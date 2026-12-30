package com.proov.proov.data.home

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.home.model.DailyAchievement
import com.proov.proov.domain.home.model.OnboardingStep
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class HomeRepositoryImplTest {
    @Test
    fun 온보딩_단계는_서버_모임_용어를_모임_단계로_바꾼다() = runTest {
        var path = ""
        val repository = homeRepository { request ->
            path = request.path
            ok("""{"isOnboardingCompleted":false,"nextOnboardingStep":"JOIN_OR_CREATE_GROUP"}""")
        }

        val step = repository.getOnboardingStep().getOrThrow()

        assertEquals("/api/v1/home/onboarding", path)
        assertEquals(OnboardingStep.JOIN_OR_CREATE_CREW, step)
    }

    @Test
    fun 온보딩을_마쳤으면_단계가_없다() = runTest {
        val repository = homeRepository { ok("""{"isOnboardingCompleted":true,"nextOnboardingStep":null}""") }

        assertNull(repository.getOnboardingStep().getOrThrow())
    }

    @Test
    fun 알_수_없는_온보딩_단계는_마친_것으로_본다() = runTest {
        val repository = homeRepository { ok("""{"isOnboardingCompleted":false,"nextOnboardingStep":"NEW_STEP"}""") }

        assertNull(repository.getOnboardingStep().getOrThrow())
    }

    @Test
    fun 오늘의_공약은_상태_없이_전체를_요청하고_모임_정보를_매핑한다() = runTest {
        var path = ""
        var status: String? = "unset"
        val repository = homeRepository { request ->
            path = request.path
            status = request.url.parameters["status"]
            ok(
                """{"totalCount":3,"pendingCount":2,"completedCount":1,"promises":[
                    {"promiseId":"P1","promiseTitle":"책 읽기","groupId":"G1","groupName":"매일 한 걸음",
                     "isCompleted":true}]}""",
            )
        }

        val today = repository.getTodayPromises().getOrThrow()

        assertEquals("/api/v1/home/today-promises", path)
        assertNull(status)
        assertEquals(Triple(3, 2, 1), Triple(today.totalCount, today.pendingCount, today.completedCount))
        val promise = today.promises.single()
        assertEquals("G1" to "매일 한 걸음", promise.crewId to promise.crewName)
        assertEquals("책 읽기", promise.title)
        assertEquals(true, promise.isCompleted)
    }

    @Test
    fun 오늘_인증_현황은_오늘_날짜를_파싱한다() = runTest {
        val repository = homeRepository { ok("""{"today":"2026-12-16","verifiedPromiseCount":2}""") }

        val verification = repository.getTodayVerification().getOrThrow()

        assertEquals(LocalDate(2026, 12, 16), verification.today)
        assertEquals(2, verification.verifiedPromiseCount)
    }

    @Test
    fun 캘린더는_기간을_쿼리로_보내고_날짜별_달성률을_돌려준다() = runTest {
        var query = ""
        val repository = homeRepository { request ->
            query = "${request.url.parameters["startDate"]}~${request.url.parameters["endDate"]}"
            ok("""{"days":[{"date":"2026-12-14","achievementRate":75},{"date":"2026-12-15","achievementRate":0}]}""")
        }

        val days = repository.getDailyAchievements(LocalDate(2026, 12, 14), LocalDate(2026, 12, 15)).getOrThrow()

        assertEquals("2026-12-14~2026-12-15", query)
        assertEquals(
            listOf(DailyAchievement(LocalDate(2026, 12, 14), 75), DailyAchievement(LocalDate(2026, 12, 15), 0)),
            days,
        )
    }

    @Test
    fun 평균_달성률은_기간을_쿼리로_보낸다() = runTest {
        var path = ""
        var query = ""
        val repository = homeRepository { request ->
            path = request.path
            query = "${request.url.parameters["startDate"]}~${request.url.parameters["endDate"]}"
            ok("""{"averageAchievementRate":43}""")
        }

        val rate = repository.getAverageAchievementRate(LocalDate(2026, 12, 14), LocalDate(2026, 12, 20)).getOrThrow()

        assertEquals("/api/v1/home/average-achievements", path)
        assertEquals("2026-12-14~2026-12-20", query)
        assertEquals(43, rate)
    }

    @Test
    fun 잘못된_기간은_공통_Api_실패로_전달한다() = runTest {
        val repository = homeRepository { fail(HttpStatusCode.BadRequest, "INVALID_INPUT") }

        val error = repository.getDailyAchievements(LocalDate(2026, 12, 20), LocalDate(2026, 12, 14)).exceptionOrNull()

        assertIs<ProovException.Api>(error)
        assertEquals("INVALID_INPUT", error.code)
    }
}
