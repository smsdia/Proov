package com.proov.proov.presentation.crew.impl.create.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.crew.model.CrewInvitation

/** 모임 미리보기 화면에 보여 줄 모임 정보. [inviteCode]는 사용자가 입력한 코드로, 입장 요청에 그대로 쓴다. */
@Immutable
internal data class CrewInvitePreviewUiModel(
    val crewId: String,
    val inviteCode: String,
    val crewName: String,
    val crewImageUrl: String,
    val leaderNickname: String,
    val memberCount: Int,
    val maxMemberCount: Int,
    val status: CrewInviteStatus,
) {
    companion object {
        /** 미리보기에 쓰는 예시 값. [status]와 [memberCount]로 여러 상태를 만든다. */
        fun fake(
            inviteCode: String,
            status: CrewInviteStatus = CrewInviteStatus.Joinable,
            memberCount: Int = 3,
        ) = CrewInvitePreviewUiModel(
            crewId = "G1",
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

/** 조회 응답을 미리보기로 바꾼다. 이미 참여 중이면 만석이어도 입장할 수 있으므로 먼저 본다. */
internal fun CrewInvitation.toUiModel(
    inviteCode: String,
): CrewInvitePreviewUiModel = CrewInvitePreviewUiModel(
    crewId = crewId,
    inviteCode = inviteCode,
    crewName = crewName,
    // TODO: 서버가 모임 대표 사진을 내려주면 매핑
    crewImageUrl = "",
    leaderNickname = ownerNickname,
    memberCount = memberCount,
    maxMemberCount = maxMemberCount,
    status = when {
        isAlreadyJoined -> CrewInviteStatus.AlreadyJoined
        isFull -> CrewInviteStatus.Full
        else -> CrewInviteStatus.Joinable
    },
)
