package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.domain.auth.model.AuthException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.signup_error_expired
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SignupViewModelTest {
    private val authRepository = FakeAuthRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `들어오면 추천 닉네임으로 입력칸을 채운다`() {
        authRepository.suggestion = Result.success("성실한 하늘색 수달")

        val viewModel = SignupViewModel(authRepository)

        assertEquals("성실한 하늘색 수달", viewModel.uiState.value.nickname.text.toString())
    }

    @Test
    fun `추천에 실패하면 빈칸으로 둔다`() {
        val viewModel = SignupViewModel(authRepository)

        assertEquals("", viewModel.uiState.value.nickname.text.toString())
    }

    @Test
    fun `가입에 성공하면 공백을 정리한 닉네임을 보내고 모임 만들기로 이동한다`() = runTest {
        val viewModel = SignupViewModel(authRepository)
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd("  성실한   수달 ")

        viewModel.submit()

        assertEquals("성실한 수달", authRepository.signedUpNickname)
        assertEquals(SignupSideEffect.NavigateToCrewCreate, viewModel.sideEffect.first())
    }

    @Test
    fun `닉네임이 비어 있으면 가입을 요청하지 않는다`() {
        val viewModel = SignupViewModel(authRepository)

        viewModel.submit()

        assertNull(authRepository.signedUpNickname)
    }

    @Test
    fun `서버가 중복이라고 하면 입력칸에 중복 오류를 보여 준다`() {
        authRepository.signUpResult = { Result.failure(AuthException.NicknameTaken()) }
        val viewModel = SignupViewModel(authRepository)
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd("수달")

        viewModel.submit()

        assertEquals(SignupNicknameError.DUPLICATED, viewModel.uiState.value.nicknameError)
        assertEquals(false, viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun `로그인 자격 정보가 만료되면 안내 후 로그인으로 돌아간다`() = runTest {
        authRepository.signUpResult = { Result.failure(AuthException.LoginAttemptExpired()) }
        val viewModel = SignupViewModel(authRepository)
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd("수달")

        viewModel.submit()

        assertEquals(
            listOf(SignupSideEffect.ShowToast(Res.string.signup_error_expired), SignupSideEffect.NavigateToLogin),
            viewModel.sideEffect.take(2).toList(),
        )
    }
}
