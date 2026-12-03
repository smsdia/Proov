package com.proov.proov.presentation.home.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.component.HomeTopbar
import com.proov.proov.presentation.home.impl.component.calendar.HomeCalendarHeader
import com.proov.proov.presentation.home.impl.component.calendar.HomeCalendarWeek
import com.proov.proov.presentation.home.impl.component.crew.HomeCrewListItem
import com.proov.proov.presentation.home.impl.component.crew.HomeCrewTopbar
import com.proov.proov.presentation.home.impl.component.promiseinfo.HomeUserPromiseInfoCard
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate

@Composable
internal fun HomeRoute(
    viewModel: HomeViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        // TODO: 주 선택 UI 확정 후 연결
        onClickWeek = {},
        onSelectCrewFilter = viewModel::selectCrewFilter,
    )
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onClickWeek: () -> Unit,
    onSelectCrewFilter: (HomeCrewFilter) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeTopbar(
            isNotificationActive = true,
            onClickNotification = {},
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PromiseType.entries.forEach { type ->
                HomeUserPromiseInfoCard(
                    promiseType = type,
                    userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        HomeCalendarHeader(
            month = uiState.calendar.month,
            weekOfMonth = uiState.calendar.weekOfMonth,
            onClickWeek = onClickWeek,
            modifier = Modifier.align(Alignment.Start),
        )

        Spacer(modifier = Modifier.height(10.dp))

        HomeCalendarWeek(days = uiState.calendar.days)

        Spacer(modifier = Modifier.height(14.dp))

        HomeCrewTopbar(
            selectedFilter = uiState.selectedCrewFilter,
            counts = uiState.crewCounts,
            onSelectFilter = onSelectCrewFilter,
        )

        Spacer(modifier = Modifier.height(2.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = uiState.crews,
                key = { it.crewId },
            ) { crew ->
                HomeCrewListItem(
                    homeCrewUiModel = crew
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun HomeScreenPreview() {
    ProovTheme {
        HomeScreen(
            uiState = HomeUiState(
                calendar = HomeCalendarUiModel.from(LocalDate(2026, 12, 3)),
                crewCounts = persistentMapOf(
                    HomeCrewFilter.ALL to 2,
                    HomeCrewFilter.BEFORE_VERIFICATION to 1,
                    HomeCrewFilter.COMPLETED to 1,
                ),
                crews = persistentListOf(
                    HomeCrewUiModel(crewId = "1", title = "푸루루루부", subtitle = "개발하는 방"),
                    HomeCrewUiModel(crewId = "2", title = "아침 러닝", subtitle = "매일 6시 기상", isCompleted = true),
                ),
            ),
            onClickWeek = {},
            onSelectCrewFilter = {},
        )
    }
}
