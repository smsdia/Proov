package com.proov.proov.core.designsystem.component.badge

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

private const val SKEW_RATIO = 1f / 16f

/**
 * 좌우 사선의 각도가 고정된 평행사변형 도형. 가로 기울기는 높이의 1/16(약 3.6°)이라 너비만 자유롭게 바꿔 쓴다.
 */
object ParallelogramShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val skew = size.height * SKEW_RATIO
        return Outline.Generic(
            Path().apply {
                moveTo(skew, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width - skew, size.height)
                lineTo(0f, size.height)
                close()
            },
        )
    }
}
