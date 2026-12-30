package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarDayUiModel
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringArrayResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_day_of_week

/** 월요일부터 일요일까지 한 줄. 월 캘린더의 둘째 줄부터는 [showWeekday]를 끄고 요일을 생략한다. */
@Composable
internal fun HomeCalendarWeek(
    days: ImmutableList<HomeCalendarDayUiModel>,
    modifier: Modifier = Modifier,
    showWeekday: Boolean = true,
) {
    val weekdays = stringArrayResource(Res.array.home_day_of_week)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        days.forEachIndexed { index, day ->
            HomeCalendarItem(
                isSelected = day.isToday,
                weekday = weekdays[index].takeIf { showWeekday },
                date = day.dayOfMonth.toString(),
                level = day.level,
                isDimmed = !day.isInMonth,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarWeekPreview() {
    ProovTheme {
        HomeCalendarWeek(days = HomeCalendarUiModel.from(LocalDate(2026, 12, 3)).days)
    }
}
