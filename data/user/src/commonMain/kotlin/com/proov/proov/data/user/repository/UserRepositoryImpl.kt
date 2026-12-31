package com.proov.proov.data.user.repository

import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.data.user.remote.dto.request.UpdateProfileRequest
import com.proov.proov.data.user.remote.service.UserService
import com.proov.proov.domain.user.model.UserProfile
import com.proov.proov.domain.user.model.VerificationStreak
import com.proov.proov.domain.user.repository.UserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** 상태를 갖지 않고 매번 서버에서 읽는다. */
@Inject
@ContributesBinding(AppScope::class)
class UserRepositoryImpl internal constructor(private val service: UserService) : UserRepository {
    override suspend fun getMyProfile(): Result<UserProfile> = request { service.getMe().toDomain() }

    override suspend fun updateNickname(
        nickname: String,
    ): Result<UserProfile> = request { service.updateMe(UpdateProfileRequest(nickname)).toDomain() }

    override suspend fun getVerificationStreak(): Result<VerificationStreak> =
        request { service.getVerificationStreak().toDomain() }

    private suspend inline fun <T> request(
        crossinline block: suspend () -> T,
    ): Result<T> = suspendRunCatching { mapUserErrors { block() } }
}
