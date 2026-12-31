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
    fun 상세는_설정과_이번_주_진행을_매핑하고_모르는_인증_방식은_뺀다() = runTest {
        var path = ""
        val repository = promiseRepository { request ->
            path = request.path
            ok(
                """{"verificationMethods":["TEXT","VIDEO"],"startsOn":"2026-12-12","endsOn":"2027-01-08",
                    "weeklyTargetDays":3,"dailyTargetCount":2,"thisWeekAchievedDays":1,"todayVerificationCount":1}""",
            )
        }

        val detail = repository.getPromiseDetail("P1").getOrThrow()

        assertEquals("/api/v1/promises/P1", path)
        assertEquals(setOf(VerificationMethod.TEXT), detail.verificationMethods)
        assertEquals(LocalDate(2026, 12, 12), detail.startsOn)
        assertEquals(LocalDate(2027, 1, 8), detail.endsOn)
        assertEquals(1, detail.thisWeekAchievedDays)
        assertEquals(1, detail.todayVerificationCount)
    }

    @Test
    fun 상세를_작성자가_아닌_회원이_부르면_NotMember() = runTest {
        val repository = promiseRepository { fail(HttpStatusCode.Forbidden, "FORBIDDEN") }

        assertIs<PromiseException.NotMember>(repository.getPromiseDetail("P1").exceptionOrNull())
    }

    @Test
    fun 요약은_진행_중이면_달성_현황을_매핑한다() = runTest {
        var path = ""
        val repository = promiseRepository { request ->
            path = request.path
            ok(
                """{"promiseTitle":"책 읽기","groupId":"G1","groupName":"책 읽는 모임","isMine":true,
                    "endsOn":"2027-01-08","isEnded":false,"progress":{"achievementRate":14,"verificationCount":4,
                    "currentStreakDays":2,"targetVerificationCount":28},"remainingRevisionCount":3}""",
            )
        }

        val summary = repository.getPromiseSummary("P1").getOrThrow()

        assertEquals("/api/v1/promises/P1/summary", path)
        assertEquals("G1", summary.crewId)
        assertEquals(LocalDate(2027, 1, 8), summary.endsOn)
        assertEquals(14, summary.progress?.achievementRate)
        assertEquals(28, summary.progress?.targetVerificationCount)
        assertEquals(3, summary.remainingRevisionCount)
    }

    @Test
    fun 요약은_종료된_공약이면_달성_현황이_없다() = runTest {
        val repository = promiseRepository {
            ok(
                """{"promiseTitle":"책 읽기","groupId":"G1","groupName":"책 읽는 모임","isMine":true,
                    "endsOn":"2026-08-31","isEnded":true,"progress":null,"remainingRevisionCount":3}""",
            )
        }

        val summary = repository.getPromiseSummary("P1").getOrThrow()

        assertEquals(true, summary.isEnded)
        assertEquals(null, summary.progress)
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
