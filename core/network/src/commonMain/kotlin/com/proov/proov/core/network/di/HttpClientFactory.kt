package com.proov.proov.core.network.di

import com.proov.proov.core.network.BuildKonfig
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.io.IOException
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS = 15_000L
private const val MAX_RETRIES = 2
private const val RETRY_BASE_DELAY_MILLIS = 1_000L

private object KermitKtorLogger : Logger {
    private val kermit = co.touchlab.kermit.Logger.withTag("Ktor")

    override fun log(
        message: String,
    ) = kermit.d { message }
}

internal val ProovJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * 두 클라이언트가 공유하는 설정(직렬화, 타임아웃, 로깅, 재시도, 실패 매핑)으로 [HttpClient]를 만든다.
 * 토큰 문제로 실패하면 [onUnauthorized]가 불리고, [configure]로 클라이언트별 플러그인을 더한다.
 * [engine]과 [retryBaseDelayMillis]는 테스트에서 MockEngine과 짧은 대기를 넣을 때만 바꾼다.
 * 앱 코드는 이 함수를 직접 부르지 않고 `@AuthHttpClient`/`@NoAuthHttpClient`를 주입받는다.
 * data 모듈 테스트가 실제와 같은 실패 매핑으로 Service를 검증할 수 있도록 공개한다.
 */
fun createHttpClient(
    baseUrl: String = BuildKonfig.BASE_URL,
    engine: HttpClientEngine? = null,
    retryBaseDelayMillis: Long = RETRY_BASE_DELAY_MILLIS,
    onUnauthorized: suspend () -> Unit = {},
    configure: HttpClientConfig<*>.() -> Unit = {},
): HttpClient {
    require(baseUrl.isNotBlank()) { "local.properties에 base.url이 없습니다." }

    val config: HttpClientConfig<*>.() -> Unit = {
        installProovResponseValidator(ProovJson, onUnauthorized)
        install(ContentNegotiation) {
            json(ProovJson)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = TIMEOUT_MILLIS
            connectTimeoutMillis = TIMEOUT_MILLIS
        }
        // POST 등은 서버가 처리했는데 응답만 잃었을 수 있어 중복 생성을 막기 위해 GET만 재시도한다
        install(HttpRequestRetry) {
            maxRetries = MAX_RETRIES
            retryIf { request, response ->
                request.method == HttpMethod.Get && response.status == HttpStatusCode.ServiceUnavailable
            }
            retryOnExceptionIf { request, cause ->
                request.method == HttpMethod.Get && cause is IOException
            }
            exponentialDelay(baseDelayMs = retryBaseDelayMillis, randomizationMs = retryBaseDelayMillis)
        }
        // BODY는 요청·응답 라인과 본문을 남기고 헤더는 남기지 않으므로 Authorization 헤더가 로그에 노출되지 않는다.
        // 본문에는 토큰이 있으므로 출력 여부는 Kermit 전역 설정에 맡긴다(release에서는 LogWriter가 비어 있어 아무것도 출력되지 않는다)
        install(Logging) {
            level = LogLevel.BODY
            logger = KermitKtorLogger
        }
        configure()
        defaultRequest {
            url(baseUrl)
            header(HttpHeaders.ContentType, ContentType.Application.Json)
        }
    }
    return if (engine == null) HttpClient(config) else HttpClient(engine, config)
}
