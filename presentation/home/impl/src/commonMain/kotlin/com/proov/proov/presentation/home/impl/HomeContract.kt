@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.home.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewListType
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

@Immutable
internal data class HomeUiState(
    val calendar: HomeCalendarUiModel,
    val selectedCrewFilter: HomeCrewFilter = HomeCrewFilter.ALL,
    val crewCounts: ImmutableMap<HomeCrewFilter, Int> = persistentMapOf(),
    val crews: ImmutableList<HomeCrewUiModel> = persistentListOf(),
    val isCrewLoading: Boolean = false,
    val tutorials: ImmutableList<HomeTutorialUiModel> = persistentListOf(),
) {
    val crewListType: HomeCrewListType
        get() = when {
            isCrewLoading -> HomeCrewListType.LOADING
            crews.isEmpty() -> HomeCrewListType.EMPTY
            else -> HomeCrewListType.CONTENT
        }
}

/** 홈 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface HomeAction {
    data object NotificationClick : HomeAction

    data object WeekClick : HomeAction

    data class CrewFilterSelect(val filter: HomeCrewFilter) : HomeAction

    data class TutorialActionClick(val action: HomeTutorialAction) : HomeAction

    data object CreatePledgeClick : HomeAction
}
