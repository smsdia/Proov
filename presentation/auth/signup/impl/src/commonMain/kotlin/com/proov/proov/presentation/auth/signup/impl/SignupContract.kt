package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.core.common.util.validateNameLength
import com.proov.proov.presentation.auth.signup.impl.model.SignupProfileImageSource

/** 닉네임 입력 오류 유형. */
internal enum class SignupNicknameError {
    TOO_SHORT,
    TOO_LONG,
    DUPLICATED,
}

/**
 * @property imageUrl 프로필 사진. 기본 마스코트를 쓰면 빈 문자열이다.
 * @property duplicatedNickname 서버에서 중복으로 판정된 닉네임. 입력값이 달라지면 오류가 자동으로 해제된다.
 */
@Stable
internal data class SignupUiState(
    val nickname: TextFieldState = TextFieldState(),
    val imageUrl: String = "",
    val duplicatedNickname: String? = null,
) {
    val normalizedNickname: String
        get() = normalizeName(nickname.text)

    val nicknameError: SignupNicknameError?
        get() = when (validateNameLength(normalizedNickname)) {
            NameLengthError.TOO_SHORT -> SignupNicknameError.TOO_SHORT
            NameLengthError.TOO_LONG -> SignupNicknameError.TOO_LONG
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
