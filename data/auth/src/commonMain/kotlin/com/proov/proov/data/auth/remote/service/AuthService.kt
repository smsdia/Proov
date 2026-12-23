package com.proov.proov.data.auth.remote.service

import com.proov.proov.core.network.di.NoAuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.auth.remote.dto.request.LoginRequest
import com.proov.proov.data.auth.remote.dto.request.LoginStartRequest
import com.proov.proov.data.auth.remote.dto.request.RefreshTokenRequest
import com.proov.proov.data.auth.remote.dto.request.SignUpRequest
import com.proov.proov.data.auth.remote.dto.response.LoginResponse
import com.proov.proov.data.auth.remote.dto.response.LoginStartResponse
import com.proov.proov.data.auth.remote.dto.response.NicknameAvailabilityResponse
import com.proov.proov.data.auth.remote.dto.response.NicknameSuggestionResponse
import com.proov.proov.data.auth.remote.dto.response.TokensResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** auth 엔드포인트. 모두 토큰 없이 호출하므로 `@NoAuthHttpClient`만 쓴다. 계약은 `docs/server/auth.md`. */
@Inject
internal class AuthService(@NoAuthHttpClient private val client: HttpClient) {
    suspend fun startLogin(
        request: LoginStartRequest,
    ): LoginStartResponse = client.post("api/v1/auth/login/start") { setBody(request) }
        .body<BaseResponse<LoginStartResponse>>()
        .requireData()

    suspend fun login(
        request: LoginRequest,
    ): LoginResponse = client.post("api/v1/auth/login") { setBody(request) }
        .body<BaseResponse<LoginResponse>>()
        .requireData()

    suspend fun signUp(
        request: SignUpRequest,
    ): TokensResponse = client.post("api/v1/users") { setBody(request) }
        .body<BaseResponse<TokensResponse>>()
        .requireData()

    suspend fun refresh(
        request: RefreshTokenRequest,
    ): TokensResponse = client.post("api/v1/auth/refresh") { setBody(request) }
        .body<BaseResponse<TokensResponse>>()
        .requireData()

    // 응답 data가 null이므로 봉투를 읽지 않는다
    suspend fun logout(
        request: RefreshTokenRequest,
    ) {
        client.post("api/v1/auth/logout") { setBody(request) }
    }

    suspend fun suggestNickname(): NicknameSuggestionResponse = client.get("api/v1/nicknames/suggestion")
        .body<BaseResponse<NicknameSuggestionResponse>>()
        .requireData()

    suspend fun checkNickname(
        nickname: String,
    ): NicknameAvailabilityResponse = client.get("api/v1/nicknames/availability") { parameter("value", nickname) }
        .body<BaseResponse<NicknameAvailabilityResponse>>()
        .requireData()
}
