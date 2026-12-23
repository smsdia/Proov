package com.proov.proov.core.network.auth

/**
 * Access Token 재발급 계약. 재발급 엔드포인트와 규칙은 auth 기능의 지식이므로 `data:auth`가 구현한다.
 * bearer 플러그인이 동시 재발급을 하나로 합친 뒤 호출하므로 구현은 한 번의 재발급만 처리하면 된다.
 */
fun interface AuthTokenRefresher {
    /**
     * 새 토큰을 [TokenManager][com.proov.proov.core.crypto.token.TokenManager]에 저장했으면 `true`.
     * Refresh Token이 죽어 복구할 수 없으면(`REFRESH_TOKEN_INVALID`, `REFRESH_TOKEN_REUSED`)
     * 구현이 `expireSession()`을 호출한 뒤 `false`를 반환한다.
     * 오프라인·타임아웃·503 같은 일시적 실패는 `false`가 아니라 예외를 던진다.
     * `false`는 세션 만료로 이어지지만, 예외는 원래 요청만 실패시키고 세션을 유지한다.
     */
    suspend fun refresh(): Boolean
}
