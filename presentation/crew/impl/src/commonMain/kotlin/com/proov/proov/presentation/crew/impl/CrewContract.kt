@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.crew.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

/**
 * @property crews 선택한 필터에 해당하는 모임 목록.
 * @property crewCounts 필터별 모임 수. 탭의 개수 표시에 쓴다.
 */
@Immutable
internal data class CrewUiState(
    val selectedFilter: CrewFilter = CrewFilter.IN_PROGRESS,
    val crewCounts: ImmutableMap<CrewFilter, Int> = persistentMapOf(),
    val crews: ImmutableList<CrewUiModel> = persistentListOf(),
)
