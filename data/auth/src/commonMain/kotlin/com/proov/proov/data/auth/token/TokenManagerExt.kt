package com.proov.proov.data.auth.token

import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.data.auth.remote.dto.response.TokensResponse
import kotlin.time.Instant

/** 로그인·회원가입·재발급 응답의 두 토큰과 Refresh Token 만료 시각을 함께 저장한다. */
internal suspend fun TokenManager.save(
    tokens: TokensResponse,
) = save(
    accessToken = tokens.accessToken,
    refreshToken = tokens.refreshToken,
    refreshTokenExpiresAt = Instant.parse(tokens.refreshTokenExpiresAt),
)
