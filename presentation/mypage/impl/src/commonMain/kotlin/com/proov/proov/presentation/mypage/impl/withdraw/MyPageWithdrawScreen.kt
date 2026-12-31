package com.proov.proov.presentation.mypage.impl.withdraw

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.textfield.ProovFieldScrollMargin
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.mypage.impl.withdraw.component.MyPageWithdrawNotice
import com.proov.proov.presentation.mypage.impl.withdraw.component.MyPageWithdrawNoticeCheck
import com.proov.proov.presentation.mypage.impl.withdraw.component.MyPageWithdrawReasonCard
import com.proov.proov.presentation.mypage.impl.withdraw.component.MyPageWithdrawTopbar
import com.proov.proov.presentation.mypage.impl.withdraw.component.OtherReasonFieldMinHeight
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_action
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_completed
import proov.presentation.mypage.impl.generated.resources.mypage_withdraw_reason_title

private val HorizontalPadding = 20.dp

@Composable
internal fun MyPageWithdrawRoute(
    navigateUp: () -> Unit,
    navigateToLogin: () -> Unit,
    viewModel: MyPageWithdrawViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            MyPageWithdrawSideEffect.Withdrawn -> {
                globalUiEventTrigger.showToast(getString(Res.string.mypage_withdraw_completed))
                navigateToLogin()
            }
        }
    }

    MyPageWithdrawScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                MyPageWithdrawAction.BackClick -> navigateUp()
                is MyPageWithdrawAction.ReasonSelect -> viewModel.selectReason(action.reason)
                MyPageWithdrawAction.NoticeCheckToggle -> viewModel.toggleNoticeCheck()
                MyPageWithdrawAction.WithdrawClick -> viewModel.withdraw()
            }
        },
    )
}

@Composable
private fun MyPageWithdrawScreen(
    uiState: MyPageWithdrawUiState,
    onAction: (MyPageWithdrawAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70)
            .pointerInput(Unit) {
                detectTapGestures { focusManager.clearFocus() }
            }
            .padding(bottom = 16.dp),
    ) {
        MyPageWithdrawTopbar(
            navigateUp = {
                onAction(MyPageWithdrawAction.BackClick)
            },
        )

        // 여러 줄인 기타 사유 칸은 커서 줄 아래 남은 칸과 글자 수 줄까지 키보드를 따라 함께 올라가게 한다
        ProovFieldScrollMargin(bottomMargin = OtherReasonFieldMinHeight) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HorizontalPadding)
                    .padding(top = 10.dp),
            ) {
                MyPageWithdrawNotice()

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(Res.string.mypage_withdraw_reason_title),
                    style = Proov.typography.label.l16,
                    color = Proov.colors.neutral.n700,
                )

                Spacer(modifier = Modifier.height(8.dp))

                MyPageWithdrawReasonCard(
                    selectedReason = uiState.selectedReason,
                    otherReason = uiState.otherReason,
                    otherReasonError = uiState.otherReasonError,
                    onReasonSelect = { onAction(MyPageWithdrawAction.ReasonSelect(it)) },
                )

                Spacer(modifier = Modifier.height(14.dp))

                MyPageWithdrawNoticeCheck(
                    isChecked = uiState.isNoticeChecked,
                    onToggle = { onAction(MyPageWithdrawAction.NoticeCheckToggle) },
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        ProovButton(
            text = stringResource(Res.string.mypage_withdraw_action),
            onClick = { onAction(MyPageWithdrawAction.WithdrawClick) },
            modifier = Modifier
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .padding(horizontal = HorizontalPadding),
            size = ProovButtonSize.Large,
            enabled = uiState.isWithdrawEnabled,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageWithdrawScreenPreview() {
    ProovTheme {
        MyPageWithdrawScreen(
            uiState = MyPageWithdrawUiState(
                selectedReason = MyPageWithdrawReason.OTHER,
                otherReason = TextFieldState(),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageWithdrawScreenEnabledPreview() {
    ProovTheme {
        MyPageWithdrawScreen(
            uiState = MyPageWithdrawUiState(
                selectedReason = MyPageWithdrawReason.NOT_USING,
                isNoticeChecked = true,
            ),
            onAction = {},
        )
    }
}
