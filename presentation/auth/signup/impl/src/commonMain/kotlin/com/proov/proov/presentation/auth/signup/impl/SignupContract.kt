@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.common.util.normalizeName
import com.proov.proov.core.common.util.validateNameLength

/** 닉네임 입력 오류 유형. */
internal enum class SignupNameError {
    TOO_SHORT,
    TOO_LONG,
    DUPLICATED,
}

/**
 * @property duplicatedName 서버에서 중복으로 판정된 닉네임. 입력값이 달라지면 오류가 자동으로 해제된다.
 */
@Stable
internal data class SignupUiState(
    val name: TextFieldState = TextFieldState(),
    val imageUrl: String = "",
    val duplicatedName: String? = null,
) {
    val normalizedName: String
        get() = normalizeName(name.text)

    val nameError: SignupNameError?
        get() = when (validateNameLength(normalizedName)) {
            NameLengthError.TOO_SHORT -> SignupNameError.TOO_SHORT
            NameLengthError.TOO_LONG -> SignupNameError.TOO_LONG
            null -> if (normalizedName == duplicatedName) SignupNameError.DUPLICATED else null
        }
}
