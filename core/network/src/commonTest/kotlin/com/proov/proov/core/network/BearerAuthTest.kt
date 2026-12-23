package com.proov.proov.core.network

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.core.network.auth.AuthTokenRefresher
import com.proov.proov.core.network.auth.installBearerAuth
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class BearerAuthTest {
    private val expiredResponse = """{"status":401,"code":"EXPIRED_TOKEN"}"""
    private val okResponse = """{"status":200,"code":"OK","data":null}"""

    @Test
    fun 저장된_Access_Token을_붙인다() = runTest {
        val tokenManager = FakeTokenManager(access = "access-1", refresh = "refresh-1")
        var authorization: String? = null
        val client = testClient(
            MockEngine { request ->
                authorization = request.headers[HttpHeaders.Authorization]
                respondJson(okResponse)
            },
        ) { installBearerAuth(tokenManager) { true } }

        client.get("api")

        assertEquals("Bearer access-1", authorization)
    }

    @Test
    fun 로그아웃_뒤_다시_로그인하면_새_토큰을_붙인다() = runTest {
        val tokenManager = FakeTokenManager(access = "old", refresh = "refresh")
        val authorizations = mutableListOf<String?>()
        val client = testClient(
            MockEngine { request ->
                authorizations += request.headers[HttpHeaders.Authorization]
                respondJson(okResponse)
            },
        ) { installBearerAuth(tokenManager) { true } }

        client.get("api")
        tokenManager.clear()
        tokenManager.save("new", "refresh-2", Instant.DISTANT_FUTURE)
        client.get("api")

        assertEquals(listOf<String?>("Bearer old", "Bearer new"), authorizations)
    }

    @Test
    fun 만료된_토큰은_재발급_후_재시도한다() = runTest {
        val tokenManager = FakeTokenManager(access = "expired", refresh = "refresh-1")
        val refresher = AuthTokenRefresher {
            tokenManager.save("fresh", "refresh-2", Instant.DISTANT_FUTURE)
            true
        }
        val client = testClient(
            MockEngine { request ->
                if (request.headers[HttpHeaders.Authorization] == "Bearer fresh") {
                    respondJson(okResponse)
                } else {
                    respondJson(expiredResponse, HttpStatusCode.Unauthorized)
                }
            },
        ) { installBearerAuth(tokenManager, refresher) }

        client.get("api")

        assertEquals(0, tokenManager.expireCount)
    }

    @Test
    fun 동시에_만료돼도_재발급은_한_번이다() = runTest {
        val tokenManager = FakeTokenManager(access = "expired", refresh = "refresh-1")
        var refreshCount = 0
        val refresher = AuthTokenRefresher {
            refreshCount++
            delay(10)
            tokenManager.save("fresh", "refresh-2", Instant.DISTANT_FUTURE)
            true
        }
        val client = testClient(
            MockEngine { request ->
                if (request.headers[HttpHeaders.Authorization] == "Bearer fresh") {
                    respondJson(okResponse)
                } else {
                    respondJson(expiredResponse, HttpStatusCode.Unauthorized)
                }
            },
        ) { installBearerAuth(tokenManager, refresher) }

        List(3) { async { client.get("api") } }.awaitAll()

        assertEquals(1, refreshCount)
    }

    @Test
    fun 재발급에_실패하면_Unauthorized이고_세션을_만료시킨다() = runTest {
        val tokenManager = FakeTokenManager(access = "expired", refresh = "dead")
        val refresher = AuthTokenRefresher {
            tokenManager.expireSession()
            false
        }
        val client = testClient(
            MockEngine { respondJson(expiredResponse, HttpStatusCode.Unauthorized) },
            onUnauthorized = tokenManager::expireSession,
        ) { installBearerAuth(tokenManager, refresher) }

        assertFailsWith<ProovException.Unauthorized> { client.get("api") }

        assertEquals(null, tokenManager.accessToken())
    }

    @Test
    fun 재발급이_일시적으로_실패하면_세션을_유지한다() = runTest {
        val tokenManager = FakeTokenManager(access = "expired", refresh = "refresh-1")
        val refresher = AuthTokenRefresher { throw ProovException.NetworkUnavailable() }
        val client = testClient(
            MockEngine { respondJson(expiredResponse, HttpStatusCode.Unauthorized) },
            onUnauthorized = tokenManager::expireSession,
        ) { installBearerAuth(tokenManager, refresher) }

        assertFailsWith<ProovException.NetworkUnavailable> { client.get("api") }

        assertEquals(0, tokenManager.expireCount)
        assertEquals("refresh-1", tokenManager.refreshToken())
    }

    @Test
    fun 재발급_후에도_401이면_세션을_만료시킨다() = runTest {
        val tokenManager = FakeTokenManager(access = "invalid", refresh = "refresh-1")
        val refresher = AuthTokenRefresher {
            tokenManager.save("still-invalid", "refresh-2", Instant.DISTANT_FUTURE)
            true
        }
        val client = testClient(
            MockEngine { respondJson("""{"status":401,"code":"INVALID_TOKEN"}""", HttpStatusCode.Unauthorized) },
            onUnauthorized = tokenManager::expireSession,
        ) { installBearerAuth(tokenManager, refresher) }

        assertFailsWith<ProovException.Unauthorized> { client.get("api") }

        assertEquals(1, tokenManager.expireCount)
    }
}
