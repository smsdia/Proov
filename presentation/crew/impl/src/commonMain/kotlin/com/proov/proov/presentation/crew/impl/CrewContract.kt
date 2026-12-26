package com.proov.proov.presentation.crew.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import org.jetbrains.compose.resources.StringResource

/**
 * @property crewsByFilter 필터별 모임 목록. 두 필터를 함께 불러 탭을 바꿔도 다시 요청하지 않는다.
 */
@Immutable
internal data class CrewUiState(
    val selectedFilter: CrewFilter = CrewFilter.IN_PROGRESS,
    val crewsByFilter: ImmutableMap<CrewFilter, ImmutableList<CrewUiModel>> = persistentMapOf(),
) {
    /** 선택한 필터에 해당하는 모임 목록. */
    val crews: ImmutableList<CrewUiModel>
        get() = crewsByFilter[selectedFilter] ?: persistentListOf()

    /** 필터별 모임 수. 탭의 개수 표시에 쓴다. */
    val crewCounts: ImmutableMap<CrewFilter, Int>
        get() = crewsByFilter.mapValues { it.value.size }.toImmutableMap()
}

internal sealed interface CrewSideEffect {
    data class ShowToast(val message: StringResource) : CrewSideEffect
}
