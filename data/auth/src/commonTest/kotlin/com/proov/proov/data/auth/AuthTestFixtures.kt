package com.proov.proov.data.auth

import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.core.network.di.createHttpClient
import com.proov.proov.data.auth.remote.service.AuthService
import com.proov.proov.domain.auth.model.SocialCredential
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.social.SocialLoginClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlin.time.Instant

internal const val REFRESH_EXPIRES_AT = "2026-12-29T11:00:00Z"

internal val tokensJson = """
    {"accessToken":"access-new","accessTokenExpiresAt":"2026-11-29T11:30:00Z",
     "refreshToken":"refresh-new","refreshTokenExpiresAt":"$REFRESH_EXPIRES_AT"}
""".trimIndent()

/** 실제 앱과 같은 실패 매핑을 거치는 Service. [handler]는 요청 경로로 응답을 고른다. */
internal fun authService(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
): AuthService = AuthService(
    createHttpClient(
        baseUrl = "https://test.proov/",
        engine = MockEngine(handler),
        retryBaseDelayMillis = 1,
    ),
)

internal fun MockRequestHandleScope.ok(
    data: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respondJson("""{"status":${status.value},"code":"OK","data":$data}""", status)

internal fun MockRequestHandleScope.fail(
    status: HttpStatusCode,
    code: String,
): HttpResponseData = respondJson("""{"status":${status.value},"code":"$code","message":"$code"}""", status)

private fun MockRequestHandleScope.respondJson(
    content: String,
    status: HttpStatusCode,
): HttpResponseData = respond(
    content = content,
    status = status,
    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
)

internal val HttpRequestData.path: String get() = url.encodedPath

internal val HttpRequestData.bodyText: String get() = (body as TextContent).text

internal class FakeSocialLoginClient(
    var result: () -> SocialCredential = { SocialCredential(SocialProvider.KAKAO, "id-token") },
) : SocialLoginClient {
    var receivedNonce: String? = null
        private set

    override suspend fun login(
        provider: SocialProvider,
        nonce: String,
    ): SocialCredential {
        receivedNonce = nonce
        return result()
    }
}

internal class FakeTokenManager(
    var access: String? = null,
    var refresh: String? = null,
    var expiresAt: Instant? = null,
) : TokenManager {
    var expireCount = 0
        private set

    private val events = Channel<Unit>(Channel.UNLIMITED)
    override val sessionExpired: Flow<Unit> = events.receiveAsFlow()

    override suspend fun accessToken(): String? = access

    override suspend fun refreshToken(): String? = refresh

    override suspend fun refreshTokenExpiresAt(): Instant? = expiresAt

    override suspend fun save(
        accessToken: String,
        refreshToken: String,
        refreshTokenExpiresAt: Instant,
    ) {
        access = accessToken
        refresh = refreshToken
        expiresAt = refreshTokenExpiresAt
    }

    override suspend fun clear() {
        access = null
        refresh = null
        expiresAt = null
    }

    override suspend fun expireSession() {
        expireCount++
        clear()
    }
}
