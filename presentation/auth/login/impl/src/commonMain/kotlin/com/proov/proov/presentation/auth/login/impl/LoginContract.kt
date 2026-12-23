@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.auth.login.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * @property isLoggingIn 로그인 요청 중이면 `true`. 이때 버튼을 다시 눌러도 무시한다.
 */
@Immutable
internal data class LoginUiState(
    val providers: ImmutableList<SocialLoginProvider> = persistentListOf(),
    val isLoggingIn: Boolean = false,
)

internal sealed interface LoginSideEffect {
    data object NavigateToHome : LoginSideEffect

    data object NavigateToSignup : LoginSideEffect

    data class ShowToast(val message: StringResource) : LoginSideEffect
}
