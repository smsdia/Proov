package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.component.list.ProovListItem
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

private val MenuMinWidth = 170.dp
private val MenuGap = 8.dp
private val MenuShape = RoundedCornerShape(12.dp)
private val MenuHorizontalPadding = 20.dp
private val MenuVerticalPadding = 4.dp
private val MenuBorderWidth = 1.dp
private const val ANIMATION_MILLIS = 200

// 메뉴는 공유 아이콘 바로 아래 오른쪽에 붙으므로 우상단에서 펼쳐진다
private val MenuTransformOrigin = TransformOrigin(1f, 0f)

/**
 * 화면 전체를 dim으로 덮고 [anchorBounds] 바로 아래에 공유 메뉴를 띄운다.
 * [anchorBounds]는 루트 좌표계 기준이며, 아직 모르면 아무것도 그리지 않는다. dim과 뒤로 가기는 [onDismiss]로 닫는다. 메뉴에는 [items]만 보여 준다.
 */
@Composable
internal fun CrewDetailShareMenuOverlay(
    visible: Boolean,
    anchorBounds: Rect?,
    items: ImmutableList<CrewShareMenuItem>,
    memberCount: Int,
    onDismiss: () -> Unit,
    onItemClick: (CrewShareMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = visible,
        onBackCompleted = onDismiss,
    )

    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    AnimatedVisibility(
        visible = visible && anchorBounds != null,
        modifier = modifier,
        enter = fadeIn(tween(ANIMATION_MILLIS)),
        exit = fadeOut(tween(ANIMATION_MILLIS)),
    ) {
        val bounds = anchorBounds ?: return@AnimatedVisibility
        val density = LocalDensity.current

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { overlayOrigin = it.positionInRoot() }
                .background(Proov.colors.fills.dim)
                .noRippleClickable(onClick = onDismiss),
        ) {
            val menuEndPadding = (maxWidth - with(density) { (bounds.right - overlayOrigin.x).toDp() })
                .coerceAtLeast(0.dp)
            val menuTopPadding = with(density) { (bounds.bottom - overlayOrigin.y).toDp() } + MenuGap

            CrewDetailShareMenu(
                items = items,
                memberCount = memberCount,
                onItemClick = onItemClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = menuEndPadding, top = menuTopPadding)
                    .animateEnterExit(
                        enter = fadeIn(tween(ANIMATION_MILLIS)) +
                            scaleIn(tween(ANIMATION_MILLIS), transformOrigin = MenuTransformOrigin),
                        exit = fadeOut(tween(ANIMATION_MILLIS)) +
                            scaleOut(tween(ANIMATION_MILLIS), transformOrigin = MenuTransformOrigin),
                    ),
            )
        }
    }
}

@Composable
private fun CrewDetailShareMenu(
    items: ImmutableList<CrewShareMenuItem>,
    memberCount: Int,
    onItemClick: (CrewShareMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(min = MenuMinWidth)
            .width(IntrinsicSize.Max)
            .clip(MenuShape)
            .background(Proov.colors.neutral.n0)
            .border(MenuBorderWidth, Proov.colors.neutral.n300, MenuShape)
            .padding(horizontal = MenuHorizontalPadding, vertical = MenuVerticalPadding),
    ) {
        items.forEachIndexed { index, item ->
            ProovListItem(
                itemText = when (item) {
                    CrewShareMenuItem.MEMBER_MANAGE -> stringResource(item.label, memberCount)
                    else -> stringResource(item.label)
                },
                onClickItem = { onItemClick(item) },
                textStyle = Proov.typography.label.l14,
                showDivider = index != items.lastIndex,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailShareMenuPreview() {
    ProovTheme {
        CrewDetailShareMenu(
            items = CrewShareMenuItem.entries.toImmutableList(),
            memberCount = 3,
            onItemClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
