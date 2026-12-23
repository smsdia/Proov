package com.proov.proov.core.crypto.token

import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/**
 * 로그인 토큰의 단일 보관소.
 * [SecureStorage][com.proov.proov.core.crypto.SecureStorage] 위에 메모리 캐시를 두며, 네트워크는 알지 못한다.
 * 로그인·회원가입·재발급은 [save], 사용자 로그아웃은 [clear], 복구할 수 없는 인증 실패는 [expireSession]을 호출한다.
 */
interface TokenManager {
    /** 세션 만료 알림. 토큰이 남아 있던 상태에서 [expireSession]이 불렸을 때만 한 번 방출하며, 수집 전 방출은 보관된다. */
    val sessionExpired: Flow<Unit>

    suspend fun accessToken(): String?

    suspend fun refreshToken(): String?

    /** 스플래시의 자동 로그인 판단에 쓰는 Refresh Token 만료 시각. 저장된 적이 없거나 해석할 수 없으면 `null`. */
    suspend fun refreshTokenExpiresAt(): Instant?

    /** 저장소 쓰기에 실패해도 메모리에는 반영되므로 앱이 살아 있는 동안 세션이 유지된다. */
    suspend fun save(
        accessToken: String,
        refreshToken: String,
        refreshTokenExpiresAt: Instant,
    )

    /** 사용자 로그아웃용 삭제. [sessionExpired]를 방출하지 않는다. */
    suspend fun clear()

    /** 토큰을 삭제하고 세션 만료를 알린다. 동시에 여러 번 불려도 알림은 한 번이다. */
    suspend fun expireSession()
}
