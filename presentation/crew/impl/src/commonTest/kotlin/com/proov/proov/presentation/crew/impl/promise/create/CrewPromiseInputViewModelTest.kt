package com.proov.proov.presentation.crew.impl.promise.create

import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseVerifyMethod
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CrewPromiseInputViewModelTest {
    private val monday = LocalDate(2026, 11, 9)

    @Test
    fun `모임을 고르고 STEP2로 가면 고른 모임을 상단에 보여 줄 수 있다`() {
        val viewModel = CrewPromiseCreateViewModel()
        val crew = viewModel.uiState.value.select.crews.first()

        viewModel.selectCrew(crew.crewId)
        viewModel.moveToNextStep()

        assertEquals(crew, viewModel.uiState.value.selectedCrew)
    }

    @Test
    fun `인증 방식은 다시 누르면 해제되고 마지막 하나를 해제하면 비어 있게 된다`() {
        val viewModel = CrewPromiseCreateViewModel()

        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.TEXT)
        assertEquals(2, viewModel.uiState.value.input.verifyMethods.size)

        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.PHOTO)
        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.TEXT)
        assertTrue(viewModel.uiState.value.input.isVerifyMethodError)
    }

    @Test
    fun `횟수는 허용 범위 안으로 맞춰진다`() {
        val viewModel = CrewPromiseCreateViewModel()

        viewModel.changeDailyCount(0)
        assertEquals(1, viewModel.uiState.value.input.dailyCount)

        viewModel.changeDailyCount(99)
        assertEquals(10, viewModel.uiState.value.input.dailyCount)
    }

    @Test
    fun `앱으로 돌아와 날짜가 바뀌면 화면에 보이는 기간도 새 날짜 기준으로 다시 계산된다`() {
        val viewModel = CrewPromiseCreateViewModel()
        viewModel.refreshToday(monday)
        assertEquals(monday, viewModel.uiState.value.input.period.start)

        viewModel.refreshToday(LocalDate(2026, 11, 10))

        assertEquals(LocalDate(2026, 11, 10), viewModel.uiState.value.input.period.start)
    }

    @Test
    fun `기간 카드와 인증 주기를 바꾸면 값이 반영되고 시작 전에는 확정값이 없다`() {
        val viewModel = CrewPromiseCreateViewModel()
        viewModel.refreshToday(monday)

        viewModel.selectPeriodOption(CrewPromisePeriodOption.TWO_WEEKS)
        viewModel.selectFrequency(CrewPromiseFrequency.WEEKLY_DAILY)

        val input = viewModel.uiState.value.input
        assertEquals(14, input.period.days)
        assertEquals(CrewPromiseFrequency.WEEKLY_DAILY, input.frequency)
        assertNull(input.started)
        assertFalse(input.isStartEnabled)
    }

    @Test
    fun `시작 전에는 완료 요약이 없고 시작하면 확정 기간과 선택지 순서대로 정렬한 인증 방식으로 요약한다`() {
        val viewModel = CrewPromiseCreateViewModel()
        val crew = viewModel.uiState.value.select.crews.first()
        viewModel.selectCrew(crew.crewId)
        viewModel.refreshToday(monday)
        viewModel.uiState.value.input.title.edit { append("  매일 코딩  ") }
        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.TEXT)
        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.PHOTO)
        viewModel.toggleVerifyMethod(CrewPromiseVerifyMethod.PHOTO)
        assertNull(viewModel.uiState.value.completed)

        viewModel.startPromise(monday)

        val completed = assertNotNull(viewModel.uiState.value.completed)
        assertEquals("매일 코딩", completed.title)
        assertEquals(crew.name, completed.crewName)
        assertEquals(viewModel.uiState.value.input.started?.period, completed.period)
        assertEquals(listOf(CrewPromiseVerifyMethod.PHOTO, CrewPromiseVerifyMethod.TEXT), completed.verifyMethods)
    }

    @Test
    fun `알림을 끄고 시작하면 완료 요약의 알림 시간이 비어 있다`() {
        val viewModel = CrewPromiseCreateViewModel()
        viewModel.refreshToday(monday)
        viewModel.uiState.value.input.title.edit { append("매일 코딩") }
        viewModel.toggleReminder(false)

        viewModel.startPromise(monday)

        assertNull(assertNotNull(viewModel.uiState.value.completed).reminderTime)
    }
}
