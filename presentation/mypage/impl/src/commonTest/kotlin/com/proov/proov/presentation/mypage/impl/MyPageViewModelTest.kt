package com.proov.proov.presentation.mypage.impl

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MyPageViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `로그아웃하면 토큰을 지우고 로그인 화면 이동을 알린다`() = runTest {
        val authRepository = FakeAuthRepository()
        val viewModel = MyPageViewModel(authRepository)

        viewModel.logout()

        assertTrue(authRepository.loggedOut)
        assertEquals(MyPageSideEffect.LoggedOut, viewModel.sideEffect.first())
    }
}
