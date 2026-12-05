package com.proov.proov.presentation.notification.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun NotificationRoute() {
    NotificationScreen()
}

@Composable
private fun NotificationScreen() {
}

@Composable
@Preview
private fun NotificationScreenPreview() {
    ProovTheme {
        NotificationScreen()
    }
}
