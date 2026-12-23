package com.proov.proov.core.network.di

import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.core.network.auth.AuthTokenRefresher
import com.proov.proov.core.network.auth.installBearerAuth
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient

/**
 * shared의 AppGraph가 컴파일 시점에 자동으로 수집한다.
 * 한정자 없는 [HttpClient]는 제공하지 않으므로 Service는 [AuthHttpClient]와 [NoAuthHttpClient] 중 하나를 골라야 한다.
 */
@BindingContainer
@ContributesTo(AppScope::class)
object NetworkProvider {
    @Provides
    @SingleIn(AppScope::class)
    @NoAuthHttpClient
    fun provideNoAuthHttpClient(): HttpClient = createHttpClient()

    @Provides
    @SingleIn(AppScope::class)
    @AuthHttpClient
    fun provideAuthHttpClient(
        tokenManager: TokenManager,
        refresher: AuthTokenRefresher,
    ): HttpClient = createHttpClient(
        // 재발급까지 실패한 401이면 세션을 끝내 앱 최상위가 로그인 화면으로 보낸다
        onUnauthorized = tokenManager::expireSession,
    ) {
        installBearerAuth(tokenManager, refresher)
    }
}
