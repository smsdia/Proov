package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

/**
 * @property promises 선택한 필터에 해당하는 공약 목록. 비어 있으면 빈 화면을 그린다.
 * @property promiseCounts 필터별 공약 수. 탭의 개수 표시에 쓴다.
 */
@Immutable
internal data class CrewDetailUiState(
    val crewName: String = "",
    val todayHistories: ImmutableList<CrewTodayHistoryUiModel> = persistentListOf(),
    val selectedFilter: CrewPromiseFilter = CrewPromiseFilter.MINE,
    val promiseCounts: ImmutableMap<CrewPromiseFilter, Int> = persistentMapOf(),
    val promises: ImmutableList<CrewPromiseUiModel> = persistentListOf(),
)

/** 모임 상세 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewDetailAction {
    data object BackClick : CrewDetailAction

    data object ShareClick : CrewDetailAction

    data object MoreClick : CrewDetailAction

    data class FilterSelect(val filter: CrewPromiseFilter) : CrewDetailAction

    data class PromiseClick(val promiseId: String) : CrewDetailAction

    data object CrewPromiseCreateClick : CrewDetailAction
}
