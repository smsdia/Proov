package com.proov.proov.core.designsystem.component.textfield

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

private const val SELECTION_BACKGROUND_ALPHA = 0.4f

/**
 * [content] 안 입력 칸의 선택 핸들(물방울)과 선택 영역을 커서 색 [color]에 맞추는 래퍼.
 * `cursorBrush`로는 핸들 색이 바뀌지 않으므로 `BasicTextField`를 직접 쓰는 곳도 이걸로 감싼다. 선택 영역은 글자가 보이도록 옅게 칠한다.
 */
@Composable
fun ProovTextSelection(
    color: Color,
    content: @Composable () -> Unit,
) {
    val colors = remember(color) {
        TextSelectionColors(handleColor = color, backgroundColor = color.copy(alpha = SELECTION_BACKGROUND_ALPHA))
    }
    CompositionLocalProvider(LocalTextSelectionColors provides colors, content = content)
}
