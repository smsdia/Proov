package com.proov.proov.data.auth.repository

import co.touchlab.kermit.Logger
import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.data.auth.remote.dto.request.LoginRequest
import com.proov.proov.data.auth.remote.dto.request.LoginStartRequest
import com.proov.proov.data.auth.remote.dto.request.RefreshTokenRequest
import com.proov.proov.data.auth.remote.dto.request.toDto
import com.proov.proov.data.auth.remote.service.AuthService
import com.proov.proov.data.auth.token.save
import com.proov.proov.domain.auth.model.AuthException
import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.repository.AuthRepository
import com.proov.proov.domain.auth.social.SocialLoginClient
import com.proov.proov.domain.auth.social.SocialLoginException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

// 서버는 남은 시간이 60초 미만인 Refresh Token을 거절하므로 그보다 짧으면 자동 로그인하지 않는다
private val MIN_REFRESH_TOKEN_LIFETIME = 60.seconds

/**
 * 신규 계정의 로그인 자격 정보를 회원가입까지 메모리에만 보관하므로 앱 전체에서 하나만 둔다.
 * 원본 ID 토큰이 들어 있어 NavKey나 저장소에 남기지 않는다.
 */
@Inject
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class AuthRepositoryImpl internal constructor(
    private val service: AuthService,
    private val socialLoginClient: SocialLoginClient,
    private val tokenManager: TokenManager,
    private val clock: Clock,
) : AuthRepository {
    private val logger = Logger.withTag("Auth")
    private var pendingSignUp: LoginRequest? = null

    override suspend fun login(
        provider: SocialProvider,
    ): Result<LoginResult> = suspendRunCatching {
        mapAuthErrors { startLogin(provider) }
    }.onFailure { error ->
        // 사용자가 소셜 로그인 창을 닫은 경우는 실패가 아니다
        if (error !is SocialLoginException.Cancelled) logger.w(error) { "$provider 로그인 실패" }
    }

    private suspend fun startLogin(
        provider: SocialProvider,
    ): LoginResult {
        pendingSignUp = null
        val attempt = service.startLogin(LoginStartRequest(provider.name))
        val credential = socialLoginClient.login(provider, attempt.nonce)
        val request = credential.toDto(attempt.loginToken)
        val response = service.login(request)

        response.tokens?.let { tokenManager.save(it) }
        return response.toDomain().also { result ->
            if (result == LoginResult.NeedsSignUp) pendingSignUp = request
        }
    }

    override suspend fun signUp(
        nickname: String,
    ): Result<Unit> = suspendRunCatching {
        val login = pendingSignUp ?: throw AuthException.LoginAttemptExpired()
        val tokens = try {
            mapAuthErrors { service.signUp(login.toDto(nickname)) }
        } catch (e: AuthException.LoginAttemptExpired) {
            // 같은 자격 정보로는 다시 가입할 수 없으므로 버린다. 닉네임 오류는 자격 정보를 유지해 재시도할 수 있다
            pendingSignUp = null
            throw e
        }
        tokenManager.save(tokens)
        pendingSignUp = null
    }.onFailure { error -> logger.w(error) { "회원가입 실패" } }

    override fun cancelSignUp() {
        pendingSignUp = null
    }

    override suspend fun suggestNickname(): Result<String> = suspendRunCatching {
        service.suggestNickname().nickname
    }

    override suspend fun isNicknameAvailable(
        nickname: String,
    ): Result<Boolean> = suspendRunCatching {
        service.checkNickname(nickname).available
    }

    override suspend fun logout() {
        val refreshToken = tokenManager.refreshToken()
        try {
            // 서버 세션 종료는 한 번만 시도한다. 실패해도 기기에는 토큰이 남지 않으므로 그 세션은 쓸 수 없다
            if (refreshToken != null) suspendRunCatching { service.logout(RefreshTokenRequest(refreshToken)) }
        } finally {
            tokenManager.clear()
        }
    }

    override suspend fun hasValidSession(): Boolean {
        val expiresAt = tokenManager.refreshTokenExpiresAt()
        val isValid = tokenManager.refreshToken() != null &&
            expiresAt != null &&
            expiresAt - clock.now() >= MIN_REFRESH_TOKEN_LIFETIME
        if (!isValid) tokenManager.clear()
        return isValid
    }
}
