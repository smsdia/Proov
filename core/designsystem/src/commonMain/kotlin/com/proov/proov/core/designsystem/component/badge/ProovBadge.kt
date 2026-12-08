package com.proov.proov.core.designsystem.component.badge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.proov.proov.core.designsystem.component.text.ProovOutlinedText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 각도가 고정된 평행사변형 배경의 배지. 너비는 텍스트에 맞춰 늘어난다.
 *
 * @param badgeText 배지에 표시할 문자열
 * @param textStyle 배지 텍스트 스타일
 * @param contentColor 배지 텍스트 색
 * @param containerColor 배지 배경 색
 * @param outlineColor 배지 텍스트 외곽선 색
 * @param containerHeight 배경 도형의 높이. 지정하지 않으면 텍스트 줄 높이에 맞추고, 지정하면 배경만 이 높이로 세로 중앙에 그린다
 */
@Composable
fun ProovBadge(
    badgeText: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = Proov.typography.point.p32,
    contentColor: Color = Proov.colors.neutral.n900,
    containerColor: Color = Proov.colors.primary.green400,
    outlineColor: Color = Proov.colors.neutral.n900,
    containerHeight: Dp = Dp.Unspecified,
) {
    Box(
        modifier = modifier
            .drawBehind {
                val height = if (containerHeight.isSpecified) containerHeight.toPx() else size.height
                val outline = ParallelogramShape.createOutline(
                    size = Size(size.width, height),
                    layoutDirection = layoutDirection,
                    density = this,
                )
                translate(top = (size.height - height) / 2) {
                    drawOutline(outline = outline, color = containerColor)
                }
            }
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        ProovOutlinedText(
            text = badgeText,
            style = textStyle,
            color = contentColor,
            outlineColor = outlineColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun ProovBadgePreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProovBadge(badgeText = "999개")
            ProovBadge(
                badgeText = "999개",
                contentColor = Proov.colors.primary.green400,
            )
        }
    }
}
