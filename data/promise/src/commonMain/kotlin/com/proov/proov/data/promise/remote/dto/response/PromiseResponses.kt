package com.proov.proov.data.promise.remote.dto.response

import com.proov.proov.domain.promise.model.PromiseDeletionPreview
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.domain.promise.model.PromiseProgress
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.domain.promise.model.SavedPromise
import com.proov.proov.domain.promise.model.VerificationMethod
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/** 공약 생성과 수정이 함께 쓰는 응답. */
@Serializable
internal data class PromiseResponse(
    val promiseId: String,
    val groupId: String,
    val groupName: String,
    val promiseTitle: String,
    val verificationMethods: List<String>,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: String,
    val endsOn: String,
    val revisionCount: Int,
    val remainingRevisionCount: Int,
) {
    fun toDomain(): SavedPromise = SavedPromise(
        promiseId = promiseId,
        crewId = groupId,
        crewName = groupName,
        title = promiseTitle,
        verificationMethods = verificationMethods.toVerificationMethods(),
        weeklyTargetDays = weeklyTargetDays,
        dailyTargetCount = dailyTargetCount,
        startsOn = LocalDate.parse(startsOn),
        endsOn = LocalDate.parse(endsOn),
        revisionCount = revisionCount,
        remainingRevisionCount = remainingRevisionCount,
    )
}

@Serializable
internal data class DeletionPreviewResponse(
    val promiseTitle: String,
    val verificationCount: Long,
    val receivedCheerCount: Long,
) {
    fun toDomain(): PromiseDeletionPreview = PromiseDeletionPreview(
        title = promiseTitle,
        verificationCount = verificationCount.toInt(),
        receivedCheerCount = receivedCheerCount.toInt(),
    )
}

@Serializable
internal data class PromiseDetailResponse(
    val verificationMethods: List<String>,
    val startsOn: String,
    val endsOn: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val thisWeekAchievedDays: Int,
    val todayVerificationCount: Long,
) {
    fun toDomain(): PromiseDetail = PromiseDetail(
        verificationMethods = verificationMethods.toVerificationMethods(),
        weeklyTargetDays = weeklyTargetDays,
        dailyTargetCount = dailyTargetCount,
        startsOn = LocalDate.parse(startsOn),
        endsOn = LocalDate.parse(endsOn),
        thisWeekAchievedDays = thisWeekAchievedDays,
        todayVerificationCount = todayVerificationCount.toInt(),
    )
}

@Serializable
internal data class PromiseSummaryResponse(
    val promiseTitle: String,
    val groupId: String,
    val groupName: String,
    val isMine: Boolean,
    val endsOn: String,
    val isEnded: Boolean,
    val progress: PromiseProgressResponse? = null,
    val remainingRevisionCount: Int? = null,
) {
    fun toDomain(): PromiseSummary = PromiseSummary(
        title = promiseTitle,
        crewId = groupId,
        crewName = groupName,
        isMine = isMine,
        endsOn = LocalDate.parse(endsOn),
        isEnded = isEnded,
        progress = progress?.toDomain(),
        remainingRevisionCount = remainingRevisionCount,
    )
}

@Serializable
internal data class PromiseProgressResponse(
    val achievementRate: Int? = null,
    val verificationCount: Long,
    val currentStreakDays: Int,
    val targetVerificationCount: Long,
) {
    fun toDomain(): PromiseProgress = PromiseProgress(
        achievementRate = achievementRate,
        verificationCount = verificationCount.toInt(),
        currentStreakDays = currentStreakDays,
        targetVerificationCount = targetVerificationCount.toInt(),
    )
}

/** 모르는 인증 방식은 앱이 다룰 수 없으므로 뺀다. */
private fun List<String>.toVerificationMethods(): Set<VerificationMethod> =
    mapNotNull { name -> VerificationMethod.entries.firstOrNull { it.name == name } }.toSet()
