package com.proov.proov.ui.platform

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavKey
import com.proov.proov.navigation.MainTab
import kotlinx.collections.immutable.ImmutableList

/** [com.proov.proov.ui.component.ProovTabShell]에서 플랫폼마다 모양이 달라지는 부분. iOS는 유리 질감의 알약형 바, Android는 평평한 바와 떠 있는 FAB다. */
@Stable
internal interface TabChrome {
    /** `+` 버튼이 화면 루트 좌표계에서 차지하는 영역. 아직 모르면 null이다. */
    val plusBounds: Rect?

    /** Scaffold의 `bottomBar` 자리에 들어가는 바. [currentTab]이 null이면 아래로 내려가며 사라져야 한다. */
    @Composable
    fun BottomBar(
        tabs: ImmutableList<MainTab>,
        currentTab: MainTab?,
        onTabClick: (MainTab) -> Unit,
        onPlusClick: () -> Unit,
    )

    /**
     * Scaffold 본문 자리. [content]에 플랫폼별 수정자를 적용해 호출한다.
     *
     * @param barBottomPadding 바가 차지하는 높이. 애니메이션 중에도 바 자리가 남아 있는 동안은 그대로 유지된다
     * @param contentPadding 화면에 적용할 여백. 바가 보이지 않는 화면은 하단이 0이다
     */
    @Composable
    fun Content(
        currentTab: MainTab?,
        contentKey: NavKey,
        barBottomPadding: Dp,
        contentPadding: PaddingValues,
        onPlusClick: () -> Unit,
        content: @Composable (Modifier) -> Unit,
    )

    /** 메뉴가 열렸을 때 dim 위에 같은 모양으로 다시 그리는 `+` 버튼. 전달받은 [modifier]를 반드시 적용한다. */
    @Composable
    fun PlusButton(
        onClick: () -> Unit,
        modifier: Modifier,
    )
}

/** 플랫폼에 맞는 [TabChrome]을 만든다. */
@Composable
internal expect fun rememberTabChrome(): TabChrome

/** 바가 내려가는 동안에도 마지막으로 선택된 탭을 그리도록 [tab]이 null이 되기 전의 값을 유지한다. */
@Composable
internal fun rememberRetainedTab(
    tab: MainTab?,
): MainTab {
    var last by remember { mutableStateOf(MainTab.entries.first()) }
    SideEffect { if (tab != null) last = tab }
    return tab ?: last
}
