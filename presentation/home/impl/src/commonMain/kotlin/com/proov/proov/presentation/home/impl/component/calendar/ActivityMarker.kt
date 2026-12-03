package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ParallelogramShape
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.calendar.ActivityLevel

private val MarkerSize = 6.dp
private val FutureBorderWidth = 0.5.dp
private val FutureDashLength = 1.dp
private val FutureDashGap = 1.dp

@Composable
internal fun ActivityMarker(
    level: ActivityLevel,
    modifier: Modifier = Modifier,
) {
    when (level) {
        ActivityLevel.FUTURE -> FutureActivityMarker(modifier)
        else -> Spacer(
            modifier = modifier
                .size(MarkerSize)
                .background(color = level.containerColor(), shape = ParallelogramShape),
        )
    }
}

@Composable
private fun FutureActivityMarker(
    modifier: Modifier = Modifier,
) {
    val borderColor = Proov.colors.neutral.n500

    Spacer(
        modifier = modifier
            .size(MarkerSize)
            .drawBehind {
                val outline = ParallelogramShape.createOutline(size, layoutDirection, this)
                drawOutline(
                    outline = outline,
                    color = borderColor,
                    style = Stroke(
                        width = FutureBorderWidth.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(
                                FutureDashLength.toPx(),
                                FutureDashGap.toPx(),
                            ),
                        ),
                    ),
                )
            },
    )
}

@Preview(showBackground = true)
@Composable
private fun ActivityMarkerPreview() {
    ProovTheme {
        Column {
            Row {
                ActivityLevel.entries.forEach { ActivityMarker(level = it) }
            }
        }
    }
}
