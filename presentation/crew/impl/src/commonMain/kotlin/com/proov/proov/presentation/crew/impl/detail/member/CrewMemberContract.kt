package com.proov.proov.presentation.crew.impl.detail.member

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.member.model.CrewMemberUiModel
import com.proov.proov.presentation.crew.impl.model.CrewInviteSheetMessage
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * @property imageUrl 모임. 멤버 프로필 이미지 URL.
 * @property leader 모임장. 모임장 섹션에 보여 주며, 모임장 참여가 없으면 `null`이라 섹션을 숨긴다.
 * @property members 모임장을 뺀 멤버 목록. 비어 있으면 빈 화면을 그린다.
 * @property inviteCode 초대 바텀시트에 보여 줄 초대 코드. 시트를 열 때 새로 받아 오며 `null`이면 시트를 닫는다.
 * @property inviteSheetMessage 초대 바텀시트 안에 띄울 안내. 재발급 결과를 알리며 시트를 닫으면 지운다.
 * @property kickTarget 내보내기 확인 다이얼로그를 연 멤버. `null`이면 다이얼로그를 닫는다.
 * @property isKicking 내보내기를 요청 중인지 여부. 요청 중에는 로딩 오버레이를 띄운다.
 */
@Immutable
internal data class CrewMemberUiState(
    val imageUrl: String = "",
    val crewName: String = "",
    val leader: CrewMemberUiModel? = null,
    val members: ImmutableList<CrewMemberUiModel> = persistentListOf(),
    val inviteCode: String? = null,
    val inviteSheetMessage: CrewInviteSheetMessage? = null,
    val kickTarget: CrewMemberUiModel? = null,
    val isKicking: Boolean = false,
) {
    /** 모임장을 포함한 전체 참여 인원. */
    val participantCount: Int
        get() = members.size + if (leader != null) 1 else 0

    /** 화면을 보는 사용자가 모임장인지 여부. 모임장일 때만 내보내기 버튼을 보여 준다. */
    val isViewerLeader: Boolean
        get() = leader?.isMe == true
}

/** 멤버 관리 화면에서 ViewModel이나 내비게이션으로 보내는 사용자 입력. */
internal sealed interface CrewMemberAction {
    data object BackClick : CrewMemberAction

    data class KickClick(val memberId: String) : CrewMemberAction

    data object KickDismiss : CrewMemberAction

    data object KickConfirm : CrewMemberAction

    data object InviteClick : CrewMemberAction

    data object InviteSheetDismiss : CrewMemberAction

    /** 초대 바텀시트의 확인 다이얼로그에서 재발급을 골랐을 때. */
    data object InviteCodeReissue : CrewMemberAction
}

/** 멤버 관리 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewMemberSideEffect {
    /** 멤버를 내보냈음을 알리는 스낵바를 띄운다. */
    data object ShowKickCompletedSnackbar : CrewMemberSideEffect

    data class ShowToast(val message: StringResource) : CrewMemberSideEffect

    /** 더 이상 참여자가 아니어서 안내 스낵바를 띄우고 화면을 닫는다. */
    data object CloseAsNotMember : CrewMemberSideEffect
}
