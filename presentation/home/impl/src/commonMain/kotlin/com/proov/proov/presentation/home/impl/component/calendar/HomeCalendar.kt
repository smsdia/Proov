package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMode
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMonthUiModel
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarRange
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.calendar.monthRangeOf
import com.proov.proov.presentation.home.impl.model.calendar.weekRangeOf
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_calendar_month_title
import proov.presentation.home.impl.generated.resources.home_calendar_week_title

/**
 * 좌우로 넘기는 홈 캘린더. 주 모드는 이번 주, 월 모드는 [expandedMonth]에서 시작하고 미래로는 넘기지 않는다.
 * 페이지가 멈추면 [onShowRange]로 그 페이지의 기간을 알려 달성률을 불러오게 한다.
 *
 * @param onClickHeader 제목을 누르면 지금 보고 있는 주의 월요일을 넘긴다. 월 모드에서는 의미 없는 값이다
 */
@Composable
internal fun HomeCalendar(
    today: LocalDate,
    mode: HomeCalendarMode,
    expandedMonth: YearMonth?,
    rates: ImmutableMap<LocalDate, Int>,
    onClickHeader: (visibleMonday: LocalDate) -> Unit,
    onShowRange: (ClosedRange<LocalDate>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val range = remember(today) { HomeCalendarRange(today) }
    val currentOnShowRange by rememberUpdatedState(onShowRange)

    Column(modifier = modifier.animateContentSize()) {
        // 모드·오늘이 바뀌면 페이저 초기화
        key(mode, range) {
            when (mode) {
                HomeCalendarMode.WEEK -> {
                    val pagerState = rememberPagerState(initialPage = range.weekCount - 1) { range.weekCount }
                    val visibleWeek = HomeCalendarUiModel.from(range.mondayAt(pagerState.currentPage))
                    ReportSettledPage(pagerState) { page -> currentOnShowRange(weekRangeOf(range.mondayAt(page))) }

                    HomeCalendarHeader(
                        title = stringResource(
                            Res.string.home_calendar_week_title,
                            visibleWeek.month,
                            visibleWeek.weekOfMonth,
                        ),
                        isExpanded = false,
                        onClick = { onClickHeader(range.mondayAt(pagerState.currentPage)) },
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) { page ->
                        HomeCalendarWeek(days = HomeCalendarUiModel.from(range.mondayAt(page), today, rates).days)
                    }
                }

                HomeCalendarMode.MONTH -> {
                    val initialPage = range.monthPageOf(expandedMonth ?: range.lastMonth)
                    val pagerState = rememberPagerState(initialPage = initialPage) { range.monthCount }
                    val visibleMonth = range.monthAt(pagerState.currentPage)
                    ReportSettledPage(pagerState) { page -> currentOnShowRange(monthRangeOf(range.monthAt(page))) }

                    HomeCalendarHeader(
                        title = stringResource(
                            Res.string.home_calendar_month_title,
                            visibleMonth.year,
                            visibleMonth.month.number,
                        ),
                        isExpanded = true,
                        onClick = { onClickHeader(range.mondayAt(range.weekCount - 1)) },
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) { page ->
                        HomeCalendarMonth(
                            weeks = HomeCalendarMonthUiModel.from(range.monthAt(page), today, rates).weeks
                        )
                    }
                }
            }
        }
    }
}

/** 페이지가 멈췄을 때만 보내는 페이지 알림. 넘기는 도중에는 보내지 않는다. */
@Composable
private fun ReportSettledPage(
    pagerState: PagerState,
    onSettled: (Int) -> Unit,
) {
    val currentOnSettled by rememberUpdatedState(onSettled)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { currentOnSettled(it) }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarWeekModePreview() {
    ProovTheme {
        HomeCalendar(
            today = LocalDate(2026, 12, 16),
            mode = HomeCalendarMode.WEEK,
            expandedMonth = null,
            rates = persistentMapOf(LocalDate(2026, 12, 14) to 100, LocalDate(2026, 12, 15) to 40),
            onClickHeader = {},
            onShowRange = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarMonthModePreview() {
    ProovTheme {
        HomeCalendar(
            today = LocalDate(2026, 12, 16),
            mode = HomeCalendarMode.MONTH,
            expandedMonth = YearMonth(2026, 12),
            rates = persistentMapOf(LocalDate(2026, 12, 1) to 80, LocalDate(2026, 12, 15) to 30),
            onClickHeader = {},
            onShowRange = {},
        )
    }
}
