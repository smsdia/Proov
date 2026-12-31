package com.proov.proov.presentation.mypage.impl

import com.proov.proov.core.model.exception.ProovException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_error_failed
import proov.presentation.mypage.impl.generated.resources.mypage_error_network
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyPageViewModelTest {
    private val authRepository = FakeAuthRepository()
    private val userRepository = FakeUserRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = MyPageViewModel(authRepository, userRepository, appVersion = "1.2.3")

    @Test
    fun `앱 버전은 주입받은 설치 버전을 쓴다`() {
        assertEquals("1.2.3", createViewModel().uiState.value.appVersion)
    }

    @Test
    fun `불러오면 닉네임과 연속 인증 일수를 채우고 아직 없는 값은 0으로 둔다`() {
        val viewModel = createViewModel()

        viewModel.loadUser()

        val user = viewModel.uiState.value.user
        assertEquals("성실한 수달", user.nickname)
        assertEquals(2, user.streakDays)
        assertEquals(7, user.maxStreakDays)
        assertEquals(0, user.crewCount)
        assertEquals(0, user.reminderPromiseCount)
    }

    @Test
    fun `다시 불러오다 실패하면 받았던 값을 두고 한 번만 안내한다`() = runTest {
        val viewModel = createViewModel()
        viewModel.loadUser()
        userRepository.profile = Result.failure(IllegalStateException())
        userRepository.streak = Result.failure(IllegalStateException())

        viewModel.loadUser()

        assertEquals(MyPageSideEffect.ShowToast(Res.string.mypage_error_failed), viewModel.sideEffect.first())
        assertEquals("성실한 수달", viewModel.uiState.value.user.nickname)
        assertEquals(2, viewModel.uiState.value.user.streakDays)
    }

    @Test
    fun `오프라인이면 네트워크 문구로 안내한다`() = runTest {
        userRepository.streak = Result.failure(ProovException.NetworkUnavailable())
        val viewModel = createViewModel()

        viewModel.loadUser()

        assertEquals(MyPageSideEffect.ShowToast(Res.string.mypage_error_network), viewModel.sideEffect.first())
        assertEquals("성실한 수달", viewModel.uiState.value.user.nickname)
    }

    @Test
    fun `로그아웃하면 토큰을 지우고 로그인 화면 이동을 알린다`() = runTest {
        val viewModel = createViewModel()

        viewModel.logout()

        assertTrue(authRepository.loggedOut)
        assertEquals(MyPageSideEffect.LoggedOut, viewModel.sideEffect.first())
    }

    @Test
    fun `로그아웃 중에는 다시 눌러도 한 번만 보내고 로그인 화면으로 떠날 때까지 로그아웃 중으로 둔다`() {
        authRepository.logoutGate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.logout()
        viewModel.logout()
        assertTrue(viewModel.uiState.value.isLoggingOut)

        authRepository.logoutGate?.complete(Unit)
        assertEquals(1, authRepository.logoutCount)
        assertTrue(viewModel.uiState.value.isLoggingOut)
    }
}
