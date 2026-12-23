package com.proov.proov.core.crypto.token

import co.touchlab.kermit.Logger
import com.proov.proov.core.crypto.SecureKey
import com.proov.proov.core.crypto.SecureStorage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Instant

@Inject
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class TokenManagerImpl(private val secureStorage: SecureStorage) : TokenManager {
    private val logger = Logger.withTag("TokenManager")
    private val mutex = Mutex()

    // 저장소를 한 번 읽은 뒤에는 메모리 값이 기준이다
    private var isLoaded = false
    private var accessToken: String? = null
    private var refreshToken: String? = null
    private var refreshTokenExpiresAt: Instant? = null

    // 앱 최상위가 수집을 시작하기 전에 만료돼도 알림을 잃지 않도록 버퍼에 남긴다
    private val expiredEvents = Channel<Unit>(Channel.CONFLATED)
    override val sessionExpired: Flow<Unit> = expiredEvents.receiveAsFlow()

    override suspend fun accessToken(): String? = mutex.withLock {
        loadLocked()
        accessToken
    }

    override suspend fun refreshToken(): String? = mutex.withLock {
        loadLocked()
        refreshToken
    }

    override suspend fun refreshTokenExpiresAt(): Instant? = mutex.withLock {
        loadLocked()
        refreshTokenExpiresAt
    }

    override suspend fun save(
        accessToken: String,
        refreshToken: String,
        refreshTokenExpiresAt: Instant,
    ) = mutex.withLock {
        this.accessToken = accessToken
        this.refreshToken = refreshToken
        this.refreshTokenExpiresAt = refreshTokenExpiresAt
        isLoaded = true
        putOrLog(SecureKey.ACCESS_TOKEN, accessToken)
        putOrLog(SecureKey.REFRESH_TOKEN, refreshToken)
        putOrLog(SecureKey.REFRESH_TOKEN_EXPIRES_AT, refreshTokenExpiresAt.toString())
    }

    override suspend fun clear() = mutex.withLock {
        clearLocked()
    }

    override suspend fun expireSession() = mutex.withLock {
        loadLocked()
        val hadSession = accessToken != null || refreshToken != null
        clearLocked()
        if (hadSession) expiredEvents.trySend(Unit)
        Unit
    }

    private suspend fun loadLocked() {
        if (isLoaded) return
        // 일시적 입출력 오류는 전파하고 isLoaded를 남기지 않아 다음 호출에서 다시 읽는다
        accessToken = secureStorage.get(SecureKey.ACCESS_TOKEN)
        refreshToken = secureStorage.get(SecureKey.REFRESH_TOKEN)
        refreshTokenExpiresAt = secureStorage.get(SecureKey.REFRESH_TOKEN_EXPIRES_AT)?.let(Instant::parseOrNull)
        isLoaded = true
    }

    private suspend fun clearLocked() {
        accessToken = null
        refreshToken = null
        refreshTokenExpiresAt = null
        isLoaded = true
        TOKEN_KEYS.forEach { key ->
            secureStorage.remove(key).onFailure { logger.w(it) { "${key.id} 삭제 실패" } }
        }
    }

    private suspend fun putOrLog(
        key: SecureKey,
        value: String,
    ) {
        secureStorage.put(key, value).onFailure { logger.w(it) { "${key.id} 저장 실패" } }
    }

    private companion object {
        val TOKEN_KEYS = listOf(SecureKey.ACCESS_TOKEN, SecureKey.REFRESH_TOKEN, SecureKey.REFRESH_TOKEN_EXPIRES_AT)
    }
}
