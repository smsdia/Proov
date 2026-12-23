package com.proov.proov.data.auth

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.data.auth.token.AuthTokenRefresherImpl
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

class AuthTokenRefresherImplTest {
    private val tokenManager =
        FakeTokenManager(access = "access-old", refresh = "refresh-old", expiresAt = Instant.DISTANT_FUTURE)

    @Test
    fun 재발급에_성공하면_두_토큰을_함께_교체한다() = runTest {
        var body = ""
        val refresher = AuthTokenRefresherImpl(
            authService { request ->
                body = request.bodyText
                ok(tokensJson)
            },
            tokenManager,
        )

        assertTrue(refresher.refresh())

        assertEquals("""{"refreshToken":"refresh-old"}""", body)
        assertEquals("access-new", tokenManager.access)
        assertEquals("refresh-new", tokenManager.refresh)
    }

    @Test
    fun 재사용이_감지되면_세션을_만료시킨다() = runTest {
        val refresher = AuthTokenRefresherImpl(
            authService { fail(HttpStatusCode.Unauthorized, "REFRESH_TOKEN_REUSED") },
            tokenManager,
        )

        assertFalse(refresher.refresh())

        assertEquals(1, tokenManager.expireCount)
    }

    @Test
    fun 경합_중_다른_요청이_저장한_토큰이_있으면_그_토큰을_쓴다() = runTest {
        val refresher = AuthTokenRefresherImpl(
            authService {
                tokenManager.refresh = "refresh-saved-by-other"
                fail(HttpStatusCode.Conflict, "REFRESH_TOKEN_RACE")
            },
            tokenManager,
        )

        assertTrue(refresher.refresh())

        assertEquals(0, tokenManager.expireCount)
    }

    @Test
    fun 경합인데_최신_토큰이_없으면_세션을_만료시킨다() = runTest {
        val refresher = AuthTokenRefresherImpl(
            authService { fail(HttpStatusCode.Conflict, "REFRESH_TOKEN_RACE") },
            tokenManager,
        )

        assertFalse(refresher.refresh())

        assertEquals(1, tokenManager.expireCount)
    }

    @Test
    fun 일시적_장애는_예외로_전파하고_세션을_유지한다() = runTest {
        val refresher = AuthTokenRefresherImpl(
            authService { fail(HttpStatusCode.ServiceUnavailable, "SERVICE_UNAVAILABLE") },
            tokenManager,
        )

        assertFailsWith<ProovException.Api> { refresher.refresh() }

        assertEquals(0, tokenManager.expireCount)
        assertEquals("refresh-old", tokenManager.refresh)
    }

    @Test
    fun Refresh_Token이_없으면_재발급하지_않고_만료시킨다() = runTest {
        tokenManager.clear()
        val refresher = AuthTokenRefresherImpl(authService { error("호출하지 않는다") }, tokenManager)

        assertFalse(refresher.refresh())
    }
}
