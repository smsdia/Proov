package com.proov.proov.presentation.crew.impl.promise.create.model

import androidx.compose.foundation.text.input.TextFieldState
import com.proov.proov.core.common.util.NameLengthError
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CrewPromiseInputUiModelTest {
    private val friday = LocalDate(2026, 11, 13)
    private val saturday = LocalDate(2026, 11, 14)

    private fun input(
        today: LocalDate = friday,
        title: String = "산책하기",
        frequency: CrewPromiseFrequency = CrewPromiseFrequency.DAILY,
    ) = CrewPromiseInputUiModel(today = today, title = TextFieldState(title), frequency = frequency)

    @Test
    fun `처음에는 제목이 비어 있어 시작 버튼이 꺼져 있고 오류도 보이지 않는다`() {
        val state = input(title = "")

        assertFalse(state.isStartEnabled)
        assertNull(state.titleError)
        assertEquals(CrewPromisePeriodOption.FOUR_WEEKS, state.periodOption)
    }

    @Test
    fun `공백만 입력하면 제목이 너무 짧다는 오류가 보인다`() {
        assertEquals(NameLengthError.TOO_SHORT, input(title = "   ").titleError)
    }

    @Test
    fun `제목과 기간과 인증 방식이 모두 맞으면 시작 버튼이 켜진다`() {
        assertTrue(input().isStartEnabled)
    }

    @Test
    fun `인증 방식을 모두 해제하면 시작 버튼이 꺼진다`() {
        val state = input().copy(verifyMethods = kotlinx.collections.immutable.persistentSetOf())

        assertTrue(state.isVerifyMethodError)
        assertFalse(state.isStartEnabled)
    }

    @Test
    fun `주 n일에서 7일을 고르면 하루 1회로 바뀌고 주 n일은 6으로 돌아간다`() {
        val state = input(frequency = CrewPromiseFrequency.WEEKLY).withWeeklyDays(7)

        assertEquals(CrewPromiseFrequency.DAILY, state.frequency)
        assertEquals(PROMISE_DAILY_COUNT_MIN, state.dailyCount)
        assertEquals(PROMISE_WEEKLY_DAYS_MAX, state.weeklyDays)
    }

    @Test
    fun `주 n일 하루 m회에서 7일을 고르면 m회를 유지한 채 하루 n회로 바뀐다`() {
        val state = input(frequency = CrewPromiseFrequency.WEEKLY_DAILY).copy(dailyCount = 3).withWeeklyDays(7)

        assertEquals(CrewPromiseFrequency.DAILY, state.frequency)
        assertEquals(3, state.dailyCount)
    }

    @Test
    fun `주 n일 공약은 첫 주 잔여일이 부족하면 화면에 보이는 기간도 다음 주 월요일부터다`() {
        val state = input(frequency = CrewPromiseFrequency.WEEKLY).withWeeklyDays(4)

        assertEquals(LocalDate(2026, 11, 16), state.period.start)
        assertTrue(state.period.firstWeekShifted)
    }

    @Test
    fun `시작 버튼을 눌러도 날짜가 같으면 기간 변경으로 보지 않는다`() {
        val started = input().startPromise(friday).started

        assertNotNull(started)
        assertFalse(started.periodChanged)
        assertEquals(friday, started.period.start)
    }

    @Test
    fun `시작 버튼을 누른 시점에 날짜가 바뀌어 첫 주 보정이 달라지면 확정 기간과 변경 여부를 남긴다`() {
        // 금요일에는 주 3일을 채울 수 있지만 토요일에는 남은 날이 2일뿐이라 다음 주 월요일로 밀린다
        val state = input(frequency = CrewPromiseFrequency.WEEKLY).withWeeklyDays(3)
        assertEquals(friday, state.period.start)

        val started = state.startPromise(saturday).started

        assertNotNull(started)
        assertTrue(started.periodChanged)
        assertEquals(LocalDate(2026, 11, 16), started.period.start)
        assertEquals(28, started.period.days)
    }

    @Test
    fun `직접 고른 시작일이 자정 이후 과거가 되면 일수를 유지한 채 오늘로 확정한다`() {
        val chosen = CrewPromisePeriod(friday, LocalDate(2026, 11, 19))
        val state = input().copy(periodOption = CrewPromisePeriodOption.CUSTOM, customPeriod = chosen)

        val started = state.startPromise(saturday).started

        assertNotNull(started)
        assertTrue(started.periodChanged)
        assertEquals(saturday, started.period.start)
        assertEquals(chosen.days, started.period.days)
    }

    @Test
    fun `조건을 지키지 못하면 시작 버튼을 눌러도 확정되지 않는다`() {
        assertNull(input(title = "").startPromise(friday).started)
    }
}
