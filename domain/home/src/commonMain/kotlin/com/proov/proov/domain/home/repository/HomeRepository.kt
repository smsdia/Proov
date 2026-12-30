package com.proov.proov.domain.home.repository

import com.proov.proov.domain.home.model.DailyAchievement
import com.proov.proov.domain.home.model.OnboardingStep
import com.proov.proov.domain.home.model.TodayPromises
import com.proov.proov.domain.home.model.TodayVerification
import kotlinx.datetime.LocalDate

/**
 * 홈 화면 계약. 캐시 없이 매번 서버에서 읽고 실패는 `ProovException`으로 전달한다.
 * 기간을 받는 조회는 [startDate]와 [endDate]를 포함해 최대 31일까지다.
 */
interface HomeRepository {
    /** 이어서 안내할 온보딩 단계. 온보딩을 마쳤으면 `null`. */
    suspend fun getOnboardingStep(): Result<OnboardingStep?>

    /** 오늘 진행하는 내 공약 전체와 탭별 개수. */
    suspend fun getTodayPromises(): Result<TodayPromises>

    /** 서버 기준 오늘 날짜와 오늘 목표를 채운 공약 수. */
    suspend fun getTodayVerification(): Result<TodayVerification>

    /** 기간의 날짜별 달성률. 빠지는 날 없이 날짜순이다. */
    suspend fun getDailyAchievements(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<List<DailyAchievement>>

    /** 기간에 진행한 내 공약들의 기간 달성률 평균(0~100). */
    suspend fun getAverageAchievementRate(
        startDate: LocalDate,
        endDate: LocalDate,
    ): Result<Int>
}
