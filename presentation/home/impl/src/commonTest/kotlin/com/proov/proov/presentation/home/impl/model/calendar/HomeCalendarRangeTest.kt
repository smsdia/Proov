package com.proov.proov.presentation.home.impl.model.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeCalendarRangeTest {
    private val range = HomeCalendarRange(LocalDate(2026, 12, 16))

    @Test
    fun `마지막 주 페이지는 이번 주이고 첫 페이지는 12개월 전이 속한 주이다`() {
        assertEquals(LocalDate(2026, 12, 14), range.mondayAt(range.weekCount - 1))
        assertEquals(LocalDate(2025, 12, 15), range.mondayAt(0))
    }

    @Test
    fun `마지막 달 페이지는 이번 주가 속한 달이고 첫 페이지는 12개월 전 주의 달이다`() {
        assertEquals(YearMonth(2026, 12), range.monthAt(range.monthCount - 1))
        assertEquals(YearMonth(2025, 12), range.monthAt(0))
        assertEquals(range.monthCount - 1, range.monthPageOf(YearMonth(2026, 12)))
    }

    @Test
    fun `이번 주 목요일이 다음 달이면 마지막 달은 다음 달이다`() {
        // 9월 29일(화), 그 주 목요일 10월 1일
        val range = HomeCalendarRange(LocalDate(2026, 9, 29))

        assertEquals(YearMonth(2026, 10), range.lastMonth)
    }

    @Test
    fun `오늘이 다음 달로 넘어갔지만 이번 주 목요일이 이전 달이면 마지막 달은 오늘의 달이다`() {
        // 1월 1일(금), 그 주 목요일 12월 31일
        val range = HomeCalendarRange(LocalDate(2027, 1, 1))

        assertEquals(YearMonth(2027, 1), range.lastMonth)
    }

    @Test
    fun `범위 밖의 달은 가까운 끝 페이지로 맞춘다`() {
        assertEquals(0, range.monthPageOf(YearMonth(2020, 1)))
        assertEquals(range.monthCount - 1, range.monthPageOf(YearMonth(2030, 1)))
    }

    @Test
    fun `불러올 기간은 오늘 이후를 잘라 내고 시작이 오늘 이후이면 없다`() {
        val today = LocalDate(2026, 12, 16)

        assertEquals<ClosedRange<LocalDate>?>(
            LocalDate(2026, 12, 14)..today,
            achievementRangeOf(LocalDate(2026, 12, 14), LocalDate(2026, 12, 20), today),
        )
        assertNull(achievementRangeOf(LocalDate(2026, 12, 17), LocalDate(2026, 12, 20), today))
    }
}
