package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.compose.foundation.layout.Box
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
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailDeleteBottomSheet
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoCard
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoMoreBottomSheet
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTab
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabCheerContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabInfoContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabVerificationContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailTopbar
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailMoreMenu
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailTab
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseProgressUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseSummaryUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewReceivedCheerUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import org.jetbrains.compose.resources.getString
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member

private val HorizontalPadding = 20.dp

@Composable
internal fun CrewPromiseDetailRoute(
    promiseId: String,
    navigateUp: () -> Unit,
    navigateToHistory: () -> Unit,
    navigateToReminder: (String) -> Unit,
    navigateToEdit: (String) -> Unit,
    navigateToVerificationDetail: (String) -> Unit,
    viewModel: CrewPromiseDetailViewModel =
        assistedMetroViewModel<CrewPromiseDetailViewModel, CrewPromiseDetailViewModel.Factory,> {
            create(promiseId)
        },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadPromise()
        viewModel.loadVerifications()
        viewModel.loadCheers()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewPromiseDetailSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            is CrewPromiseDetailSideEffect.CloseWithToast -> {
                globalUiEventTrigger.showToast(getString(sideEffect.message))
                navigateUp()
            }
            CrewPromiseDetailSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CrewPromiseDetailScreen(
            uiState = uiState,
            onAction = { action ->
                when (action) {
                    CrewPromiseDetailAction.BackClick -> navigateUp()
                    is CrewPromiseDetailAction.MoreMenuClick -> when (action.menu) {
                        CrewPromiseDetailMoreMenu.HISTORY -> navigateToHistory()
                        CrewPromiseDetailMoreMenu.REMINDER -> navigateToReminder(promiseId)
                        CrewPromiseDetailMoreMenu.EDIT -> navigateToEdit(promiseId)
                        CrewPromiseDetailMoreMenu.DELETE -> viewModel.openDeleteSheet()
                    }
                    CrewPromiseDetailAction.DeleteSheetDismiss -> viewModel.dismissDeleteSheet()
                    CrewPromiseDetailAction.DeleteConfirm -> viewModel.deletePromise()
                    is CrewPromiseDetailAction.VerificationClick -> navigateToVerificationDetail(action.verificationId)
                    CrewPromiseDetailAction.VerificationLoadMore -> viewModel.loadMoreVerifications()
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isDeleting)
    }
}

@Composable
private fun CrewPromiseDetailScreen(
    uiState: CrewPromiseDetailUiState,
    onAction: (CrewPromiseDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    screenState: CrewPromiseDetailScreenState = rememberCrewPromiseDetailScreenState(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        CrewPromiseDetailTopbar(
            onClickBack = { onAction(CrewPromiseDetailAction.BackClick) },
            onClickMore = screenState::openMoreSheet,
            isMe = uiState.canOpenMore,
        )

        // 달성 요약과 탭은 스크롤되지 않는 고정 영역이다
        Column(
            modifier = Modifier.padding(horizontal = HorizontalPadding),
        ) {
            CrewPromiseDetailInfoCard(summary = uiState.summary)

            Spacer(modifier = Modifier.height(20.dp))

            CrewPromiseDetailInfoTab(
                selectedTab = screenState.selectedTab,
                verificationCount = uiState.verificationCount,
                cheerCount = uiState.cheerTotalCount,
                onSelectTab = screenState::selectTab,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (screenState.selectedTab) {
            CrewPromiseDetailTab.INFO -> CrewPromiseDetailInfoTabInfoContent(
                info = uiState.info,
                // 받는 중에는 받은 응원 탭처럼 남은 영역의 가운데에 로딩을 보인다
                modifier = (
                    if (uiState.info == null) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.verticalScroll(rememberScrollState())
                    }
                    ).padding(horizontal = HorizontalPadding, vertical = 12.dp),
            )

            CrewPromiseDetailTab.VERIFICATION -> CrewPromiseDetailInfoTabVerificationContent(
                verifications = uiState.verifications,
                ownerNickname = uiState.ownerNickname,
                isMine = uiState.summary?.isMine == true,
                isLoadingMore = uiState.isLoadingMoreVerifications,
                onClickVerification = { onAction(CrewPromiseDetailAction.VerificationClick(it)) },
                onLoadMore = { onAction(CrewPromiseDetailAction.VerificationLoadMore) },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = HorizontalPadding),
            )

            CrewPromiseDetailTab.CHEER -> CrewPromiseDetailInfoTabCheerContent(
                cheers = uiState.cheers,
                isLoading = uiState.isLoadingCheers,
                // 받는 중이거나 비어 있으면 인증 내역 탭처럼 남은 영역의 가운데에 보인다
                modifier = (
                    if (uiState.cheers.isEmpty()) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.verticalScroll(rememberScrollState())
                    }
                    ).padding(horizontal = HorizontalPadding),
            )
        }
    }

    uiState.deletePreview?.let { preview ->
        CrewPromiseDetailDeleteBottomSheet(
            promiseName = preview.promiseName,
            verificationCount = preview.verificationCount,
            isChecked = screenState.isDeleteChecked,
            onToggleCheck = screenState::toggleDeleteCheck,
            onConfirm = { onAction(CrewPromiseDetailAction.DeleteConfirm) },
            onDismiss = { onAction(CrewPromiseDetailAction.DeleteSheetDismiss) },
        )
    }

    val info = uiState.info
    if (screenState.isMoreSheetVisible && info != null) {
        CrewPromiseDetailInfoMoreBottomSheet(
            promiseName = uiState.summary?.promiseName.orEmpty(),
            info = info,
            verificationCount = uiState.verificationCount,
            onClickMenu = {
                screenState.closeMoreSheet()
                if (it == CrewPromiseDetailMoreMenu.DELETE) screenState.resetDeleteCheck()
                onAction(CrewPromiseDetailAction.MoreMenuClick(it))
            },
            onDismiss = screenState::closeMoreSheet,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailScreenPreview() {
    ProovTheme {
        CrewPromiseDetailScreen(
            uiState = CrewPromiseDetailUiState(
                summary = CrewPromiseSummaryUiModel(
                    crewId = "G1",
                    crewName = "푸루루루부",
                    promiseName = "매일 30분 독서",
                    isMine = true,
                    endedDate = null,
                    progress = CrewPromiseProgressUiModel(
                        achievementRate = 60,
                        verifiedCount = 12,
                        streakDays = 5,
                        goalCount = 20,
                    ),
                    remainingRevisionCount = 3,
                ),
                ownerNickname = "달리는 판다",
                verificationCount = 12,
                info = CrewPromiseDetailInfoUiModel.fake(),
                verifications = CrewPromiseDetailVerificationUiModel.fakes(),
                cheers = CrewReceivedCheerUiModel.fakes(),
            ),
            onAction = {},
        )
    }
}
