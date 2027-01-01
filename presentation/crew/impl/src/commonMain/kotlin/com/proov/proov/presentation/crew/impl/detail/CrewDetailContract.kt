package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewLeaveSummaryUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import com.proov.proov.presentation.crew.impl.model.CrewInviteSheetMessage
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.StringResource

/**
 * @property promisesByFilter 필터별 공약 목록. 비어 있으면 빈 화면을 그린다.
 * @property promiseCounts 필터별 공약 수. 탭의 개수 표시에 쓴다. 진행 중인 공약만 보여도 종료된 공약까지 센 서버 값이다.
 * @property isManaging 모임 종료나 나가기를 요청 중인지 여부. 요청 중에는 로딩 오버레이를 띄운다.
 * @property isOngoingOnly "진행 중인 공약만"을 골랐는지 여부. 두 탭 모두에서 종료된 공약을 숨긴다.
 * @property memberCount 모임의 현재 참여 인원. 공유 메뉴의 멤버 관리 항목에 보여 준다.
 * @property inviteCode 초대 바텀시트에 보여 줄 초대 코드. 시트를 열 때 새로 받아 오며 `null`이면 시트를 닫는다.
 * @property inviteSheetMessage 초대 바텀시트 안에 띄울 안내. 재발급 결과를 알리며 시트를 닫으면 지운다.
 * @property isViewerLeader 화면을 보는 사용자가 모임장인지 여부. 모임장만 초대 코드를 재발급할 수 있다.
 * @property shareMenuItems 보는 사람의 역할에 맞춰 더보기 메뉴에 보여 줄 항목.
 * @property leaveSummary 모임 나가기 바텀시트에서 사라질 기록을 안내하는 요약. 시트를 열 때 받아 오며 `null`이면 시트를 닫는다.
 * @property cheerTargetPromise 응원 바텀시트를 연 친구 공약. `null`이면 바텀시트를 닫는다.
 * @property selectedCheerType 응원 바텀시트에서 고른 응원. 아직 고르지 않았으면 `null`.
 */
@Immutable
internal data class CrewDetailUiState(
    val crewName: String = "",
    val todayHistories: ImmutableList<CrewTodayHistoryUiModel> = persistentListOf(),
    val selectedFilter: CrewDetailPromiseFilter = CrewDetailPromiseFilter.MINE,
    val promisesByFilter: ImmutableMap<CrewDetailPromiseFilter, ImmutableList<CrewPromiseUiModel>> = persistentMapOf(),
    val promiseCounts: ImmutableMap<CrewDetailPromiseFilter, Int> = persistentMapOf(),
    val isOngoingOnly: Boolean = false,
    val isManaging: Boolean = false,
    val memberCount: Int = 0,
    val inviteCode: String? = null,
    val inviteSheetMessage: CrewInviteSheetMessage? = null,
    val isViewerLeader: Boolean = false,
    val shareMenuItems: ImmutableList<CrewShareMenuItem> = persistentListOf(),
    val leaveSummary: CrewLeaveSummaryUiModel? = null,
    val cheerTargetPromise: CrewPromiseUiModel? = null,
    val selectedCheerType: CrewCheerType? = null,
) {
    /** 선택한 필터에 해당하는 공약 목록. [isOngoingOnly]이면 종료된 공약을 뺀다. */
    val promises: ImmutableList<CrewPromiseUiModel>
        get() {
            val promises = promisesByFilter[selectedFilter] ?: persistentListOf()
            return if (isOngoingOnly) promises.filterNot { it.isEnded }.toImmutableList() else promises
        }

    val isCheerBottomSheetVisible: Boolean
        get() = cheerTargetPromise != null
}

/** 모임 상세 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewDetailAction {
    data object BackClick : CrewDetailAction

    data class FilterSelect(val filter: CrewDetailPromiseFilter) : CrewDetailAction

    /** "진행 중인 공약만"을 [checked]로 바꿨을 때. */
    data class OngoingOnlyToggle(val checked: Boolean) : CrewDetailAction

    data class PromiseClick(val promiseId: String) : CrewDetailAction

    /** 오늘의 인증 내역에서 [verificationId] 인증 사진을 눌렀을 때. */
    data class TodayHistoryClick(val verificationId: String) : CrewDetailAction

    data object CrewPromiseCreateClick : CrewDetailAction

    data class VerifyClick(val promiseId: String) : CrewDetailAction

    data class CheerClick(val promiseId: String) : CrewDetailAction

    data class CheerSelect(val cheerType: CrewCheerType) : CrewDetailAction

    data object CheerBottomSheetDismiss : CrewDetailAction

    data object CheerSendClick : CrewDetailAction

    data object InviteClick : CrewDetailAction

    data object InviteSheetDismiss : CrewDetailAction

    /** 초대 바텀시트의 확인 다이얼로그에서 재발급을 골랐을 때. */
    data object InviteCodeReissue : CrewDetailAction

    data object EndCrewConfirm : CrewDetailAction

    data object LeaveClick : CrewDetailAction

    data object LeaveSheetDismiss : CrewDetailAction

    data object LeaveConfirm : CrewDetailAction

    data object MemberManageClick : CrewDetailAction
}

/** 모임 상세 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewDetailSideEffect {
    /** 보낸 [cheerType]의 이름을 넣은 응원 완료 스낵바를 띄운다. */
    data class ShowCheerSentSnackbar(val cheerType: CrewCheerType) : CrewDetailSideEffect

    data class ShowToast(val message: StringResource) : CrewDetailSideEffect

    /** 더 이상 참여자가 아니어서 안내 스낵바를 띄우고 상세를 닫는다. */
    data object CloseAsNotMember : CrewDetailSideEffect

    /** 모임을 종료했거나 나가서 모임 탭으로 돌아간다. */
    data object NavigateToCrewList : CrewDetailSideEffect
}
