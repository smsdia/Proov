package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageNicknameError
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MyPageProfileEditViewModelTest {
    @Test
    fun `지금 닉네임과 사진을 채워서 연다`() {
        val state = MyPageProfileEditViewModel().uiState.value
        val user = MyPageUserUiModel.fake()

        assertEquals(user.nickname, state.nickname.text.toString())
        assertEquals(user.nickname, state.savedNickname)
        assertEquals(user.profileImageUrl, state.profileImage)
    }

    @Test
    fun `고른 사진을 프로필 사진으로 바꾸고 기본 이미지를 고르면 지운다`() {
        val viewModel = MyPageProfileEditViewModel()

        viewModel.changeImage("content://media/1")
        assertEquals("content://media/1", viewModel.uiState.value.profileImage)

        viewModel.clearImage()
        assertNull(viewModel.uiState.value.profileImage)
    }

    @Test
    fun `지금 닉네임은 그대로 저장할 수 있다`() = runTest {
        val viewModel = MyPageProfileEditViewModel()

        viewModel.saveProfile()

        assertEquals(MyPageProfileEditSideEffect.ProfileSaved, viewModel.sideEffect.first())
    }

    @Test
    fun `이미 쓰이는 닉네임으로 바꾸면 중복 오류를 띄운다`() {
        val viewModel = MyPageProfileEditViewModel()
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd(MyPageUserUiModel.fakeTakenNicknames().first())

        viewModel.saveProfile()

        assertEquals(MyPageNicknameError.DUPLICATED, viewModel.uiState.value.nicknameError)
    }

    @Test
    fun `쓰이지 않는 닉네임으로 바꾸면 저장한다`() = runTest {
        val viewModel = MyPageProfileEditViewModel()
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd("새로운 닉네임")

        viewModel.saveProfile()

        assertEquals(MyPageProfileEditSideEffect.ProfileSaved, viewModel.sideEffect.first())
    }

    @Test
    fun `닉네임이 비어 있으면 저장하지 않는다`() {
        val viewModel = MyPageProfileEditViewModel()
        viewModel.uiState.value.nickname.setTextAndPlaceCursorAtEnd("   ")

        viewModel.saveProfile()

        assertEquals(MyPageNicknameError.TOO_SHORT, viewModel.uiState.value.nicknameError)
    }
}
