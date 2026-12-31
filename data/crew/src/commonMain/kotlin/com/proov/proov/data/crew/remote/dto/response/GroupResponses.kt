package com.proov.proov.data.crew.remote.dto.response

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.crew.model.Crew
import com.proov.proov.domain.crew.model.CrewCreated
import com.proov.proov.domain.crew.model.CrewInvitation
import com.proov.proov.domain.crew.model.CrewLeavePreview
import com.proov.proov.domain.crew.model.CrewPage
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
internal data class GroupsResponse(
    val ongoingGroupCount: Long,
    val endedGroupCount: Long,
    val groups: List<GroupSummaryResponse>,
    val nextCursor: String? = null,
) {
    fun toDomain(): CrewPage = CrewPage(
        crews = CursorPage(groups.map { it.toDomain() }, nextCursor),
        ongoingCount = ongoingGroupCount.toInt(),
        endedCount = endedGroupCount.toInt(),
    )
}

@Serializable
internal data class GroupSummaryResponse(
    val groupId: String,
    val groupName: String,
    val ownerNickname: String? = null,
    val currentMemberCount: Long,
    val averageAchievementRate: Int? = null,
    val endedAt: String? = null,
) {
    fun toDomain(): Crew = Crew(
        id = groupId,
        name = groupName,
        ownerNickname = ownerNickname,
        memberCount = currentMemberCount.toInt(),
        averageAchievementRate = averageAchievementRate,
        endedAt = endedAt?.let(Instant::parse),
    )
}

@Serializable
internal data class CreateGroupResponse(val groupId: String, val groupName: String, val inviteCode: String) {
    fun toDomain(): CrewCreated = CrewCreated(id = groupId, name = groupName, inviteCode = inviteCode)
}

@Serializable
internal data class GroupInvitationResponse(
    val groupId: String,
    val groupName: String,
    val ownerNickname: String,
    val maxMemberCount: Int,
    val currentMemberCount: Long,
    val isAlreadyJoined: Boolean,
    val isFull: Boolean,
) {
    fun toDomain(): CrewInvitation = CrewInvitation(
        crewId = groupId,
        crewName = groupName,
        ownerNickname = ownerNickname,
        memberCount = currentMemberCount.toInt(),
        maxMemberCount = maxMemberCount,
        isAlreadyJoined = isAlreadyJoined,
        isFull = isFull,
    )
}

/** 모임 입장 결과. */
@Serializable
internal data class GroupIdResponse(val groupId: String)

/** 초대 코드 조회와 재발급이 함께 쓰는 응답. */
@Serializable
internal data class InviteCodeResponse(val groupId: String, val inviteCode: String)

@Serializable
internal data class LeavePreviewResponse(
    val groupName: String,
    val promiseCount: Long,
    val verificationCount: Long,
    val receivedCheerCount: Long,
) {
    fun toDomain(): CrewLeavePreview = CrewLeavePreview(
        crewName = groupName,
        promiseCount = promiseCount.toInt(),
        verificationCount = verificationCount.toInt(),
        receivedCheerCount = receivedCheerCount.toInt(),
    )
}
