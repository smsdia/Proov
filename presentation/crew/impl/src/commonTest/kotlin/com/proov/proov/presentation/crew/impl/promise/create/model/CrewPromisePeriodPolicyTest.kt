package com.proov.proov.presentation.crew.impl.promise.create.model

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CrewPromisePeriodPolicyTest {
    private val monday = LocalDate(2026, 11, 9)
    private val friday = LocalDate(2026, 11, 13)

    @Test
    fun `4주는 오늘부터 28일이고 종료일은 시작일 더하기 27일이다`() {
        val period = CrewPromisePeriodPolicy.fromWeeks(monday, weeks = 4)

        assertEquals(LocalDate(2026, 12, 6), period.end)
        assertEquals(28, period.days)
        assertEquals(DayOfWeek.SUNDAY, period.end.dayOfWeek)
        assertFalse(period.firstWeekShifted)
    }

    @Test
    fun `첫 주에 남은 날이 주당 인증일보다 적으면 다음 주 월요일로 미루고 기간은 유지한다`() {
        // 금요일은 금토일 3일이 남아 주 4일을 채울 수 없다
        val period = CrewPromisePeriodPolicy.fromWeeks(friday, weeks = 2, weeklyDays = 4)

        assertEquals(LocalDate(2026, 11, 16), period.start)
        assertEquals(DayOfWeek.MONDAY, period.start.dayOfWeek)
        assertEquals(14, period.days)
        assertTrue(period.firstWeekShifted)
    }

    @Test
    fun `첫 주에 남은 날이 주당 인증일과 같으면 오늘부터 시작한다`() {
        val period = CrewPromisePeriodPolicy.fromWeeks(friday, weeks = 2, weeklyDays = 3)

        assertEquals(friday, period.start)
        assertFalse(period.firstWeekShifted)
    }

    @Test
    fun `하루 n회는 요일과 상관없이 보정하지 않는다`() {
        assertEquals(friday, CrewPromisePeriodPolicy.fromWeeks(friday, weeks = 1).start)
    }

    @Test
    fun `직접 고른 시작일이 지나면 일수를 유지한 채 오늘로 당긴다`() {
        val chosen = CrewPromisePeriod(monday, monday.let { LocalDate(2026, 11, 22) })

        val clamped = CrewPromisePeriodPolicy.clampToToday(today = LocalDate(2026, 11, 10), chosen)

        assertEquals(LocalDate(2026, 11, 10), clamped.start)
        assertEquals(LocalDate(2026, 11, 23), clamped.end)
        assertEquals(chosen.days, clamped.days)
    }

    @Test
    fun `시작일이 오늘 이후이면 직접 고른 기간을 그대로 둔다`() {
        val chosen = CrewPromisePeriod(friday, LocalDate(2026, 11, 20))

        assertEquals(chosen, CrewPromisePeriodPolicy.clampToToday(monday, chosen))
    }

    @Test
    fun `인증 주기별 최소 기간과 선택 범위를 검증한다`() {
        fun error(
            start: LocalDate,
            days: Int,
            weekly: Boolean,
        ) = CrewPromisePeriodPolicy.validate(
            today = monday,
            period = CrewPromisePeriod(start, LocalDate.fromEpochDays(start.toEpochDays() + days - 1)),
            isWeekly = weekly,
        )

        assertEquals(CrewPromisePeriodError.TOO_SHORT_DAILY, error(monday, days = 2, weekly = false))
        assertNull(error(monday, days = 3, weekly = false))
        assertEquals(CrewPromisePeriodError.TOO_SHORT_WEEKLY, error(monday, days = 6, weekly = true))
        assertNull(error(monday, days = 7, weekly = true))
        assertNull(error(monday, days = 84, weekly = true))
        assertEquals(CrewPromisePeriodError.TOO_LONG, error(monday, days = 85, weekly = true))
        assertNull(error(LocalDate(2026, 12, 9), days = 7, weekly = true))
        assertEquals(CrewPromisePeriodError.START_OUT_OF_RANGE, error(LocalDate(2026, 12, 10), days = 7, weekly = true))
        assertEquals(CrewPromisePeriodError.START_OUT_OF_RANGE, error(LocalDate(2026, 11, 8), days = 7, weekly = true))
    }
}
