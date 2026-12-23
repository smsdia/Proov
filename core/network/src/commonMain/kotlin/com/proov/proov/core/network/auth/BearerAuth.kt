package com.proov.proov.core.network.auth

import com.proov.proov.core.crypto.token.TokenManager
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * `@AuthHttpClient` 전용 bearer 인증 설치.
 * 401이면 [AuthTokenRefresher]로 한 번 재발급하고 원래 요청을 재시도한다.
 * 재시도까지 401일 때의 세션 만료는 클라이언트 생성 시 `onUnauthorized`로 처리한다.
 */
internal fun HttpClientConfig<*>.installBearerAuth(
    tokenManager: TokenManager,
    refresher: AuthTokenRefresher,
) {
    val refreshMutex = Mutex()

    install(Auth) {
        bearer {
            // TokenManager가 메모리 캐시를 가지므로 Ktor 캐시는 끈다. 켜 두면 로그아웃·재로그인 뒤에도 이전 토큰을 보낸다
            cacheTokens = false
            loadTokens { tokenManager.bearerTokens() }
            refreshTokens {
                refreshMutex.withLock {
                    // 기다리는 동안 다른 요청이 이미 재발급했으면 다시 요청하지 않고 그 토큰을 쓴다
                    val current = tokenManager.bearerTokens()
                    if (current != null && current.accessToken != oldTokens?.accessToken) return@withLock current
                    if (refresher.refresh()) tokenManager.bearerTokens() else null
                }
            }
        }
    }
}

private suspend fun TokenManager.bearerTokens(): BearerTokens? = accessToken()?.let { BearerTokens(it, refreshToken()) }
