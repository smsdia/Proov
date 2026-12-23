package com.proov.proov.presentation.auth.signup.impl

import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.repository.AuthRepository

/** 테스트마다 필요한 결과만 바꿔 쓰는 [AuthRepository]. */
internal class FakeAuthRepository(
    var loginResult: suspend () -> Result<LoginResult> = { Result.success(LoginResult.LoggedIn) },
    var signUpResult: suspend () -> Result<Unit> = { Result.success(Unit) },
    var suggestion: Result<String> = Result.failure(IllegalStateException("추천 없음")),
    var hasValidSession: Boolean = false,
) : AuthRepository {
    var loginCount = 0
        private set
    var signedUpNickname: String? = null
        private set
    var loggedOut = false
        private set

    override suspend fun login(
        provider: SocialProvider,
    ): Result<LoginResult> {
        loginCount++
        return loginResult()
    }

    override suspend fun signUp(
        nickname: String,
    ): Result<Unit> {
        signedUpNickname = nickname
        return signUpResult()
    }

    override fun cancelSignUp() = Unit

    override suspend fun suggestNickname(): Result<String> = suggestion

    override suspend fun isNicknameAvailable(
        nickname: String,
    ): Result<Boolean> = Result.success(true)

    override suspend fun logout() {
        loggedOut = true
    }

    override suspend fun hasValidSession(): Boolean = hasValidSession
}
