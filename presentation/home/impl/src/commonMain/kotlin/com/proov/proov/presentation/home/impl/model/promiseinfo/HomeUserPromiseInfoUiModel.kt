package com.proov.proov.presentation.home.impl.model.promiseinfo

import androidx.compose.runtime.Immutable

/**
 * 홈 상단 두 카드의 값. 값이 `null`이면 아직 처음 불러오는 중이라 그 자리를 스켈레톤으로 그린다.
 *
 * @property weeklyAchievementRate 이번 주 공약 전체 달성률(0~100)
 * @property todayVerifiedPromiseCount 오늘 하루 목표를 모두 채운 공약 수
 */
@Immutable
internal data class HomeUserPromiseInfoUiModel(
    val weeklyAchievementRate: Int? = null,
    val todayVerifiedPromiseCount: Int? = null,
)
