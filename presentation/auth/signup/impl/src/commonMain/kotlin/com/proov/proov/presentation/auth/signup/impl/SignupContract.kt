package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthRule
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.presentation.auth.signup.impl.model.SignupProfileImageSource
import org.jetbrains.compose.resources.StringResource

/** 닉네임 입력 오류 유형. */
internal enum class SignupNicknameError {
    TOO_SHORT,
    TOO_LONG,
    DUPLICATED,
}

/**
 * @property imageUrl 프로필 사진. 기본 마스코트를 쓰면 빈 문자열이다.
 * @property duplicatedNickname 서버에서 중복으로 판정된 닉네임. 입력값이 달라지면 오류가 자동으로 해제된다.
 * @property isSubmitting 가입 요청 중이면 `true`. 이때 다음 버튼을 다시 눌러도 무시한다.
 */
@Stable
internal data class SignupUiState(
    val nickname: TextFieldState = TextFieldState(),
    val imageUrl: String = "",
    val duplicatedNickname: String? = null,
    val isSubmitting: Boolean = false,
) {
    val normalizedNickname: String
        get() = normalizeName(nickname.text)

    val nicknameError: SignupNicknameError?
        get() = when (NameLengthRule.validate(normalizedNickname)) {
            TextLengthError.TOO_SHORT -> SignupNicknameError.TOO_SHORT
            TextLengthError.TOO_LONG -> SignupNicknameError.TOO_LONG
            null -> if (normalizedNickname == duplicatedNickname) SignupNicknameError.DUPLICATED else null
        }
}

/** 프로필 설정 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface SignupAction {
    data object BackClick : SignupAction

    data object NextClick : SignupAction

    /** 사진 변경 바텀시트에서 [source]를 골랐을 때. */
    data class ImageSourceSelect(val source: SignupProfileImageSource) : SignupAction

    data object PermissionDialogDismiss : SignupAction

    data object PermissionSettingsClick : SignupAction
}

internal sealed interface SignupSideEffect {
    /** 가입 완료. 홈을 시작점으로 두고 첫 모임 만들기를 연다. */
    data object NavigateToCrewCreate : SignupSideEffect

    /** 로그인 자격 정보가 만료됐거나 이미 가입된 계정이라 로그인부터 다시 해야 한다. */
    data object NavigateToLogin : SignupSideEffect

    data class ShowToast(val message: StringResource) : SignupSideEffect
}
