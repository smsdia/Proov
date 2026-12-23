package com.proov.proov.data.auth

import com.proov.proov.data.auth.remote.service.AuthService
import com.proov.proov.data.auth.repository.AuthRepositoryImpl
import com.proov.proov.domain.auth.model.AuthException
import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialCredential
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.social.SocialLoginException
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class AuthRepositoryImplTest {
    private val now = Instant.parse("2026-12-20T00:00:00Z")
    private val fixedClock = object : Clock {
        override fun now(): Instant = now
    }
    private val tokenManager = FakeTokenManager()
    private val socialLoginClient = FakeSocialLoginClient()
    private val requests = mutableMapOf<String, String>()

    private fun repository(
        service: AuthService,
    ) = AuthRepositoryImpl(service, socialLoginClient, tokenManager, fixedClock)

    private fun loginService(
        isMember: Boolean,
        signUp: suspend MockRequestHandleScope.() -> HttpResponseData = { ok(tokensJson, HttpStatusCode.Created) },
    ) = authService { request ->
        if (request.method.value == "POST") requests[request.path] = request.bodyText
        when (request.path) {
            "/api/v1/auth/login/start" ->
                ok("""{"loginToken":"login-token","nonce":"server-nonce","expiresAt":"2026-12-06T07:05:00Z"}""")
            "/api/v1/auth/login" ->
                if (isMember) {
                    ok(
                        """{"isCompletedSignUp":true,"tokens":$tokensJson}"""
                    )
                } else {
                    ok("""{"isCompletedSignUp":false}""")
                }
            "/api/v1/users" -> signUp()
            else -> error("예상하지 못한 경로: ${request.path}")
        }
    }

    @Test
    fun 기존_회원은_서버_nonce로_SDK를_부르고_토큰을_저장한다() = runTest {
        val result = repository(loginService(isMember = true)).login(SocialProvider.KAKAO)

        assertEquals(LoginResult.LoggedIn, result.getOrThrow())
        assertEquals("server-nonce", socialLoginClient.receivedNonce)
        assertTrue(requests.getValue("/api/v1/auth/login").contains("\"loginToken\":\"login-token\""))
        assertEquals("refresh-new", tokenManager.refresh)
        assertEquals(Instant.parse(REFRESH_EXPIRES_AT), tokenManager.expiresAt)
    }

    @Test
    fun 카카오_로그인은_authorizationCode를_보내지_않는다() = runTest {
        repository(loginService(isMember = true)).login(SocialProvider.KAKAO)

        assertFalse(requests.getValue("/api/v1/auth/login").contains("authorizationCode"))
    }

    @Test
    fun Apple_로그인은_authorizationCode를_보낸다() = runTest {
        socialLoginClient.result = { SocialCredential(SocialProvider.APPLE, "apple-id-token", "apple-code") }

        repository(loginService(isMember = true)).login(SocialProvider.APPLE)

        assertTrue(requests.getValue("/api/v1/auth/login").contains("\"authorizationCode\":\"apple-code\""))
    }

    @Test
    fun 신규_계정은_로그인_자격_정보로_회원가입한다() = runTest {
        val repository = repository(loginService(isMember = false))

        assertEquals(LoginResult.NeedsSignUp, repository.login(SocialProvider.KAKAO).getOrThrow())
        assertNull(tokenManager.refresh)
        repository.signUp("성실한 수달").getOrThrow()

        val body = requests.getValue("/api/v1/users")
        assertTrue(body.contains("\"idToken\":\"id-token\""))
        assertTrue(body.contains("\"loginToken\":\"login-token\""))
        assertTrue(body.contains("\"nickname\":\"성실한 수달\""))
        assertEquals("refresh-new", tokenManager.refresh)
    }

    @Test
    fun 닉네임이_중복이면_자격_정보를_유지해_다시_가입할_수_있다() = runTest {
        var attempts = 0
        val repository = repository(
            loginService(isMember = false) {
                attempts++
                if (attempts ==
                    1
                ) {
                    fail(HttpStatusCode.Conflict, "NICKNAME_TAKEN")
                } else {
                    ok(tokensJson, HttpStatusCode.Created)
                }
            },
        )
        repository.login(SocialProvider.KAKAO)

        assertIs<AuthException.NicknameTaken>(repository.signUp("수달").exceptionOrNull())

        assertTrue(repository.signUp("다른 수달").isSuccess)
    }

    @Test
    fun 로그인_시도가_만료되면_회원가입_만료로_실패하고_자격_정보를_버린다() = runTest {
        val repository = repository(
            loginService(isMember = false) { fail(HttpStatusCode.Unauthorized, "LOGIN_ATTEMPT_INVALID") },
        )
        repository.login(SocialProvider.KAKAO)

        assertIs<AuthException.LoginAttemptExpired>(repository.signUp("수달").exceptionOrNull())
        assertIs<AuthException.LoginAttemptExpired>(repository.signUp("수달").exceptionOrNull())
    }

    @Test
    fun 탈퇴_처리_중인_계정의_로그인은_WithdrawalInProgress다() = runTest {
        val repository = repository(
            authService { request ->
                when (request.path) {
                    "/api/v1/auth/login/start" ->
                        ok("""{"loginToken":"login-token","nonce":"n","expiresAt":"2026-12-06T07:05:00Z"}""")
                    else -> fail(HttpStatusCode.Conflict, "WITHDRAWAL_PENDING")
                }
            },
        )

        assertIs<AuthException.WithdrawalInProgress>(repository.login(SocialProvider.KAKAO).exceptionOrNull())
    }

    @Test
    fun 로그인_없이_가입하면_회원가입_만료다() = runTest {
        val result = repository(loginService(isMember = false)).signUp("수달")

        assertIs<AuthException.LoginAttemptExpired>(result.exceptionOrNull())
    }

    @Test
    fun 소셜_로그인을_취소하면_Cancelled로_실패한다() = runTest {
        socialLoginClient.result = { throw SocialLoginException.Cancelled() }

        val result = repository(loginService(isMember = true)).login(SocialProvider.KAKAO)

        assertIs<SocialLoginException.Cancelled>(result.exceptionOrNull())
    }

    @Test
    fun 로그아웃은_서버가_실패해도_토큰을_지운다() = runTest {
        tokenManager.save("access", "refresh", now + 1.days)
        val repository = repository(authService { fail(HttpStatusCode.ServiceUnavailable, "SERVICE_UNAVAILABLE") })

        repository.logout()

        assertNull(tokenManager.refresh)
        assertEquals(0, tokenManager.expireCount)
    }

    @Test
    fun 만료까지_충분히_남은_세션은_자동_로그인한다() = runTest {
        tokenManager.save("access", "refresh", now + 1.days)

        assertTrue(repository(authService { error("호출하지 않는다") }).hasValidSession())
    }

    @Test
    fun 만료가_60초_미만_남은_세션은_지우고_자동_로그인하지_않는다() = runTest {
        tokenManager.save("access", "refresh", now + 30.seconds)

        assertFalse(repository(authService { error("호출하지 않는다") }).hasValidSession())
        assertNull(tokenManager.refresh)
    }

    @Test
    fun 닉네임_확인과_추천은_응답_값을_돌려준다() = runTest {
        val repository = repository(
            authService { request ->
                when (request.path) {
                    "/api/v1/nicknames/suggestion" -> ok("""{"nickname":"성실한 하늘색 수달"}""")
                    "/api/v1/nicknames/availability" -> {
                        assertEquals("수달", request.url.parameters["value"])
                        ok("""{"available":false}""")
                    }
                    else -> error("예상하지 못한 경로: ${request.path}")
                }
            },
        )

        assertEquals("성실한 하늘색 수달", repository.suggestNickname().getOrThrow())
        assertFalse(repository.isNicknameAvailable("수달").getOrThrow())
    }
}
