package com.proov.proov.presentation.crew.impl.detail.member.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.crew.model.CrewMember
import com.proov.proov.domain.crew.model.CrewRole
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** 멤버 관리 화면에 보여 줄 모임 구성원 한 명. [isLeader]는 모임장 여부, [isMe]는 지금 화면을 보는 사용자 본인인지 여부이다. */
@Immutable
internal data class CrewMemberUiModel(
    val memberId: String = "",
    val nickname: String = "",
    val imageUrl: String = "",
    val isLeader: Boolean = false,
    val isMe: Boolean = false,
) {
    companion object {
        /** 미리보기에 쓰는 예시 모임장. 화면을 보는 사용자 본인이다. */
        fun fakeLeader() = CrewMemberUiModel(memberId = "m1", nickname = "성실한 분홍색 수달", isLeader = true, isMe = true)

        /** 미리보기에 쓰는 예시 일반 멤버 목록. */
        fun fakeMembers(): ImmutableList<CrewMemberUiModel> = persistentListOf(
            CrewMemberUiModel(memberId = "m2", nickname = "가나디 안경 빡빡빡 닦아주기"),
            CrewMemberUiModel(memberId = "m3", nickname = "달리는 판다"),
        )
    }
}

/** [myMemberId]와 같은 참여 ID를 본인으로 표시한다. 프로필 사진은 서버가 내려주기 전까지 비워 둔다. */
internal fun CrewMember.toUiModel(
    myMemberId: String,
): CrewMemberUiModel = CrewMemberUiModel(
    memberId = memberId,
    nickname = nickname,
    isLeader = role == CrewRole.OWNER,
    isMe = memberId == myMemberId,
)
