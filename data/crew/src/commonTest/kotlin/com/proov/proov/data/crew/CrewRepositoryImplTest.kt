package com.proov.proov.data.crew

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.model.CrewStatus
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class CrewRepositoryImplTest {
    @Test
    fun 내_모임_목록은_상태를_쿼리로_보내고_종료_시각을_파싱한다() = runTest {
        var query: String? = null
        val repository = crewRepository { request ->
            query = request.url.parameters["status"]
            ok(
                """{"groups":[
                    {"groupId":"G1","groupName":"매일 한 걸음","ownerNickname":null,"currentMemberCount":3,
                     "averageAchievementRate":null,"endedAt":"2026-08-31T03:00:00Z"}
                ]}""",
            )
        }

        val crew = repository.getCrews(CrewStatus.ENDED).getOrThrow().single()

        assertEquals("ENDED", query)
        assertEquals("G1", crew.id)
        assertNull(crew.ownerNickname)
        assertEquals(3, crew.memberCount)
        assertNull(crew.averageAchievementRate)
        assertEquals(Instant.parse("2026-08-31T03:00:00Z"), crew.endedAt)
    }

    @Test
    fun 모임_생성은_이름과_정원을_보내고_저장된_이름과_초대_코드를_돌려준다() = runTest {
        var body = ""
        val repository = crewRepository { request ->
            body = request.bodyText
            ok("""{"groupId":"G1","groupName":"매일 한 걸음","inviteCode":"K7QX2M9P"}""", HttpStatusCode.Created)
        }

        val created = repository.createCrew(name = "매일 한 걸음", capacity = 4).getOrThrow()

        assertEquals("""{"name":"매일 한 걸음","capacity":4}""", body)
        assertEquals("K7QX2M9P", created.inviteCode)
    }

    @Test
    fun 상세는_역할과_구성원을_매핑한다() = runTest {
        val repository = crewRepository {
            ok(
                """{"groupId":"G1","groupName":"매일 한 걸음","ownerNickname":"꾸준한 너구리","maxMemberCount":4,
                    "currentMemberCount":2,"averageAchievementRate":50,"endedAt":null,"myRole":"MEMBER",
                    "myGroupMemberId":"M2","members":[
                    {"groupMemberId":"M1","memberNickname":"꾸준한 너구리","memberRole":"OWNER"},
                    {"groupMemberId":"M2","memberNickname":"성실한 수달","memberRole":"MEMBER"}]}""",
            )
        }

        val detail = repository.getCrewDetail("G1").getOrThrow()

        assertEquals(CrewRole.MEMBER, detail.myRole)
        assertEquals("M2", detail.myMemberId)
        assertEquals(listOf(CrewRole.OWNER, CrewRole.MEMBER), detail.members.map { it.role })
        assertNull(detail.endedAt)
    }

    @Test
    fun 내_공약에는_응원_여부가_없으므로_false로_본다() = runTest {
        val repository = crewRepository {
            ok(
                """{"promises":[{"promiseId":"P1","promiseTitle":"책 읽기","authorNickname":"성실한 수달",
                    "weeklyTargetDays":7,"dailyTargetCount":1,"startsOn":"2026-12-12","endsOn":"2027-01-08",
                    "achievementRate":14}],"promiseCount":1}""",
            )
        }

        val promises = repository.getMyPromises("G1").getOrThrow()

        assertEquals(1, promises.promiseCount)
        assertFalse(promises.promises.single().cheeredToday)
    }

    @Test
    fun 친구_공약은_응원_여부를_매핑한다() = runTest {
        val repository = crewRepository {
            ok(
                """{"promises":[{"promiseId":"P2","promiseTitle":"아침 달리기","authorNickname":"다정한 여우",
                    "weeklyTargetDays":3,"dailyTargetCount":1,"startsOn":"2026-12-01","endsOn":"2026-12-28",
                    "achievementRate":25,"cheeredToday":true}],"promiseCount":1}""",
            )
        }

        assertTrue(repository.getFriendPromises("G1").getOrThrow().promises.single().cheeredToday)
    }

    @Test
    fun 오늘의_인증은_10건만_요청하고_사진은_비워_둔다() = runTest {
        var size: String? = null
        val repository = crewRepository { request ->
            size = request.url.parameters["size"]
            ok(
                """{"records":[{"verificationId":"V1","promiseId":"P2","promiseTitle":"아침 달리기",
                    "authorNickname":"다정한 여우","content":null,"recordedAtUtc":"2026-12-19T00:30:00Z",
                    "authorLocalDate":"2026-12-19"}],"nextCursor":null}""",
            )
        }

        val record = repository.getTodayVerifications("G1").getOrThrow().single()

        assertEquals("10", size)
        assertNull(record.content)
        assertNull(record.photoUrl)
        assertEquals(Instant.parse("2026-12-19T00:30:00Z"), record.recordedAt)
    }

    @Test
    fun 나가기_미리보기는_받은_응원만_매핑한다() = runTest {
        val repository = crewRepository {
            ok(
                """{"groupName":"매일 한 걸음","promiseCount":2,"verificationCount":4,
                    "sentCheerCount":3,"receivedCheerCount":5}""",
            )
        }

        val preview = repository.getLeavePreview("G1").getOrThrow()

        assertEquals(2, preview.promiseCount)
        assertEquals(4, preview.verificationCount)
        assertEquals(5, preview.receivedCheerCount)
    }

    @Test
    fun 입장은_경로의_모임_ID와_초대_코드를_보낸다() = runTest {
        var path = ""
        var body = ""
        val repository = crewRepository { request ->
            path = request.path
            body = request.bodyText
            ok("""{"groupId":"G1"}""")
        }

        assertEquals("G1", repository.joinCrew("G1", "K7QX2M9P").getOrThrow())
        assertEquals("/api/v1/groups/G1/members", path)
        assertEquals("""{"inviteCode":"K7QX2M9P"}""", body)
    }

    @Test
    fun 화면이_분기하는_서버_코드는_CrewException으로_바꾼다() = runTest {
        val cases = mapOf(
            "GROUP_NOT_FOUND" to CrewException.NotFound::class,
            "GROUP_ENDED" to CrewException.Ended::class,
            "INVITE_CODE_NOT_FOUND" to CrewException.InviteCodeNotFound::class,
            "INVITE_CODE_CHANGED" to CrewException.InviteCodeChanged::class,
            "GROUP_CAPACITY_REACHED" to CrewException.CapacityReached::class,
        )
        cases.forEach { (code, type) ->
            val repository = crewRepository { fail(HttpStatusCode.Conflict, code) }

            val error = repository.joinCrew("G1", "K7QX2M9P").exceptionOrNull()

            assertTrue(type.isInstance(error), "$code → $error")
        }
    }

    @Test
    fun 화면이_분기하지_않는_서버_코드는_Api로_남긴다() = runTest {
        val repository = crewRepository { fail(HttpStatusCode.Forbidden, "GROUP_OWNER_ONLY") }

        val error = repository.reissueInviteCode("G1").exceptionOrNull()

        assertIs<ProovException.Api>(error)
        assertEquals("GROUP_OWNER_ONLY", error.code)
    }
}
