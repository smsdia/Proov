package com.proov.proov.presentation.mypage.impl

import com.proov.proov.domain.user.model.UserProfile
import com.proov.proov.domain.user.model.VerificationStreak
import com.proov.proov.domain.user.repository.UserRepository
import kotlinx.coroutines.CompletableDeferred

/** 함수마다 돌려줄 결과를 바꿔 끼우는 [UserRepository]. 보낸 닉네임을 기록한다. */
internal class FakeUserRepository : UserRepository {
    var profile: Result<UserProfile> = Result.success(UserProfile(id = "U1", nickname = "성실한 수달"))
    var streak: Result<VerificationStreak> = Result.success(VerificationStreak(currentDays = 2, longestDays = 7))

    /** 값이 없으면 보낸 닉네임을 그대로 저장한 것으로 본다. */
    var updated: Result<UserProfile>? = null

    /** 값이 있으면 닉네임 수정이 이 신호를 받을 때까지 멈춘다. 저장 중 상태를 시험할 때 쓴다. */
    var updateGate: CompletableDeferred<Unit>? = null

    val updatedNicknames = mutableListOf<String>()

    override suspend fun getMyProfile(): Result<UserProfile> = profile

    override suspend fun updateNickname(
        nickname: String,
    ): Result<UserProfile> {
        updatedNicknames += nickname
        updateGate?.await()
        return updated ?: Result.success(UserProfile(id = "U1", nickname = nickname))
    }

    override suspend fun getVerificationStreak(): Result<VerificationStreak> = streak
}
