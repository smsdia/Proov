package com.proov.proov.presentation.auth.login.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.auth.model.AuthException
import com.proov.proov.domain.auth.model.LoginResult
import com.proov.proov.domain.auth.model.SocialProvider
import com.proov.proov.domain.auth.repository.AuthRepository
import com.proov.proov.domain.auth.social.SocialLoginException
import com.proov.proov.presentation.auth.login.impl.model.LoginProviderSupport
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import proov.presentation.auth.login.impl.generated.resources.Res
import proov.presentation.auth.login.impl.generated.resources.login_error_failed
import proov.presentation.auth.login.impl.generated.resources.login_error_network
import proov.presentation.auth.login.impl.generated.resources.login_error_withdrawal

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class LoginViewModel(providerSupport: LoginProviderSupport, private val authRepository: AuthRepository) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(LoginUiState(providers = providerSupport.providers))
    internal val uiState: StateFlow<LoginUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<LoginSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<LoginSideEffect> = sideEffectChannel.receiveAsFlow()

    /**
     * 소셜 SDK 로그인부터 서버 로그인까지 진행한다. 기존 회원은 홈, 신규 계정은 회원가입으로 보낸다.
     * 홈으로 갈 때는 화면이 사라질 때까지 로그인 중으로 두고, 회원가입에서 돌아올 수 있는 경우와 실패하면 끈다.
     */
    internal fun login(
        provider: SocialLoginProvider,
    ) {
        if (uiStateFlow.value.isLoggingIn) return
        uiStateFlow.update { it.copy(isLoggingIn = true) }

        viewModelScope.launch {
            authRepository.login(provider.toDomain())
                .onSuccess { result ->
                    when (result) {
                        LoginResult.LoggedIn -> sideEffectChannel.send(LoginSideEffect.NavigateToHome)
                        LoginResult.NeedsSignUp -> {
                            uiStateFlow.update { it.copy(isLoggingIn = false) }
                            sideEffectChannel.send(LoginSideEffect.NavigateToSignup)
                        }
                    }
                }
                .onFailure { error ->
                    uiStateFlow.update { it.copy(isLoggingIn = false) }
                    error.toMessage()?.let { sideEffectChannel.send(LoginSideEffect.ShowToast(it)) }
                }
        }
    }
}

private fun SocialLoginProvider.toDomain(): SocialProvider = when (this) {
    SocialLoginProvider.KAKAO -> SocialProvider.KAKAO
    SocialLoginProvider.GOOGLE -> SocialProvider.GOOGLE
    SocialLoginProvider.APPLE -> SocialProvider.APPLE
}

// 사용자가 소셜 로그인 창을 닫은 경우는 알리지 않는다
private fun Throwable.toMessage(): StringResource? = when (this) {
    is SocialLoginException.Cancelled -> null
    is ProovException.NetworkUnavailable -> Res.string.login_error_network
    is AuthException.WithdrawalInProgress -> Res.string.login_error_withdrawal
    else -> Res.string.login_error_failed
}
