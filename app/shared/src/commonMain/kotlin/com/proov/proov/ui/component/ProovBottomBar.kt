package com.proov.proov.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.navigation.MainTab
import com.proov.proov.ui.extension.specularHighlight
import com.skydoves.cloudy.Sky
import com.skydoves.cloudy.cloudy
import com.skydoves.cloudy.rememberSky
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_plus
import proov.core.designsystem.generated.resources.Res as DesignRes

private val TabVerticalPadding = 2.dp
private val BarHorizontalPadding = 25.dp
private val BarBottomPadding = 25.dp
private val BarGap = 16.dp
private val BarInnerPadding = 2.dp
private val SelectionBleed = 2.dp
private val IconSize = 28.dp
private val BlurRadius = 6.dp
private const val SPECULAR_ANGLE_DEGREES = -60f
private const val SPECULAR_OPACITY = 0.8f
private const val SPECULAR_SHARPNESS = 3f
private val SpecularStrokeWidth = 1.5.dp

/**
 * 화면 하단에 떠 있는 유리 질감의 바텀 바와 `+` 버튼.
 * 뒤 배경은 [sky]에 담긴 화면을 흐리게 비춘다. 두 영역의 위치는 굴절 렌즈를 맞추도록 [onBarBounds], [onPlusBounds]로 전달한다.
 */
@Composable
internal fun ProovBottomBar(
    tabs: ImmutableList<MainTab>,
    currentTab: MainTab?,
    sky: Sky,
    onTabClick: (MainTab) -> Unit,
    onPlusClick: () -> Unit,
    onBarBounds: (Rect) -> Unit,
    onPlusBounds: (Rect) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .navigationBarsPadding()
            .padding(
                start = BarHorizontalPadding,
                end = BarHorizontalPadding,
                bottom = BarBottomPadding
            ),
        horizontalArrangement = Arrangement.spacedBy(BarGap),
    ) {
        TabPill(
            tabs = tabs,
            currentTab = currentTab,
            sky = sky,
            onTabClick = onTabClick,
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned { onBarBounds(it.boundsInRoot()) },
        )
        PlusButton(
            sky = sky,
            onClick = onPlusClick,
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .onGloballyPositioned { onPlusBounds(it.boundsInRoot()) },
        )
    }
}

@Composable
private fun TabPill(
    tabs: ImmutableList<MainTab>,
    currentTab: MainTab?,
    sky: Sky,
    onTabClick: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectionColor = Proov.colors.fills.vibrantTertiary
    val selectionBleedPx = with(LocalDensity.current) { SelectionBleed.toPx() }
    val selectedIndex by animateFloatAsState(
        targetValue = tabs.indexOf(currentTab).coerceAtLeast(0).toFloat(),
        animationSpec = spring(),
    )

    // 높이는 지정하지 않고 탭 내용과 여백으로 정해지므로 글자 크기 설정에 따라 함께 커진다
    Box(modifier = modifier.glass(sky)) {
        Box(
            modifier = Modifier
                .padding(BarInnerPadding)
                .fillMaxWidth(1f / tabs.size)
                .fillMaxHeight()
                .graphicsLayer {
                    translationX = selectedIndex * size.width
                    scaleX = (size.width + selectionBleedPx * 2) / size.width
                }
                .drawBehind {
                    drawRoundRect(
                        color = selectionColor,
                        cornerRadius = CornerRadius(size.height / 2),
                        blendMode = BlendMode.Multiply,
                    )
                },
        )
        Row(modifier = Modifier.padding(BarInnerPadding)) {
            tabs.forEach { tab ->
                val color = if (tab == currentTab) Proov.colors.accents.blue else Proov.colors.neutral.n900
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .noRippleClickable(
                            onClick = {
                                onTabClick(tab)
                            }
                        )
                        .padding(vertical = TabVerticalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = vectorResource(tab.icon),
                        contentDescription = null,
                        modifier = Modifier.size(IconSize),
                        tint = color,
                    )
                    Text(
                        text = stringResource(tab.label),
                        style = Proov.typography.caption.c12,
                        color = color,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** 바텀 바의 `+` 버튼. 메뉴가 열렸을 때 dim 위에 같은 모양으로 다시 그리려고 internal로 연다. */
@Composable
internal fun PlusButton(
    sky: Sky,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .glass(sky)
            .noRippleClickable(
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_plus),
            contentDescription = null,
            modifier = Modifier.size(IconSize),
            tint = Proov.colors.neutral.n900,
        )
    }
}

/** 색 없이 뒤 화면만 흐리게 비추는 투명한 알약 모양의 유리 표면이다. 굴절은 [com.proov.proov.ui.ProovApp]에서 화면 컨테이너에 렌즈로 적용한다. */
@Composable
private fun Modifier.glass(
    sky: Sky,
): Modifier {
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { SpecularStrokeWidth.toPx() }
    val blurRadiusPx = with(density) { BlurRadius.roundToPx() }
    return this
        .clip(CircleShape)
        .cloudy(
            sky = sky,
            radius = blurRadiusPx,
            shape = CircleShape,
        )
        .specularHighlight(
            color = Proov.colors.neutral.n0,
            angleDegrees = SPECULAR_ANGLE_DEGREES,
            opacity = SPECULAR_OPACITY,
            sharpness = SPECULAR_SHARPNESS,
            strokeWidthPx = strokeWidthPx,
        )
}

@Preview
@Composable
private fun ProovBottomBarPreview() {
    ProovTheme {
        ProovBottomBar(
            tabs = MainTab.entries.toImmutableList(),
            currentTab = MainTab.HOME,
            sky = rememberSky(),
            onTabClick = {},
            onPlusClick = {},
            onBarBounds = {},
            onPlusBounds = {},
        )
    }
}
