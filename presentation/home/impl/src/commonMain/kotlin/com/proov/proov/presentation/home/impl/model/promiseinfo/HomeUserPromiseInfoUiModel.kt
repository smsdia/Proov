package com.proov.proov.presentation.home.impl.model.promiseinfo

import androidx.compose.runtime.Immutable

@Immutable
internal data class HomeUserPromiseInfoUiModel(
    val homeUserPromiseInfoTodayUiModel: HomeUserPromiseInfoTodayUiModel = HomeUserPromiseInfoTodayUiModel(),
    val homeUserPromiseInfoWeekUiModel: HomeUserPromiseInfoWeekUiModel = HomeUserPromiseInfoWeekUiModel(),
    //val today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
)

@Immutable
internal data class HomeUserPromiseInfoTodayUiModel(
    val todayCompletePromiseCount: Int = 0,
)

@Immutable
internal data class HomeUserPromiseInfoWeekUiModel(
    val weekProgressRate: Float = 0f,
)
