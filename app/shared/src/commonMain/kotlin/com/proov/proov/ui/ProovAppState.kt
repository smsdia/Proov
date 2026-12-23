package com.proov.proov.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.proov.proov.core.crypto.token.TokenManager
import com.proov.proov.core.navigation.NavigationState
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.rememberNavigationState
import com.proov.proov.core.network.monitor.NetworkMonitor
import com.proov.proov.navigation.MainTab
import com.proov.proov.navigation.ProovNavConfig
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.splash.api.Splash
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Stable
class ProovAppState(
    val navigationState: NavigationState,
    coroutineScope: CoroutineScope,
    networkMonitor: NetworkMonitor,
    tokenManager: TokenManager,
) {
    val navigator = Navigator(navigationState)

    /** 로그인 세션 만료 알림. 앱 최상위가 수집해 안내 후 로그인 화면으로 보낸다. */
    val sessionExpired: Flow<Unit> = tokenManager.sessionExpired

    val isOffline: StateFlow<Boolean> = networkMonitor.isOnline
        .map(Boolean::not)
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val tabs: ImmutableList<MainTab> = MainTab.entries.toImmutableList()

    /** 화면에 보이는 키가 탭의 루트이면 해당 탭, 아니면 null이다. null이면 바텀 바를 숨긴다. */
    val currentTab: MainTab?
        get() = navigationState.currentKey.let { key -> MainTab.entries.find { it.route == key } }

    /** 뒤로 가면 앱이 종료되는 화면인지. 시작 화면이어도 스플래시는 확인 없이 바로 종료한다. */
    val isAtExitRoot: Boolean
        get() = navigationState.currentKey.let { it == navigationState.startKey && it != Splash }

    /** 탭 전환은 바텀 바에서만 호출한다. 이미 선택된 탭이면 그 탭의 루트로 돌아간다. */
    fun navigateToTab(
        tab: MainTab,
    ) = navigator.navigate(tab.route)
}

@Composable
fun rememberProovAppState(
    networkMonitor: NetworkMonitor,
    tokenManager: TokenManager,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
): ProovAppState {
    val navigationState = rememberNavigationState(
        configuration = ProovNavConfig,
        startKey = Splash,
        // navigateAndClear로 이동할 수 있는 키는 모두 최상위 키로 등록해야 한다
        topLevelKeys = setOf(Splash, Login) + MainTab.entries.map { it.route },
    )
    return remember(networkMonitor, tokenManager, navigationState, coroutineScope) {
        ProovAppState(
            networkMonitor = networkMonitor,
            tokenManager = tokenManager,
            navigationState = navigationState,
            coroutineScope = coroutineScope,
        )
    }
}
