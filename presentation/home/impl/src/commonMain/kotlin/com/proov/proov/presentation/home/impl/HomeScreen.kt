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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.navigation.LocalBottomBarInset
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.home.impl.component.HomeTopbar
import com.proov.proov.presentation.home.impl.component.calendar.HomeCalendar
import com.proov.proov.presentation.home.impl.component.promise.homePromiseSection
import com.proov.proov.presentation.home.impl.component.promiseinfo.HomeUserPromiseInfoCard
import com.proov.proov.presentation.home.impl.component.tutorial.HomeTutorialCard
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_load_retry

private val HorizontalPadding = 20.dp

/**
 * 홈 탭. 화면이 보일 때마다 전체를 다시 불러온다.
 *
 * @param navigateToCrewCreate 모임 만들기로 간다. 인자가 `true`이면 초대 코드 입력 다이얼로그로 시작한다
 */
@Composable
internal fun HomeRoute(
    navigateToNotification: () -> Unit,
    navigateToCrewDetail: (crewId: String) -> Unit,
    navigateToCrewCreate: (startWithInviteCode: Boolean) -> Unit,
    navigateToPromiseCreate: () -> Unit,
    navigateToCrewTab: () -> Unit,
    viewModel: HomeViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.load()
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is HomeSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            is HomeSideEffect.ShowRetrySnackbar -> globalUiEventTrigger.showSnackbar(
                SnackbarState.Error(
                    message = getString(sideEffect.message),
                    actionLabel = getString(Res.string.home_load_retry),
                    onAction = viewModel::load,
                ),
            )
        }
    }

    HomeScreen(
        uiState = uiState,
        bottomBarInset = LocalBottomBarInset.current,
        onAction = { action ->
            when (action) {
                HomeAction.NotificationClick -> navigateToNotification()
                is HomeAction.CalendarHeaderClick -> viewModel.toggleCalendarMode(action.visibleMonday)
                is HomeAction.CalendarRangeShow -> viewModel.showCalendarRange(action.range)
                is HomeAction.PromiseFilterSelect -> viewModel.selectPromiseFilter(action.filter)
                is HomeAction.PromiseClick -> navigateToCrewDetail(action.crewId)
                is HomeAction.TutorialActionClick -> when (action.action) {
                    HomeTutorialAction.CREATE_CREW -> navigateToCrewCreate(false)
                    HomeTutorialAction.ENTER_INVITE_CODE -> navigateToCrewCreate(true)
                    HomeTutorialAction.CREATE_PLEDGE -> navigateToPromiseCreate()
                    HomeTutorialAction.VERIFY -> navigateToCrewTab()
                }
                HomeAction.CreatePledgeClick -> navigateToPromiseCreate()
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
                        today = uiState.today,
                        userPromiseInfoUiModel = uiState.promiseInfo,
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
                    HomeCalendar(
                        today = uiState.today,
                        mode = uiState.calendarMode,
                        expandedMonth = uiState.expandedMonth,
                        rates = uiState.achievementRates,
                        onClickHeader = { onAction(HomeAction.CalendarHeaderClick(it)) },
                        onShowRange = { onAction(HomeAction.CalendarRangeShow(it)) },
                    )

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
                homePromiseSection(
                    selectedFilter = uiState.selectedPromiseFilter,
                    counts = uiState.promiseCounts,
                    listType = uiState.promiseListType,
                    promises = uiState.promises,
                    onSelectFilter = { onAction(HomeAction.PromiseFilterSelect(it)) },
                    onClickPromise = { onAction(HomeAction.PromiseClick(it.crewId)) },
                    onClickCreatePledge = { onAction(HomeAction.CreatePledgeClick) },
                )
            }
        }
    }
}

private val PreviewToday = LocalDate(2026, 12, 3)

@Composable
@Preview(showBackground = true)
private fun HomeScreenPreview() {
    ProovTheme {
        HomeScreen(
            uiState = HomeUiState(
                today = PreviewToday,
                promiseInfo = HomeUserPromiseInfoUiModel(
                    weeklyAchievementRate = 43,
                    todayVerifiedPromiseCount = 1,
                ),
                achievementRates = persistentMapOf(LocalDate(2026, 11, 30) to 100, LocalDate(2026, 12, 1) to 50),
                promiseCounts = persistentMapOf(
                    HomePromiseFilter.ALL to 2,
                    HomePromiseFilter.BEFORE_VERIFICATION to 1,
                    HomePromiseFilter.COMPLETED to 1,
                ),
                allPromises = persistentListOf(
                    HomePromiseUiModel("1", "책 읽기", "1", "매일 한 걸음", isCompleted = false),
                    HomePromiseUiModel("2", "아침 러닝", "2", "매일 6시 기상", isCompleted = true),
                ),
                isOnboardingLoaded = true,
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
            uiState = HomeUiState(today = PreviewToday),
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
                today = PreviewToday,
                isOnboardingLoaded = true,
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
                today = PreviewToday,
                allPromises = persistentListOf(),
                isOnboardingLoaded = true,
            ),
            onAction = {},
        )
    }
}
