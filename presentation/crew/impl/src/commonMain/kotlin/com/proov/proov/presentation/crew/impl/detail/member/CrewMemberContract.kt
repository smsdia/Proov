package com.proov.proov.presentation.crew.impl.detail.member

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.member.model.CrewMemberUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * @property imageUrl 모임. 멤버 프로필 이미지 URL.
 * @property leader 모임장. 모임장 섹션에 보여 준다.
 * @property members 모임장을 뺀 멤버 목록. 비어 있으면 빈 화면을 그린다.
 * @property inviteCode 모임 초대 코드. 초대 바텀시트에 보여 준다.
 * @property kickTarget 내보내기 확인 다이얼로그를 연 멤버. `null`이면 다이얼로그를 닫는다.
 * @property isInviteSheetVisible 초대 바텀시트를 띄울지 여부.
 */
@Immutable
internal data class CrewMemberUiState(
    val imageUrl: String = "",
    val crewName: String = "",
    val leader: CrewMemberUiModel = CrewMemberUiModel(),
    val members: ImmutableList<CrewMemberUiModel> = persistentListOf(),
    val inviteCode: String = "",
    val kickTarget: CrewMemberUiModel? = null,
    val isInviteSheetVisible: Boolean = false,
) {
    /** 모임장을 포함한 전체 참여 인원. */
    val participantCount: Int
        get() = members.size + 1

    /** 화면을 보는 사용자가 모임장인지 여부. 모임장일 때만 내보내기 버튼을 보여 준다. */
    val isViewerLeader: Boolean
        get() = leader.isMe
}

/** 멤버 관리 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewMemberAction {
    data object BackClick : CrewMemberAction

    data object InviteClick : CrewMemberAction

    data object InviteSheetDismiss : CrewMemberAction

    data class KickClick(val memberId: String) : CrewMemberAction

    data object KickDismiss : CrewMemberAction

    data object KickConfirm : CrewMemberAction
}

/** 멤버 관리 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewMemberSideEffect {
    /** 멤버를 내보냈음을 알리는 스낵바를 띄운다. */
    data object ShowKickCompletedSnackbar : CrewMemberSideEffect
}
