package com.proov.proov.presentation.home.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.navigation.LocalBottomBarInset
import com.proov.proov.presentation.home.impl.component.HomeTopbar
import com.proov.proov.presentation.home.impl.component.calendar.HomeCalendarHeader
import com.proov.proov.presentation.home.impl.component.calendar.HomeCalendarWeek
import com.proov.proov.presentation.home.impl.component.crew.homeCrewSection
import com.proov.proov.presentation.home.impl.component.promiseinfo.HomeUserPromiseInfoCard
import com.proov.proov.presentation.home.impl.component.tutorial.HomeTutorialCard
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate

private val HorizontalPadding = 20.dp

@Composable
internal fun HomeRoute(
    onNotificationClick: () -> Unit,
    viewModel: HomeViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        bottomBarInset = LocalBottomBarInset.current,
        onAction = { action ->
            when (action) {
                HomeAction.NotificationClick -> onNotificationClick()
                // TODO: 주 선택 UI 확정 후 연결
                HomeAction.WeekClick -> Unit
                is HomeAction.CrewFilterSelect -> viewModel.selectCrewFilter(action.filter)
                is HomeAction.TutorialActionClick -> viewModel.onClickTutorialAction(action.action)
                // TODO: 공약 생성 화면 연결
                HomeAction.CreatePledgeClick -> Unit
            }
        },
    )
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    bottomBarInset: Dp = 0.dp,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 상단바와 카드는 스크롤되지 않는 고정 영역이다
        // 상단바는 화면 전체 너비 기준으로 자체 좌우 여백을 가지므로 카드 여백 밖에 둔다
        HomeTopbar(
            isNotificationActive = true,
            onClickNotification = { onAction(HomeAction.NotificationClick) },
        )

        Column(
            modifier = Modifier.padding(horizontal = HorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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

            // 리스트의 contentPadding 안에서는 스크롤된 아이템이 비치므로 간격은 고정 영역에 둔다
            Spacer(modifier = Modifier.height(15.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = HorizontalPadding,
                end = HorizontalPadding,
                bottom = bottomBarInset,
            ),
        ) {
            item(key = "calendar") {
                Column {
                    HomeCalendarHeader(
                        month = uiState.calendar.month,
                        weekOfMonth = uiState.calendar.weekOfMonth,
                        onClickWeek = { onAction(HomeAction.WeekClick) },
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    HomeCalendarWeek(days = uiState.calendar.days)

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            if (uiState.tutorials.isNotEmpty()) {
                item(key = "tutorial") {
                    HomeTutorialCard(
                        tutorials = uiState.tutorials,
                        onClickAction = { onAction(HomeAction.TutorialActionClick(it)) },
                    )
                }
            } else {
                homeCrewSection(
                    selectedFilter = uiState.selectedCrewFilter,
                    counts = uiState.crewCounts,
                    listType = uiState.crewListType,
                    crews = uiState.crews,
                    onSelectFilter = { onAction(HomeAction.CrewFilterSelect(it)) },
                    onClickCreatePledge = { onAction(HomeAction.CreatePledgeClick) },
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
            onAction = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun HomeScreenLoadingPreview() {
    ProovTheme {
        HomeScreen(
            uiState = HomeUiState(
                calendar = HomeCalendarUiModel.from(LocalDate(2026, 12, 3)),
                isCrewLoading = true,
            ),
            onAction = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun HomeScreenTutorialPreview() {
    ProovTheme {
        HomeScreen(
            uiState = HomeUiState(
                calendar = HomeCalendarUiModel.from(LocalDate(2026, 12, 3)),
                tutorials = HomeTutorialUiModel.listFrom(HomeTutorialStep.CREATE_PLEDGE),
            ),
            onAction = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun HomeScreenEmptyPreview() {
    ProovTheme {
        HomeScreen(
            uiState = HomeUiState(
                calendar = HomeCalendarUiModel.from(LocalDate(2026, 12, 3)),
            ),
            onAction = {},
        )
    }
}
