package com.proov.proov.presentation.crew.impl.promise.detail.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodPolicy
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MAX
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_DAILY_COUNT_MIN
import com.proov.proov.presentation.crew.impl.promise.input.model.PROMISE_WEEKLY_DAYS_MIN
import com.proov.proov.presentation.crew.impl.promise.input.model.toSettings
import com.proov.proov.presentation.crew.impl.promise.input.model.toUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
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
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_end_date_passed
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_error_revision_limit
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted

/**
 * [promiseId] 공약의 수정 입력을 관리하는 ViewModel. 입력 규칙은 생성 화면과 같은 [CrewPromiseInputUiModel]을 쓰고,
 * 기간은 처음 저장된 시작일부터 계산한다. [Factory]로 공약 id를 넘겨 생성한다.
 */
@AssistedInject
class CrewPromiseEditViewModel(
    @Assisted private val promiseId: String,
    private val promiseRepository: PromiseRepository,
    private val reminderStore: CrewPromiseReminderStore,
) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(CrewPromiseEditUiState())
    internal val uiState: StateFlow<CrewPromiseEditUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<CrewPromiseEditSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<CrewPromiseEditSideEffect> = sideEffectChannel.receiveAsFlow()

    private var saveJob: Job? = null

    init {
        load()
    }

    /** 저장된 공약을 한 번 불러와 입력을 채운다. 고치는 중인 입력을 덮지 않도록 다시 불러오지 않는다. 실패하면 화면을 닫는다. */
    private fun load() {
        viewModelScope.launch {
            val summary = async { promiseRepository.getPromiseSummary(promiseId) }
            val detail = async { promiseRepository.getPromiseDetail(promiseId) }
            val summaryResult = summary.await()
            val detailResult = detail.await()

            val error = summaryResult.exceptionOrNull() ?: detailResult.exceptionOrNull()
            if (error != null) {
                sideEffectChannel.send(error.toLoadSideEffect())
                return@launch
            }
            val loadedSummary = summaryResult.getOrThrow()
            val loadedDetail = detailResult.getOrThrow()
            uiStateFlow.update {
                it.copy(
                    input = createInput(loadedSummary, loadedDetail, it.input.today),
                    remainingCount = loadedSummary.remainingRevisionCount ?: 0,
                    isLoaded = true,
                )
            }
        }
    }

    private fun createInput(
        summary: PromiseSummary,
        detail: PromiseDetail,
        today: LocalDate,
    ): CrewPromiseInputUiModel {
        val frequency = CrewPromiseFrequency.from(detail.weeklyTargetDays, detail.dailyTargetCount)
        val saved = CrewPromisePeriod(detail.startsOn, detail.endsOn)
        val option = CrewPromisePeriodOption.entries.firstOrNull { option ->
            option.weeks?.let { CrewPromisePeriodPolicy.fromFixedStart(detail.startsOn, it) } == saved
        } ?: CrewPromisePeriodOption.CUSTOM
        val reminderTime = reminderStore.reminderTime.value
        val isDaily = frequency == CrewPromiseFrequency.DAILY
        return CrewPromiseInputUiModel(
            today = today,
            title = TextFieldState(summary.title),
            frequency = frequency,
            weeklyDays = if (isDaily) PROMISE_WEEKLY_DAYS_MIN else detail.weeklyTargetDays,
            dailyCount = detail.dailyTargetCount,
            periodOption = option,
            customPeriod = saved.takeIf { option == CrewPromisePeriodOption.CUSTOM },
            fixedStart = detail.startsOn,
            savedEnd = detail.endsOn,
            verifyMethods = detail.verificationMethods.map { it.toUiModel() }.toImmutableSet(),
            isReminderEnabled = reminderTime != null,
            reminderTime = reminderTime ?: CrewPromiseInputUiModel().reminderTime,
        )
    }

    /** 기간 카드를 켜고 끄는 기준 날짜를 [today]로 갱신한다. */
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

    /** 기간 카드를 고른다. 종료일이 지나 꺼진 카드는 무시한다. */
    internal fun selectPeriodOption(
        option: CrewPromisePeriodOption,
    ) {
        updateInput { if (it.isPeriodOptionEnabled(option)) it.copy(periodOption = option) else it }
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
     * 처음 저장된 시작일과 고른 종료일로 공약을 고친다. 성공하면 알림을 기기에 저장하고 화면을 닫는다.
     * 실패하면 입력을 그대로 두고 안내한다. 수정 버튼을 켤 수 없거나 요청 중이면 무시한다.
     */
    internal fun save() {
        val state = uiStateFlow.value
        if (!state.isSaveEnabled || saveJob?.isActive == true) return
        val input = state.input
        uiStateFlow.update { it.copy(isSaving = true) }
        saveJob = viewModelScope.launch {
            promiseRepository.updatePromise(promiseId, input.toSettings(input.period))
                .onSuccess {
                    reminderStore.save(input.reminderTime.takeIf { input.isReminderEnabled })
                    sideEffectChannel.send(CrewPromiseEditSideEffect.Close)
                }
                .onFailure { error ->
                    uiStateFlow.update {
                        it.copy(
                            isSaving = false,
                            remainingCount = if (error is PromiseException.RevisionLimit) 0 else it.remainingCount,
                        )
                    }
                    sideEffectChannel.send(error.toSaveSideEffect())
                }
        }
    }

    private fun updateInput(
        transform: (CrewPromiseInputUiModel) -> CrewPromiseInputUiModel,
    ) {
        uiStateFlow.update { it.copy(input = transform(it.input)) }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(
            @Assisted promiseId: String,
        ): CrewPromiseEditViewModel
    }
}

/** 고칠 공약을 불러오지 못했을 때. 입력을 채울 수 없으므로 모두 화면을 닫는다. */
private fun Throwable.toLoadSideEffect(): CrewPromiseEditSideEffect = when (this) {
    is PromiseException.NotMember -> CrewPromiseEditSideEffect.CloseAsNotMember
    is PromiseException.PromiseNotFound -> CrewPromiseEditSideEffect.CloseWithToast(
        Res.string.crew_promise_error_deleted
    )
    is ProovException.NetworkUnavailable -> CrewPromiseEditSideEffect.CloseWithToast(Res.string.crew_error_network)
    else -> CrewPromiseEditSideEffect.CloseWithToast(Res.string.crew_promise_edit_error_failed)
}

private fun Throwable.toSaveSideEffect(): CrewPromiseEditSideEffect = when (this) {
    is PromiseException.NotMember -> CrewPromiseEditSideEffect.CloseAsNotMember
    is PromiseException.PromiseNotFound -> CrewPromiseEditSideEffect.CloseWithToast(
        Res.string.crew_promise_error_deleted
    )
    is PromiseException.RevisionLimit -> CrewPromiseEditSideEffect.ShowToast(
        Res.string.crew_promise_edit_error_revision_limit
    )
    is PromiseException.EndDatePassed ->
        CrewPromiseEditSideEffect.ShowToast(Res.string.crew_promise_edit_error_end_date_passed)
    is PromiseException.CrewEnded -> CrewPromiseEditSideEffect.ShowToast(Res.string.crew_promise_edit_error_crew_ended)
    is ProovException.NetworkUnavailable -> CrewPromiseEditSideEffect.ShowToast(Res.string.crew_error_network)
    else -> CrewPromiseEditSideEffect.ShowToast(Res.string.crew_promise_edit_error_failed)
}
