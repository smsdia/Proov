package com.proov.proov.presentation.crew.impl.create.model

import androidx.compose.runtime.Immutable

/** 모임 미리보기 화면에 보여 줄 모임 정보. */
@Immutable
internal data class CrewInvitePreviewUiModel(
    val inviteCode: String,
    val crewName: String,
    val crewImageUrl: String,
    val leaderNickname: String,
    val memberCount: Int,
    val maxMemberCount: Int,
    val status: CrewInviteStatus,
) {
    companion object {
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 값. [status]와 [memberCount]로 세 상태를 모두 만든다. */
        // TODO: 서버 연동 시 초대 코드 조회 응답으로 교체하고 제거
        fun fake(
            inviteCode: String,
            status: CrewInviteStatus = CrewInviteStatus.Joinable,
            memberCount: Int = 3,
        ) = CrewInvitePreviewUiModel(
            inviteCode = inviteCode,
            crewName = "백엔드 취준방",
            crewImageUrl = "",
            leaderNickname = "씩씩한 호랑이",
            memberCount = memberCount,
            maxMemberCount = 10,
            status = status,
        )
    }
}
