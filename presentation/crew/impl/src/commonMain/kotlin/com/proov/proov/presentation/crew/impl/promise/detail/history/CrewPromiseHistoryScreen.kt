package com.proov.proov.presentation.crew.impl.promise.detail.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.crew.impl.component.CrewLoadingFooter
import com.proov.proov.presentation.crew.impl.component.LoadMoreEffect
import com.proov.proov.presentation.crew.impl.promise.detail.history.component.CrewPromiseHistoryGroupHeader
import com.proov.proov.presentation.crew.impl.promise.detail.history.component.CrewPromiseHistoryGroupItem
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryGroupUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_history

@Composable
internal fun CrewPromiseHistoryRoute(
    navigateUp: () -> Unit,
    viewModel: CrewPromiseHistoryViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadGroups()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewPromiseHistorySideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
        }
    }

    CrewPromiseHistoryScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CrewPromiseHistoryAction.BackClick -> navigateUp()
                is CrewPromiseHistoryAction.GroupClick -> viewModel.toggleGroup(action.promiseId)
                CrewPromiseHistoryAction.LoadMore -> viewModel.loadMoreGroups()
                is CrewPromiseHistoryAction.GroupLoadMore -> viewModel.loadMoreRecords(action.promiseId)
            }
        },
    )
}

@Composable
private fun CrewPromiseHistoryScreen(
    uiState: CrewPromiseHistoryUiState,
    onAction: (CrewPromiseHistoryAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    listState.LoadMoreEffect(
        isLoadingMore = uiState.isLoadingMore,
        onLoadMore = { onAction(CrewPromiseHistoryAction.LoadMore) },
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_promise_detail_more_history),
            onClickBack = { onAction(CrewPromiseHistoryAction.BackClick) },
        )

        // 펼친 그룹의 끝을 알아야 기록을 이어 받을 수 있어 헤더와 기록을 각각 목록 항목으로 둔다
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            uiState.groups.forEachIndexed { index, group ->
                historyGroup(
                    group = group,
                    isFirst = index == 0,
                    onAction = onAction,
                )
            }

            if (uiState.isLoadingMore) {
                item(key = LOADING_FOOTER_KEY) {
                    CrewLoadingFooter()
                }
            }
        }
    }
}

private const val LOADING_FOOTER_KEY = "loading"

/** 그룹 헤더와, 펼쳤으면 그 기록을 목록 항목으로 더한다. 마지막 기록이 보이면 다음 기록을 부른다. */
private fun LazyListScope.historyGroup(
    group: CrewPromiseHistoryGroupUiModel,
    isFirst: Boolean,
    onAction: (CrewPromiseHistoryAction) -> Unit,
) {
    item(key = "group-${group.id}") {
        CrewPromiseHistoryGroupHeader(
            promiseName = group.promiseName,
            verificationCount = group.verificationCount,
            // 그룹 사이는 기록 사이보다 4dp 더 띄운다
            modifier = Modifier
                .padding(top = if (isFirst) 0.dp else 4.dp)
                .clickable { onAction(CrewPromiseHistoryAction.GroupClick(group.id)) },
        )
    }

    if (!group.isExpanded) return

    itemsIndexed(group.entries, key = { _, entry -> "entry-${group.id}-${entry.id}" }) { index, entry ->
        if (index == group.entries.lastIndex) {
            LaunchedEffect(entry.id) {
                onAction(CrewPromiseHistoryAction.GroupLoadMore(group.id))
            }
        }
        CrewPromiseHistoryGroupItem(entry = entry)
    }

    if (group.isLoadingMore) {
        item(key = "loading-${group.id}") {
            CrewLoadingFooter()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseHistoryScreenPreview() {
    ProovTheme {
        CrewPromiseHistoryScreen(
            uiState = CrewPromiseHistoryUiState(groups = CrewPromiseHistoryGroupUiModel.fakes()),
            onAction = {},
        )
    }
}
