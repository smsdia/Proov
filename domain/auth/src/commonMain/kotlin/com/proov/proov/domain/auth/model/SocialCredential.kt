package com.proov.proov.domain.auth.model

/**
 * 소셜 SDK 로그인 결과. 서버 로그인·회원가입에 그대로 제출한다.
 *
 * @property idToken 제공자가 발급한 OIDC ID 토큰. 서버가 준 nonce가 담겨 있다
 * @property authorizationCode Apple 로그인일 때만 있는 일회용 인가 코드
 */
data class SocialCredential(val provider: SocialProvider, val idToken: String, val authorizationCode: String? = null)
