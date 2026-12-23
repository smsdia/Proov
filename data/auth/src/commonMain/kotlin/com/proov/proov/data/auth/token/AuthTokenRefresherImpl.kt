package com.proov.proov.data.auth.token

import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.core.network.auth.AuthTokenRefresher
import com.proov.proov.data.auth.remote.dto.request.RefreshTokenRequest
import com.proov.proov.data.auth.remote.service.AuthService
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * `/auth/refresh`로 토큰을 회전한다. 동시 재발급은 `core:network`의 bearer 플러그인이 하나로 합친 뒤 부른다.
 * 오프라인·503 같은 일시적 실패는 예외로 전파해 세션을 유지하고, 복구할 수 없을 때만 세션을 만료시킨다.
 */
@Inject
@ContributesBinding(AppScope::class)
class AuthTokenRefresherImpl internal constructor(
    private val service: AuthService,
    private val tokenManager: TokenManager,
) : AuthTokenRefresher {
    override suspend fun refresh(): Boolean {
        val refreshToken = tokenManager.refreshToken() ?: return expire()
        val tokens = try {
            service.refresh(RefreshTokenRequest(refreshToken))
        } catch (e: ProovException.Api) {
            return when (e.code) {
                // 같은 로그인으로 다시 회전할 수 없다. 소셜 로그인부터 다시 해야 한다
                "REFRESH_TOKEN_INVALID", "REFRESH_TOKEN_REUSED", "INVALID_INPUT" -> expire()
                // 이미 회전된 토큰을 다시 낸 경우. 409는 새 토큰을 주지 않으므로 그 사이 저장된 최신 토큰이 있을 때만 이어 간다.
                // 없으면 회전 응답을 잃은 것이라 같은 토큰을 다시 내면 세션 전체가 폐기되므로 재로그인으로 보낸다
                "REFRESH_TOKEN_RACE" -> tokenManager.refreshToken().let { it != null && it != refreshToken } || expire()
                else -> throw e
            }
        }
        tokenManager.save(tokens)
        return true
    }

    private suspend fun expire(): Boolean {
        tokenManager.expireSession()
        return false
    }
}
