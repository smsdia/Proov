package com.proov.proov.presentation.auth.signup.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun SignupRoute() {
    SignupScreen()
}

@Composable
private fun SignupScreen() {
}

@Composable
@Preview
private fun SignupScreenPreview() {
    ProovTheme {
        SignupScreen()
    }
}
