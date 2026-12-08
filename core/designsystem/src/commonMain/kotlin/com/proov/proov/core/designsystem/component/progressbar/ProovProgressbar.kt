package com.proov.proov.core.designsystem.component.progressbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

@Composable
fun ProovProgressbar(
    progress: Float,
    fillColor: Color = Proov.colors.neutral.n900,
    trackColor: Color = Proov.colors.neutral.n200,
    modifier: Modifier = Modifier,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .drawBehind {
                drawRect(
                    color = trackColor
                )

                if (clampedProgress > 0f) {
                    drawRect(
                        color = fillColor,
                        size = size.copy(width = size.width * clampedProgress),
                    )
                }
            }
    )
}

@Preview
@Composable
private fun ProovProgressbarPreview() {
    ProovTheme {
        ProovProgressbar(
            progress = 0.5f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
