package com.proov.proov.domain.auth.social

import com.proov.proov.domain.auth.model.SocialCredential
import com.proov.proov.domain.auth.model.SocialProvider

/**
 * 플랫폼 소셜 SDK 로그인 계약. 구현은 `data:auth`의 플랫폼 소스셋에 있다.
 * 화면을 띄우는 SDK라도 구현이 현재 화면을 직접 찾으므로 호출하는 쪽은 Context를 넘기지 않는다.
 */
interface SocialLoginClient {
    /**
     * [provider]로 로그인해 ID 토큰을 받는다. [nonce]는 서버의 로그인 시작 API가 준 값을 그대로 넘긴다.
     *
     * @throws SocialLoginException 사용자가 취소했거나 SDK가 실패한 경우
     */
    suspend fun login(
        provider: SocialProvider,
        nonce: String,
    ): SocialCredential
}

/** 소셜 SDK 로그인 실패. 화면은 [Cancelled]면 아무것도 하지 않고 [Failed]면 오류를 알린다. */
sealed class SocialLoginException(message: String? = null, cause: Throwable? = null) : Exception(message, cause) {
    /** 사용자가 로그인 화면을 닫은 경우. */
    class Cancelled : SocialLoginException("사용자가 소셜 로그인을 취소했다")

    /** SDK 오류, 지원하지 않는 수단, ID 토큰 누락 등. */
    class Failed(message: String, cause: Throwable? = null) : SocialLoginException(message, cause)
}
