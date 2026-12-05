package com.proov.proov.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

// 안내 토스트가 떠 있는 시간과 같다
private const val CONFIRM_WINDOW_MILLIS = 2000L

@Composable
internal actual fun ExitConfirmBackHandler(
    enabled: Boolean,
    onShowMessage: () -> Unit,
) {
    var isConfirming by remember { mutableStateOf(false) }

    // 안내 후 시간이 지나면 다시 첫 번째 뒤로 가기로 돌아간다
    LaunchedEffect(isConfirming) {
        if (isConfirming) {
            delay(CONFIRM_WINDOW_MILLIS.milliseconds)
            isConfirming = false
        }
    }

    // 확인 시간 동안에는 핸들러를 꺼서 두 번째 뒤로 가기를 시스템 기본 동작(앱 종료)에 넘긴다
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = enabled && !isConfirming,
        onBackCompleted = {
            isConfirming = true
            onShowMessage()
        },
    )
}
