package com.proov.proov.ui

import androidx.compose.runtime.Composable

@Composable
internal actual fun ExitConfirmBackHandler(
    enabled: Boolean,
    onShowMessage: () -> Unit,
) {
    // iOS에는 뒤로 가기로 앱을 종료하는 동작이 없다
}
