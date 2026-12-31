package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.auth.model.AuthException
import com.proov.proov.domain.auth.repository.AuthRepository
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
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.signup_error_already_signed_up
import proov.presentation.auth.signup.impl.generated.resources.signup_error_expired
import proov.presentation.auth.signup.impl.generated.resources.signup_error_failed
import proov.presentation.auth.signup.impl.generated.resources.signup_error_invalid_nickname
import proov.presentation.auth.signup.impl.generated.resources.signup_error_network
import proov.presentation.auth.signup.impl.generated.resources.signup_error_withdrawal

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SignupViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(SignupUiState())
    internal val uiState: StateFlow<SignupUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<SignupSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<SignupSideEffect> = sideEffectChannel.receiveAsFlow()

    init {
        // 추천은 예약이 아니므로 실패해도 빈칸에서 직접 입력하면 된다
        viewModelScope.launch {
            authRepository.suggestNickname().onSuccess { suggestion ->
                val nickname = uiStateFlow.value.nickname
                if (nickname.text.isEmpty()) nickname.setTextAndPlaceCursorAtEnd(suggestion)
            }
        }
    }

    internal fun changeImage(
        imageUrl: String,
    ) {
        uiStateFlow.update { it.copy(imageUrl = imageUrl) }
    }

    /** 고른 사진을 지워 기본 마스코트로 되돌린다. */
    internal fun clearImage() {
        uiStateFlow.update { it.copy(imageUrl = "") }
    }

    /** 닉네임으로 가입한다. 프로필 사진은 업로드 API가 배포되기 전까지 보내지 않는다. */
    internal fun submit() {
        val state = uiStateFlow.value
        if (state.isSubmitting || state.nicknameError != null) return
        val nickname = state.normalizedNickname
        uiStateFlow.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            // TODO: S3 사진 업로드 API가 배포되면 imageUrl을 올려 프로필 사진으로 등록
            authRepository.signUp(nickname)
                // 성공하면 백스택을 비우고 떠나므로 가입 중으로 둔 채 이동한다
                .onSuccess { sideEffectChannel.send(SignupSideEffect.NavigateToCrewCreate) }
                .onFailure {
                    uiStateFlow.update { state -> state.copy(isSubmitting = false) }
                    handleFailure(it, nickname)
                }
        }
    }

    private suspend fun handleFailure(
        error: Throwable,
        nickname: String,
    ) {
        when (error) {
            is AuthException.NicknameTaken -> uiStateFlow.update { it.copy(duplicatedNickname = nickname) }
            is AuthException.InvalidNickname -> showToast(Res.string.signup_error_invalid_nickname)
            is AuthException.LoginAttemptExpired -> leaveToLogin(Res.string.signup_error_expired)
            is AuthException.AlreadySignedUp -> leaveToLogin(Res.string.signup_error_already_signed_up)
            is AuthException.WithdrawalInProgress -> leaveToLogin(Res.string.signup_error_withdrawal)
            is ProovException.NetworkUnavailable -> showToast(Res.string.signup_error_network)
            else -> showToast(Res.string.signup_error_failed)
        }
    }

    private suspend fun showToast(
        message: StringResource,
    ) = sideEffectChannel.send(SignupSideEffect.ShowToast(message))

    private suspend fun leaveToLogin(
        message: StringResource,
    ) {
        showToast(message)
        sideEffectChannel.send(SignupSideEffect.NavigateToLogin)
    }

    // 뒤로 가기, 시스템 뒤로 가기, 가입 완료 어느 경우든 화면을 떠나면 보관한 로그인 자격 정보를 버린다
    override fun onCleared() {
        authRepository.cancelSignUp()
    }
}
