package com.proov.proov.core.network.di

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.core.network.model.ErrorResponse
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlin.coroutines.cancellation.CancellationException

// 토큰 문제를 뜻하는 401 코드. 그 밖의 401(INVALID_ID_TOKEN 등)은 화면이 분기하는 업무 오류다
private val TOKEN_ERROR_CODES = setOf("UNAUTHORIZED", "EXPIRED_TOKEN", "INVALID_TOKEN")

/**
 * 모든 실패를 [ProovException]으로 바꾸는 검증기. 호출하는 쪽이 빠뜨릴 수 없도록 클라이언트 생성 시 한 번 설치한다.
 * 토큰 문제로 [ProovException.Unauthorized]가 될 때 던지기 전에 [onUnauthorized]를 호출한다.
 */
internal fun HttpClientConfig<*>.installProovResponseValidator(
    json: Json,
    onUnauthorized: suspend () -> Unit,
) {
    HttpResponseValidator {
        validateResponse { response ->
            if (response.status.isSuccess()) return@validateResponse
            val exception = response.toProovException(json)
            if (exception is ProovException.Unauthorized) onUnauthorized()
            throw exception
        }
        handleResponseExceptionWithRequest { cause, _ ->
            throw cause.toProovException()
        }
    }
}

private suspend fun HttpResponse.toProovException(
    json: Json,
): ProovException {
    val body = errorBodyOrNull(json)
    return when {
        status == HttpStatusCode.Unauthorized && (body == null || body.code in TOKEN_ERROR_CODES) ->
            ProovException.Unauthorized()

        body != null -> ProovException.Api(status = status.value, code = body.code, message = body.message)

        else -> ProovException.Unknown(status = status.value)
    }
}

// 406처럼 본문이 없거나 HTML 오류 페이지면 봉투를 해석할 수 없다
private suspend fun HttpResponse.errorBodyOrNull(
    json: Json,
): ErrorResponse? = try {
    json.decodeFromString<ErrorResponse>(bodyAsText())
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}

// 취소는 그대로 전파해야 suspendRunCatching이 취소와 타임아웃을 구분할 수 있다
private fun Throwable.toProovException(): Throwable = when (this) {
    is ProovException, is CancellationException -> this
    is IOException -> ProovException.NetworkUnavailable(this)
    else -> ProovException.Unknown(cause = this)
}
