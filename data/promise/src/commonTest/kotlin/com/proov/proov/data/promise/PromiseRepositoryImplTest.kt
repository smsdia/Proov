package com.proov.proov.data.promise

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.PromiseSettings
import com.proov.proov.domain.promise.model.VerificationMethod
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PromiseRepositoryImplTest {
    private val settings = PromiseSettings(
        title = "책 읽기",
        weeklyTargetDays = 3,
        dailyTargetCount = 1,
        startsOn = LocalDate(2026, 12, 31),
        endsOn = LocalDate(2027, 1, 27),
        verificationMethods = setOf(VerificationMethod.PHOTO, VerificationMethod.TEXT),
    )

    private val savedJson = """{"promiseId":"P1","groupId":"G1","groupName":"책 읽는 모임","promiseTitle":"책 읽기",
        "verificationMethods":["TEXT","VIDEO"],"weeklyTargetDays":3,"dailyTargetCount":1,
        "startsOn":"2027-01-04","endsOn":"2027-01-31","revisionCount":0,"remainingRevisionCount":3}"""

    @Test
    fun 생성은_모임_id와_날짜와_인증_방식을_보내고_저장된_날짜를_돌려준다() = runTest {
        var body = ""
        val repository = promiseRepository { request ->
            body = request.bodyText
            ok(savedJson, HttpStatusCode.Created)
        }

        val saved = repository.createPromise("G1", settings).getOrThrow()

        assertEquals(
            """{"groupId":"G1","title":"책 읽기","weeklyTargetDays":3,"dailyTargetCount":1,""" +
                """"startsOn":"2026-12-31","endsOn":"2027-01-27","verificationMethods":["TEXT","PHOTO"]}""",
            body,
        )
        assertEquals(LocalDate(2027, 1, 4), saved.startsOn)
        assertEquals("책 읽는 모임", saved.crewName)
        // 모르는 인증 방식은 버린다
        assertEquals(setOf(VerificationMethod.TEXT), saved.verificationMethods)
    }

    @Test
    fun 수정은_모임_id_없이_PUT으로_보낸다() = runTest {
        var method: HttpMethod? = null
        var body = ""
        val repository = promiseRepository { request ->
            method = request.method
            body = request.bodyText
            ok(savedJson)
        }

        repository.updatePromise("P1", settings).getOrThrow()

        assertEquals(HttpMethod.Put, method)
        assertEquals(false, body.contains("groupId"))
    }

    @Test
    fun 삭제_미리보기는_개수를_Int로_바꾼다() = runTest {
        val repository = promiseRepository {
            ok("""{"promiseTitle":"아침 달리기","verificationCount":2,"receivedCheerCount":1}""")
        }

        val preview = repository.getDeletionPreview("P1").getOrThrow()

        assertEquals("아침 달리기", preview.title)
        assertEquals(2, preview.verificationCount)
        assertEquals(1, preview.receivedCheerCount)
    }

    @Test
    fun 삭제는_data가_null이어도_성공한다() = runTest {
        val repository = promiseRepository { ok("null") }

        assertEquals(Unit, repository.deletePromise("P1").getOrThrow())
    }

    @Test
    fun 화면이_분기하는_서버_코드는_PromiseException으로_바꾼다() = runTest {
        val cases = listOf(
            Triple(HttpStatusCode.BadRequest, "PROMISE_START_DATE_INVALID", PromiseException.StartDateInvalid::class),
            Triple(HttpStatusCode.NotFound, "PROMISE_NOT_FOUND", PromiseException.PromiseNotFound::class),
            Triple(HttpStatusCode.NotFound, "GROUP_NOT_FOUND", PromiseException.NotMember::class),
            Triple(HttpStatusCode.Forbidden, "FORBIDDEN", PromiseException.NotMember::class),
            Triple(HttpStatusCode.Conflict, "GROUP_ENDED", PromiseException.CrewEnded::class),
            Triple(HttpStatusCode.Conflict, "PROMISE_REVISION_LIMIT", PromiseException.RevisionLimit::class),
            Triple(HttpStatusCode.BadRequest, "PROMISE_END_DATE_PASSED", PromiseException.EndDatePassed::class),
            Triple(
                HttpStatusCode.BadRequest,
                "PROMISE_START_DATE_IMMUTABLE",
                PromiseException.StartDateImmutable::class
            ),
        )
        cases.forEach { (status, code, type) ->
            val repository = promiseRepository { fail(status, code) }

            val error = repository.createPromise("G1", settings).exceptionOrNull()

            assertEquals(type, error!!::class, code)
        }
    }

    @Test
    fun 화면이_반응하지_않는_코드는_Api로_남긴다() = runTest {
        val repository = promiseRepository { fail(HttpStatusCode.BadRequest, "PROMISE_PERIOD_INVALID") }

        val error = repository.createPromise("G1", settings).exceptionOrNull()

        assertIs<ProovException.Api>(error)
        assertEquals("PROMISE_PERIOD_INVALID", error.code)
    }
}
