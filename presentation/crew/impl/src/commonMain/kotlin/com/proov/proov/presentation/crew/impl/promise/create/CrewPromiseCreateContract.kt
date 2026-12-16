package com.proov.proov.presentation.crew.impl.promise.create

import androidx.compose.runtime.Stable
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCompleteUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalTime

/**
 * 단계마다 쓰는 값은 각 단계 모델이 가지고, 단계를 오가도 값이 남도록 항상 함께 보관한다.
 *
 * @property step 지금 보여 주는 단계.
 * @property select STEP1(모임 선택) 본문이 그리는 값.
 * @property input STEP2(공약 상세) 본문이 그리는 값. 시작 버튼으로 확정되면 [completed]의 재료가 된다.
 */
@Stable
internal data class CrewPromiseCreateUiState(
    val step: CrewPromiseCreateStep = CrewPromiseCreateStep.STEP1,
    val select: CrewPromiseSelectUiModel = CrewPromiseSelectUiModel(),
    val input: CrewPromiseInputUiModel = CrewPromiseInputUiModel(),
) {
    /** 현재 단계에서 다음 단계로 넘어갈 수 있는지 여부. */
    val canMoveNext: Boolean
        get() = step.next != null && (step != CrewPromiseCreateStep.STEP1 || select.isNextEnabled)

    /** STEP1에서 고른 모임. STEP2 상단에 보여 준다. */
    val selectedCrew: CrewPromiseSelectCrewUiModel?
        get() = select.crews.firstOrNull { it.crewId == select.selectedCrewId }

    /** 시작 버튼으로 확정된 공약의 요약. 값이 있으면 입력 단계 대신 생성 완료 화면을 그린다. 확정 전이면 `null`이다. */
    val completed: CrewPromiseCompleteUiModel?
        get() {
            val started = input.started ?: return null
            return CrewPromiseCompleteUiModel(
                title = input.normalizedTitle,
                crewName = selectedCrew?.name.orEmpty(),
                frequency = input.frequency,
                weeklyDays = input.weeklyDays,
                dailyCount = input.dailyCount,
                period = started.period,
                verifyMethods = CrewPromiseVerifyMethod.entries.filter { it in input.verifyMethods }.toImmutableList(),
                reminderTime = input.reminderTime.takeIf { input.isReminderEnabled },
            )
        }
}

internal sealed interface CrewPromiseCreateAction {
    data object BackClick : CrewPromiseCreateAction

    data class CrewClick(val crewId: String) : CrewPromiseCreateAction

    data object NewCrewClick : CrewPromiseCreateAction

    data object NextClick : CrewPromiseCreateAction

    data object CrewChangeClick : CrewPromiseCreateAction

    data class FrequencyClick(val frequency: CrewPromiseFrequency) : CrewPromiseCreateAction

    data class WeeklyDaysChange(val days: Int) : CrewPromiseCreateAction

    data class DailyCountChange(val count: Int) : CrewPromiseCreateAction

    data class PeriodOptionClick(val option: CrewPromisePeriodOption) : CrewPromiseCreateAction

    data class VerifyMethodClick(val method: CrewPromiseVerifyMethod) : CrewPromiseCreateAction

    data class ReminderToggle(val enabled: Boolean) : CrewPromiseCreateAction

    data class ReminderTimeChange(val time: LocalTime) : CrewPromiseCreateAction

    data object StartClick : CrewPromiseCreateAction
}

internal sealed interface CrewPromiseCreateSideEffect {
    /** 시작 버튼을 누른 사이 날짜가 바뀌어 확정 기간이 화면에 보이던 기간과 달라졌음을 알리는 스낵바를 띄운다. */
    data object ShowPeriodChangedSnackbar : CrewPromiseCreateSideEffect
}
