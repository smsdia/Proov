package com.proov.proov.presentation.crew.impl.promise.create

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MAX
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MIN
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseCreateViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(
        CrewPromiseCreateUiState(select = CrewPromiseSelectUiModel(crews = CrewPromiseSelectCrewUiModel.fakes())),
    )
    internal val uiState: StateFlow<CrewPromiseCreateUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseCreateSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseCreateSideEffect> = sideEffectChannel.receiveAsFlow()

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
     * 시작 버튼을 눌러 [today] 기준으로 기간을 확정한다.
     * 조건을 지키지 못했으면 [CrewPromiseInputUiModel.started]를 채우지 않는다.
     * 확정 기간이 화면에 보이던 기간과 다르면 [CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar]를 보낸다.
     */
    internal fun startPromise(
        today: LocalDate,
    ) {
        updateInput { it.startPromise(today) }
        if (uiStateFlow.value.input.started?.periodChanged == true) {
            sideEffectChannel.trySend(CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar)
        }
    }

    private fun updateInput(
        transform: (CrewPromiseInputUiModel) -> CrewPromiseInputUiModel,
    ) {
        uiStateFlow.update { it.copy(input = transform(it.input)) }
    }
}
