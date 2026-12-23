package com.proov.proov.ui.platform

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.navigation.MainTab
import com.proov.proov.navigation.NAV_TRANSITION_MILLIS
import com.skydoves.cloudy.LiquidGlassGlow
import com.skydoves.cloudy.Sky
import com.skydoves.cloudy.liquidGlass
import com.skydoves.cloudy.rememberSky
import com.skydoves.cloudy.sky
import kotlinx.collections.immutable.ImmutableList

// NavDisplay 기본 전환(크로스페이드)의 길이와 같다. 전환 스펙을 바꾸면 함께 바꾼다
private const val LENS_REFRACTION = 0.08f
private const val LENS_CURVE = 0.1f
private const val LENS_EDGE = 0.1f
private const val LENS_GLOW_INTENSITY = 0.3f

@Composable
internal fun rememberGlassTabChrome(): TabChrome {
    val sky = rememberSky()
    return remember(sky) { GlassTabChrome(sky) }
}

/** iOS의 [TabChrome]. 유리 질감의 알약형 [ProovBottomBar]와 분리된 `+` 버튼, 굴절 렌즈를 그린다. */
private class GlassTabChrome(private val sky: Sky) : TabChrome {
    private var barBounds by mutableStateOf<Rect?>(null)
    override var plusBounds by mutableStateOf<Rect?>(null)
        private set

    @Composable
    override fun BottomBar(
        tabs: ImmutableList<MainTab>,
        currentTab: MainTab?,
        onTabClick: (MainTab) -> Unit,
        onPlusClick: () -> Unit,
    ) {
        val shownTab = rememberRetainedTab(currentTab)

        AnimatedVisibility(
            visible = currentTab != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            // 바가 사라지면 굴절 렌즈도 함께 끈다
            DisposableEffect(Unit) {
                onDispose {
                    barBounds = null
                    plusBounds = null
                }
            }
            ProovBottomBar(
                tabs = tabs,
                currentTab = shownTab,
                sky = sky,
                onTabClick = onTabClick,
                onPlusClick = onPlusClick,
                onBarBounds = { barBounds = it },
                onPlusBounds = { plusBounds = it },
            )
        }
    }

    @Composable
    override fun Content(
        currentTab: MainTab?,
        contentKey: NavKey,
        barBottomPadding: Dp,
        contentPadding: PaddingValues,
        onPlusClick: () -> Unit,
        content: @Composable (Modifier) -> Unit,
    ) {
        // 화면 전환은 스크롤처럼 자동으로 감지되지 않으므로, 전환 애니메이션이 끝날 때까지 뒤 화면 캡처를 갱신한다
        // 바텀 바가 없는 화면에서는 캡처를 쓰지 않으므로 갱신하지 않는다
        LaunchedEffect(contentKey) {
            if (currentTab != null || barBounds != null) sky.invalidate(NAV_TRANSITION_MILLIS.toLong())
        }

        content(
            // 렌즈 좌표는 화면 전체 기준이므로 여백은 렌즈 뒤에 적용한다
            Modifier
                .fillMaxSize()
                .sky(sky)
                .background(Proov.colors.neutral.n50)
                .glassLens(bounds = barBounds)
                .glassLens(bounds = plusBounds)
                .padding(top = contentPadding.calculateTopPadding())
                .consumeWindowInsets(contentPadding),
        )
    }

    @Composable
    override fun PlusButton(
        onClick: () -> Unit,
        modifier: Modifier,
    ) = PlusButton(sky = sky, onClick = onClick, modifier = modifier)
}

/** 바텀 바 영역 위치에 약한 굴절 렌즈를 적용한다. 영역을 아직 모르거나 크기가 0이면 적용하지 않는다. */
@Composable
private fun Modifier.glassLens(
    bounds: Rect?,
): Modifier {
    // 바가 화면 밖에서 슬라이드되어 들어오는 첫 프레임에는 보이는 영역의 크기가 0이고, cloudy는 0 크기 렌즈를 거부한다
    val visibleBounds = bounds?.takeIf { it.width > 0f && it.height > 0f }
    val lens = visibleBounds ?: Rect(Offset.Zero, Size(1f, 1f))
    return liquidGlass(
        lensCenter = lens.center,
        lensSize = lens.size,
        cornerRadius = lens.height / 2,
        refraction = LENS_REFRACTION,
        curve = LENS_CURVE,
        edge = LENS_EDGE,
        glow = LiquidGlassGlow(intensity = LENS_GLOW_INTENSITY),
        enabled = visibleBounds != null,
    )
}
