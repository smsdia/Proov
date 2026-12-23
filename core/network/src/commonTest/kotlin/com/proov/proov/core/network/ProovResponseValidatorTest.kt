package com.proov.proov.core.network

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.core.network.model.BaseResponse
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ProovResponseValidatorTest {
    @Serializable
    private data class Nickname(val nickname: String)

    @Test
    fun 성공_봉투는_data를_꺼낸다() = runTest {
        val client =
            testClient(
                MockEngine {
                    respondJson("""{"status":200,"code":"OK","message":"성공","data":{"nickname":"수달"}}""")
                }
            )

        val data = client.get("api").body<BaseResponse<Nickname>>().requireData()

        assertEquals(Nickname("수달"), data)
    }

    @Test
    fun 성공인데_data가_없으면_Unknown이다() = runTest {
        val client = testClient(MockEngine { respondJson("""{"status":200,"code":"OK","data":null}""") })

        val error = assertFailsWith<ProovException.Unknown> {
            client.get("api").body<BaseResponse<Nickname>>().requireData()
        }

        assertEquals(200, error.status)
    }

    @Test
    fun 에러_봉투는_Api로_바뀐다() = runTest {
        val client = testClient(
            MockEngine {
                respondJson("""{"status":409,"code":"NICKNAME_TAKEN","message":"이미 사용 중"}""", HttpStatusCode.Conflict)
            },
        )

        val error = assertFailsWith<ProovException.Api> { client.post("api") }

        assertEquals(409, error.status)
        assertEquals("NICKNAME_TAKEN", error.code)
        assertEquals("이미 사용 중", error.message)
    }

    @Test
    fun 토큰_오류_401은_Unauthorized다() = runTest {
        val client = testClient(
            MockEngine { respondJson("""{"status":401,"code":"EXPIRED_TOKEN"}""", HttpStatusCode.Unauthorized) },
        )

        assertFailsWith<ProovException.Unauthorized> { client.get("api") }
    }

    @Test
    fun 업무_오류_401은_Api다() = runTest {
        val client = testClient(
            MockEngine {
                respondJson("""{"status":401,"code":"LOGIN_ATTEMPT_INVALID"}""", HttpStatusCode.Unauthorized)
            },
        )

        val error = assertFailsWith<ProovException.Api> { client.post("api") }

        assertEquals("LOGIN_ATTEMPT_INVALID", error.code)
    }

    @Test
    fun 해석할_수_없는_본문은_Unknown이다() = runTest {
        val client = testClient(MockEngine { respond("", HttpStatusCode.NotAcceptable) })

        val error = assertFailsWith<ProovException.Unknown> { client.get("api") }

        assertEquals(406, error.status)
    }

    @Test
    fun 입출력_오류는_NetworkUnavailable이다() = runTest {
        val client = testClient(MockEngine { throw IOException("끊김") })

        assertFailsWith<ProovException.NetworkUnavailable> { client.post("api") }
    }

    @Test
    fun GET의_503은_두_번_재시도한다() = runTest {
        var requestCount = 0
        val client = testClient(
            MockEngine {
                requestCount++
                respondJson("""{"status":503,"code":"SERVICE_UNAVAILABLE"}""", HttpStatusCode.ServiceUnavailable)
            },
        )

        assertFailsWith<ProovException.Api> { client.get("api") }

        assertEquals(3, requestCount)
    }

    @Test
    fun POST의_503은_재시도하지_않는다() = runTest {
        var requestCount = 0
        val client = testClient(
            MockEngine {
                requestCount++
                respondJson("""{"status":503,"code":"SERVICE_UNAVAILABLE"}""", HttpStatusCode.ServiceUnavailable)
            },
        )

        assertFailsWith<ProovException.Api> { client.post("api") }

        assertEquals(1, requestCount)
    }

    @Test
    fun GET의_입출력_오류는_재시도_후_성공할_수_있다() = runTest {
        var requestCount = 0
        val client = testClient(
            MockEngine {
                requestCount++
                if (requestCount == 1) throw IOException("끊김")
                respondJson("""{"status":200,"code":"OK","data":{"nickname":"수달"}}""")
            },
        )

        val data = client.get("api").body<BaseResponse<Nickname>>().requireData()

        assertEquals(Nickname("수달"), data)
        assertEquals(2, requestCount)
    }
}
