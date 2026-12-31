package com.proov.proov.presentation.home.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.home.repository.HomeRepository
import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarMode
import com.proov.proov.presentation.home.impl.model.calendar.achievementRangeOf
import com.proov.proov.presentation.home.impl.model.calendar.mondayOf
import com.proov.proov.presentation.home.impl.model.calendar.monthOfWeek
import com.proov.proov.presentation.home.impl.model.calendar.weekRangeOf
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.toUiModel
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialUiModel
import com.proov.proov.presentation.home.impl.model.tutorial.toTutorialStep
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_error_failed
import proov.presentation.home.impl.generated.resources.home_error_network
import proov.presentation.home.impl.generated.resources.home_load_error_failed
import proov.presentation.home.impl.generated.resources.home_load_error_network
import kotlin.time.Clock

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class HomeViewModel(private val homeRepository: HomeRepository, clock: Clock) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(HomeUiState(today = clock.todayIn(TimeZone.currentSystemDefault())))
    internal val uiState: StateFlow<HomeUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<HomeSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<HomeSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null
    private val calendarJobs = mutableSetOf<Job>()

    /** 이번 불러오기에서 이미 요청한 기간. 다시 불러오면 비운다. */
    private val requestedRanges = mutableSetOf<ClosedRange<LocalDate>>()

    /** 캘린더가 마지막으로 보여 준 기간. */
    private var visibleRange: ClosedRange<LocalDate>? = null

    /** 불러오기가 서버의 오늘을 기다리는 중인지 여부. 이 동안 들어온 페이지 기간은 불러오기가 이어서 부른다. */
    private var isTodayPending = false

    /**
     * 홈 전체의 다시 불러오기. 섹션마다 성공하는 대로 반영하고 실패한 섹션은 이전 값을 둔다.
     * 안내는 한 번이고, 이번 불러오기 전에 값이 없던 섹션이 실패하면 다시 시도 스낵바, 그 외에는 토스트다.
     * 이번 주와 캘린더는 서버의 오늘을 받은 뒤 그 기준으로 부르고, 진행 중인 캘린더 요청은 취소한다.
     */
    internal fun load() {
        loadJob?.cancel()
        calendarJobs.forEach { it.cancel() }
        calendarJobs.clear()
        requestedRanges.clear()
        isTodayPending = true
        loadJob = viewModelScope.launch {
            val before = uiStateFlow.value
            var failure: Throwable? = null
            var hasMissingFailure = false
            fun record(
                error: Throwable?,
                wasMissing: Boolean,
            ) {
                if (error == null) return
                failure = error
                if (wasMissing) hasMissingFailure = true
            }

            coroutineScope {
                launch { record(loadOnboarding(), wasMissing = !before.isOnboardingLoaded) }
                launch { record(loadTodayPromises(), wasMissing = before.allPromises == null) }
                launch {
                    record(loadTodayVerification(), wasMissing = before.promiseInfo.todayVerifiedPromiseCount == null)
                    isTodayPending = false
                    val today = uiStateFlow.value.today
                    launch {
                        record(
                            loadWeeklyAchievement(today),
                            wasMissing = before.promiseInfo.weeklyAchievementRate == null,
                        )
                    }
                    val range = calendarRangeAfterToday(before.today, today)
                    val wasMissing = !before.achievementRates.covers(range, today)
                    launch { record(loadAchievements(range), wasMissing = wasMissing) }
                }
            }
            val error = failure ?: return@launch
            val sideEffect = if (hasMissingFailure) {
                HomeSideEffect.ShowRetrySnackbar(error.toLoadErrorMessage())
            } else {
                HomeSideEffect.ShowToast(error.toHomeErrorMessage())
            }
            sideEffectChannel.send(sideEffect)
        }
    }

    /**
     * 캘린더 페이지가 보여 주는 기간의 달성률 불러오기. 이미 요청한 기간은 건너뛰고 실패는 토스트로 알린다.
     * 불러오기가 서버의 오늘을 기다리는 동안에는 기간만 기억하고 불러오기에 맡긴다.
     */
    internal fun showCalendarRange(
        range: ClosedRange<LocalDate>,
    ) {
        visibleRange = range
        if (isTodayPending) return
        val job = viewModelScope.launch {
            loadAchievements(range)?.let {
                sideEffectChannel.send(HomeSideEffect.ShowToast(it.toHomeErrorMessage()))
            }
        }
        calendarJobs += job
        job.invokeOnCompletion { calendarJobs -= job }
    }

    /** 서버의 오늘을 받은 뒤 불러올 캘린더 기간. 기기 날짜 기준 이번 주를 보고 있었으면 서버 기준 이번 주다. */
    private fun calendarRangeAfterToday(
        previousToday: LocalDate,
        today: LocalDate,
    ): ClosedRange<LocalDate> {
        val thisWeek = weekRangeOf(mondayOf(today))
        val range = visibleRange ?: return thisWeek
        return if (range == weekRangeOf(mondayOf(previousToday))) thisWeek else range
    }

    /** 캘린더 펼치기와 접기. 주 캘린더는 [visibleMonday]가 속한 달로 펼치고, 월 캘린더는 이번 주로 접는다. */
    internal fun toggleCalendarMode(
        visibleMonday: LocalDate,
    ) {
        uiStateFlow.update {
            when (it.calendarMode) {
                HomeCalendarMode.WEEK -> it.copy(
                    calendarMode = HomeCalendarMode.MONTH,
                    expandedMonth = monthOfWeek(visibleMonday),
                )
                HomeCalendarMode.MONTH -> it.copy(calendarMode = HomeCalendarMode.WEEK, expandedMonth = null)
            }
        }
    }

    /** 공약 탭 선택. 이미 불러온 공약을 기기에서 나누므로 다시 요청하지 않는다. */
    internal fun selectPromiseFilter(
        filter: HomePromiseFilter,
    ) {
        uiStateFlow.update { it.copy(selectedPromiseFilter = filter) }
    }

    /** 온보딩 단계 불러오기. 처음 실패하면 튜토리얼 대신 공약 목록을 보이고, 이미 정했으면 이전 단계를 둔다. */
    private suspend fun loadOnboarding(): Throwable? = homeRepository.getOnboardingStep().fold(
        onSuccess = { step ->
            uiStateFlow.update {
                it.copy(
                    isOnboardingLoaded = true,
                    tutorials = HomeTutorialUiModel.listFrom(step?.toTutorialStep()),
                )
            }
            null
        },
        onFailure = { error ->
            uiStateFlow.update { if (it.isOnboardingLoaded) it else it.copy(isOnboardingLoaded = true) }
            error
        },
    )

    private suspend fun loadTodayPromises(): Throwable? = homeRepository.getTodayPromises().fold(
        onSuccess = { today ->
            uiStateFlow.update {
                it.copy(
                    allPromises = today.promises.map { promise -> promise.toUiModel() }.toImmutableList(),
                    promiseCounts = persistentMapOf(
                        HomePromiseFilter.ALL to today.totalCount,
                        HomePromiseFilter.BEFORE_VERIFICATION to today.pendingCount,
                        HomePromiseFilter.COMPLETED to today.completedCount,
                    ),
                )
            }
            null
        },
        onFailure = { it },
    )

    private suspend fun loadTodayVerification(): Throwable? = homeRepository.getTodayVerification().fold(
        onSuccess = { verification ->
            uiStateFlow.update {
                it.copy(
                    today = verification.today,
                    promiseInfo = it.promiseInfo.copy(todayVerifiedPromiseCount = verification.verifiedPromiseCount),
                )
            }
            null
        },
        onFailure = { it },
    )

    private suspend fun loadWeeklyAchievement(
        today: LocalDate,
    ): Throwable? {
        val week = weekRangeOf(mondayOf(today))
        return homeRepository.getAverageAchievementRate(week.start, week.endInclusive).fold(
            onSuccess = { rate ->
                uiStateFlow.update { it.copy(promiseInfo = it.promiseInfo.copy(weeklyAchievementRate = rate)) }
                null
            },
            onFailure = { it },
        )
    }

    /** 오늘 이후를 잘라 낸 기간의 날짜별 달성률 불러오기. 이미 요청했거나 부를 날이 없으면 건너뛴다. */
    private suspend fun loadAchievements(
        range: ClosedRange<LocalDate>,
    ): Throwable? {
        val clipped = achievementRangeOf(range.start, range.endInclusive, uiStateFlow.value.today) ?: return null
        if (!requestedRanges.add(clipped)) return null

        return homeRepository.getDailyAchievements(clipped.start, clipped.endInclusive).fold(
            onSuccess = { days ->
                uiStateFlow.update { state ->
                    val loaded = days.associate { it.date to it.achievementRate }
                    val rates = state.achievementRates.toPersistentMap().puttingAll(loaded)
                    state.copy(achievementRates = rates)
                }
                null
            },
            onFailure = { error ->
                requestedRanges.remove(clipped)
                error
            },
        )
    }
}

/** [range] 중 [today]까지의 날짜를 모두 불러왔는지 여부. 부를 날이 없으면 불러온 것으로 본다. */
private fun Map<LocalDate, Int>.covers(
    range: ClosedRange<LocalDate>,
    today: LocalDate,
): Boolean {
    val clipped = achievementRangeOf(range.start, range.endInclusive, today) ?: return true
    return generateSequence(clipped.start) { it.plus(1, DateTimeUnit.DAY) }
        .takeWhile { it <= clipped.endInclusive }
        .all { it in this }
}

/** 처음 불러오기 실패를 알리는 스낵바 문구. */
private fun Throwable.toLoadErrorMessage(): StringResource = when (this) {
    is ProovException.NetworkUnavailable -> Res.string.home_load_error_network
    else -> Res.string.home_load_error_failed
}

/** 홈이 따로 반응하지 않는 실패의 공통 안내 문구. */
private fun Throwable.toHomeErrorMessage(): StringResource = when (this) {
    is ProovException.NetworkUnavailable -> Res.string.home_error_network
    else -> Res.string.home_error_failed
}
