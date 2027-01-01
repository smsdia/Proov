package com.proov.proov.presentation.crew.impl.promise.create

import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseCreateViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `처음에는 모임이 선택되지 않고 다음으로 넘어갈 수 없다`() {
        val state = createViewModel().uiState.value

        assertNull(state.select.selectedCrewId)
        assertFalse(state.select.isNextEnabled)
        assertTrue(state.select.crews.isNotEmpty())
    }

    @Test
    fun `미리 고른 모임이 있으면 그 모임을 고른 채 공약 상세 입력부터 시작하고 뒤로 가면 선택 단계가 보인다`() {
        val viewModel = createViewModel()

        viewModel.startWithCrew("G1")

        assertEquals(CrewPromiseCreateStep.STEP2, viewModel.uiState.value.step)
        assertEquals("G1", viewModel.uiState.value.select.selectedCrewId)
        viewModel.moveToPreviousStep()
        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)
        assertEquals("G1", viewModel.uiState.value.select.selectedCrewId)
    }

    @Test
    fun `미리 고른 모임은 처음 한 번만 적용하고 없으면 모임 선택부터 시작한다`() {
        val viewModel = createViewModel()
        viewModel.startWithCrew(null)
        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)

        viewModel.startWithCrew("G1")
        viewModel.moveToPreviousStep()
        viewModel.startWithCrew("G1")

        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)
    }

    @Test
    fun `모임을 선택하지 않으면 다음 단계로 넘어가지 않는다`() {
        val viewModel = createViewModel()

        viewModel.moveToNextStep()

        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)
    }

    @Test
    fun `다른 모임을 선택하면 이전 선택이 해제되고 하나만 남는다`() {
        val viewModel = createViewModel()
        val (first, second) = viewModel.uiState.value.select.crews.map { it.crewId }

        viewModel.selectCrew(first)
        viewModel.selectCrew(second)

        assertEquals(second, viewModel.uiState.value.select.selectedCrewId)
    }

    @Test
    fun `모임을 선택하면 다음 단계로 넘어갔다가 이전 단계로 돌아와도 선택이 남는다`() {
        val viewModel = createViewModel()
        val crewId = viewModel.uiState.value.select.crews.first().crewId

        viewModel.selectCrew(crewId)
        viewModel.moveToNextStep()
        assertEquals(CrewPromiseCreateStep.STEP2, viewModel.uiState.value.step)

        viewModel.moveToPreviousStep()
        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)
        assertEquals(crewId, viewModel.uiState.value.select.selectedCrewId)
    }

    @Test
    fun `첫 단계에서 이전으로, 마지막 단계에서 다음으로 가도 단계가 바뀌지 않는다`() {
        val viewModel = createViewModel()

        viewModel.moveToPreviousStep()
        assertEquals(CrewPromiseCreateStep.STEP1, viewModel.uiState.value.step)

        viewModel.selectCrew(viewModel.uiState.value.select.crews.first().crewId)
        viewModel.moveToNextStep()
        viewModel.moveToNextStep()
        assertEquals(CrewPromiseCreateStep.STEP2, viewModel.uiState.value.step)
    }
}
