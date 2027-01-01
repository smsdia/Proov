package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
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
import com.proov.proov.presentation.crew.impl.component.CrewInviteCodeBottomSheet
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailCheerBottomSheet
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailOngoingOnlyFilter
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailPromiseEmpty
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailPromiseTab
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailShareMenuOverlay
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailTodayHistory
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailTopbar
import com.proov.proov.presentation.crew.impl.detail.component.CrewEndDialog
import com.proov.proov.presentation.crew.impl.detail.component.CrewLeaveBottomSheet
import com.proov.proov.presentation.crew.impl.detail.component.CrewPromiseItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import org.jetbrains.compose.resources.getString
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_sent
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member

private val HorizontalPadding = 20.dp

@Composable
internal fun CrewDetailRoute(
    crewId: String,
    navigateUp: () -> Unit,
    navigateToPromiseDetail: (String) -> Unit,
    navigateToPromiseVerification: (String) -> Unit,
    navigateToVerificationDetail: (String) -> Unit,
    navigateToMember: (String) -> Unit,
    navigateToPromiseCreate: () -> Unit,
    navigateToCrewList: () -> Unit,
    viewModel: CrewDetailViewModel = assistedMetroViewModel<CrewDetailViewModel, CrewDetailViewModel.Factory> {
        create(crewId)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadDetail()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewDetailSideEffect.ShowCheerSentSnackbar -> {
                val cheerLabel = getString(sideEffect.cheerType.label)
                globalUiEventTrigger.showSnackbar(
                    SnackbarState.Success(getString(Res.string.crew_detail_cheer_sent, cheerLabel)),
                )
            }
            is CrewDetailSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            CrewDetailSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
            CrewDetailSideEffect.NavigateToCrewList -> navigateToCrewList()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CrewDetailScreen(
            uiState = uiState,
            onAction = { action ->
                when (action) {
                    CrewDetailAction.BackClick -> navigateUp()
                    CrewDetailAction.MemberManageClick -> navigateToMember(crewId)
                    CrewDetailAction.EndCrewConfirm -> viewModel.endCrew()
                    CrewDetailAction.LeaveConfirm -> viewModel.leaveCrew()
                    is CrewDetailAction.FilterSelect -> viewModel.selectFilter(action.filter)
                    is CrewDetailAction.OngoingOnlyToggle -> viewModel.toggleOngoingOnly(action.checked)
                    is CrewDetailAction.PromiseClick -> navigateToPromiseDetail(action.promiseId)
                    is CrewDetailAction.TodayHistoryClick -> navigateToVerificationDetail(action.verificationId)
                    is CrewDetailAction.VerifyClick -> navigateToPromiseVerification(action.promiseId)
                    CrewDetailAction.CrewPromiseCreateClick -> navigateToPromiseCreate()
                    is CrewDetailAction.CheerClick -> viewModel.openCheerBottomSheet(action.promiseId)
                    is CrewDetailAction.CheerSelect -> viewModel.selectCheer(action.cheerType)
                    CrewDetailAction.CheerBottomSheetDismiss -> viewModel.dismissCheerBottomSheet()
                    CrewDetailAction.CheerSendClick -> viewModel.sendCheer()
                    CrewDetailAction.InviteClick -> viewModel.openInviteSheet()
                    CrewDetailAction.InviteSheetDismiss -> viewModel.dismissInviteSheet()
                    CrewDetailAction.InviteCodeReissue -> viewModel.reissueInviteCode()
                    CrewDetailAction.LeaveClick -> viewModel.openLeaveSheet()
                    CrewDetailAction.LeaveSheetDismiss -> viewModel.dismissLeaveSheet()
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isManaging)
    }
}

@Composable
private fun CrewDetailScreen(
    uiState: CrewDetailUiState,
    onAction: (CrewDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    screenState: CrewDetailScreenState = rememberCrewDetailScreenState(),
) {
    Box(modifier = modifier.fillMaxSize()) {
        CrewDetailContent(
            uiState = uiState,
            onAction = onAction,
            onShareClick = { onAction(CrewDetailAction.InviteClick) },
            onMoreClick = screenState::openShareMenu,
            onMoreIconPositioned = screenState::updateMoreIconBounds,
        )

        CrewDetailShareMenuOverlay(
            visible = screenState.isShareMenuVisible,
            anchorBounds = screenState.moreIconBounds,
            items = uiState.shareMenuItems,
            memberCount = uiState.memberCount,
            onDismiss = screenState::closeShareMenu,
            onItemClick = { item ->
                screenState.closeShareMenu()
                when (item) {
                    CrewShareMenuItem.MEMBER_MANAGE -> onAction(CrewDetailAction.MemberManageClick)
                    CrewShareMenuItem.END_CREW -> screenState.openEndDialog()
                    CrewShareMenuItem.LEAVE_CREW -> {
                        screenState.resetLeaveCheck()
                        onAction(CrewDetailAction.LeaveClick)
                    }
                }
            },
        )
    }

    uiState.inviteCode?.let { inviteCode ->
        CrewInviteCodeBottomSheet(
            crewName = uiState.crewName,
            inviteCode = inviteCode,
            onDismiss = { onAction(CrewDetailAction.InviteSheetDismiss) },
            onReissue = { onAction(CrewDetailAction.InviteCodeReissue) }.takeIf { uiState.isViewerLeader },
            message = uiState.inviteSheetMessage,
        )
    }

    if (screenState.isEndDialogVisible) {
        CrewEndDialog(
            onConfirm = {
                screenState.closeEndDialog()
                onAction(CrewDetailAction.EndCrewConfirm)
            },
            onDismiss = screenState::closeEndDialog,
        )
    }

    uiState.leaveSummary?.let { summary ->
        CrewLeaveBottomSheet(
            crewName = uiState.crewName,
            summary = summary,
            isChecked = screenState.isLeaveChecked,
            onToggleCheck = screenState::toggleLeaveCheck,
            onConfirm = { onAction(CrewDetailAction.LeaveConfirm) },
            onDismiss = { onAction(CrewDetailAction.LeaveSheetDismiss) },
        )
    }

    uiState.cheerTargetPromise?.let { promise ->
        CrewDetailCheerBottomSheet(
            friendPromise = promise.title,
            selectedCheerType = uiState.selectedCheerType,
            onClickCheer = { onAction(CrewDetailAction.CheerSelect(it)) },
            onClickSend = { onAction(CrewDetailAction.CheerSendClick) },
            onDismiss = { onAction(CrewDetailAction.CheerBottomSheetDismiss) },
        )
    }
}

@Composable
private fun CrewDetailContent(
    uiState: CrewDetailUiState,
    onAction: (CrewDetailAction) -> Unit,
    onShareClick: () -> Unit,
    onMoreClick: () -> Unit,
    onMoreIconPositioned: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CrewDetailTopbar(
            crewName = uiState.crewName,
            onClickBack = { onAction(CrewDetailAction.BackClick) },
            onClickShare = onShareClick,
            onClickMore = onMoreClick,
            onMoreIconPositioned = onMoreIconPositioned,
        )

        // 오늘의 인증 내역과 탭은 스크롤되지 않는 고정 영역이다
        Column(modifier = Modifier.padding(horizontal = HorizontalPadding)) {
            Spacer(modifier = Modifier.height(4.dp))

            CrewDetailTodayHistory(
                histories = uiState.todayHistories,
                onClickHistory = { onAction(CrewDetailAction.TodayHistoryClick(it)) },
            )

            Spacer(modifier = Modifier.height(12.dp))

            CrewDetailPromiseTab(
                selectedFilter = uiState.selectedFilter,
                counts = uiState.promiseCounts,
                onSelectFilter = { onAction(CrewDetailAction.FilterSelect(it)) },
            )

            Spacer(modifier = Modifier.height(12.dp))

            CrewDetailOngoingOnlyFilter(
                checked = uiState.isOngoingOnly,
                onCheckedChange = { onAction(CrewDetailAction.OngoingOnlyToggle(it)) },
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (uiState.promises.isEmpty()) {
            CrewDetailPromiseEmpty(
                modifier = Modifier
                    .padding(top = 40.dp)
                    .navigationBarsPadding(),
                onClickCrewPromiseCreate = { onAction(CrewDetailAction.CrewPromiseCreateClick) },
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = HorizontalPadding,
                    end = HorizontalPadding,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = uiState.promises, key = { it.promiseId }) { promise ->
                    CrewPromiseItem(
                        promise = promise,
                        onClickPromise = if (promise.filter == CrewDetailPromiseFilter.MINE) {
                            { onAction(CrewDetailAction.PromiseClick(promise.promiseId)) }
                        } else {
                            null
                        },
                        onClickVerify = { onAction(CrewDetailAction.VerifyClick(promise.promiseId)) },
                        onClickCheer = { onAction(CrewDetailAction.CheerClick(promise.promiseId)) },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailScreenPreview() {
    ProovTheme {
        CrewDetailScreen(
            uiState = CrewDetailUiState(
                crewName = "푸루루루부",
                todayHistories = CrewTodayHistoryUiModel.fakes(),
                promiseCounts = persistentMapOf(
                    CrewDetailPromiseFilter.MINE to 2,
                    CrewDetailPromiseFilter.FRIEND to 2,
                ),
                promisesByFilter = CrewPromiseUiModel.fakes()
                    .groupBy { it.filter }
                    .mapValues { it.value.toImmutableList() }
                    .toImmutableMap(),
            ),
            onAction = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailScreenEmptyPreview() {
    ProovTheme {
        CrewDetailScreen(
            uiState = CrewDetailUiState(
                crewName = "푸루루루부",
                todayHistories = CrewTodayHistoryUiModel.fakes(),
                promiseCounts = persistentMapOf(
                    CrewDetailPromiseFilter.MINE to 0,
                    CrewDetailPromiseFilter.FRIEND to 2,
                ),
            ),
            onAction = {},
        )
    }
}
