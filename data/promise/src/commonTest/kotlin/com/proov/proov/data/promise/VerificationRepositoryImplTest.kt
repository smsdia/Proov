package com.proov.proov.data.promise

import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.model.PromiseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Instant

class VerificationRepositoryImplTest {
    @Test
    fun 인증_등록은_글만_보내고_기록된_시각과_날짜를_돌려준다() = runTest {
        var path = ""
        var body = ""
        val repository = verificationRepository { request ->
            path = request.path
            body = request.bodyText
            ok(
                """{"verificationId":"V1","promiseId":"P1","recordedAtUtc":"2026-12-12T09:00:00Z",
                    "authorLocalDate":"2026-12-12","todayVerificationCount":2,"dailyTargetCount":2,
                    "previousAchievementRate":88,"achievementRate":92}""",
                HttpStatusCode.Created,
            )
        }

        val registered = repository.registerVerification("P1", "오늘은 책을 삼십 분 동안 읽었습니다.").getOrThrow()

        assertEquals("/api/v1/promises/P1/verifications", path)
        assertEquals("""{"content":"오늘은 책을 삼십 분 동안 읽었습니다."}""", body)
        assertEquals(Instant.parse("2026-12-12T09:00:00Z"), registered.recordedAt)
        assertEquals(LocalDate(2026, 12, 12), registered.authorLocalDate)
        assertEquals(2, registered.todayVerificationCount)
        assertEquals(2, registered.dailyTargetCount)
        assertEquals(88, registered.previousAchievementRate)
        assertEquals(92, registered.achievementRate)
    }

    @Test
    fun 글이_없으면_content를_보내지_않는다() = runTest {
        var body = ""
        val repository = verificationRepository { request ->
            body = request.bodyText
            ok(
                """{"verificationId":"V1","promiseId":"P1","recordedAtUtc":"2026-12-12T09:00:00Z",
                    "authorLocalDate":"2026-12-12","todayVerificationCount":2,"dailyTargetCount":2,
                    "previousAchievementRate":88,"achievementRate":92}""",
            )
        }

        repository.registerVerification("P1", null)

        assertEquals("{}", body)
    }

    @Test
    fun 인증_등록_거절은_PromiseException으로_바꾼다() = runTest {
        val cases = listOf(
            Triple(
                HttpStatusCode.Conflict,
                "VERIFICATION_OUTSIDE_PROMISE_PERIOD",
                PromiseException.OutsidePeriod::class
            ),
            Triple(HttpStatusCode.BadRequest, "VERIFICATION_METHOD_MISMATCH", PromiseException.MethodMismatch::class),
            Triple(HttpStatusCode.Conflict, "GROUP_ENDED", PromiseException.CrewEnded::class),
            Triple(HttpStatusCode.NotFound, "PROMISE_NOT_FOUND", PromiseException.PromiseNotFound::class),
        )
        cases.forEach { (status, code, type) ->
            val repository = verificationRepository { fail(status, code) }

            val error = repository.registerVerification("P1", "글").exceptionOrNull()

            assertEquals(type, error!!::class, code)
        }
    }

    @Test
    fun 공약별_인증_기록은_커서와_크기를_보내고_작성자와_전체_수를_함께_매핑한다() = runTest {
        var cursor: String? = null
        var size: String? = null
        val repository = verificationRepository { request ->
            cursor = request.url.parameters["cursor"]
            size = request.url.parameters["size"]
            ok(
                """{"authorNickname":"성실한 수달","isMine":true,"verificationCount":7,
                    "records":[{"verificationId":"V1","content":null,"recordedAtUtc":"2026-12-12T09:00:00Z",
                    "authorLocalDate":"2026-12-12","cheers":[{"cheerType":"GREAT_JOB","count":2},
                    {"cheerType":"UNKNOWN","count":1}]}],"nextCursor":"C2"}""",
            )
        }

        val page = repository.getPromiseVerifications("P1", cursor = "C1", size = 20).getOrThrow()

        assertEquals("C1", cursor)
        assertEquals("20", size)
        assertEquals("성실한 수달", page.authorNickname)
        assertEquals(true, page.isMine)
        assertEquals(7, page.verificationCount)
        assertEquals("C2", page.records.nextCursor)
        val record = page.records.items.single()
        assertNull(record.content)
        assertEquals(mapOf(CheerType.GREAT_JOB to 2), record.cheers)
    }

    @Test
    fun 첫_페이지는_cursor를_보내지_않는다() = runTest {
        var hasCursor = true
        val repository = verificationRepository { request ->
            hasCursor = request.url.parameters.contains("cursor")
            ok("""{"authorNickname":"성실한 수달","isMine":true,"verificationCount":0,"records":[],"nextCursor":null}""")
        }

        repository.getPromiseVerifications("P1", cursor = null, size = 20).getOrThrow()

        assertEquals(false, hasCursor)
    }

    @Test
    fun 인증_상세는_모임과_응원_여부를_매핑하고_없으면_VerificationNotFound() = runTest {
        val repository = verificationRepository {
            ok(
                """{"verificationId":"V1","promiseId":"P1","promiseTitle":"책 읽기","groupId":"G1",
                    "groupName":"매일 한 걸음","ownerNickname":"성실한 수달","isMine":false,
                    "content":"오늘은 책을 삼십 분 동안 읽었습니다.","recordedAtUtc":"2026-12-12T09:00:00Z",
                    "authorLocalDate":"2026-12-12","cheers":[],"cheered":true}""",
            )
        }

        val detail = repository.getVerificationDetail("V1").getOrThrow()

        assertEquals("매일 한 걸음", detail.crewName)
        assertEquals(true, detail.cheered)
        assertEquals(emptyMap(), detail.cheers)

        val missing = verificationRepository { fail(HttpStatusCode.NotFound, "VERIFICATION_NOT_FOUND") }
        assertIs<PromiseException.VerificationNotFound>(missing.getVerificationDetail("V1").exceptionOrNull())
    }

    @Test
    fun 내_인증_기록은_공약별_묶음과_이어_읽을_커서를_매핑한다() = runTest {
        var recordSize: String? = null
        val repository = verificationRepository { request ->
            recordSize = request.url.parameters["recordSize"]
            ok(
                """{"promises":[{"promiseId":"P1","promiseTitle":"책 읽기","groupId":"G1","groupName":"매일 한 걸음",
                    "verificationCount":21,"latestRecordedAtUtc":"2026-12-12T09:00:00Z","records":[
                    {"verificationId":"V1","content":"글","recordedAtUtc":"2026-12-12T09:00:00Z",
                     "authorLocalDate":"2026-12-12","cheers":[]}],"nextRecordsCursor":"R2"}],"nextCursor":null}""",
            )
        }

        val page = repository.getMyVerifications(cursor = null, size = 20, recordSize = 20).getOrThrow()

        assertEquals("20", recordSize)
        assertNull(page.nextCursor)
        val group = page.items.single()
        assertEquals(21, group.verificationCount)
        assertEquals("R2", group.nextRecordsCursor)
        assertEquals("V1", group.records.single().verificationId)
    }
}
