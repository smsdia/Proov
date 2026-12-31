package com.proov.proov.presentation.crew.impl.promise.detail.edit

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.presentation.crew.impl.promise.FakePromiseRepository
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.promiseDetail
import com.proov.proov.presentation.crew.impl.promise.promiseSummary
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_revision_limit
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseEditViewModelTest {
    private val repository = FakePromiseRepository()
    private val reminderStore = CrewPromiseReminderStore()

    // 저장된 기간은 12월 14일(월)부터 4주다
    private val today = LocalDate(2026, 12, 31)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = CrewPromiseEditViewModel(
        promiseId = "P1",
        promiseRepository = repository,
        reminderStore = reminderStore,
    ).apply { refreshToday(today) }

    @Test
    fun `저장된 공약으로 입력을 채우고 저장된 기간과 맞는 기간 카드를 고른다`() {
        val state = createViewModel().uiState.value

        assertTrue(state.isLoaded)
        assertEquals("책 읽기", state.input.title.text.toString())
        assertEquals(CrewPromisePeriodOption.FOUR_WEEKS, state.input.periodOption)
        assertEquals(CrewPromisePeriod(LocalDate(2026, 12, 14), LocalDate(2027, 1, 10)), state.input.period)
        assertEquals(3, state.remainingCount)
        assertTrue(state.isSaveEnabled)
    }

    @Test
    fun `저장된 기간이 카드와 맞지 않으면 직접 선택으로 그 기간을 보여 준다`() {
        repository.detail = Result.success(promiseDetail(endsOn = LocalDate(2027, 1, 5)))

        val input = createViewModel().uiState.value.input

        assertEquals(CrewPromisePeriodOption.CUSTOM, input.periodOption)
        assertEquals(CrewPromisePeriod(LocalDate(2026, 12, 14), LocalDate(2027, 1, 5)), input.period)
    }

    @Test
    fun `기간 카드는 시작일을 옮기지 않고 종료일이 지난 카드는 고를 수 없다`() {
        val viewModel = createViewModel()

        viewModel.selectPeriodOption(CrewPromisePeriodOption.TWO_WEEKS)
        assertEquals(CrewPromisePeriodOption.FOUR_WEEKS, viewModel.uiState.value.input.periodOption)
        assertFalse(viewModel.uiState.value.input.isPeriodOptionEnabled(CrewPromisePeriodOption.TWO_WEEKS))

        viewModel.selectPeriodOption(CrewPromisePeriodOption.EIGHT_WEEKS)
        assertEquals(
            CrewPromisePeriod(LocalDate(2026, 12, 14), LocalDate(2027, 2, 7)),
            viewModel.uiState.value.input.period,
        )
    }

    @Test
    fun `저장된 기간 카드는 종료일이 지났어도 다른 카드를 골랐다가 다시 고를 수 있다`() {
        repository.detail = Result.success(promiseDetail(endsOn = LocalDate(2026, 12, 27)))
        val viewModel = createViewModel()
        assertEquals(CrewPromisePeriodOption.TWO_WEEKS, viewModel.uiState.value.input.periodOption)

        viewModel.selectPeriodOption(CrewPromisePeriodOption.EIGHT_WEEKS)
        viewModel.selectPeriodOption(CrewPromisePeriodOption.TWO_WEEKS)

        assertEquals(CrewPromisePeriodOption.TWO_WEEKS, viewModel.uiState.value.input.periodOption)
        assertFalse(viewModel.uiState.value.input.isPeriodOptionEnabled(CrewPromisePeriodOption.ONE_WEEK))
    }

    @Test
    fun `날짜를 고르지 않은 직접 선택은 저장된 기간을 그대로 둔다`() {
        val viewModel = createViewModel()

        viewModel.selectPeriodOption(CrewPromisePeriodOption.CUSTOM)

        assertEquals(
            CrewPromisePeriod(LocalDate(2026, 12, 14), LocalDate(2027, 1, 10)),
            viewModel.uiState.value.input.period,
        )
    }

    @Test
    fun `저장하면 처음 저장된 시작일과 고른 종료일을 보내고 닫는다`() = runTest {
        val viewModel = createViewModel()
        viewModel.selectPeriodOption(CrewPromisePeriodOption.EIGHT_WEEKS)

        viewModel.save()

        val settings = repository.updatedWith.single().second
        assertEquals(LocalDate(2026, 12, 14), settings.startsOn)
        assertEquals(LocalDate(2027, 2, 7), settings.endsOn)
        assertEquals(CrewPromiseEditSideEffect.Close, viewModel.sideEffect.first())
    }

    @Test
    fun `저장 중에는 다시 보내지 않는다`() {
        repository.updateGate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.save()
        viewModel.save()

        assertEquals(1, repository.updatedWith.size)
        assertFalse(viewModel.uiState.value.isSaveEnabled)
    }

    @Test
    fun `수정 횟수를 다 쓰면 안내하고 수정 버튼을 끈다`() = runTest {
        repository.updateResults += { Result.failure(PromiseException.RevisionLimit()) }
        val viewModel = createViewModel()

        viewModel.save()

        assertEquals(
            CrewPromiseEditSideEffect.ShowToast(Res.string.crew_promise_edit_error_revision_limit),
            viewModel.sideEffect.first(),
        )
        assertEquals(0, viewModel.uiState.value.remainingCount)
        assertFalse(viewModel.uiState.value.isSaveEnabled)
    }

    @Test
    fun `남은 수정 횟수가 없으면 수정 버튼을 켜지 않는다`() {
        repository.summary = Result.success(promiseSummary(remainingRevisionCount = 0))

        assertFalse(createViewModel().uiState.value.isSaveEnabled)
    }

    @Test
    fun `공약을 불러오지 못하면 안내하고 닫는다`() = runTest {
        repository.detail = Result.failure(ProovException.NetworkUnavailable())

        val viewModel = createViewModel()

        assertEquals(
            CrewPromiseEditSideEffect.CloseWithToast(Res.string.crew_error_network),
            viewModel.sideEffect.first(),
        )
        assertFalse(viewModel.uiState.value.isLoaded)
    }

    @Test
    fun `네트워크가 아닌 이유로 불러오지 못하면 수정 실패 안내와 함께 닫는다`() = runTest {
        repository.summary = Result.failure(IllegalStateException())

        val viewModel = createViewModel()

        assertEquals(
            CrewPromiseEditSideEffect.CloseWithToast(Res.string.crew_promise_edit_error_failed),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `공약이 사라졌으면 삭제 안내와 함께 닫는다`() = runTest {
        repository.summary = Result.failure(PromiseException.PromiseNotFound())

        val viewModel = createViewModel()

        assertEquals(
            CrewPromiseEditSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted),
            viewModel.sideEffect.first(),
        )
    }
}
