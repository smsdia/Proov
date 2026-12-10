package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.StringResource

/**
 * @property promises 선택한 필터에 해당하는 공약 목록. 비어 있으면 빈 화면을 그린다.
 * @property promiseCounts 필터별 공약 수. 탭의 개수 표시에 쓴다.
 * @property memberCount 모임의 현재 참여 인원. 공유 메뉴의 멤버 관리 항목에 보여 준다.
 * @property isShareMenuVisible 공유 아이콘 아래 메뉴를 띄울지 여부.
 * @property cheerTargetPromise 응원 바텀시트를 연 친구 공약. `null`이면 바텀시트를 닫는다.
 * @property selectedCheerType 응원 바텀시트에서 고른 응원. 아직 고르지 않았으면 `null`.
 */
@Immutable
internal data class CrewDetailUiState(
    val crewName: String = "",
    val todayHistories: ImmutableList<CrewTodayHistoryUiModel> = persistentListOf(),
    val selectedFilter: CrewPromiseFilter = CrewPromiseFilter.MINE,
    val promiseCounts: ImmutableMap<CrewPromiseFilter, Int> = persistentMapOf(),
    val promises: ImmutableList<CrewPromiseUiModel> = persistentListOf(),
    val memberCount: Int = 0,
    val isShareMenuVisible: Boolean = false,
    val cheerTargetPromise: CrewPromiseUiModel? = null,
    val selectedCheerType: CrewCheerType? = null,
) {
    val isCheerBottomSheetVisible: Boolean
        get() = cheerTargetPromise != null
}

/** 모임 상세 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewDetailAction {
    data object BackClick : CrewDetailAction

    data object ShareClick : CrewDetailAction

    data object MoreClick : CrewDetailAction

    data class FilterSelect(val filter: CrewPromiseFilter) : CrewDetailAction

    data class PromiseClick(val promiseId: String) : CrewDetailAction

    data object CrewPromiseCreateClick : CrewDetailAction

    data class CheerClick(val promiseId: String) : CrewDetailAction

    data class CheerSelect(val cheerType: CrewCheerType) : CrewDetailAction

    data object CheerBottomSheetDismiss : CrewDetailAction

    data object CheerSendClick : CrewDetailAction

    data object ShareMenuDismiss : CrewDetailAction

    data class ShareMenuItemClick(val item: CrewShareMenuItem) : CrewDetailAction
}

/** 모임 상세 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewDetailSideEffect {
    data class ShowSuccessSnackbar(val message: StringResource) : CrewDetailSideEffect
}
