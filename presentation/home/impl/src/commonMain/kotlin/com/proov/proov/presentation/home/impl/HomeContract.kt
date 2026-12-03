@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.home.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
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
)
