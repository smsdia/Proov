package com.proov.proov.data.auth.remote.dto.response

import com.proov.proov.domain.auth.model.LoginResult
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginStartResponse(val loginToken: String, val nonce: String, val expiresAt: String)

@Serializable
internal data class LoginResponse(val isCompletedSignUp: Boolean, val tokens: TokensResponse? = null) {
    /** 기존 회원인데 토큰이 없으면 계약 위반이므로 신규 계정으로 취급하지 않고 실패시킨다. */
    fun toDomain(): LoginResult = when {
        !isCompletedSignUp -> LoginResult.NeedsSignUp
        tokens != null -> LoginResult.LoggedIn
        else -> error("기존 회원 로그인 응답에 tokens가 없다")
    }
}

/** 로그인·회원가입·재발급이 함께 쓰는 토큰 묶음. */
@Serializable
internal data class TokensResponse(
    val accessToken: String,
    val accessTokenExpiresAt: String,
    val refreshToken: String,
    val refreshTokenExpiresAt: String,
)

@Serializable
internal data class NicknameSuggestionResponse(val nickname: String)

@Serializable
internal data class NicknameAvailabilityResponse(val available: Boolean)
