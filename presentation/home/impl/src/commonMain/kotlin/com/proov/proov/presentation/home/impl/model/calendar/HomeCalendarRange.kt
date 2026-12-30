package com.proov.proov.presentation.home.impl.model.calendar

import androidx.compose.runtime.Immutable
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

// TODO: users/me에 가입일(joinedDate)이 추가되면 가입일까지로 교체
private const val MAX_PAST_MONTHS = 12

/**
 * 홈 캘린더가 넘길 수 있는 범위와 페이지 번호. 마지막 페이지가 이번 주(이번 달)이고 미래로는 넘기지 않는다.
 * 과거는 [today]에서 [MAX_PAST_MONTHS]개월 전이 속한 주와 그 주의 월요일이 속한 달까지다.
 */
@Immutable
internal data class HomeCalendarRange(val today: LocalDate) {
    private val thisMonday = mondayOf(today)
    private val firstMonday = mondayOf(today.minus(MAX_PAST_MONTHS, DateTimeUnit.MONTH))
    private val firstMonth = firstMonday.yearMonth

    /** 주 캘린더의 페이지 수. */
    val weekCount: Int = firstMonday.daysUntil(thisMonday) / DAYS_IN_WEEK + 1

    /** 오늘이 속한 달과 이번 주(목요일 기준)가 속한 달 중 늦은 달. 펼쳤을 때 오늘과 이번 주가 모두 보이게 한다. */
    val lastMonth: YearMonth = maxOf(today.yearMonth, monthOfWeek(thisMonday))

    /** 월 캘린더의 페이지 수. */
    val monthCount: Int = firstMonth.monthsUntil(lastMonth) + 1

    /** 주 캘린더 [page]번 페이지의 월요일. */
    fun mondayAt(
        page: Int,
    ): LocalDate = firstMonday.plus(page * DAYS_IN_WEEK, DateTimeUnit.DAY)

    /** 월 캘린더 [page]번 페이지의 달. */
    fun monthAt(
        page: Int,
    ): YearMonth = firstMonth.plus(page, DateTimeUnit.MONTH)

    /** [month]의 페이지. 범위 밖이면 가까운 끝 페이지다. */
    fun monthPageOf(
        month: YearMonth,
    ): Int = firstMonth.monthsUntil(month).coerceIn(0, monthCount - 1)
}

/** 날짜별 달성률을 불러올 기간. 오늘 이후는 값이 없으므로 잘라 내고, 시작일이 오늘 이후이면 `null`이다. */
internal fun achievementRangeOf(
    start: LocalDate,
    end: LocalDate,
    today: LocalDate,
): ClosedRange<LocalDate>? = if (start > today) null else start..minOf(end, today)

/** 주 캘린더 한 페이지가 보여 주는 기간. */
internal fun weekRangeOf(
    monday: LocalDate,
): ClosedRange<LocalDate> = monday..monday.plus(DAYS_IN_WEEK - 1, DateTimeUnit.DAY)

/** 월 캘린더 한 페이지에서 달성률을 칠하는 기간. 다른 달 날짜는 칠하지 않으므로 그 달의 1일부터 말일까지다. */
internal fun monthRangeOf(
    month: YearMonth,
): ClosedRange<LocalDate> = month.firstDay..month.lastDay
