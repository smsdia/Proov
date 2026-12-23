package com.proov.proov.core.crypto.token

import com.proov.proov.core.crypto.SecureKey
import com.proov.proov.core.crypto.SecureStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

private val EXPIRES_AT = Instant.parse("2026-12-29T11:00:00Z")

class TokenManagerImplTest {
    private class FakeSecureStorage(
        initial: Map<SecureKey, String> = emptyMap(),
        private val failWrites: Boolean = false,
    ) : SecureStorage {
        val values = initial.toMutableMap()
        var getCount = 0
            private set

        override suspend fun put(
            key: SecureKey,
            value: String,
        ): Result<Unit> {
            if (failWrites) return Result.failure(IllegalStateException("쓰기 실패"))
            values[key] = value
            return Result.success(Unit)
        }

        override suspend fun get(
            key: SecureKey,
        ): String? {
            getCount++
            return values[key]
        }

        override suspend fun remove(
            key: SecureKey,
        ): Result<Unit> {
            values.remove(key)
            return Result.success(Unit)
        }
    }

    @Test
    fun 저장소의_토큰을_한_번만_읽는다() = runTest {
        val storage = FakeSecureStorage(mapOf(SecureKey.ACCESS_TOKEN to "access", SecureKey.REFRESH_TOKEN to "refresh"))
        val manager = TokenManagerImpl(storage)

        assertEquals("access", manager.accessToken())
        assertEquals("refresh", manager.refreshToken())
        manager.refreshTokenExpiresAt()
        // access, refresh, 만료 시각을 처음 한 번만 읽는다
        assertEquals(3, storage.getCount)
    }

    @Test
    fun 만료_시각을_저장하고_다시_읽는다() = runTest {
        val storage = FakeSecureStorage()
        TokenManagerImpl(storage).save("access", "refresh", EXPIRES_AT)

        assertEquals(EXPIRES_AT, TokenManagerImpl(storage).refreshTokenExpiresAt())
    }

    @Test
    fun 저장에_실패해도_메모리의_토큰은_유지된다() = runTest {
        val manager = TokenManagerImpl(FakeSecureStorage(failWrites = true))

        manager.save("access", "refresh", EXPIRES_AT)

        assertEquals("access", manager.accessToken())
    }

    @Test
    fun 로그아웃은_토큰을_지우고_만료를_알리지_않는다() = runTest {
        val storage = FakeSecureStorage()
        val manager = TokenManagerImpl(storage)
        manager.save("access", "refresh", EXPIRES_AT)

        manager.clear()

        assertNull(manager.accessToken())
        assertTrue(storage.values.isEmpty())
        manager.expireSession()
        val events = mutableListOf<Unit>()
        val job = launch { manager.sessionExpired.toList(events) }
        advanceUntilIdle()
        job.cancel()
        assertTrue(events.isEmpty())
    }

    @Test
    fun 세션_만료는_여러_번_불려도_한_번만_알린다() = runTest {
        val manager = TokenManagerImpl(FakeSecureStorage())
        manager.save("access", "refresh", EXPIRES_AT)

        manager.expireSession()
        manager.expireSession()

        assertNull(manager.refreshToken())
        val events = mutableListOf<Unit>()
        val job = launch { manager.sessionExpired.toList(events) }
        advanceUntilIdle()
        job.cancel()
        assertEquals(1, events.size)
    }

    @Test
    fun 수집_전에_만료돼도_알림을_잃지_않는다() = runTest {
        val manager = TokenManagerImpl(FakeSecureStorage(mapOf(SecureKey.REFRESH_TOKEN to "refresh")))

        manager.expireSession()

        manager.sessionExpired.take(1).first()
    }
}
