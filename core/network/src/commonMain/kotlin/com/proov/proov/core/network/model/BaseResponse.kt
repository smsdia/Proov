package com.proov.proov.core.network.model

import com.proov.proov.core.model.exception.ProovException
import kotlinx.serialization.Serializable

/**
 * 서버 성공 응답 봉투. Service는 `body<BaseResponse<T>>().requireData()`로 [data]를 꺼낸다.
 * 실패 응답은 이 타입까지 오지 않고 validator가 [ProovException]으로 바꿔 던진다.
 * `data`가 없는 엔드포인트는 봉투를 읽지 않고 `Unit`을 반환한다.
 */
@Serializable
data class BaseResponse<T>(val status: Int, val code: String, val message: String? = null, val data: T? = null) {
    /** 성공 응답의 [data]. 없으면 계약 위반이므로 [ProovException.Unknown]을 던진다. */
    fun requireData(): T = data ?: throw ProovException.Unknown(
        status = status,
        cause = IllegalStateException("$code 응답에 data가 없다"),
    )
}

/** 서버 실패 응답 봉투. `errors` 맵은 화면이 쓰지 않으므로 읽지 않는다. */
@Serializable
internal data class ErrorResponse(val status: Int, val code: String, val message: String? = null)
