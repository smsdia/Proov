package com.proov.proov.ui.platform

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.navigation.MainTab
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_plus
import proov.core.designsystem.generated.resources.Res as DesignRes

private val TabTopPadding = 10.dp
private val TabBottomPadding = 20.dp
private val TabIconLabelGap = 2.dp
private val IconSize = 28.dp
private val FabSize = 56.dp
private val FabCorner = 20.dp
private val FabEndMargin = 20.dp
private val FabBarGap = 14.dp

@Composable
internal fun rememberFlatTabChrome(): TabChrome = remember { FlatTabChrome() }

/** Android의 [TabChrome]. 화면 폭을 모두 쓰는 평평한 [FlatTabBar]와 콘텐츠 위에 떠 있는 `+` 버튼을 그린다. */
private class FlatTabChrome : TabChrome {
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
            FlatTabBar(tabs = tabs, currentTab = shownTab, onTabClick = onTabClick)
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
        // `+` 버튼은 바 높이에서 일정 간격 위에 두고, 내려갈 때는 바와 함께 화면 밖으로 나간다
        // 이 버튼 영역은 하단 여백에 포함하지 않으므로 콘텐츠는 버튼 아래로 스크롤된다
        val fabBottomOffset = barBottomPadding + FabBarGap
        val fabOffsetPx = with(LocalDensity.current) { fabBottomOffset.roundToPx() }

        Box(modifier = Modifier.fillMaxSize()) {
            content(
                Modifier
                    .fillMaxSize()
                    .background(Proov.colors.neutral.n50)
                    .padding(top = contentPadding.calculateTopPadding())
                    .consumeWindowInsets(contentPadding),
            )

            AnimatedVisibility(
                visible = currentTab != null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = FabEndMargin, bottom = fabBottomOffset),
                enter = slideInVertically(initialOffsetY = { it + fabOffsetPx }),
                exit = slideOutVertically(targetOffsetY = { it + fabOffsetPx }),
            ) {
                PlusFab(
                    onClick = onPlusClick,
                    modifier = Modifier.onGloballyPositioned { plusBounds = it.boundsInRoot() },
                )
            }
        }
    }

    @Composable
    override fun PlusButton(
        onClick: () -> Unit,
        modifier: Modifier,
    ) = PlusFab(onClick = onClick, modifier = modifier)
}

@Composable
private fun FlatTabBar(
    tabs: ImmutableList<MainTab>,
    currentTab: MainTab,
    onTabClick: (MainTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n70),
    ) {
        HorizontalDivider(
            color = Proov.colors.neutral.n150
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            tabs.forEach { tab ->
                val color = if (tab == currentTab) Proov.colors.neutral.n900 else Proov.colors.neutral.n400

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .noRippleClickable(onClick = { onTabClick(tab) })
                        .padding(top = TabTopPadding, bottom = TabBottomPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(TabIconLabelGap),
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

@Composable
private fun PlusFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = vectorResource(DesignRes.drawable.ic_plus),
        contentDescription = null,
        modifier = modifier
            .size(FabSize)
            .clip(RoundedCornerShape(FabCorner))
            .background(Proov.colors.neutral.n900)
            .noRippleClickable(onClick = onClick)
            .padding(2.dp),
        tint = Proov.colors.neutral.n0,
    )
}

@Preview
@Composable
private fun FlatTabBarPreview() {
    ProovTheme {
        FlatTabBar(
            tabs = MainTab.entries.toImmutableList(),
            currentTab = MainTab.HOME,
            onTabClick = {},
        )
    }
}
