package com.proov.proov.presentation.home.impl

import com.proov.proov.domain.home.model.DailyAchievement
import com.proov.proov.domain.home.model.OnboardingStep
import com.proov.proov.domain.home.model.TodayPromise
import com.proov.proov.domain.home.model.TodayPromises
import com.proov.proov.domain.home.model.TodayVerification
import com.proov.proov.domain.home.repository.HomeRepository
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.time.Clock
import kotlin.time.Instant

internal val fixedClock = object : Clock {
    override fun now(): Instant = Instant.parse("2026-12-16T03:00:00Z")
}

/** 서버 기준 오늘. 수요일이라 이번 주는 12월 14일(월)부터 20일(일)까지다. */
internal val serverToday = LocalDate(2026, 12, 16)

internal fun todayPromise(
    id: String,
    isCompleted: Boolean = false,
) = TodayPromise(
    promiseId = "P$id",
    title = "공약 $id",
    crewId = "G$id",
    crewName = "모임 $id",
    isCompleted = isCompleted,
)

/** 각 응답을 바꿔 끼울 수 있는 홈 Repository. 기간 조회는 요청한 기간을 기록하고 날짜마다 [rate]를 돌려준다. */
internal class FakeHomeRepository : HomeRepository {
    var onboarding: () -> Result<OnboardingStep?> = { Result.success(null) }
    var todayPromises: () -> Result<TodayPromises> = {
        Result.success(
            TodayPromises(
                totalCount = 2,
                pendingCount = 1,
                completedCount = 1,
                promises = listOf(todayPromise("1"), todayPromise("2", isCompleted = true)),
            ),
        )
    }
    var todayVerification: () -> Result<TodayVerification> = { Result.success(TodayVerification(serverToday, 1)) }
    var rate: (LocalDate) -> Result<Int> = { Result.success(50) }
    var averageRate: () -> Result<Int> = { Result.success(43) }

    val dailyRequests = mutableListOf<ClosedRange<LocalDate>>()
    val averageRequests = mutableListOf<ClosedRange<LocalDate>>()

    override suspend fun getOnboardingStep(): Result<OnboardingStep?> = onboarding()

    override suspend fun getTodayPromises(): Result<TodayPromises> = todayPromises()

    override suspend fun getTodayVerification(): Result<TodayVerification> = todayVerification()

    override suspend fun getDailyAchievements(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<List<DailyAchievement>> {
        dailyRequests += startDate..endDate
        val days = List(startDate.daysUntil(endDate) + 1) { index -> startDate.plus(index, DateTimeUnit.DAY) }
        val rates = days.map(rate)
        rates.firstNotNullOfOrNull { it.exceptionOrNull() }?.let { return Result.failure(it) }
        return Result.success(days.zip(rates) { date, result -> DailyAchievement(date, result.getOrThrow()) })
    }

    override suspend fun getAverageAchievementRate(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<Int> {
        averageRequests += startDate..endDate
        return averageRate()
    }
}
