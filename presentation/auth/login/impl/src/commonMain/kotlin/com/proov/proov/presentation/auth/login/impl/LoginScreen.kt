package com.proov.proov.presentation.auth.login.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun LoginRoute() {
    LoginScreen()
}

@Composable
private fun LoginScreen() {
}

@Composable
@Preview
private fun LoginScreenPreview() {
    ProovTheme {
        LoginScreen()
    }
}
