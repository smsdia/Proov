package com.proov.proov.data.crew.remote.dto.response

import com.proov.proov.domain.crew.model.CrewDetail
import com.proov.proov.domain.crew.model.CrewMember
import com.proov.proov.domain.crew.model.CrewPromise
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.model.CrewTodayVerification
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
internal data class GroupDetailResponse(
    val groupId: String,
    val groupName: String,
    val ownerNickname: String? = null,
    val maxMemberCount: Int,
    val currentMemberCount: Long,
    val averageAchievementRate: Int? = null,
    val endedAt: String? = null,
    val myRole: String,
    val myGroupMemberId: String,
    val members: List<GroupMemberResponse>,
) {
    fun toDomain(): CrewDetail = CrewDetail(
        id = groupId,
        name = groupName,
        ownerNickname = ownerNickname,
        memberCount = currentMemberCount.toInt(),
        maxMemberCount = maxMemberCount,
        averageAchievementRate = averageAchievementRate,
        endedAt = endedAt?.let(Instant::parse),
        myRole = myRole.toCrewRole(),
        myMemberId = myGroupMemberId,
        members = members.map { it.toDomain() },
    )
}

@Serializable
internal data class GroupMemberResponse(val groupMemberId: String, val memberNickname: String, val memberRole: String) {
    fun toDomain(): CrewMember = CrewMember(
        memberId = groupMemberId,
        nickname = memberNickname,
        role = memberRole.toCrewRole(),
    )
}

/** 모르는 역할은 권한이 적은 [CrewRole.MEMBER]로 본다. */
private fun String.toCrewRole(): CrewRole = if (this == "OWNER") CrewRole.OWNER else CrewRole.MEMBER

/** 내 공약 목록과 친구 공약 목록이 함께 쓰는 응답. 내 공약에는 `cheeredToday`가 없다. */
@Serializable
internal data class GroupPromisesResponse(val promises: List<GroupPromiseResponse>, val promiseCount: Int) {
    fun toDomain(): CrewPromises = CrewPromises(
        promises = promises.map { it.toDomain() },
        promiseCount = promiseCount,
    )
}

@Serializable
internal data class GroupPromiseResponse(
    val promiseId: String,
    val promiseTitle: String,
    val authorNickname: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val achievementRate: Int? = null,
    val isEnded: Boolean = false,
    val cheeredToday: Boolean = false,
) {
    fun toDomain(): CrewPromise = CrewPromise(
        promiseId = promiseId,
        title = promiseTitle,
        authorNickname = authorNickname,
        weeklyTargetDays = weeklyTargetDays,
        dailyTargetCount = dailyTargetCount,
        achievementRate = achievementRate,
        isEnded = isEnded,
        cheeredToday = cheeredToday,
    )
}

@Serializable
internal data class GroupVerificationsResponse(
    val records: List<GroupVerificationResponse>,
    val nextCursor: String? = null,
) {
    fun toDomain(): List<CrewTodayVerification> = records.map { it.toDomain() }
}

@Serializable
internal data class GroupVerificationResponse(
    val verificationId: String,
    val promiseId: String,
    val promiseTitle: String,
    val authorNickname: String,
    val content: String? = null,
    val recordedAtUtc: String,
) {
    // TODO: 서버가 인증 사진(photo)을 내려주면 photoUrl에 매핑
    fun toDomain(): CrewTodayVerification = CrewTodayVerification(
        verificationId = verificationId,
        promiseId = promiseId,
        promiseTitle = promiseTitle,
        authorNickname = authorNickname,
        content = content,
        recordedAt = Instant.parse(recordedAtUtc),
        photoUrl = null,
    )
}
