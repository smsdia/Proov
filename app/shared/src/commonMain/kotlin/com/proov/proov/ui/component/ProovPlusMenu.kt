package com.proov.proov.ui.component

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.component.list.ProovListItem
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proov.app.shared.generated.resources.Res
import proov.app.shared.generated.resources.main_plus_menu_create_crew
import proov.app.shared.generated.resources.main_plus_menu_create_pledge
import proov.app.shared.generated.resources.main_plus_menu_join_by_code
import kotlin.math.roundToInt

private val MenuMinWidth = 170.dp
private val MenuGap = 16.dp
private val MenuShape = RoundedCornerShape(12.dp)
private val MenuHorizontalPadding = 20.dp
private val MenuVerticalPadding = 4.dp
private val MenuBorderWidth = 1.dp
private const val ANIMATION_MILLIS = 200

/** `+` 버튼 메뉴의 항목. */
internal enum class PlusMenuItem(val label: StringResource) {
    CREATE_PLEDGE(Res.string.main_plus_menu_create_pledge),
    CREATE_CREW(Res.string.main_plus_menu_create_crew),
    JOIN_BY_CODE(Res.string.main_plus_menu_join_by_code),
}

/**
 * 화면 전체를 dim으로 덮고, 그 위 [plusBounds] 자리에 [plusButton]을 다시 그린 뒤 버튼 위에 메뉴를 띄운다.
 * [plusBounds]는 이 컴포저블과 같은 루트 좌표계여야 하며, 아직 모르면 아무것도 그리지 않는다.
 * dim, `+` 버튼, 뒤로 가기는 [onDismiss]로 닫는다.
 *
 * @param plusButton 원래 버튼과 같은 모양의 `+` 버튼. 전달받은 [Modifier]를 반드시 적용한다
 */
@Composable
internal fun ProovPlusMenuOverlay(
    visible: Boolean,
    plusBounds: Rect?,
    onDismiss: () -> Unit,
    onItemClick: (PlusMenuItem) -> Unit,
    plusButton: @Composable (Modifier) -> Unit,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = visible,
        onBackCompleted = onDismiss,
    )

    AnimatedVisibility(
        visible = visible && plusBounds != null,
        enter = fadeIn(tween(ANIMATION_MILLIS)),
        exit = fadeOut(tween(ANIMATION_MILLIS)),
    ) {
        val bounds = plusBounds ?: return@AnimatedVisibility
        val density = LocalDensity.current

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Proov.colors.fills.dim)
                .noRippleClickable(onClick = onDismiss),
        ) {
            val menuEndPadding = maxWidth - with(density) { bounds.right.toDp() }
            val menuBottomPadding = maxHeight - with(density) { bounds.top.toDp() } + MenuGap

            PlusMenu(
                onItemClick = onItemClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = menuEndPadding, bottom = menuBottomPadding)
                    .animateEnterExit(
                        enter = fadeIn(tween(ANIMATION_MILLIS)) +
                            scaleIn(tween(ANIMATION_MILLIS), transformOrigin = MenuTransformOrigin),
                        exit = fadeOut(tween(ANIMATION_MILLIS)) +
                            scaleOut(tween(ANIMATION_MILLIS), transformOrigin = MenuTransformOrigin),
                    ),
            )

            plusButton(
                Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()) }
                    .size(
                        width = with(density) { bounds.width.toDp() },
                        height = with(density) { bounds.height.toDp() },
                    ),
            )
        }
    }
}

// 메뉴는 `+` 버튼 바로 위 오른쪽에 붙으므로 우하단에서 펼쳐진다
private val MenuTransformOrigin = TransformOrigin(1f, 1f)

@Composable
private fun PlusMenu(
    onItemClick: (PlusMenuItem) -> Unit,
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
        PlusMenuItem.entries.forEachIndexed { index, item ->
            ProovListItem(
                itemText = stringResource(item.label),
                onClickItem = { onItemClick(item) },
                textStyle = Proov.typography.label.l14,
                showDivider = index != PlusMenuItem.entries.lastIndex,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlusMenuPreview() {
    ProovTheme {
        PlusMenu(
            onItemClick = {},
            modifier = Modifier.padding(20.dp),
        )
    }
}
