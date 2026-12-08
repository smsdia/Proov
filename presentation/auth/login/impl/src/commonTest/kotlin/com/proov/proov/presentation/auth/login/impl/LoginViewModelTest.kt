package com.proov.proov.presentation.auth.login.impl

import com.proov.proov.presentation.auth.login.impl.model.LoginProviderSupport
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private class FakeLoginProviderSupport(override val providers: ImmutableList<SocialLoginProvider>) :
    LoginProviderSupport

class LoginViewModelTest {
    @Test
    fun `플랫폼이 제공하는 로그인 수단만 화면 상태에 담긴다`() {
        val viewModel = LoginViewModel(FakeLoginProviderSupport(persistentListOf(SocialLoginProvider.KAKAO)))

        val providers = viewModel.uiState.value.providers

        assertEquals(listOf(SocialLoginProvider.KAKAO), providers)
        assertFalse(SocialLoginProvider.APPLE in providers)
    }

    @Test
    fun `로그인 수단은 플랫폼이 정한 순서를 유지한다`() {
        val viewModel = LoginViewModel(
            FakeLoginProviderSupport(persistentListOf(SocialLoginProvider.KAKAO, SocialLoginProvider.APPLE)),
        )

        assertEquals(
            listOf(SocialLoginProvider.KAKAO, SocialLoginProvider.APPLE),
            viewModel.uiState.value.providers,
        )
    }
}
