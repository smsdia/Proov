package com.proov.proov.presentation.splash.impl

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `유효한 세션이 있으면 홈으로 간다`() {
        val viewModel = SplashViewModel(FakeAuthRepository(hasValidSession = true))

        assertEquals(SplashDestination.HOME, viewModel.destination.value)
    }

    @Test
    fun `세션이 없거나 만료됐으면 로그인으로 간다`() {
        val viewModel = SplashViewModel(FakeAuthRepository(hasValidSession = false))

        assertEquals(SplashDestination.LOGIN, viewModel.destination.value)
    }
}
