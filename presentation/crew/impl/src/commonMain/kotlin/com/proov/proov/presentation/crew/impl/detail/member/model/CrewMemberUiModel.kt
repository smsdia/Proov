package com.proov.proov.presentation.crew.impl.detail.member.model

import androidx.compose.runtime.Immutable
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
        // TODO: 서버 연동 시 모임 상세의 구성원 목록으로 교체하고 제거
        /** 서버 연동 전 화면 확인에 쓰는 임시 모임장. 화면을 보는 사용자 본인이다. */
        fun fakeLeader() = CrewMemberUiModel(memberId = "m1", nickname = "성실한 분홍색 수달", isLeader = true, isMe = true)

        /** 서버 연동 전 화면 확인에 쓰는 임시 일반 멤버 목록. */
        fun fakeMembers(): ImmutableList<CrewMemberUiModel> = persistentListOf(
            CrewMemberUiModel(memberId = "m2", nickname = "가나디 안경 빡빡빡 닦아주기"),
            CrewMemberUiModel(memberId = "m3", nickname = "달리는 판다"),
        )
    }
}
