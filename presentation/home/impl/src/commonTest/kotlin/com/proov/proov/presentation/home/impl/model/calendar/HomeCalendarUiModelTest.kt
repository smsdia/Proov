package com.proov.proov.presentation.home.impl.model.calendar

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeCalendarUiModelTest {
    @Test
    fun `주 시작은 월요일이고 오늘 이후는 FUTURE다`() {
        val model = HomeCalendarUiModel.from(LocalDate(2026, 12, 3))

        assertEquals(listOf(30, 1, 2, 3, 4, 5, 6), model.days.map { it.dayOfMonth })
        assertEquals(listOf(false, false, false, true, false, false, false), model.days.map { it.isToday })
        assertEquals(
            listOf(
                ActivityLevel.NONE,
                ActivityLevel.NONE,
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
}
