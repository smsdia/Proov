package com.proov.proov.presentation.crew.impl.promise.verification.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailCheerBottomSheet
import com.proov.proov.presentation.crew.impl.promise.verification.component.CrewPromiseVerificationCamera
import com.proov.proov.presentation.crew.impl.promise.verification.detail.component.CrewPromiseVerificationDetailCheerCard
import com.proov.proov.presentation.crew.impl.promise.verification.detail.component.CrewPromiseVerificationDetailTopbar
import com.proov.proov.presentation.crew.impl.promise.verification.detail.component.CrewPromiseVerificationText
import com.proov.proov.presentation.crew.impl.promise.verification.detail.component.CrewPromiseVerificationUserInfo
import com.proov.proov.presentation.crew.impl.promise.verification.model.CrewPromiseVerificationDetailUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import org.jetbrains.compose.resources.getString
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member

@Composable
internal fun CrewPromiseVerificationDetailRoute(
    verificationId: String,
    navigateUp: () -> Unit,
    viewModel: CrewPromiseVerificationDetailViewModel =
        assistedMetroViewModel<CrewPromiseVerificationDetailViewModel, CrewPromiseVerificationDetailViewModel.Factory> {
            create(verificationId)
        },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadDetail()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewPromiseVerificationDetailSideEffect.ShowToast ->
                globalUiEventTrigger.showToast(getString(sideEffect.message))
            is CrewPromiseVerificationDetailSideEffect.CloseWithToast -> {
                globalUiEventTrigger.showToast(getString(sideEffect.message))
                navigateUp()
            }
            CrewPromiseVerificationDetailSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
        }
    }

    CrewPromiseVerificationDetailScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CrewPromiseVerificationDetailAction.BackClick -> navigateUp()
                CrewPromiseVerificationDetailAction.CheerClick -> viewModel.openCheerBottomSheet()
                is CrewPromiseVerificationDetailAction.CheerSelect -> viewModel.selectCheer(action.cheerType)
                CrewPromiseVerificationDetailAction.CheerBottomSheetDismiss -> viewModel.dismissCheerBottomSheet()
                CrewPromiseVerificationDetailAction.CheerSendClick -> viewModel.sendCheer()
            }
        },
    )
}

@Composable
private fun CrewPromiseVerificationDetailScreen(
    uiState: CrewPromiseVerificationDetailUiState,
    onAction: (CrewPromiseVerificationDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = uiState.detail

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = Proov.colors.neutral.n50,
            ),
    ) {
        CrewPromiseVerificationDetailTopbar(
            navigateUp = { onAction(CrewPromiseVerificationDetailAction.BackClick) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 20.dp),
        ) {
            CrewPromiseVerificationUserInfo(
                nickname = detail.nickname,
                isMe = detail.isMe,
                promiseDate = detail.promiseDate,
                promiseName = detail.promiseName,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (detail.imageUrl != null) {
                CrewPromiseVerificationCamera(
                    image = detail.imageUrl,
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (detail.verificationText != null) {
                CrewPromiseVerificationText(
                    verificationText = detail.verificationText,
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            CrewPromiseVerificationDetailCheerCard(
                isMe = detail.isMe,
                isCheerSent = detail.isCheerSent,
                cheers = detail.cheers,
                onClickCheer = { onAction(CrewPromiseVerificationDetailAction.CheerClick) },
            )
        }
    }

    if (uiState.isCheerBottomSheetVisible) {
        CrewDetailCheerBottomSheet(
            friendPromise = detail.promiseName,
            selectedCheerType = uiState.selectedCheerType,
            onClickCheer = { onAction(CrewPromiseVerificationDetailAction.CheerSelect(it)) },
            onClickSend = { onAction(CrewPromiseVerificationDetailAction.CheerSendClick) },
            onDismiss = { onAction(CrewPromiseVerificationDetailAction.CheerBottomSheetDismiss) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationDetailScreenPreview() {
    ProovTheme {
        CrewPromiseVerificationDetailScreen(
            uiState = CrewPromiseVerificationDetailUiState(
                detail = CrewPromiseVerificationDetailUiModel.fake(),
            ),
            onAction = {},
        )
    }
}
