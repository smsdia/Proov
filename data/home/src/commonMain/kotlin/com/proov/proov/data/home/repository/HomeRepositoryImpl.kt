package com.proov.proov.data.home.repository

import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.data.home.remote.service.HomeService
import com.proov.proov.domain.home.model.DailyAchievement
import com.proov.proov.domain.home.model.OnboardingStep
import com.proov.proov.domain.home.model.TodayPromises
import com.proov.proov.domain.home.model.TodayVerification
import com.proov.proov.domain.home.repository.HomeRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.datetime.LocalDate

/** 상태 없이 매번 서버에서 읽는 홈 Repository. 화면마다 따로 반응하는 오류 코드가 없어 공통 실패만 전달한다. */
@Inject
@ContributesBinding(AppScope::class)
class HomeRepositoryImpl internal constructor(private val service: HomeService) : HomeRepository {
    override suspend fun getOnboardingStep(): Result<OnboardingStep?> =
        suspendRunCatching { service.getOnboarding().toDomain() }

    override suspend fun getTodayPromises(): Result<TodayPromises> =
        suspendRunCatching { service.getTodayPromises().toDomain() }

    override suspend fun getTodayVerification(): Result<TodayVerification> =
        suspendRunCatching { service.getTodayVerification().toDomain() }

    override suspend fun getDailyAchievements(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<List<DailyAchievement>> = suspendRunCatching {
        service.getCalendar(startDate.toString(), endDate.toString()).toDomain()
    }

    override suspend fun getAverageAchievementRate(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<Int> = suspendRunCatching {
        service.getAverageAchievements(startDate.toString(), endDate.toString()).averageAchievementRate
    }
}
