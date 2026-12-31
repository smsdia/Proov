package com.proov.proov.data.promise.remote.dto.response

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.data.promise.cheer.remote.dto.response.toCheerTypeOrNull
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.PromiseVerificationPage
import com.proov.proov.domain.promise.model.RegisteredVerification
import com.proov.proov.domain.promise.model.VerificationDetail
import com.proov.proov.domain.promise.model.VerificationRecord
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
internal data class RegisteredVerificationResponse(
    val verificationId: String,
    val promiseId: String,
    val recordedAtUtc: String,
    val authorLocalDate: String,
    val todayVerificationCount: Long,
    val dailyTargetCount: Int,
    val previousAchievementRate: Int,
    val achievementRate: Int,
) {
    fun toDomain(): RegisteredVerification = RegisteredVerification(
        verificationId = verificationId,
        promiseId = promiseId,
        recordedAt = Instant.parse(recordedAtUtc),
        authorLocalDate = LocalDate.parse(authorLocalDate),
        todayVerificationCount = todayVerificationCount.toInt(),
        dailyTargetCount = dailyTargetCount,
        previousAchievementRate = previousAchievementRate,
        achievementRate = achievementRate,
    )
}

@Serializable
internal data class VerificationRecordsResponse(
    val authorNickname: String,
    val isMine: Boolean,
    val verificationCount: Long,
    val records: List<VerificationRecordResponse>,
    val nextCursor: String? = null,
) {
    fun toDomain(): PromiseVerificationPage = PromiseVerificationPage(
        records = CursorPage(items = records.map { it.toDomain() }, nextCursor = nextCursor),
        authorNickname = authorNickname,
        isMine = isMine,
        verificationCount = verificationCount.toInt(),
    )
}

@Serializable
internal data class VerificationRecordResponse(
    val verificationId: String,
    val content: String? = null,
    val recordedAtUtc: String,
    val authorLocalDate: String,
    val cheers: List<CheerCountResponse> = emptyList(),
) {
    // TODO: 서버가 인증 사진(photo)을 내려주면 photoUrl에 매핑
    fun toDomain(): VerificationRecord = VerificationRecord(
        verificationId = verificationId,
        content = content,
        photoUrl = null,
        recordedAt = Instant.parse(recordedAtUtc),
        authorLocalDate = LocalDate.parse(authorLocalDate),
        cheers = cheers.toCheerCounts(),
    )
}

@Serializable
internal data class CheerCountResponse(val cheerType: String, val count: Long)

@Serializable
internal data class VerificationDetailResponse(
    val verificationId: String,
    val promiseId: String,
    val promiseTitle: String,
    val groupId: String,
    val groupName: String,
    val ownerNickname: String,
    val isMine: Boolean,
    val content: String? = null,
    val recordedAtUtc: String,
    val authorLocalDate: String,
    val cheers: List<CheerCountResponse> = emptyList(),
    val cheered: Boolean,
) {
    // TODO: 서버가 인증 사진(photo)을 내려주면 photoUrl에 매핑
    fun toDomain(): VerificationDetail = VerificationDetail(
        verificationId = verificationId,
        promiseId = promiseId,
        promiseTitle = promiseTitle,
        crewId = groupId,
        crewName = groupName,
        ownerNickname = ownerNickname,
        isMine = isMine,
        content = content,
        photoUrl = null,
        recordedAt = Instant.parse(recordedAtUtc),
        authorLocalDate = LocalDate.parse(authorLocalDate),
        cheers = cheers.toCheerCounts(),
        cheered = cheered,
    )
}

@Serializable
internal data class MyVerificationsResponse(
    val promises: List<MyVerificationGroupResponse>,
    val nextCursor: String? = null,
) {
    fun toDomain(): CursorPage<PromiseVerificationGroup> = CursorPage(
        items = promises.map { it.toDomain() },
        nextCursor = nextCursor,
    )
}

@Serializable
internal data class MyVerificationGroupResponse(
    val promiseId: String,
    val promiseTitle: String,
    val groupId: String,
    val groupName: String,
    val verificationCount: Long,
    val records: List<VerificationRecordResponse>,
    val nextRecordsCursor: String? = null,
) {
    fun toDomain(): PromiseVerificationGroup = PromiseVerificationGroup(
        promiseId = promiseId,
        promiseTitle = promiseTitle,
        crewId = groupId,
        crewName = groupName,
        verificationCount = verificationCount.toInt(),
        records = records.map { it.toDomain() },
        nextRecordsCursor = nextRecordsCursor,
    )
}

/** 모르는 응원 종류는 보여 줄 수 없으므로 뺀다. */
private fun List<CheerCountResponse>.toCheerCounts(): Map<CheerType, Int> = mapNotNull { cheer ->
    cheer.cheerType.toCheerTypeOrNull()?.let { it to cheer.count.toInt() }
}.toMap()
