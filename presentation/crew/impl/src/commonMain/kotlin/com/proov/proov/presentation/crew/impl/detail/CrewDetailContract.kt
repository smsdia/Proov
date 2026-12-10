package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewLeaveSummaryUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

/**
 * @property promises 선택한 필터에 해당하는 공약 목록. 비어 있으면 빈 화면을 그린다.
 * @property promiseCounts 필터별 공약 수. 탭의 개수 표시에 쓴다.
 * @property memberCount 모임의 현재 참여 인원. 공유 메뉴의 멤버 관리 항목에 보여 준다.
 * @property inviteCode 모임 초대 코드. 공유 바텀시트에 보여 준다.
 * @property isInviteSheetVisible 공유 아이콘을 눌러 여는 초대 바텀시트를 띄울지 여부.
 * @property isViewerLeader 화면을 보는 사용자가 모임장인지 여부.
 * @property shareMenuItems 보는 사람의 역할에 맞춰 더보기 메뉴에 보여 줄 항목.
 * @property isEndDialogVisible 모임 종료하기 확인 다이얼로그를 띄울지 여부.
 * @property isLeaveSheetVisible 모임 나가기 바텀시트를 띄울지 여부.
 * @property leaveSummary 모임 나가기 바텀시트에서 사라질 기록을 안내하는 요약.
 * @property isLeaveChecked 모임 나가기 바텀시트에서 기록이 사라지는 것을 확인했는지 여부. 확인해야 나가기 버튼이 켜진다.
 * @property isShareMenuVisible 더보기 아이콘 아래 메뉴를 띄울지 여부.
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
    val inviteCode: String = "",
    val isInviteSheetVisible: Boolean = false,
    val isViewerLeader: Boolean = false,
    val shareMenuItems: ImmutableList<CrewShareMenuItem> = persistentListOf(),
    val isEndDialogVisible: Boolean = false,
    val isLeaveSheetVisible: Boolean = false,
    val leaveSummary: CrewLeaveSummaryUiModel = CrewLeaveSummaryUiModel(),
    val isLeaveChecked: Boolean = false,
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

    data object InviteSheetDismiss : CrewDetailAction

    data object EndCrewDismiss : CrewDetailAction

    data object EndCrewConfirm : CrewDetailAction

    data object LeaveSheetDismiss : CrewDetailAction

    data object LeaveCheckToggle : CrewDetailAction

    data object LeaveConfirm : CrewDetailAction

    data object ShareMenuDismiss : CrewDetailAction

    data class ShareMenuItemClick(val item: CrewShareMenuItem) : CrewDetailAction
}

/** 모임 상세 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewDetailSideEffect {
    /** 보낸 [cheerType]의 이름을 넣은 응원 완료 스낵바를 띄운다. */
    data class ShowCheerSentSnackbar(val cheerType: CrewCheerType) : CrewDetailSideEffect
}
