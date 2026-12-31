package com.proov.proov.presentation.mypage.impl

import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.repository.AuthRepository
import kotlinx.coroutines.CompletableDeferred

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

    /** 값이 있으면 로그아웃이 이 신호를 받을 때까지 멈춘다. 로그아웃 중 상태를 시험할 때 쓴다. */
    var logoutGate: CompletableDeferred<Unit>? = null

    var logoutCount = 0
        private set

    override suspend fun logout() {
        loggedOut = true
        logoutCount++
        logoutGate?.await()
    }

    override suspend fun hasValidSession(): Boolean = hasValidSession
}
