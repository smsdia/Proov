package com.proov.proov.core.designsystem.component.textfield

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** 입력 칸 아래 오류 문구와 글자 수 줄(8dp 간격 + 한 줄)을 덮는 기본 여백. */
val ProovFieldBottomMargin: Dp = 32.dp

/**
 * [content] 안 스크롤 컨테이너가 포커스된 입력 칸을 보여 줄 때, 칸 아래 [bottomMargin]까지 함께 보이게 하는 래퍼.
 * 하단 고정 버튼이 있는 입력 화면에서 스크롤 컨테이너를 이걸로 감싼다.
 *
 * 키보드가 올라와 스크롤 영역이 줄면 스크롤 컨테이너는 포커스된 칸이 가려지는 순간부터 매 프레임 따라 스크롤한다.
 * 그 "가려짐" 판단에 여백을 더하므로, 오류 문구도 키보드와 같은 프레임에 함께 올라가 버튼에 가리지 않는다.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProovFieldScrollMargin(
    bottomMargin: Dp = ProovFieldBottomMargin,
    content: @Composable () -> Unit,
) {
    val bottomMarginPx = with(LocalDensity.current) { bottomMargin.toPx() }
    val spec = remember(bottomMarginPx) { BottomMarginBringIntoViewSpec(bottomMarginPx) }
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}

/** 기본 계산과 같지만 칸의 끝을 [bottomMarginPx]만큼 늘려서 본다. */
private class BottomMarginBringIntoViewSpec(private val bottomMarginPx: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float {
        val trailingEdge = offset + size + bottomMarginPx
        return when {
            offset >= 0 && trailingEdge <= containerSize -> 0f
            offset < 0 && trailingEdge > containerSize -> 0f
            abs(offset) < abs(trailingEdge - containerSize) -> offset
            else -> trailingEdge - containerSize
        }
    }
}
