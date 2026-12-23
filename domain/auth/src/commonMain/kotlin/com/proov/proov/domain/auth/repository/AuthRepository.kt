package com.proov.proov.domain.auth.repository

import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialProvider

/**
 * 로그인 세션 계약. 실패는 [AuthException][com.proov.proov.domain.auth.model.AuthException],
 * `SocialLoginException`, `ProovException`으로 전달한다.
 */
interface AuthRepository {
    /**
     * 로그인 시작 → 소셜 SDK → 서버 로그인을 한 번에 진행한다. 기존 회원이면 토큰을 저장한다.
     * 사용자가 SDK 화면을 닫으면 `SocialLoginException.Cancelled`로 실패한다.
     */
    suspend fun login(
        provider: SocialProvider,
    ): Result<LoginResult>

    /**
     * 직전 로그인의 자격 정보와 [nickname]으로 가입하고 토큰을 저장한다.
     * 닉네임 오류(`AuthException.NicknameTaken`, `InvalidNickname`)는 자격 정보를 유지하므로 같은 화면에서 다시 시도할 수 있다.
     * 자격 정보가 없거나 만료됐으면 `AuthException.LoginAttemptExpired`로 실패하며 로그인부터 다시 해야 한다.
     */
    suspend fun signUp(
        nickname: String,
    ): Result<Unit>

    /** 회원가입을 그만두고 로그인 화면으로 돌아갈 때 보관한 자격 정보를 버린다. */
    fun cancelSignUp()

    /** 회원가입 화면에 미리 채울 익명 닉네임. 예약이 아니므로 가입 시 다시 검사한다. */
    suspend fun suggestNickname(): Result<String>

    /** 닉네임 규칙과 중복을 확인한다. 규칙 위반은 `ProovException.Api`, 중복이면 `false`. */
    suspend fun isNicknameAvailable(
        nickname: String,
    ): Result<Boolean>

    /** 서버 로그아웃을 한 번 시도하고 결과와 관계없이 기기의 토큰을 지운다. 항상 성공한다. */
    suspend fun logout()

    /** 서버 호출 없이 판단하는 자동 로그인 가능 여부. 만료됐으면 토큰을 지우고 `false`. */
    suspend fun hasValidSession(): Boolean
}
