package com.proov.proov.presentation.mypage.impl

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.navigation.LocalBottomBarInset
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.mypage.impl.component.MyPageFooter
import com.proov.proov.presentation.mypage.impl.component.MyPageLogoutDialog
import com.proov.proov.presentation.mypage.impl.component.MyPageMenuCard
import com.proov.proov.presentation.mypage.impl.component.MyPageStreakCard
import com.proov.proov.presentation.mypage.impl.component.MyPageTopbar
import com.proov.proov.presentation.mypage.impl.component.MyPageUserCard
import com.proov.proov.presentation.mypage.impl.model.MyPageMenu
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_snail
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_logout_completed
import proov.core.designsystem.generated.resources.Res as DesignRes

private val HorizontalPadding = 20.dp

@Composable
internal fun MyPageRoute(
    navigateToProfileEdit: () -> Unit,
    navigateToAlarmSetting: () -> Unit,
    navigateToWithdraw: () -> Unit,
    navigateToLogin: () -> Unit,
    viewModel: MyPageViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    val logoutCompletedMessage = stringResource(Res.string.mypage_logout_completed)
    var isLogoutDialogVisible by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadUser()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            MyPageSideEffect.LoggedOut -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Success(logoutCompletedMessage))
                navigateToLogin()
            }
            is MyPageSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MyPageScreen(
            uiState = uiState,
            isLogoutDialogVisible = isLogoutDialogVisible,
            bottomBarInset = LocalBottomBarInset.current,
            onAction = { action ->
                when (action) {
                    MyPageAction.EditClick -> navigateToProfileEdit()
                    is MyPageAction.MenuClick -> when (action.menu) {
                        MyPageMenu.NOTIFICATION -> navigateToAlarmSetting()
                        MyPageMenu.LOGOUT -> isLogoutDialogVisible = true
                        MyPageMenu.WITHDRAW -> navigateToWithdraw()
                        // TODO: 문의하기 화면이 정해지면 연결
                        MyPageMenu.INQUIRY -> Unit
                    }
                    MyPageAction.LogoutConfirm -> {
                        isLogoutDialogVisible = false
                        viewModel.logout()
                    }
                    MyPageAction.LogoutDialogDismiss -> isLogoutDialogVisible = false
                    // TODO: 약관 문서 확정 후 연결
                    MyPageAction.PrivacyPolicyClick,
                    MyPageAction.TermsOfServiceClick,
                    -> Unit
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isLoggingOut)
    }
}

@Composable
private fun MyPageScreen(
    uiState: MyPageUiState,
    isLogoutDialogVisible: Boolean,
    onAction: (MyPageAction) -> Unit,
    modifier: Modifier = Modifier,
    bottomBarInset: Dp = 0.dp,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n50)
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomBarInset),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MyPageHeader(
            user = uiState.user,
            onClickEdit = { onAction(MyPageAction.EditClick) },
        )

        MyPageStreakCard(
            streakDays = uiState.user.streakDays,
            maxStreakDays = uiState.user.maxStreakDays,
            modifier = Modifier
                .padding(horizontal = HorizontalPadding),
        )

        MyPageMenuCard(
            reminderPromiseCount = uiState.user.reminderPromiseCount,
            onClickMenu = { onAction(MyPageAction.MenuClick(it)) },
            modifier = Modifier
                .padding(horizontal = HorizontalPadding),
        )

        MyPageFooter(
            appVersion = uiState.appVersion,
            onClickPrivacyPolicy = { onAction(MyPageAction.PrivacyPolicyClick) },
            onClickTermsOfService = { onAction(MyPageAction.TermsOfServiceClick) },
            modifier = Modifier
                .padding(horizontal = HorizontalPadding),
        )
    }

    if (isLogoutDialogVisible) {
        MyPageLogoutDialog(
            onConfirm = { onAction(MyPageAction.LogoutConfirm) },
            onDismiss = { onAction(MyPageAction.LogoutDialogDismiss) },
        )
    }
}

/** 상단바와 내 정보 카드를 묶은 머리 영역. 달팽이가 상단바 높이부터 카드 윗변까지 걸쳐 앉는다. */
@Composable
private fun MyPageHeader(
    user: MyPageUserUiModel,
    onClickEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        // 달팽이를 아래쪽에 붙여 발이 카드 윗변에 닿게 하고, 달팽이가 상단바보다 크면 이 영역이 달팽이 높이만큼 커진다
        Box(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            MyPageTopbar()

            Image(
                imageVector = vectorResource(DesignRes.drawable.img_snail),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = HorizontalPadding + 12.dp),
            )
        }

        MyPageUserCard(
            nickname = user.nickname,
            crewCount = user.crewCount,
            profileImageUrl = user.profileImageUrl,
            onClickEdit = onClickEdit,
            modifier = Modifier
                .padding(horizontal = HorizontalPadding),
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun MyPageScreenPreview() {
    ProovTheme {
        MyPageScreen(
            uiState = MyPageUiState(user = MyPageUserUiModel.fake(), appVersion = "1.0.0"),
            isLogoutDialogVisible = false,
            onAction = {},
        )
    }
}
