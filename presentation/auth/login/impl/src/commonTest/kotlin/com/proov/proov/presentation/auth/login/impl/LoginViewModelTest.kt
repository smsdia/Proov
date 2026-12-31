package com.proov.proov.presentation.auth.login.impl

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.social.SocialLoginException
import com.proov.proov.presentation.auth.login.impl.model.LoginProviderSupport
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import proov.presentation.auth.login.impl.generated.resources.Res
import proov.presentation.auth.login.impl.generated.resources.login_error_network
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeLoginProviderSupport(override val providers: ImmutableList<SocialLoginProvider>) :
    LoginProviderSupport

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private val authRepository = FakeAuthRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        providers: ImmutableList<SocialLoginProvider> = persistentListOf(SocialLoginProvider.KAKAO),
    ) = LoginViewModel(FakeLoginProviderSupport(providers), authRepository)

    @Test
    fun `플랫폼이 제공하는 로그인 수단만 정한 순서대로 화면 상태에 담긴다`() {
        val viewModel = createViewModel(persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.GOOGLE))

        assertEquals(listOf(SocialLoginProvider.KAKAO, SocialLoginProvider.GOOGLE), viewModel.uiState.value.providers)
    }

    @Test
    fun `기존 회원이면 화면을 떠날 때까지 로그인 중으로 두고 홈으로 이동한다`() = runTest {
        val viewModel = createViewModel()

        viewModel.login(SocialLoginProvider.KAKAO)

        assertEquals(LoginSideEffect.NavigateToHome, viewModel.sideEffect.first())
        assertTrue(viewModel.uiState.value.isLoggingIn)
    }

    @Test
    fun `신규 계정이면 회원가입으로 이동한다`() = runTest {
        authRepository.loginResult = { Result.success(LoginResult.NeedsSignUp) }
        val viewModel = createViewModel()

        viewModel.login(SocialLoginProvider.GOOGLE)

        assertEquals(LoginSideEffect.NavigateToSignup, viewModel.sideEffect.first())
    }

    @Test
    fun `네트워크 오류면 안내 토스트를 보낸다`() = runTest {
        authRepository.loginResult = { Result.failure(ProovException.NetworkUnavailable()) }
        val viewModel = createViewModel()

        viewModel.login(SocialLoginProvider.KAKAO)

        assertEquals(LoginSideEffect.ShowToast(Res.string.login_error_network), viewModel.sideEffect.first())
    }

    @Test
    fun `사용자가 소셜 로그인을 취소하면 아무것도 알리지 않는다`() = runTest {
        authRepository.loginResult = { Result.failure(SocialLoginException.Cancelled()) }
        val viewModel = createViewModel()

        viewModel.login(SocialLoginProvider.KAKAO)

        assertNull(withTimeoutOrNull(1_000) { viewModel.sideEffect.first() })
        assertFalse(viewModel.uiState.value.isLoggingIn)
    }

    @Test
    fun `로그인 중에는 버튼을 다시 눌러도 요청하지 않는다`() = runTest {
        val pending = CompletableDeferred<Result<LoginResult>>()
        authRepository.loginResult = { pending.await() }
        val viewModel = createViewModel()

        viewModel.login(SocialLoginProvider.KAKAO)
        viewModel.login(SocialLoginProvider.KAKAO)

        assertEquals(1, authRepository.loginCount)
        pending.complete(Result.success(LoginResult.LoggedIn))
    }
}
