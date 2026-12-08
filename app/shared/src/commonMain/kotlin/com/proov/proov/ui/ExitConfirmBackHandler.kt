package com.proov.proov.ui

import androidx.compose.runtime.Composable

/**
 * 앱의 첫 화면에서 뒤로 가기를 눌렀을 때 바로 종료하지 않고 한 번 더 누르게 하는 핸들러.
 * 첫 번째 뒤로 가기에서 [onShowMessage]를 호출하고, 일정 시간 안에 한 번 더 누르면 앱이 종료된다.
 * 뒤로 가기 종료가 없는 플랫폼(iOS)에서는 아무 일도 하지 않는다.
 *
 * @param enabled 뒤로 가기가 앱 종료로 이어지는 화면일 때만 true
 */
@Composable
internal expect fun ExitConfirmBackHandler(
    enabled: Boolean,
    onShowMessage: () -> Unit,
)
