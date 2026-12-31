package com.proov.proov.presentation.crew.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.navigation.LocalBottomBarInset
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.crew.impl.component.CrewCompletedItem
import com.proov.proov.presentation.crew.impl.component.CrewInProgressItem
import com.proov.proov.presentation.crew.impl.component.CrewLoadingFooter
import com.proov.proov.presentation.crew.impl.component.CrewMainTabTopbar
import com.proov.proov.presentation.crew.impl.component.CrewTopbar
import com.proov.proov.presentation.crew.impl.component.LoadMoreEffect
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_completed_notice

private val HorizontalPadding = 20.dp

private const val LOADING_FOOTER_KEY = "loading_footer"

@Composable
internal fun CrewRoute(
    navigateToCrewDetail: (String) -> Unit,
    viewModel: CrewViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadCrews()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is CrewSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
        }
    }

    val bottomBarInset = LocalBottomBarInset.current

    CrewScreen(
        uiState = uiState,
        bottomBarInset = bottomBarInset,
        onFilterSelect = viewModel::selectFilter,
        onCrewClick = navigateToCrewDetail,
        onLoadMore = viewModel::loadMoreCrews,
    )
}

@Composable
private fun CrewScreen(
    uiState: CrewUiState,
    onFilterSelect: (CrewFilter) -> Unit,
    onCrewClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    bottomBarInset: Dp = 0.dp,
) {
    // 탭마다 목록 길이가 달라 스크롤 위치를 따로 둔다
    val listStates = CrewFilter.entries.associateWith { rememberLazyListState() }
    val listState = listStates.getValue(uiState.selectedFilter)
    listState.LoadMoreEffect(
        isLoadingMore = uiState.isLoadingMore,
        onLoadMore = onLoadMore,
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        CrewMainTabTopbar(
            modifier = Modifier.padding(horizontal = HorizontalPadding)
        )

        CrewTopbar(
            selectedFilter = uiState.selectedFilter,
            counts = uiState.crewCounts,
            onSelectFilter = onFilterSelect,
            modifier = Modifier.padding(horizontal = HorizontalPadding),
        )

        if (uiState.selectedFilter == CrewFilter.COMPLETED) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(Res.string.crew_completed_notice),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n400,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(
                start = HorizontalPadding,
                end = HorizontalPadding,
                top = if (uiState.selectedFilter == CrewFilter.COMPLETED) 12.dp else 10.dp,
                bottom = bottomBarInset,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = uiState.crews, key = { it.crewId }) { crew ->
                if (crew.isCompleted) {
                    CrewCompletedItem(crew = crew)
                } else {
                    CrewInProgressItem(crew = crew, onClick = { onCrewClick(crew.crewId) })
                }
            }

            if (uiState.isLoadingMore) {
                item(key = LOADING_FOOTER_KEY) {
                    CrewLoadingFooter()
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun CrewScreenPreview() {
    ProovTheme {
        CrewScreen(
            uiState = previewUiState(CrewFilter.IN_PROGRESS),
            onFilterSelect = {},
            onCrewClick = {},
            onLoadMore = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun CrewScreenCompletedPreview() {
    ProovTheme {
        CrewScreen(
            uiState = previewUiState(CrewFilter.COMPLETED),
            onFilterSelect = {},
            onCrewClick = {},
            onLoadMore = {},
        )
    }
}

private fun previewUiState(
    filter: CrewFilter,
) = CrewUiState(
    selectedFilter = filter,
    crewsByFilter = previewCrewsByFilter,
    crewCounts = previewCrewsByFilter.mapValues { it.value.size }.toImmutableMap(),
)

private val previewCrewsByFilter = CrewUiModel.fakes()
    .groupBy { if (it.isCompleted) CrewFilter.COMPLETED else CrewFilter.IN_PROGRESS }
    .mapValues { it.value.toImmutableList() }
    .toImmutableMap()
