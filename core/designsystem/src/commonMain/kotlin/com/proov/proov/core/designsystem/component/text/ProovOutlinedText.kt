package com.proov.proov.core.designsystem.component.text

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 글자 외곽선이 있는 텍스트. 외곽선은 글자 경계의 중앙에 그려지며 채움 색 위에 겹친다.
 *
 * @param text 표시할 문자열
 * @param style 글자 크기와 굵기를 정하는 텍스트 스타일
 * @param color 글자 채움 색
 * @param outlineColor 외곽선 색
 * @param outlineWidth 외곽선 두께
 */
@Composable
fun ProovOutlinedText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    outlineWidth: Dp = 0.5.dp,
    outlineColor: Color = Proov.colors.neutral.n900,
) {
    val outlineWidthPx = with(LocalDensity.current) { outlineWidth.toPx() }

    Box(modifier = modifier) {
        Text(
            text = text,
            style = style,
            color = color,
        )
        Text(
            text = text,
            style = style.copy(drawStyle = Stroke(width = outlineWidthPx)),
            color = outlineColor,
        )
    }
}

@Preview
@Composable
private fun ProovOutlinedTextPreview() {
    ProovTheme {
        ProovOutlinedText(
            text = "999개",
            style = Proov.typography.point.p32,
            color = Proov.colors.primary.green400,
            outlineColor = Proov.colors.neutral.n900,
        )
    }
}
