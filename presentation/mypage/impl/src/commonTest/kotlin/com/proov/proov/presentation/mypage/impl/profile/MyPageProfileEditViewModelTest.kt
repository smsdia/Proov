package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.user.model.UserException
import com.proov.proov.domain.user.repository.UserRepository
import com.proov.proov.presentation.mypage.impl.FakeUserRepository
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageNicknameError
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_error_network
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_invalid
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_save_failed
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyPageProfileEditViewModelTest {
    private val repository = FakeUserRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = MyPageProfileEditViewModel(repository)

    private fun MyPageProfileEditViewModel.write(
        nickname: String,
    ) = uiState.value.nickname.setTextAndPlaceCursorAtEnd(nickname)

    @Test
    fun `내 닉네임을 불러와 채워서 연다`() {
        val state = createViewModel().uiState.value

        assertTrue(state.isLoaded)
        assertEquals("성실한 수달", state.nickname.text.toString())
        assertEquals("성실한 수달", state.savedNickname)
        assertNull(state.profileImage)
    }

    @Test
    fun `내 닉네임을 불러오지 못하면 안내하고 닫는다`() = runTest {
        repository.profile = Result.failure(ProovException.NetworkUnavailable())

        val viewModel = createViewModel()

        assertEquals(
            MyPageProfileEditSideEffect.CloseWithToast(Res.string.mypage_error_network),
            viewModel.sideEffect.first(),
        )
        assertFalse(viewModel.uiState.value.isLoaded)
    }

    @Test
    fun `고른 사진을 프로필 사진으로 바꾸고 기본 이미지를 고르면 지운다`() {
        val viewModel = createViewModel()

        viewModel.changeImage("content://media/1")
        assertEquals("content://media/1", viewModel.uiState.value.profileImage)

        viewModel.clearImage()
        assertNull(viewModel.uiState.value.profileImage)
    }

    @Test
    fun `닉네임이 그대로면 요청 없이 저장을 마친다`() = runTest {
        val viewModel = createViewModel()
        viewModel.changeImage("content://media/1")

        viewModel.saveProfile()

        assertEquals(MyPageProfileEditSideEffect.ProfileSaved, viewModel.sideEffect.first())
        assertTrue(repository.updatedNicknames.isEmpty())
    }

    @Test
    fun `바꾼 닉네임은 공백을 정리해 서버에 보내고 저장을 마친다`() = runTest {
        val viewModel = createViewModel()
        viewModel.write("  새로운   닉네임 ")

        viewModel.saveProfile()

        assertEquals(listOf("새로운 닉네임"), repository.updatedNicknames)
        assertEquals(MyPageProfileEditSideEffect.ProfileSaved, viewModel.sideEffect.first())
    }

    @Test
    fun `다른 회원이 쓰는 닉네임이면 중복 오류를 띄우고 입력이 바뀌면 지운다`() {
        repository.updated = Result.failure(UserException.NicknameTaken())
        val viewModel = createViewModel()
        viewModel.write("달리는 판다")

        viewModel.saveProfile()
        assertEquals(MyPageNicknameError.DUPLICATED, viewModel.uiState.value.nicknameError)

        viewModel.write("달리는 판다2")
        assertNull(viewModel.uiState.value.nicknameError)
    }

    @Test
    fun `저장 실패는 입력을 두고 이유에 맞게 안내한다`() = runTest {
        val cases = listOf(
            UserException.InvalidNickname() to
                MyPageProfileEditSideEffect.ShowToast(Res.string.mypage_profile_edit_nickname_invalid),
            ProovException.NetworkUnavailable() to
                MyPageProfileEditSideEffect.ShowToast(Res.string.mypage_error_network),
            IllegalStateException() to MyPageProfileEditSideEffect.ShowToast(
                Res.string.mypage_profile_edit_save_failed
            ),
        )
        cases.forEach { (error, expected) ->
            repository.updated = Result.failure(error)
            val viewModel = createViewModel()
            viewModel.write("새로운 닉네임")

            viewModel.saveProfile()

            assertEquals(expected, viewModel.sideEffect.first())
            assertEquals("새로운 닉네임", viewModel.uiState.value.nickname.text.toString())
        }
    }

    @Test
    fun `저장 중에는 다시 보내지 않는다`() {
        repository.updateGate = CompletableDeferred()
        val viewModel = createViewModel()
        viewModel.write("새로운 닉네임")

        viewModel.saveProfile()
        viewModel.saveProfile()

        assertEquals(1, repository.updatedNicknames.size)
    }

    @Test
    fun `내 닉네임을 받기 전에는 빈 입력을 오류로 보지 않고 먼저 쓴 입력은 지킨다`() {
        val gate = CompletableDeferred<Unit>()
        val delayed = object : UserRepository by repository {
            override suspend fun getMyProfile() = gate.await().let { repository.getMyProfile() }
        }
        val viewModel = MyPageProfileEditViewModel(delayed)
        assertNull(viewModel.uiState.value.nicknameError)

        viewModel.write("먼저 쓴 닉네임")
        gate.complete(Unit)

        assertEquals("먼저 쓴 닉네임", viewModel.uiState.value.nickname.text.toString())
        assertEquals("성실한 수달", viewModel.uiState.value.savedNickname)
        assertTrue(viewModel.uiState.value.isLoaded)
    }

    @Test
    fun `닉네임이 비어 있으면 저장하지 않는다`() {
        val viewModel = createViewModel()
        viewModel.write("   ")

        viewModel.saveProfile()

        assertEquals(MyPageNicknameError.TOO_SHORT, viewModel.uiState.value.nicknameError)
        assertTrue(repository.updatedNicknames.isEmpty())
    }

    @Test
    fun `저장 중으로 두고 성공하면 화면을 떠날 때까지 유지하며 실패하면 해제한다`() {
        repository.updateGate = CompletableDeferred()
        val viewModel = createViewModel()
        viewModel.write("새로운 닉네임")

        viewModel.saveProfile()
        assertTrue(viewModel.uiState.value.isSaving)
        repository.updateGate?.complete(Unit)
        assertTrue(viewModel.uiState.value.isSaving)

        repository.updateGate = null
        repository.updated = Result.failure(IllegalStateException())
        val failed = createViewModel()
        failed.write("새로운 닉네임")
        failed.saveProfile()
        assertFalse(failed.uiState.value.isSaving)
    }
}
