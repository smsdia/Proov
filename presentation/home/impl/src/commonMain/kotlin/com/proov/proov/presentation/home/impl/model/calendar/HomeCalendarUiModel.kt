package com.proov.proov.presentation.home.impl.model.calendar

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal const val DAYS_IN_WEEK = 7
private const val THURSDAY_OFFSET = 3

/** 홈 캘린더의 표시 단위. */
internal enum class HomeCalendarMode { WEEK, MONTH }

/** @property isInMonth 월 캘린더에서 그 달의 날짜인지 여부. 다른 달 날짜는 흐리게 그리고 달성률을 칠하지 않는다 */
@Immutable
internal data class HomeCalendarDayUiModel(
    val dayOfMonth: Int,
    val level: ActivityLevel,
    val isToday: Boolean,
    val isInMonth: Boolean = true,
)

/** [date]가 속한 주의 월요일. */
internal fun mondayOf(
    date: LocalDate,
): LocalDate = date.minus(date.dayOfWeek.ordinal, DateTimeUnit.DAY)

/** [monday]에 시작하는 주가 속한 달. 주는 목요일이 속한 달로 센다. */
internal fun monthOfWeek(
    monday: LocalDate,
): YearMonth = monday.plus(THURSDAY_OFFSET, DateTimeUnit.DAY).yearMonth

/**
 * 월요일에 시작하는 한 주의 캘린더 표시 모델. 월과 주차는 그 주의 목요일이 속한 달을 기준으로 정한다.
 */
@Immutable
internal data class HomeCalendarUiModel(
    val month: Int,
    val weekOfMonth: Int,
    val days: ImmutableList<HomeCalendarDayUiModel>,
) {
    companion object {
        /** [date]가 속한 주를 [rates]의 날짜별 달성률로 칠한 표시 모델. 값이 없는 날은 0으로 본다. */
        fun from(
            date: LocalDate,
            today: LocalDate = date,
            rates: ImmutableMap<LocalDate, Int> = persistentMapOf(),
        ): HomeCalendarUiModel {
            val monday = mondayOf(date)
            val thursday = monday.plus(THURSDAY_OFFSET, DateTimeUnit.DAY)

            return HomeCalendarUiModel(
                month = thursday.month.number,
                weekOfMonth = (thursday.day - 1) / DAYS_IN_WEEK + 1,
                days = weekDays(monday, today, rates) { true },
            )
        }
    }
}

/**
 * 한 달의 캘린더 표시 모델. 그 달의 날짜가 하루라도 있는 주를 모두 넣어 4~6줄을 만든다.
 * 다른 달 날짜는 흐리게 그리고 칠하지 않는다.
 */
@Immutable
internal data class HomeCalendarMonthUiModel(
    val year: Int,
    val month: Int,
    val weeks: ImmutableList<ImmutableList<HomeCalendarDayUiModel>>,
) {
    companion object {
        /** [yearMonth]를 [rates]의 날짜별 달성률로 칠한 표시 모델. */
        fun from(
            yearMonth: YearMonth,
            today: LocalDate,
            rates: ImmutableMap<LocalDate, Int> = persistentMapOf(),
        ): HomeCalendarMonthUiModel {
            val weeks = generateSequence(mondayOf(yearMonth.firstDay)) { it.plus(DAYS_IN_WEEK, DateTimeUnit.DAY) }
                .takeWhile { it <= yearMonth.lastDay }
                .map { monday -> weekDays(monday, today, rates) { it.yearMonth == yearMonth } }
                .toList()

            return HomeCalendarMonthUiModel(
                year = yearMonth.year,
                month = yearMonth.month.number,
                weeks = weeks.toImmutableList(),
            )
        }
    }
}

private fun weekDays(
    monday: LocalDate,
    today: LocalDate,
    rates: ImmutableMap<LocalDate, Int>,
    isInMonth: (LocalDate) -> Boolean,
): ImmutableList<HomeCalendarDayUiModel> = List(DAYS_IN_WEEK) { index ->
    val date = monday.plus(index, DateTimeUnit.DAY)
    val inMonth = isInMonth(date)
    HomeCalendarDayUiModel(
        dayOfMonth = date.day,
        level = ActivityLevel.fromAchievementRate(
            rate = if (inMonth) rates[date] ?: 0 else 0,
            isFuture = date > today,
        ),
        isToday = date == today,
        isInMonth = inMonth,
    )
}.toImmutableList()
