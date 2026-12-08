package com.proov.proov.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.navigation.LocalBottomBarInset
import com.proov.proov.navigation.MainTab
import com.proov.proov.ui.platform.rememberTabChrome
import kotlinx.collections.immutable.ImmutableList

/**
 * 탭 화면을 감싸는 외곽 구조: 바텀 바, `+` 버튼, `+` 메뉴, 스낵바 자리를 포함한다.
 * 바와 `+` 버튼의 모양은 플랫폼별 [TabChrome]이 정하고, 이동 로직은 호출하는 쪽의 콜백으로만 전달된다.
 * 바는 [currentTab]이 null이면 아래로 내려가며 사라진다.
 *
 * @param contentKey 화면 전환을 감지하는 키. 바뀌면 뒤 화면을 비추는 효과를 갱신한다
 * @param content 화면 본문. 넘겨 주는 [Modifier]를 그대로 적용해야 인셋과 효과가 맞는다
 */
@Composable
internal fun ProovTabShell(
    tabs: ImmutableList<MainTab>,
    currentTab: MainTab?,
    contentKey: NavKey,
    onTabClick: (MainTab) -> Unit,
    isPlusMenuVisible: Boolean,
    onPlusClick: () -> Unit,
    onPlusMenuDismiss: () -> Unit,
    onPlusMenuItemClick: (PlusMenuItem) -> Unit,
    snackbarHost: @Composable () -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    val chrome = rememberTabChrome()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Proov.colors.neutral.n50,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = snackbarHost,
            bottomBar = { chrome.BottomBar(tabs, currentTab, onTabClick, onPlusClick) },
        ) { innerPadding ->
            // 바가 보이지 않는 화면은 바 높이를 즉시 0으로 취급한다
            // 바가 내려가는 동안에도 바 자리가 남아 있어서, 그대로 쓰면 다음 화면의 하단 여백이 애니메이션이 끝난 뒤에야 바뀐다
            val contentPadding = if (currentTab != null) {
                innerPadding
            } else {
                PaddingValues(top = innerPadding.calculateTopPadding(), bottom = 0.dp)
            }

            // 바텀 바는 콘텐츠 위에 떠 있으므로 탭 화면이 스크롤 끝에 바 높이만큼 여백을 두게 한다
            // entry의 content는 처음 만들 때 캐시되어 파라미터로는 바 측정 이후 값이 전달되지 않으므로 CompositionLocal로 내린다
            CompositionLocalProvider(LocalBottomBarInset provides contentPadding.calculateBottomPadding()) {
                chrome.Content(
                    currentTab = currentTab,
                    contentKey = contentKey,
                    barBottomPadding = innerPadding.calculateBottomPadding(),
                    contentPadding = contentPadding,
                    onPlusClick = onPlusClick,
                    content = content,
                )
            }
        }

        ProovPlusMenuOverlay(
            visible = isPlusMenuVisible,
            plusBounds = chrome.plusBounds,
            onDismiss = onPlusMenuDismiss,
            onItemClick = onPlusMenuItemClick,
            plusButton = { modifier -> chrome.PlusButton(onClick = onPlusMenuDismiss, modifier = modifier) },
        )
    }
}
