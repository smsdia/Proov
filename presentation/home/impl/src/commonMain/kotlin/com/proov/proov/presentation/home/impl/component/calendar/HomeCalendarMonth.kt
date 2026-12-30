package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarDayUiModel
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMonthUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/** 주 캘린더 줄을 세로로 늘어놓은 월 캘린더. 요일은 첫 줄에만 보인다. */
@Composable
internal fun HomeCalendarMonth(
    weeks: ImmutableList<ImmutableList<HomeCalendarDayUiModel>>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        weeks.forEachIndexed { index, days ->
            HomeCalendarWeek(
                days = days,
                showWeekday = index == 0,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarMonthPreview() {
    ProovTheme {
        HomeCalendarMonth(
            weeks = HomeCalendarMonthUiModel.from(YearMonth(2026, 12), today = LocalDate(2026, 12, 16)).weeks,
        )
    }
}
