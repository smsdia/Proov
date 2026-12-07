package com.proov.proov.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.navigation.LocalBottomBarInset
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
import com.proov.proov.ui.component.ProovBottomBar
import com.proov.proov.ui.component.ProovPlusMenuOverlay
import com.skydoves.cloudy.LiquidGlassGlow
import com.skydoves.cloudy.liquidGlass
import com.skydoves.cloudy.rememberSky
import com.skydoves.cloudy.sky
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import proov.app.shared.generated.resources.Res
import proov.app.shared.generated.resources.main_exit_confirm

// NavDisplay 기본 전환(크로스페이드)의 길이와 같다. 전환 스펙을 바꾸면 함께 바꾼다
private const val NAV_TRANSITION_MILLIS = 700L
private const val LENS_REFRACTION = 0.08f
private const val LENS_CURVE = 0.1f
private const val LENS_EDGE = 0.1f
private const val LENS_GLOW_INTENSITY = 0.3f

@Composable
fun ProovApp(
    appState: ProovAppState,
    viewModel: MainViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState is MainUiState.Loading) return

    // 화면에 보이는 키가 탭 루트일 때만 currentTab이 null이 아니므로 바텀 바가 보인다
    val currentTab = appState.currentTab

    val sky = rememberSky()

    // 화면 전환은 스크롤처럼 자동으로 감지되지 않으므로, 전환 애니메이션이 끝날 때까지 뒤 화면 캡처를 갱신한다
    // 바텀 바가 숨겨진 화면에서는 캡처를 쓰지 않으므로 갱신하지 않는다
    LaunchedEffect(appState.navigationState.currentKey) {
        if (currentTab != null) sky.invalidate(NAV_TRANSITION_MILLIS)
    }
    var barBounds by remember { mutableStateOf<Rect?>(null) }
    var plusBounds by remember { mutableStateOf<Rect?>(null) }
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
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Proov.colors.neutral.n50,
                // 상단 status bar만 Scaffold가 맡고, 하단 nav bar는 바텀 바 또는 각 화면이 맡는다
                contentWindowInsets = WindowInsets.statusBars,
                snackbarHost = { GlobalMessageHost(messageState) },
                bottomBar = {
                    if (currentTab != null) {
                        ProovBottomBar(
                            tabs = appState.tabs,
                            currentTab = currentTab,
                            sky = sky,
                            onTabClick = appState::navigateToTab,
                            onPlusClick = { isPlusMenuVisible = true },
                            onBarBounds = { barBounds = it },
                            onPlusBounds = { plusBounds = it },
                        )
                    }
                },
            ) { innerPadding ->

                // 바텀 바는 콘텐츠 위에 떠 있으므로 탭 화면이 스크롤 끝에 바 높이만큼 여백을 두게 한다
                // entry의 content는 처음 만들 때 캐시되어 파라미터로는 바 측정 이후 값이 전달되지 않으므로 CompositionLocal로 내린다
                CompositionLocalProvider(
                    LocalBottomBarInset provides innerPadding.calculateBottomPadding(),
                ) {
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
                        // 렌즈 좌표는 화면 전체 기준이므로 여백은 렌즈 뒤에 적용한다
                        modifier = Modifier
                            .fillMaxSize()
                            .sky(sky)
                            .background(Proov.colors.neutral.n50)
                            .glassLens(bounds = barBounds, enabled = currentTab != null)
                            .glassLens(bounds = plusBounds, enabled = currentTab != null)
                            .padding(top = innerPadding.calculateTopPadding())
                            .consumeWindowInsets(innerPadding),
                    )
                }
            }

            // 플러스 메뉴가 열려 있으면 뒤로 가기는 메뉴를 닫는 데 쓰이므로 종료 확인은 끈다
            ExitConfirmBackHandler(
                enabled = appState.isAtExitRoot && !isPlusMenuVisible,
                onShowMessage = { globalUiEventHolder.showSnackbar(SnackbarState.Info(exitConfirmMessage)) },
            )

            ProovPlusMenuOverlay(
                visible = isPlusMenuVisible,
                plusBounds = plusBounds,
                sky = sky,
                onDismiss = { isPlusMenuVisible = false },
                onItemClick = {
                    isPlusMenuVisible = false
                    // TODO: 공약/모임 생성, 초대 코드 입장 화면 연결
                },
            )
        }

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

/** 바텀 바 영역 위치에 약한 굴절 렌즈를 적용한다. 영역을 아직 모르거나 바가 숨겨져 있으면 적용하지 않는다. */
@Composable
private fun Modifier.glassLens(
    bounds: Rect?,
    enabled: Boolean,
): Modifier {
    val lens = bounds ?: Rect(Offset.Zero, Size(1f, 1f))
    return liquidGlass(
        lensCenter = lens.center,
        lensSize = lens.size,
        cornerRadius = lens.height / 2,
        refraction = LENS_REFRACTION,
        curve = LENS_CURVE,
        edge = LENS_EDGE,
        glow = LiquidGlassGlow(intensity = LENS_GLOW_INTENSITY),
        enabled = enabled && bounds != null,
    )
}
