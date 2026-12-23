package com.proov.proov.core.model.exception

/**
 * 앱 전체가 공유하는 실패 타입.
 * `core:network`가 모든 네트워크 실패를 이 타입으로 바꿔 던지고, Repository는 `Result.failure`로 전달한다.
 * 화면이 다르게 반응해야 할 때만 하위 타입을 추가한다.
 */
sealed class ProovException(message: String? = null, cause: Throwable? = null) : Exception(message, cause) {
    /** 응답을 받지 못한 실패(연결 끊김, 타임아웃). */
    class NetworkUnavailable(cause: Throwable? = null) : ProovException("서버에 연결할 수 없다", cause)

    /** 토큰이 없거나 갱신까지 실패해 인증되지 않은 요청. 로그인 화면 이동은 앱 최상위의 세션 만료 처리가 맡는다. */
    class Unauthorized : ProovException("인증되지 않은 요청")

    /** 서버가 에러 봉투로 거절한 요청. [code]는 `NICKNAME_TAKEN` 같은 서버 오류 코드이며 각 기능의 domain이 해석한다. */
    class Api(val status: Int, val code: String, message: String?) : ProovException(message)

    /** 해석할 수 없는 실패. 응답을 받았다면 [status]가 남는다. */
    class Unknown(val status: Int? = null, cause: Throwable? = null) :
        ProovException("알 수 없는 실패(status=$status)", cause)
}
