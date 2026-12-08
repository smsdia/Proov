package com.proov.proov.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.navigation.toEntries
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.DialogState
import com.proov.proov.core.trigger.model.DialogType
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.core.trigger.ui.GlobalMessageHost
import com.proov.proov.core.trigger.ui.rememberDialogStateHolder
import com.proov.proov.core.trigger.ui.rememberGlobalMessageState
import com.proov.proov.core.trigger.ui.rememberGlobalUiEventHolder
import com.proov.proov.presentation.auth.login.impl.loginEntry
import com.proov.proov.presentation.auth.signup.impl.signupEntry
import com.proov.proov.presentation.crew.impl.crewEntries
import com.proov.proov.presentation.home.impl.homeEntry
import com.proov.proov.presentation.mypage.impl.mypageEntry
import com.proov.proov.presentation.notification.impl.notificationEntry
import com.proov.proov.presentation.splash.impl.splashEntry
import com.proov.proov.ui.component.ProovTabShell
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import proov.app.shared.generated.resources.Res
import proov.app.shared.generated.resources.main_exit_confirm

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
            onPlusMenuItemClick = {
                isPlusMenuVisible = false
                // TODO: 공약/모임 생성, 초대 코드 입장 화면 연결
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
        confirmText = type.confirmText,
        dismissible = type.dismissible,
        onConfirm = {
            if (isOffline) {
                onShowToast("네트워크가 아직 연결되지 않았어요")
            } else {
                dialogState.onConfirm()
                onDismiss()
            }
        },
        onDismissRequest = { if (!isOffline) onDismiss() },
    ) {
        type.content?.let {
            Text(
                text = it,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
