package com.proov.proov.core.designsystem.component.badge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
 */
@Composable
fun ProovBadge(
    badgeText: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = Proov.typography.point.p32,
    contentColor: Color = Proov.colors.neutral.n900,
    containerColor: Color = Proov.colors.primary.green400,
    outlineColor: Color = Proov.colors.neutral.n900,
) {
    Box(
        modifier = modifier
            .background(
                color = containerColor,
                shape = ParallelogramShape,
            )
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        ProovOutlinedText(
            text = badgeText,
            style = textStyle,
            color = contentColor,
            outlineColor = outlineColor,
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
