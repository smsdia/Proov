package com.proov.proov.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.navigation.toEntries
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.DialogState
import com.proov.proov.core.trigger.model.DialogType
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.core.trigger.ui.GlobalMessageHost
import com.proov.proov.core.trigger.ui.rememberDialogStateHolder
import com.proov.proov.core.trigger.ui.rememberGlobalMessageState
import com.proov.proov.core.trigger.ui.rememberGlobalUiEventHolder
import com.proov.proov.navigation.proovFadeTransition
import com.proov.proov.navigation.proovPredictiveFadeTransition
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.auth.login.impl.loginEntry
import com.proov.proov.presentation.auth.signup.impl.signupEntry
import com.proov.proov.presentation.crew.api.navigateToCrewCreate
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseCreate
import com.proov.proov.presentation.crew.impl.crewEntries
import com.proov.proov.presentation.home.impl.homeEntry
import com.proov.proov.presentation.mypage.impl.mypageEntry
import com.proov.proov.presentation.notification.impl.notificationEntry
import com.proov.proov.presentation.splash.impl.splashEntry
import com.proov.proov.ui.component.PlusMenuItem
import com.proov.proov.ui.component.ProovTabShell
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import proov.app.shared.generated.resources.Res
import proov.app.shared.generated.resources.main_exit_confirm
import proov.app.shared.generated.resources.main_session_expired

@Composable
fun ProovApp(
    appState: ProovAppState,
    viewModel: MainViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState is MainUiState.Loading) return

    // 화면에 보이는 키가 탭 루트일 때만 currentTab이 null이 아니므로 바텀 바가 보인다
    val currentTab = appState.currentTab

    var isPlusMenuVisible by remember { mutableStateOf(false) }

    // 탭 루트를 벗어나 바텀 바가 사라지면 메뉴도 함께 닫는다
    LaunchedEffect(currentTab) {
        if (currentTab == null) isPlusMenuVisible = false
    }

    val isOffline by appState.isOffline.collectAsStateWithLifecycle()
    val exitConfirmMessage = stringResource(Res.string.main_exit_confirm)
    val messageState = rememberGlobalMessageState()
    val dialogStateHolder = rememberDialogStateHolder()
    val globalUiEventHolder = rememberGlobalUiEventHolder(messageState, dialogStateHolder)
    val sessionExpiredMessage = stringResource(Res.string.main_session_expired)

    // 재발급까지 실패하면 어느 화면에 있든 안내 후 로그인 화면으로 보낸다
    // 백그라운드에서 만료돼도 이벤트는 채널에 남아 포그라운드로 돌아왔을 때 토스트와 함께 처리된다
    appState.sessionExpired.collectSideEffect {
        globalUiEventHolder.showToast(sessionExpiredMessage)
        appState.navigator.navigateAndClear(Login)
    }

    CompositionLocalProvider(
        LocalGlobalUiEventTrigger provides globalUiEventHolder,
    ) {
        ProovTabShell(
            tabs = appState.tabs,
            currentTab = currentTab,
            contentKey = appState.navigationState.currentKey,
            onTabClick = appState::navigateToTab,
            isPlusMenuVisible = isPlusMenuVisible,
            onPlusClick = { isPlusMenuVisible = true },
            onPlusMenuDismiss = { isPlusMenuVisible = false },
            onPlusMenuItemClick = { item ->
                isPlusMenuVisible = false
                // 초대 코드 입장은 홈 튜토리얼과 같이 모임 만들기를 초대 코드 다이얼로그로 시작한다
                when (item) {
                    PlusMenuItem.CREATE_PLEDGE -> appState.navigator.navigateToCrewPromiseCreate()
                    PlusMenuItem.CREATE_CREW -> appState.navigator.navigateToCrewCreate()
                    PlusMenuItem.JOIN_BY_CODE -> appState.navigator.navigateToCrewCreate(startWithInviteCode = true)
                }
            },
            snackbarHost = { GlobalMessageHost(messageState) },
        ) { contentModifier ->
            NavDisplay(
                entries = appState.navigationState.toEntries(
                    entryProvider {
                        splashEntry(appState.navigator)
                        loginEntry(appState.navigator)
                        signupEntry(appState.navigator)

                        homeEntry(appState.navigator)
                        crewEntries(appState.navigator)
                        mypageEntry(appState.navigator)

                        notificationEntry(appState.navigator)
                    },
                ),
                onBack = appState.navigator::goBack,
                modifier = contentModifier,
                // 플랫폼 기본값(Android fade, iOS 슬라이드) 대신 모든 플랫폼에서 같은 fade를 쓴다
                transitionSpec = proovFadeTransition(),
                popTransitionSpec = proovFadeTransition(),
                predictivePopTransitionSpec = proovPredictiveFadeTransition(),
            )
        }

        // 플러스 메뉴가 열려 있으면 뒤로 가기는 메뉴를 닫는 데 쓰이므로 종료 확인은 끈다
        ExitConfirmBackHandler(
            enabled = appState.isAtExitRoot && !isPlusMenuVisible,
            onShowMessage = { globalUiEventHolder.showSnackbar(SnackbarState.Info(exitConfirmMessage)) },
        )

        ProovDialogSlot(
            isOffline = isOffline,
            dialogState = dialogStateHolder.dialogState,
            onDismiss = dialogStateHolder::dismissDialog,
            onShowToast = globalUiEventHolder.showToast,
        )
    }
}

/** 최상위 앱에서 다이얼로그는 하나만 뜬다. 오프라인이면 다른 다이얼로그보다 네트워크 다이얼로그를 우선한다. */
@Composable
private fun ProovDialogSlot(
    isOffline: Boolean,
    dialogState: DialogState,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit,
) {
    val type = if (isOffline) DialogType.NETWORK else dialogState.type ?: return

    ProovDialog(
        title = type.title,
        confirmAction = ProovConfirmAction(
            text = type.confirmText,
            onClick = {
                if (isOffline) {
                    onShowToast("네트워크가 아직 연결되지 않았어요")
                } else {
                    dialogState.onConfirm()
                    onDismiss()
                }
            },
        ),
        onDismissRequest = { if (!isOffline) onDismiss() },
        description = type.content?.let(::AnnotatedString),
        dismissible = type.dismissible,
    )
}
