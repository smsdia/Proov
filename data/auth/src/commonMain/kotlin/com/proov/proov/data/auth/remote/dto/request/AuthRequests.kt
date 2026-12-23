package com.proov.proov.data.auth.remote.dto.request

import com.proov.proov.domain.auth.model.SocialCredential
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginStartRequest(val provider: String)

/** 로그인과 회원가입이 함께 쓰는 소셜 자격 정보. `authorizationCode`는 Apple만 보내고 null이면 생략된다. */
@Serializable
internal data class LoginRequest(
    val provider: String,
    val idToken: String,
    val loginToken: String,
    val authorizationCode: String? = null,
)

@Serializable
internal data class SignUpRequest(
    val provider: String,
    val idToken: String,
    val loginToken: String,
    val authorizationCode: String? = null,
    val nickname: String,
)

/** 재발급과 로그아웃이 함께 쓰는 본문. */
@Serializable
internal data class RefreshTokenRequest(val refreshToken: String)

/** SDK 결과와 로그인 시작 API의 [loginToken]으로 만드는 로그인 요청. */
internal fun SocialCredential.toDto(
    loginToken: String,
) = LoginRequest(
    provider = provider.name,
    idToken = idToken,
    loginToken = loginToken,
    authorizationCode = authorizationCode,
)

/** 보관해 둔 로그인 자격 정보에 [nickname]을 더한 회원가입 요청. */
internal fun LoginRequest.toDto(
    nickname: String,
) = SignUpRequest(
    provider = provider,
    idToken = idToken,
    loginToken = loginToken,
    authorizationCode = authorizationCode,
    nickname = nickname,
)
