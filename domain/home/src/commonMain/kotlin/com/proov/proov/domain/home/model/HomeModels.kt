package com.proov.proov.domain.home.model

import kotlinx.datetime.LocalDate

/** 이어서 안내할 온보딩 단계. 선언 순서가 진행 순서이다. */
enum class OnboardingStep {
    JOIN_OR_CREATE_CREW,
    CREATE_FIRST_PROMISE,
    MAKE_FIRST_VERIFICATION,
}

/**
 * 회원 시간대의 오늘 진행하는 내 공약과 탭별 개수. 개수는 [promises]와 무관하게 항상 세 탭 모두의 값이다.
 *
 * @property promises 최근에 만든 공약이 먼저 오는 서버 순서
 */
data class TodayPromises(
    val totalCount: Int,
    val pendingCount: Int,
    val completedCount: Int,
    val promises: List<TodayPromise>,
)

/** @property isCompleted 오늘 더 인증할 것이 없으면 `true`. 이번 주 목표를 미리 채운 공약도 포함한다 */
data class TodayPromise(
    val promiseId: String,
    val title: String,
    val crewId: String,
    val crewName: String,
    val isCompleted: Boolean,
)

/**
 * 오늘 인증 현황.
 *
 * @property today 회원 시간대의 오늘. 이번 주의 기준이다
 * @property verifiedPromiseCount 오늘 하루 목표 횟수를 모두 채운 공약 수
 */
data class TodayVerification(val today: LocalDate, val verifiedPromiseCount: Int)

/** 하루의 공약 평균 달성률. [achievementRate]는 0~100이고 공약이 없는 날도 0이다. */
data class DailyAchievement(val date: LocalDate, val achievementRate: Int)
