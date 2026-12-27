package com.proov.proov.presentation.crew.impl.promise.detail.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** 공약 수정 화면의 입력 상태를 관리하는 ViewModel. 입력 규칙은 생성 화면과 같은 [CrewPromiseInputUiModel]을 쓴다. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseEditViewModel(private val reminderStore: CrewPromiseReminderStore) : ViewModel() {
    // TODO: 공약 상세 조회 배포 후 공약 id로 상세를 조회해 초기값(처음 저장된 시작일 포함)과 남은 수정 횟수를 채운다
    private val uiStateFlow = MutableStateFlow(createUiState())
    internal val uiState: StateFlow<CrewPromiseEditUiState> = uiStateFlow.asStateFlow()

    private fun createUiState(): CrewPromiseEditUiState {
        val info = CrewPromiseDetailInfoUiModel.fake()
        val reminderTime = reminderStore.reminderTime.value
        return CrewPromiseEditUiState(
            input = CrewPromiseInputUiModel(
                title = TextFieldState("매일 30분 독서"),
                frequency = info.frequency,
                weeklyDays = info.weeklyDays,
                dailyCount = info.dailyCount,
                periodOption = CrewPromisePeriodOption.CUSTOM,
                customPeriod = info.period,
                verifyMethods = info.verifyMethods.toImmutableSet(),
                isReminderEnabled = reminderTime != null,
                reminderTime = reminderTime ?: CrewPromiseInputUiModel().reminderTime,
            ),
            remainingCount = 3,
        )
    }

    /** 기간 계산의 기준 날짜를 [today]로 갱신한다. */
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

    /** 수정한 알림 설정을 저장소에 반영해 상세와 알림 설정 화면에도 보이게 한다. */
    internal fun save() {
        // TODO: 공약 상세 조회 배포 후 PromiseRepository.updatePromise로 저장한다. 알림은 기기에만 저장한다
        val input = uiStateFlow.value.input
        reminderStore.save(input.reminderTime.takeIf { input.isReminderEnabled })
    }

    private fun updateInput(
        transform: (CrewPromiseInputUiModel) -> CrewPromiseInputUiModel,
    ) {
        uiStateFlow.update { it.copy(input = transform(it.input)) }
    }
}
