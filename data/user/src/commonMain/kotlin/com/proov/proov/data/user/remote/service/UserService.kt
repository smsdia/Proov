package com.proov.proov.data.user.remote.service

import com.proov.proov.core.network.di.AuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.user.remote.dto.request.UpdateProfileRequest
import com.proov.proov.data.user.remote.dto.response.UserProfileResponse
import com.proov.proov.data.user.remote.dto.response.VerificationStreakResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.setBody

/** 내 정보 엔드포인트. 모두 로그인 후 호출하므로 `@AuthHttpClient`를 쓴다. 계약은 `docs/server/user.md`. */
@Inject
internal class UserService(@AuthHttpClient private val client: HttpClient) {
    suspend fun getMe(): UserProfileResponse = client.get("api/v1/users/me")
        .body<BaseResponse<UserProfileResponse>>()
        .requireData()

    suspend fun updateMe(
        request: UpdateProfileRequest,
    ): UserProfileResponse = client.patch("api/v1/users/me") { setBody(request) }
        .body<BaseResponse<UserProfileResponse>>()
        .requireData()

    suspend fun getVerificationStreak(): VerificationStreakResponse = client.get("api/v1/users/me/verification-streak")
        .body<BaseResponse<VerificationStreakResponse>>()
        .requireData()
}
