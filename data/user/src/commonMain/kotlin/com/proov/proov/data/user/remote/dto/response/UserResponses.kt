package com.proov.proov.data.user.remote.dto.response

import com.proov.proov.domain.user.model.UserProfile
import com.proov.proov.domain.user.model.VerificationStreak
import kotlinx.serialization.Serializable

/** 내 정보 조회와 프로필 수정이 함께 쓰는 응답. */
@Serializable
internal data class UserProfileResponse(val id: String, val nickname: String) {
    fun toDomain(): UserProfile = UserProfile(id = id, nickname = nickname)
}

@Serializable
internal data class VerificationStreakResponse(val currentStreakDays: Int, val longestStreakDays: Int) {
    fun toDomain(): VerificationStreak = VerificationStreak(
        currentDays = currentStreakDays,
        longestDays = longestStreakDays,
    )
}
