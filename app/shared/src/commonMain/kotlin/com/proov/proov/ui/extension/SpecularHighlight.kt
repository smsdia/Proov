package com.proov.proov.ui.extension

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.toIntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

private const val SEGMENT_LENGTH_PX = 4f
private const val OPPOSITE_RIM_RATIO = 0.5f

/**
 * 알약(스타디움) 둘레를 따라 림 조명을 그리는 Specular Highlight.
 * 둘레 각 지점의 바깥쪽 법선과 고정된 빛 방향의 내적으로 세기를 정하고, 빛의 반대편 가장자리에는 [OPPOSITE_RIM_RATIO]만큼 약하게 남긴다.
 *
 * @param angleDegrees 빛이 오는 방향. 0도는 오른쪽, 음수는 위쪽이다. 기본값 -60도는 kube.io 글의 기본값이다.
 * @param sharpness 값이 클수록 빛이 한 곳에 모인다.
 */
internal fun Modifier.specularHighlight(
    color: Color,
    angleDegrees: Float,
    opacity: Float,
    sharpness: Float,
    strokeWidthPx: Float,
): Modifier = drawWithCache {
    val lightAngle = angleDegrees * PI.toFloat() / 180f
    val light = Offset(cos(lightAngle), sin(lightAngle))
    val inset = strokeWidthPx / 2f
    val radius = size.height / 2f - inset
    val straight = size.width - size.height
    val perimeter = 2f * straight + 2f * PI.toFloat() * radius
    val count = max(1, (perimeter / SEGMENT_LENGTH_PX).toInt())

    // 둘레를 위쪽 직선, 오른쪽 호, 아래쪽 직선, 왼쪽 호 순서로 따라가며 (위치, 법선)을 구한다
    fun pointAt(
        distance: Float,
    ): Pair<Offset, Offset> {
        val arc = PI.toFloat() * radius
        var d = distance
        return when {
            d < straight -> Offset(radius + inset + d, inset) to Offset(0f, -1f)
            d - straight < arc -> {
                d -= straight
                val t = -PI.toFloat() / 2f + d / radius
                Offset(size.width - radius - inset + radius * cos(t), size.height / 2f + radius * sin(t)) to
                    Offset(cos(t), sin(t))
            }
            d - straight - arc < straight -> {
                d -= straight + arc
                Offset(size.width - radius - inset - d, size.height - inset) to Offset(0f, 1f)
            }
            else -> {
                d -= 2f * straight + arc
                val t = PI.toFloat() / 2f + d / radius
                Offset(radius + inset + radius * cos(t), size.height / 2f + radius * sin(t)) to
                    Offset(cos(t), sin(t))
            }
        }
    }

    // 선분 수백 개를 레이어에 한 번만 기록하고, 매 프레임에는 레이어 하나만 그린다
    val layer = obtainGraphicsLayer()
    layer.record(density = this, layoutDirection = layoutDirection, size = size.toIntSize()) {
        repeat(count) { i ->
            val (start, normal) = pointAt(perimeter * i / count)
            val (end, _) = pointAt(perimeter * (i + 1) / count)
            val facing = normal.x * light.x + normal.y * light.y
            val strength = max(facing, 0f).pow(sharpness) + OPPOSITE_RIM_RATIO * max(-facing, 0f).pow(sharpness)
            val alpha = (strength * opacity).coerceIn(0f, 1f)
            if (alpha > 0f) drawLine(color.copy(alpha = alpha), start, end, strokeWidthPx)
        }
    }

    onDrawWithContent {
        drawContent()
        drawLayer(layer)
    }
}
