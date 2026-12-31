package com.proov.proov.data.promise

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private const val SENT_CHEER = """{"cheerId":"C1","promiseId":"P1","verificationId":null,"cheerType":"GREAT_JOB",
    "sentAt":"2026-12-12T09:00:00Z"}"""

class CheerRepositoryImplTest {
    @Test
    fun 공약_응원은_공약_경로로_응원_종류를_보낸다() = runTest {
        var method: HttpMethod? = null
        var path = ""
        var body = ""
        val repository = cheerRepository { request ->
            method = request.method
            path = request.path
            body = request.bodyText
            ok(SENT_CHEER, HttpStatusCode.Created)
        }

        repository.sendPromiseCheer("P1", CheerType.KEEP_GOING).getOrThrow()

        assertEquals(HttpMethod.Post, method)
        assertEquals("/api/v1/promises/P1/cheers", path)
        assertEquals("""{"cheerType":"KEEP_GOING"}""", body)
    }

    @Test
    fun 인증_응원은_인증_경로로_응원_종류를_보낸다() = runTest {
        var path = ""
        var body = ""
        val repository = cheerRepository { request ->
            path = request.path
            body = request.bodyText
            ok(SENT_CHEER, HttpStatusCode.Created)
        }

        repository.sendVerificationCheer("V1", CheerType.CHEER_UP).getOrThrow()

        assertEquals("/api/v1/verifications/V1/cheers", path)
        assertEquals("""{"cheerType":"CHEER_UP"}""", body)
    }

    @Test
    fun 응원_거절은_CheerException으로_바꾼다() = runTest {
        val cases = listOf(
            Triple(HttpStatusCode.Conflict, "CHEER_ALREADY_SENT_TODAY", CheerException.AlreadySent::class),
            Triple(HttpStatusCode.Conflict, "CHEER_ALREADY_SENT", CheerException.AlreadySent::class),
            Triple(HttpStatusCode.Forbidden, "CHEER_TO_SELF_NOT_ALLOWED", CheerException.SelfCheer::class),
            Triple(HttpStatusCode.NotFound, "PROMISE_NOT_FOUND", CheerException.TargetNotFound::class),
            Triple(HttpStatusCode.NotFound, "VERIFICATION_NOT_FOUND", CheerException.TargetNotFound::class),
            Triple(HttpStatusCode.NotFound, "GROUP_MEMBER_NOT_FOUND", CheerException.TargetNotFound::class),
            Triple(HttpStatusCode.NotFound, "GROUP_NOT_FOUND", CheerException.NotMember::class),
            Triple(HttpStatusCode.Conflict, "GROUP_ENDED", CheerException.CrewEnded::class),
        )
        cases.forEach { (status, code, type) ->
            val repository = cheerRepository { fail(status, code) }

            val promiseError = repository.sendPromiseCheer("P1", CheerType.GREAT_JOB).exceptionOrNull()
            val verificationError = repository.sendVerificationCheer("V1", CheerType.GREAT_JOB).exceptionOrNull()

            assertEquals(type, promiseError!!::class, code)
            assertEquals(type, verificationError!!::class, code)
        }
    }

    @Test
    fun 따로_반응하지_않는_거절은_Api로_둔다() = runTest {
        val repository = cheerRepository { fail(HttpStatusCode.BadRequest, "INVALID_INPUT") }

        val error = repository.sendPromiseCheer("P1", CheerType.GREAT_JOB).exceptionOrNull()

        assertIs<ProovException.Api>(error)
    }

    @Test
    fun 받은_응원은_서버_순서를_지키고_모르는_종류는_뺀다() = runTest {
        var path = ""
        val repository = cheerRepository { request ->
            path = request.path
            ok(
                """{"receivedCheerCount":6,"cheers":[
                    {"cheerType":"CHEER_UP","receivedCount":3,"lastReceivedAt":"2026-12-12T10:00:00Z"},
                    {"cheerType":"UNKNOWN","receivedCount":1,"lastReceivedAt":"2026-12-12T09:30:00Z"},
                    {"cheerType":"GREAT_JOB","receivedCount":2,"lastReceivedAt":"2026-12-12T09:00:00Z"}]}""",
            )
        }

        val cheers = repository.getReceivedCheers("P1").getOrThrow()

        assertEquals("/api/v1/promises/P1/cheers", path)
        assertEquals(listOf(ReceivedCheer(CheerType.CHEER_UP, 3), ReceivedCheer(CheerType.GREAT_JOB, 2)), cheers)
    }

    @Test
    fun 받은_응원이_없으면_빈_목록이고_공약이_없으면_TargetNotFound() = runTest {
        val empty = cheerRepository { ok("""{"receivedCheerCount":0,"cheers":[]}""") }
        assertEquals(emptyList(), empty.getReceivedCheers("P1").getOrThrow())

        val missing = cheerRepository { fail(HttpStatusCode.NotFound, "PROMISE_NOT_FOUND") }
        assertIs<CheerException.TargetNotFound>(missing.getReceivedCheers("P1").exceptionOrNull())
    }
}
