package com.proov.proov.presentation.mypage.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
internal fun MyPageRoute() {
    MyPageScreen()
}

@Composable
private fun MyPageScreen() {
}

@Composable
@Preview
private fun MyPageScreenPreview() {
    ProovTheme {
        MyPageScreen()
    }
}
