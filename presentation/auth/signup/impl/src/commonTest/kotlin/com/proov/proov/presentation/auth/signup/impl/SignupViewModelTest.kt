package com.proov.proov.presentation.auth.signup.impl

import kotlin.test.Test
import kotlin.test.assertEquals

class SignupViewModelTest {
    @Test
    fun `선택한 이미지가 프로필 이미지로 반영된다`() {
        val viewModel = SignupViewModel()

        viewModel.changeImage("content://media/1")

        assertEquals("content://media/1", viewModel.uiState.value.imageUrl)
    }

    @Test
    fun `기본 이미지를 고르면 사진을 지운다`() {
        val viewModel = SignupViewModel()
        viewModel.changeImage("content://media/1")

        viewModel.clearImage()

        assertEquals("", viewModel.uiState.value.imageUrl)
    }
}
