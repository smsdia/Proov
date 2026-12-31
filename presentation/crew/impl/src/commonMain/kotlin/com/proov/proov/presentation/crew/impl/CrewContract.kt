package com.proov.proov.presentation.crew.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import org.jetbrains.compose.resources.StringResource

/**
 * @property crewsByFilter 필터별로 지금까지 받은 모임 목록. 두 필터를 함께 불러 탭을 바꿔도 다시 요청하지 않는다.
 * @property crewCounts 필터별 전체 모임 수. 받은 페이지와 관계없이 서버가 내려 준 값이다.
 * @property loadingMoreFilters 다음 페이지를 받는 중인 필터.
 */
@Immutable
internal data class CrewUiState(
    val selectedFilter: CrewFilter = CrewFilter.IN_PROGRESS,
    val crewsByFilter: ImmutableMap<CrewFilter, ImmutableList<CrewUiModel>> = persistentMapOf(),
    val crewCounts: ImmutableMap<CrewFilter, Int> = persistentMapOf(),
    val loadingMoreFilters: ImmutableSet<CrewFilter> = persistentSetOf(),
) {
    /** 선택한 필터에 해당하는 모임 목록. */
    val crews: ImmutableList<CrewUiModel>
        get() = crewsByFilter[selectedFilter] ?: persistentListOf()

    /** 선택한 필터의 다음 페이지를 받는 중인지 여부. */
    val isLoadingMore: Boolean
        get() = selectedFilter in loadingMoreFilters
}

internal sealed interface CrewSideEffect {
    data class ShowToast(val message: StringResource) : CrewSideEffect
}
