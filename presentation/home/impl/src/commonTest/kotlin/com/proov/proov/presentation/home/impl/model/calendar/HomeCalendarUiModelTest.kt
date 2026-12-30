package com.proov.proov.presentation.home.impl.model.calendar

import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeCalendarUiModelTest {
    @Test
    fun `주 시작은 월요일이고 오늘 이후는 FUTURE이며 지난 날은 달성률로 칠한다`() {
        val model = HomeCalendarUiModel.from(
            date = LocalDate(2026, 12, 3),
            today = LocalDate(2026, 12, 3),
            rates = persistentMapOf(LocalDate(2026, 11, 30) to 100, LocalDate(2026, 12, 1) to 25),
        )

        assertEquals(listOf(30, 1, 2, 3, 4, 5, 6), model.days.map { it.dayOfMonth })
        assertEquals(listOf(false, false, false, true, false, false, false), model.days.map { it.isToday })
        assertEquals(
            listOf(
                ActivityLevel.LEVEL_4,
                ActivityLevel.LEVEL_1,
                ActivityLevel.NONE,
                ActivityLevel.NONE,
                ActivityLevel.FUTURE,
                ActivityLevel.FUTURE,
                ActivityLevel.FUTURE,
            ),
            model.days.map { it.level },
        )
    }

    @Test
    fun `월요일에서 일요일까지 같은 주로 계산한다`() {
        val monday = HomeCalendarUiModel.from(LocalDate(2026, 11, 30))
        val sunday = HomeCalendarUiModel.from(LocalDate(2026, 12, 6))

        assertEquals(monday.days.map { it.dayOfMonth }, sunday.days.map { it.dayOfMonth })
        assertEquals(12 to 1, monday.month to monday.weekOfMonth)
        assertEquals(12 to 1, sunday.month to sunday.weekOfMonth)
    }

    @Test
    fun `목요일이 이전 달에 있으면 이전 달의 주차다`() {
        val model = HomeCalendarUiModel.from(LocalDate(2026, 10, 26))

        assertEquals(10 to 5, model.month to model.weekOfMonth)
    }

    @Test
    fun `목요일이 새 달에 있으면 새 달 1주차다`() {
        val model = HomeCalendarUiModel.from(LocalDate(2026, 9, 28))

        assertEquals(10 to 1, model.month to model.weekOfMonth)
    }

    @Test
    fun `연말 주는 12월 5주차이고 다음 주는 1월 1주차다`() {
        val december = HomeCalendarUiModel.from(LocalDate(2026, 12, 28))
        val january = HomeCalendarUiModel.from(LocalDate(2027, 1, 4))

        assertEquals(12 to 5, december.month to december.weekOfMonth)
        assertEquals(1 to 1, january.month to january.weekOfMonth)
    }

    @Test
    fun `월 캘린더는 그 달의 날짜가 있는 주를 모두 넣고 다른 달 날짜는 칠하지 않는다`() {
        // 10월 1일(목)
        val model = HomeCalendarMonthUiModel.from(
            yearMonth = YearMonth(2026, 10),
            today = LocalDate(2026, 12, 16),
            rates = persistentMapOf(LocalDate(2026, 9, 30) to 100, LocalDate(2026, 10, 1) to 100),
        )

        assertEquals(5, model.weeks.size)
        assertEquals(listOf(28, 29, 30, 1, 2, 3, 4), model.weeks.first().map { it.dayOfMonth })
        assertEquals(listOf(26, 27, 28, 29, 30, 31, 1), model.weeks.last().map { it.dayOfMonth })
        val firstRow = model.weeks.first()
        assertEquals(listOf(false, false, false, true), firstRow.take(4).map { it.isInMonth })
        assertEquals(ActivityLevel.NONE, firstRow[2].level)
        assertEquals(ActivityLevel.LEVEL_4, firstRow[3].level)
    }

    @Test
    fun `1일이 금요일이어도 그 주를 첫 줄로 넣어 오늘을 칠한다`() {
        // 1월 1일(금), 그 주 목요일 12월 31일
        val today = LocalDate(2027, 1, 1)
        val model = HomeCalendarMonthUiModel.from(
            yearMonth = YearMonth(2027, 1),
            today = today,
            rates = persistentMapOf(today to 100),
        )

        assertEquals(5, model.weeks.size)
        val todayCell = model.weeks.first()[4]
        assertEquals(true to true, todayCell.isToday to todayCell.isInMonth)
        assertEquals(ActivityLevel.LEVEL_4, todayCell.level)
    }

    @Test
    fun `말일이 일요일을 넘기는 달은 6줄이다`() {
        // 8월 1일(토), 31일(월)
        val model = HomeCalendarMonthUiModel.from(YearMonth(2026, 8), today = LocalDate(2026, 12, 16))

        assertEquals(6, model.weeks.size)
    }
}
