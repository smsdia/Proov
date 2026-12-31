package com.proov.proov.core.designsystem.component.loading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.coroutines.delay

// 짧은 요청에서 로딩이 번쩍이지 않게 하는 지연
private const val OVERLAY_DIM_DELAY_MILLIS = 300L

// 지름 대비 선 굵기 비율 (48dp → 4dp, 24dp → 2dp)
private const val STROKE_RATIO = 12

/**
 * 받는 중임을 알리는 `green400` 원형 로딩 표시. 놓을 자리는 부르는 쪽이 정한다.
 *
 * @param size 지름. 기본 48dp이고, 목록 끝처럼 작은 자리에는 24dp를 넘긴다. 선 굵기는 지름의 1/12이다.
 */
@Composable
fun ProovLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        color = Proov.colors.primary.green400,
        strokeWidth = size / STROKE_RATIO,
    )
}

/**
 * 사용자가 보낸 요청이 끝나기를 기다리는 동안 화면을 덮는 오버레이. 화면 맨 위에 겹쳐 두고 요청 중인지를 [visible]로 넘긴다.
 * [visible]이 켜지면 바로 아래 화면의 터치를 막고 입력 포커스와 키보드를 내리며,
 * 300ms 넘게 이어질 때부터 `dim`과 가운데 [ProovLoadingIndicator]를 그린다. 꺼지면 바로 사라진다.
 */
@Composable
fun ProovLoadingOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var isDimmed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        focusManager.clearFocus()
        keyboardController?.hide()
        delay(OVERLAY_DIM_DELAY_MILLIS)
        isDimmed = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (isDimmed) Modifier.background(Proov.colors.fills.dim) else Modifier)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (isDimmed) ProovLoadingIndicator()
    }
}

@Preview
@Composable
private fun ProovLoadingIndicatorPreview() {
    ProovTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProovLoadingIndicator()
            ProovLoadingIndicator(size = 24.dp)
        }
    }
}
