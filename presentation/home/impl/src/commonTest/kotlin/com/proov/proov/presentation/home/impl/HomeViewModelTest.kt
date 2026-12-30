package com.proov.proov.presentation.home.impl

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.home.model.OnboardingStep
import com.proov.proov.domain.home.model.TodayVerification
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMode
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseListType
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStatus
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_error_failed
import proov.presentation.home.impl.generated.resources.home_load_error_failed
import proov.presentation.home.impl.generated.resources.home_load_error_network
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val repository = FakeHomeRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `불러오기 전에는 카드와 목록이 로딩 상태이다`() {
        val state = HomeViewModel(repository, fixedClock).uiState.value

        assertNull(state.promiseInfo.weeklyAchievementRate)
        assertNull(state.promiseInfo.todayVerifiedPromiseCount)
        assertEquals(HomePromiseListType.LOADING, state.promiseListType)
    }

    @Test
    fun `불러오면 서버의 오늘과 카드 값과 공약 개수를 채운다`() {
        repository.todayVerification = { Result.success(TodayVerification(LocalDate(2026, 12, 15), 2)) }
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        val state = viewModel.uiState.value
        assertEquals(LocalDate(2026, 12, 15), state.today)
        assertEquals(2, state.promiseInfo.todayVerifiedPromiseCount)
        assertEquals(43, state.promiseInfo.weeklyAchievementRate)
        assertEquals(
            mapOf(
                HomePromiseFilter.ALL to 2,
                HomePromiseFilter.BEFORE_VERIFICATION to 1,
                HomePromiseFilter.COMPLETED to 1
            ),
            state.promiseCounts,
        )
        assertEquals(HomePromiseListType.CONTENT, state.promiseListType)
    }

    @Test
    fun `이번 주 달성률과 캘린더는 서버 오늘이 속한 주로 부르고 오늘 이후는 부르지 않는다`() {
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        assertEquals(
            listOf<ClosedRange<LocalDate>>(LocalDate(2026, 12, 14)..LocalDate(2026, 12, 20)),
            repository.averageRequests
        )
        assertEquals(listOf<ClosedRange<LocalDate>>(LocalDate(2026, 12, 14)..serverToday), repository.dailyRequests)
        assertEquals(50, viewModel.uiState.value.achievementRates[LocalDate(2026, 12, 14)])
        assertNull(viewModel.uiState.value.achievementRates[LocalDate(2026, 12, 17)])
    }

    @Test
    fun `완료 탭을 고르면 다시 요청하지 않고 완료된 공약만 남긴다`() {
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()

        viewModel.selectPromiseFilter(HomePromiseFilter.COMPLETED)

        val state = viewModel.uiState.value
        assertEquals(listOf("P2"), state.promises.map { it.promiseId })
        assertEquals(2, state.promiseCounts[HomePromiseFilter.ALL])
    }

    @Test
    fun `온보딩 중이면 서버 단계에 맞춰 튜토리얼을 보인다`() {
        repository.onboarding = { Result.success(OnboardingStep.CREATE_FIRST_PROMISE) }
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        val tutorials = viewModel.uiState.value.tutorials
        assertEquals(HomeTutorialStep.CREATE_PLEDGE, tutorials.single { it.status == HomeTutorialStatus.CURRENT }.step)
    }

    @Test
    fun `처음 온보딩 조회가 실패하면 튜토리얼 대신 목록을 보인다`() {
        repository.onboarding = { Result.failure(ProovException.Unknown()) }
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        val state = viewModel.uiState.value
        assertTrue(state.tutorials.isEmpty())
        assertEquals(HomePromiseListType.CONTENT, state.promiseListType)
    }

    @Test
    fun `처음 온보딩 조회만 실패해도 다시 시도 스낵바를 띄운다`() = runTest {
        repository.onboarding = { Result.failure(ProovException.Unknown()) }
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        assertEquals(HomeSideEffect.ShowRetrySnackbar(Res.string.home_load_error_failed), viewModel.sideEffect.first())
    }

    @Test
    fun `다시 시도해 성공하면 빈 섹션을 채운다`() {
        repository.todayPromises = { Result.failure(ProovException.Unknown()) }
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()
        repository.todayPromises = FakeHomeRepository().todayPromises

        viewModel.load()

        assertEquals(HomePromiseListType.CONTENT, viewModel.uiState.value.promiseListType)
    }

    @Test
    fun `다시 불러올 때 온보딩 조회가 실패하면 이전 튜토리얼을 둔다`() {
        repository.onboarding = { Result.success(OnboardingStep.JOIN_OR_CREATE_CREW) }
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()
        repository.onboarding = { Result.failure(ProovException.Unknown()) }

        viewModel.load()

        assertEquals(HomeTutorialStep.entries.size, viewModel.uiState.value.tutorials.size)
    }

    @Test
    fun `처음 불러오기에서 여러 섹션이 실패하면 다시 시도 스낵바를 한 번 띄우고 성공한 섹션은 반영한다`() = runTest {
        repository.todayPromises = { Result.failure(ProovException.NetworkUnavailable()) }
        repository.averageRate = { Result.failure(ProovException.NetworkUnavailable()) }
        val viewModel = HomeViewModel(repository, fixedClock)

        viewModel.load()

        assertEquals(HomeSideEffect.ShowRetrySnackbar(Res.string.home_load_error_network), viewModel.sideEffect.first())
        val state = viewModel.uiState.value
        assertEquals(1, state.promiseInfo.todayVerifiedPromiseCount)
        assertNull(state.promiseInfo.weeklyAchievementRate)
        assertEquals(HomePromiseListType.LOADING, state.promiseListType)
    }

    @Test
    fun `먼저 보인 캘린더 기간도 다시 불러오기에서 새로 요청하고 그 실패를 다시 시도 스낵바로 알린다`() = runTest {
        repository.rate = { Result.failure(ProovException.Unknown()) }
        val viewModel = HomeViewModel(repository, fixedClock)
        val thisWeek = LocalDate(2026, 12, 14)..LocalDate(2026, 12, 20)
        viewModel.showCalendarRange(thisWeek)
        assertEquals(HomeSideEffect.ShowToast(Res.string.home_error_failed), viewModel.sideEffect.first())

        viewModel.load()

        assertEquals(HomeSideEffect.ShowRetrySnackbar(Res.string.home_load_error_failed), viewModel.sideEffect.first())
        assertEquals(2, repository.dailyRequests.size)
    }

    @Test
    fun `다시 불러오다 실패하면 이전 값을 둔다`() = runTest {
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()
        repository.todayPromises = { Result.failure(ProovException.Unknown()) }
        repository.averageRate = { Result.failure(ProovException.Unknown()) }

        viewModel.load()

        assertEquals(HomeSideEffect.ShowToast(Res.string.home_error_failed), viewModel.sideEffect.first())
        val state = viewModel.uiState.value
        assertEquals(2, state.allPromises?.size)
        assertEquals(43, state.promiseInfo.weeklyAchievementRate)
    }

    @Test
    fun `이미 불러온 기간은 다시 요청하지 않고 다시 불러오면 지금 페이지를 새로 부른다`() {
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()
        val lastWeek = LocalDate(2026, 12, 7)..LocalDate(2026, 12, 13)

        viewModel.showCalendarRange(lastWeek)
        viewModel.showCalendarRange(lastWeek)
        viewModel.load()

        assertEquals(
            listOf<ClosedRange<LocalDate>>(LocalDate(2026, 12, 14)..serverToday, lastWeek, lastWeek),
            repository.dailyRequests,
        )
    }

    @Test
    fun `실패한 기간은 다음에 다시 요청한다`() = runTest {
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()
        val lastWeek = LocalDate(2026, 12, 7)..LocalDate(2026, 12, 13)
        repository.rate = { Result.failure(ProovException.Unknown()) }
        viewModel.showCalendarRange(lastWeek)
        assertEquals(HomeSideEffect.ShowToast(Res.string.home_error_failed), viewModel.sideEffect.first())
        repository.rate = { Result.success(80) }

        viewModel.showCalendarRange(lastWeek)

        assertEquals(80, viewModel.uiState.value.achievementRates[LocalDate(2026, 12, 7)])
    }

    @Test
    fun `월 캘린더는 이번 달 중 오늘까지만 부른다`() {
        val viewModel = HomeViewModel(repository, fixedClock)
        viewModel.load()

        viewModel.showCalendarRange(LocalDate(2026, 12, 1)..LocalDate(2026, 12, 31))

        assertEquals<ClosedRange<LocalDate>>(LocalDate(2026, 12, 1)..serverToday, repository.dailyRequests.last())
    }

    @Test
    fun `주 캘린더를 펼치면 보고 있던 주의 달로 열고 접으면 이번 주로 돌아온다`() {
        val viewModel = HomeViewModel(repository, fixedClock)

        // 목요일 10월 29일
        viewModel.toggleCalendarMode(LocalDate(2026, 10, 26))

        assertEquals(HomeCalendarMode.MONTH, viewModel.uiState.value.calendarMode)
        assertEquals(YearMonth(2026, 10), viewModel.uiState.value.expandedMonth)

        viewModel.toggleCalendarMode(LocalDate(2026, 10, 26))

        assertEquals(HomeCalendarMode.WEEK, viewModel.uiState.value.calendarMode)
        assertNull(viewModel.uiState.value.expandedMonth)
    }
}
