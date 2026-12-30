package com.proov.proov.core.designsystem.component.shimmer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

private const val SHIMMER_DURATION_MILLIS = 1200

/**
 * 스켈레톤 로딩용 반짝임 배경. 적용한 요소의 영역 전체를 칠하므로 `clip(shape)` 뒤에 붙여 모양을 정한다.
 * [enabled]가 false이면 아무것도 그리지 않는다. 어두운 배경 위에서는 [baseColor]와 [highlightColor]를 배경에 맞춰 넘긴다.
 */
@Composable
fun Modifier.proovShimmer(
    enabled: Boolean = true,
    baseColor: Color = Proov.colors.neutral.n200,
    highlightColor: Color = Proov.colors.neutral.n100,
): Modifier {
    if (!enabled) return this

    val progress by rememberInfiniteTransition(label = "proovShimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "proovShimmerProgress",
    )

    // 진행도는 그리기 단계에서만 읽어 매 프레임 리컴포지션을 피한다
    return this.drawBehind {
        val bandWidth = size.width
        val startX = -bandWidth + progress * bandWidth * 2
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(baseColor, highlightColor, baseColor),
                start = Offset(startX, 0f),
                end = Offset(startX + bandWidth, 0f),
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovShimmerPreview() {
    ProovTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .proovShimmer(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .proovShimmer(),
            )
        }
    }
}
