package com.proov.proov.presentation.crew.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun CrewRoute() {
    CrewScreen()
}

@Composable
private fun CrewScreen() {
}

@Composable
@Preview
private fun CrewScreenPreview() {
    ProovTheme {
        CrewScreen()
    }
}
