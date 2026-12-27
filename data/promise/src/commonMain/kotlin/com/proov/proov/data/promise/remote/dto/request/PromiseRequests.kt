package com.proov.proov.data.promise.remote.dto.request

import com.proov.proov.domain.promise.model.PromiseSettings
import kotlinx.serialization.Serializable

@Serializable
internal data class CreatePromiseRequest(
    val groupId: String,
    val title: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: String,
    val endsOn: String,
    val verificationMethods: List<String>,
)

/** 수정은 모임을 옮길 수 없어 [CreatePromiseRequest]에서 모임 id만 뺀 모양이다. */
@Serializable
internal data class UpdatePromiseRequest(
    val title: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: String,
    val endsOn: String,
    val verificationMethods: List<String>,
)

/** 글과 사진 중 고른 방식만 보낸다. 사진 업로드가 열리기 전에는 [photoId]를 보내지 않는다. */
@Serializable
internal data class RegisterVerificationRequest(val content: String? = null, val photoId: String? = null)

internal fun PromiseSettings.toCreateDto(
    crewId: String,
): CreatePromiseRequest = CreatePromiseRequest(
    groupId = crewId,
    title = title,
    weeklyTargetDays = weeklyTargetDays,
    dailyTargetCount = dailyTargetCount,
    startsOn = startsOn.toString(),
    endsOn = endsOn.toString(),
    verificationMethods = verificationMethods.sortedBy { it.ordinal }.map { it.name },
)

internal fun PromiseSettings.toUpdateDto(): UpdatePromiseRequest = UpdatePromiseRequest(
    title = title,
    weeklyTargetDays = weeklyTargetDays,
    dailyTargetCount = dailyTargetCount,
    startsOn = startsOn.toString(),
    endsOn = endsOn.toString(),
    verificationMethods = verificationMethods.sortedBy { it.ordinal }.map { it.name },
)
