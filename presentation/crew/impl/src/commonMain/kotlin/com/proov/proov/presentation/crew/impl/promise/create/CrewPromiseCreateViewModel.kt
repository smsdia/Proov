package com.proov.proov.presentation.crew.impl.promise.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.repository.CrewRepository
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.presentation.crew.impl.model.toCrewErrorMessage
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.toCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MAX
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MIN
import com.proov.proov.presentation.crew.impl.promise.input.model.toSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** 모임을 고르고 공약을 입력해 서버에 만드는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseCreateViewModel(
    private val crewRepository: CrewRepository,
    private val promiseRepository: PromiseRepository,
    private val clock: Clock,
) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewPromiseCreateUiState())
    internal val uiState: StateFlow<CrewPromiseCreateUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseCreateSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseCreateSideEffect> = sideEffectChannel.receiveAsFlow()

    private var crewsJob: Job? = null
    private var hasStartedWithCrew = false

    /**
     * [crewId] 모임을 고른 채 공약 상세 입력 단계로 시작한다. 화면을 처음 열 때 한 번만 적용하고,
     * 뒤로 가면 그 모임이 고른 상태로 모임 선택 단계가 보인다. [crewId]가 없으면 아무것도 하지 않는다.
     */
    internal fun startWithCrew(
        crewId: String?,
    ) {
        if (crewId == null || hasStartedWithCrew) return
        hasStartedWithCrew = true
        uiStateFlow.update {
            it.copy(step = CrewPromiseCreateStep.STEP2, select = it.select.copy(selectedCrewId = crewId))
        }
    }

    /** 공약을 걸 수 있는 진행 중 모임을 다시 불러온다. 실패하면 이전 목록을 두고 안내한다. */
    internal fun loadCrews() {
        crewsJob?.cancel()
        crewsJob = viewModelScope.launch {
            crewRepository.getCrews(CrewStatus.ONGOING)
                .onSuccess { crews ->
                    val items = crews.map {
                        CrewPromiseSelectCrewUiModel(crewId = it.id, name = it.name, memberCount = it.memberCount)
                    }.toImmutableList()
                    uiStateFlow.update { it.copy(select = it.select.copy(crews = items)) }
                }
                .onFailure { sideEffectChannel.send(CrewPromiseCreateSideEffect.ShowToast(it.toCrewErrorMessage())) }
        }
    }

    /** 모임을 하나만 고르도록 선택한 모임을 [crewId]로 바꾼다. 이전에 고른 모임은 해제된다. */
    internal fun selectCrew(
        crewId: String,
    ) {
        uiStateFlow.update { it.copy(select = it.select.copy(selectedCrewId = crewId)) }
    }

    /** 다음 단계로 넘어간다. 현재 단계의 선택이 끝나지 않았거나 마지막 단계이면 그대로 둔다. */
    internal fun moveToNextStep() {
        uiStateFlow.update { state ->
            val next = state.step.next
            if (state.canMoveNext && next != null) state.copy(step = next) else state
        }
    }

    /** 이전 단계로 돌아간다. 첫 단계이면 그대로 둔다. */
    internal fun moveToPreviousStep() {
        uiStateFlow.update { state -> state.step.previous?.let { state.copy(step = it) } ?: state }
    }

    /** 기간 계산의 기준 날짜를 [today]로 갱신한다. 화면에 들어올 때와 앱에서 돌아올 때 날짜가 바뀌었을 수 있어 호출한다. */
    internal fun refreshToday(
        today: LocalDate,
    ) {
        updateInput { it.copy(today = today) }
    }

    internal fun selectFrequency(
        frequency: CrewPromiseFrequency,
    ) {
        updateInput { it.copy(frequency = frequency) }
    }

    /** 주 n일의 n을 [days]로 바꾼다. 7일이면 하루 n회로 바뀐다. */
    internal fun changeWeeklyDays(
        days: Int,
    ) {
        updateInput { it.withWeeklyDays(days) }
    }

    internal fun changeDailyCount(
        count: Int,
    ) {
        updateInput { it.copy(dailyCount = count.coerceIn(PROMISE_DAILY_COUNT_MIN, PROMISE_DAILY_COUNT_MAX)) }
    }

    internal fun selectPeriodOption(
        option: CrewPromisePeriodOption,
    ) {
        updateInput { it.copy(periodOption = option) }
    }

    /** 인증 방식을 켜고 끈다. 이미 고른 방식을 다시 누르면 해제된다. */
    internal fun toggleVerifyMethod(
        method: CrewPromiseVerifyMethod,
    ) {
        updateInput { input ->
            val methods = input.verifyMethods.toMutableSet().apply { if (!add(method)) remove(method) }
            input.copy(verifyMethods = methods.toImmutableSet())
        }
    }

    internal fun toggleReminder(
        enabled: Boolean,
    ) {
        updateInput { it.copy(isReminderEnabled = enabled) }
    }

    internal fun changeReminderTime(
        time: LocalTime,
    ) {
        updateInput { it.copy(reminderTime = time) }
    }

    /**
     * 시작 버튼을 눌러 [today] 기준으로 기간을 확정하고 공약을 만든다. 조건을 지키지 못했거나 요청 중이면 보내지 않는다.
     * 저장된 기간이 화면에 보이던 기간과 다르면 [CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar]를 보낸다.
     */
    internal fun startPromise(
        today: LocalDate,
    ) {
        val state = uiStateFlow.value
        if (state.isCreating) return
        val crewId = state.select.selectedCrewId ?: return
        val shown = state.input.period
        updateInput { it.startPromise(today) }
        val started = uiStateFlow.value.input.started ?: return

        uiStateFlow.update { it.copy(isCreating = true) }
        viewModelScope.launch { create(crewId, started.period, shown, canRetry = true) }
    }

    /** 자정이 지나 시작일이 과거가 되면 서버가 거절하므로, 오늘 날짜로 다시 계산해 한 번만 다시 보낸다. */
    private suspend fun create(
        crewId: String,
        period: CrewPromisePeriod,
        shown: CrewPromisePeriod,
        canRetry: Boolean,
    ) {
        promiseRepository.createPromise(crewId, uiStateFlow.value.input.toSettings(period))
            .onSuccess { saved ->
                uiStateFlow.update { state ->
                    val reminderTime = state.input.reminderTime.takeIf { state.input.isReminderEnabled }
                    state.copy(isCreating = false, completed = saved.toCompleteUiModel(reminderTime))
                }
                if (saved.startsOn != shown.start || saved.endsOn != shown.end) {
                    sideEffectChannel.send(CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar)
                }
            }
            .onFailure { error ->
                if (error is PromiseException.StartDateInvalid && canRetry) {
                    updateInput { it.startPromise(clock.todayIn(TimeZone.currentSystemDefault())) }
                    val retried = uiStateFlow.value.input.started
                    if (retried != null) {
                        create(crewId, retried.period, shown, canRetry = false)
                        return
                    }
                }
                uiStateFlow.update { it.copy(isCreating = false) }
                sideEffectChannel.send(
                    if (error is PromiseException.NotMember || error is PromiseException.CrewEnded) {
                        CrewPromiseCreateSideEffect.CloseAsNotMember
                    } else {
                        CrewPromiseCreateSideEffect.ShowToast(error.toCrewErrorMessage())
                    },
                )
            }
    }

    private fun updateInput(
        transform: (CrewPromiseInputUiModel) -> CrewPromiseInputUiModel,
    ) {
        uiStateFlow.update { it.copy(input = transform(it.input)) }
    }
}
