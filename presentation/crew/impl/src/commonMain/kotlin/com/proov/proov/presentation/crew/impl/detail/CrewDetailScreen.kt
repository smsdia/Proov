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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailCheerBottomSheet
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailPromiseEmpty
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailPromiseTab
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailShareMenuOverlay
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailTodayHistory
import com.proov.proov.presentation.crew.impl.detail.component.CrewDetailTopbar
import com.proov.proov.presentation.crew.impl.detail.component.CrewPromiseItem
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewTodayHistoryUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.getString

private val HorizontalPadding = 20.dp

@Composable
internal fun CrewDetailRoute(
    crewId: String,
    navigateUp: () -> Unit,
    navigateToPromiseDetail: (String) -> Unit,
    viewModel: CrewDetailViewModel = assistedMetroViewModel<CrewDetailViewModel, CrewDetailViewModel.Factory> {
        create(crewId)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewDetailSideEffect.ShowSuccessSnackbar ->
                globalUiEventTrigger.showSnackbar(SnackbarState.Success(getString(sideEffect.message)))
        }
    }

    CrewDetailScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CrewDetailAction.BackClick -> navigateUp()
                CrewDetailAction.ShareClick -> viewModel.openShareMenu()
                CrewDetailAction.ShareMenuDismiss -> viewModel.dismissShareMenu()
                is CrewDetailAction.ShareMenuItemClick -> {
                    viewModel.dismissShareMenu()
                    // TODO: 멤버 관리 이동, 모임 종료, 모임 나가기 기능 연결
                }
                // TODO: 모임 더보기 메뉴 연결
                CrewDetailAction.MoreClick -> Unit
                is CrewDetailAction.FilterSelect -> viewModel.selectFilter(action.filter)
                is CrewDetailAction.PromiseClick -> navigateToPromiseDetail(action.promiseId)
                // TODO: 공약 생성 화면이 구현되면 이 모임을 선택한 상태로 이동
                CrewDetailAction.CrewPromiseCreateClick -> Unit
                is CrewDetailAction.CheerClick -> viewModel.openCheerBottomSheet(action.promiseId)
                is CrewDetailAction.CheerSelect -> viewModel.selectCheer(action.cheerType)
                CrewDetailAction.CheerBottomSheetDismiss -> viewModel.dismissCheerBottomSheet()
                CrewDetailAction.CheerSendClick -> viewModel.sendCheer()
            }
        },
    )
}

@Composable
private fun CrewDetailScreen(
    uiState: CrewDetailUiState,
    onAction: (CrewDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var shareIconBounds by remember { mutableStateOf<Rect?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        CrewDetailContent(
            uiState = uiState,
            onAction = onAction,
            onShareIconPositioned = { shareIconBounds = it },
        )

        CrewDetailShareMenuOverlay(
            visible = uiState.isShareMenuVisible,
            anchorBounds = shareIconBounds,
            memberCount = uiState.memberCount,
            onDismiss = { onAction(CrewDetailAction.ShareMenuDismiss) },
            onItemClick = { onAction(CrewDetailAction.ShareMenuItemClick(it)) },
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
    onShareIconPositioned: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CrewDetailTopbar(
            crewName = uiState.crewName,
            onClickBack = { onAction(CrewDetailAction.BackClick) },
            onClickShare = { onAction(CrewDetailAction.ShareClick) },
            onClickMore = { onAction(CrewDetailAction.MoreClick) },
            onShareIconPositioned = onShareIconPositioned,
        )

        // 오늘의 인증 내역과 탭은 스크롤되지 않는 고정 영역이다
        Column(modifier = Modifier.padding(horizontal = HorizontalPadding)) {
            Spacer(modifier = Modifier.height(4.dp))

            CrewDetailTodayHistory(histories = uiState.todayHistories)

            Spacer(modifier = Modifier.height(12.dp))

            CrewDetailPromiseTab(
                selectedFilter = uiState.selectedFilter,
                counts = uiState.promiseCounts,
                onSelectFilter = { onAction(CrewDetailAction.FilterSelect(it)) },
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
                        onClickPromise = { onAction(CrewDetailAction.PromiseClick(promise.promiseId)) },
                        onClickCertify = { /* TODO: 인증하기 기능 연결 */ },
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
                    CrewPromiseFilter.MINE to 2,
                    CrewPromiseFilter.FRIEND to 2,
                ),
                promises = CrewPromiseUiModel.fakes().filter { it.filter == CrewPromiseFilter.MINE }.toImmutableList(),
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
                    CrewPromiseFilter.MINE to 0,
                    CrewPromiseFilter.FRIEND to 2,
                ),
            ),
            onAction = {},
        )
    }
}
