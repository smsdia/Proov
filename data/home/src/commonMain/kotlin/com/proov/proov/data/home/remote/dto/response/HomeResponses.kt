package com.proov.proov.data.home.remote.dto.response

import com.proov.proov.domain.home.model.DailyAchievement
import com.proov.proov.domain.home.model.OnboardingStep
import com.proov.proov.domain.home.model.TodayPromise
import com.proov.proov.domain.home.model.TodayPromises
import com.proov.proov.domain.home.model.TodayVerification
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
internal data class OnboardingResponse(val isOnboardingCompleted: Boolean, val nextOnboardingStep: String? = null) {
    /** 이어서 안내할 도메인 단계. 완료했거나 알 수 없는 단계이면 `null`이라 홈은 공약 목록을 보여 준다. */
    fun toDomain(): OnboardingStep? {
        if (isOnboardingCompleted) return null
        return when (nextOnboardingStep) {
            "JOIN_OR_CREATE_GROUP" -> OnboardingStep.JOIN_OR_CREATE_CREW
            "CREATE_FIRST_PROMISE" -> OnboardingStep.CREATE_FIRST_PROMISE
            "MAKE_FIRST_VERIFICATION" -> OnboardingStep.MAKE_FIRST_VERIFICATION
            else -> null
        }
    }
}

@Serializable
internal data class TodayPromisesResponse(
    val totalCount: Int,
    val pendingCount: Int,
    val completedCount: Int,
    val promises: List<TodayPromiseResponse>,
) {
    fun toDomain(): TodayPromises = TodayPromises(
        totalCount = totalCount,
        pendingCount = pendingCount,
        completedCount = completedCount,
        promises = promises.map { it.toDomain() },
    )
}

@Serializable
internal data class TodayPromiseResponse(
    val promiseId: String,
    val promiseTitle: String,
    val groupId: String,
    val groupName: String,
    val isCompleted: Boolean,
) {
    fun toDomain(): TodayPromise = TodayPromise(
        promiseId = promiseId,
        title = promiseTitle,
        crewId = groupId,
        crewName = groupName,
        isCompleted = isCompleted,
    )
}

@Serializable
internal data class TodayVerificationResponse(val today: String, val verifiedPromiseCount: Int) {
    fun toDomain(): TodayVerification = TodayVerification(
        today = LocalDate.parse(today),
        verifiedPromiseCount = verifiedPromiseCount,
    )
}

@Serializable
internal data class CalendarResponse(val days: List<CalendarDayResponse>) {
    fun toDomain(): List<DailyAchievement> = days.map { it.toDomain() }
}

@Serializable
internal data class CalendarDayResponse(val date: String, val achievementRate: Int) {
    fun toDomain(): DailyAchievement = DailyAchievement(
        date = LocalDate.parse(date),
        achievementRate = achievementRate,
    )
}

@Serializable
internal data class AverageAchievementResponse(val averageAchievementRate: Int)
