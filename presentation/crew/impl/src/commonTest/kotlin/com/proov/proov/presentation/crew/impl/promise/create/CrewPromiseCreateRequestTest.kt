package com.proov.proov.presentation.crew.impl.promise.create

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.VerificationMethod
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.fixedClock
import com.proov.proov.presentation.crew.impl.promise.FakePromiseRepository
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.savedPromise
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseCreateRequestTest {
    private val monday = LocalDate(2026, 11, 9)
    private val repository = FakePromiseRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun readyViewModel() = createViewModel(promiseRepository = repository).apply {
        selectCrew("G2")
        refreshToday(monday)
        uiState.value.input.title.edit { append("매일 코딩") }
    }

    @Test
    fun `진행 중 모임만 불러와 고를 수 있게 한다`() {
        var requested: CrewStatus? = null
        val crewRepository = FakeCrewRepository().apply {
            crews = { status ->
                requested = status
                Result.success(emptyList())
            }
        }

        createViewModel(crewRepository = crewRepository)

        assertEquals(CrewStatus.ONGOING, requested)
    }

    @Test
    fun `모임 목록을 못 불러오면 안내한다`() = runTest {
        val crewRepository = FakeCrewRepository().apply {
            crews = { Result.failure(ProovException.NetworkUnavailable()) }
        }

        val viewModel = createViewModel(crewRepository = crewRepository)

        assertIs<CrewPromiseCreateSideEffect.ShowToast>(viewModel.sideEffect.first())
    }

    @Test
    fun `시작하면 고른 모임과 확정 기간으로 만들고 매일 공약은 주 7일로 보낸다`() {
        val viewModel = readyViewModel()

        viewModel.startPromise(monday)

        val (crewId, settings) = repository.createdWith.single()
        assertEquals("G2", crewId)
        assertEquals("매일 코딩", settings.title)
        assertEquals(7, settings.weeklyTargetDays)
        assertEquals(1, settings.dailyTargetCount)
        assertEquals(monday, settings.startsOn)
        assertEquals(setOf(VerificationMethod.TEXT), settings.verificationMethods)
        assertFalse(viewModel.uiState.value.isCreating)
    }

    @Test
    fun `주 n일 공약은 하루 1회로 보낸다`() {
        val viewModel = readyViewModel()
        viewModel.selectFrequency(CrewPromiseFrequency.WEEKLY)
        viewModel.changeWeeklyDays(3)
        viewModel.changeDailyCount(4)

        viewModel.startPromise(monday)

        val settings = repository.createdWith.single().second
        assertEquals(3, settings.weeklyTargetDays)
        assertEquals(1, settings.dailyTargetCount)
    }

    @Test
    fun `서버가 날짜를 옮기면 저장된 날짜로 요약하고 기간 변경을 알린다`() = runTest {
        val shifted = monday.plus(DatePeriod(days = 7))
        repository.createResults += { settings ->
            Result.success(
                savedPromise(settings, startsOn = shifted, endsOn = settings.endsOn.plus(DatePeriod(days = 7)))
            )
        }
        val viewModel = readyViewModel()

        viewModel.startPromise(monday)

        val completed = assertNotNull(viewModel.uiState.value.completed)
        assertEquals(shifted, completed.period.start)
        assertEquals(CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar, viewModel.sideEffect.first())
    }

    @Test
    fun `시작일이 지났다고 거절되면 오늘 날짜로 한 번만 다시 보낸다`() = runTest {
        repository.createResults += { Result.failure(PromiseException.StartDateInvalid()) }
        val viewModel = readyViewModel()

        viewModel.startPromise(monday)

        assertEquals(2, repository.createdWith.size)
        val today = fixedClock.todayIn(TimeZone.currentSystemDefault())
        assertEquals(today, repository.createdWith.last().second.startsOn)
        assertNotNull(viewModel.uiState.value.completed)
    }

    @Test
    fun `다시 보내도 거절되면 멈추고 안내한다`() = runTest {
        repeat(2) { repository.createResults += { Result.failure(PromiseException.StartDateInvalid()) } }
        val viewModel = readyViewModel()

        viewModel.startPromise(monday)

        assertEquals(2, repository.createdWith.size)
        assertNull(viewModel.uiState.value.completed)
        assertFalse(viewModel.uiState.value.isCreating)
        assertIs<CrewPromiseCreateSideEffect.ShowToast>(viewModel.sideEffect.first())
    }

    @Test
    fun `모임 참여자가 아니거나 모임이 끝났으면 화면을 닫는다`() = runTest {
        repository.createResults += { Result.failure(PromiseException.CrewEnded()) }
        val viewModel = readyViewModel()

        viewModel.startPromise(monday)

        assertEquals(CrewPromiseCreateSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `모임을 고르지 않았으면 보내지 않는다`() {
        val viewModel = createViewModel(promiseRepository = repository)
        viewModel.refreshToday(monday)
        viewModel.uiState.value.input.title.edit { append("매일 코딩") }

        viewModel.startPromise(monday)

        assertTrue(repository.createdWith.isEmpty())
    }
}
