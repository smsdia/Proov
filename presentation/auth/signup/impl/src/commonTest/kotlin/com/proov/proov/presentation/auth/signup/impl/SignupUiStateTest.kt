package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.foundation.text.input.TextFieldState
import kotlin.test.Test
import kotlin.test.assertEquals

class SignupUiStateTest {
    @Test
    fun `길이와 중복에 따라 오류 유형이 결정된다`() {
        fun error(
            text: String,
            duplicated: String? = null,
        ) = SignupUiState(name = TextFieldState(text), duplicatedName = duplicated).nameError

        assertEquals(SignupNameError.TOO_SHORT, error("   "))
        assertEquals(null, error("루부"))
        assertEquals(null, error("a".repeat(15)))
        assertEquals(SignupNameError.TOO_LONG, error("a".repeat(16)))
        assertEquals(SignupNameError.DUPLICATED, error(" 루부 ", duplicated = "루부"))
        assertEquals(null, error("루부2", duplicated = "루부"))
    }
}
