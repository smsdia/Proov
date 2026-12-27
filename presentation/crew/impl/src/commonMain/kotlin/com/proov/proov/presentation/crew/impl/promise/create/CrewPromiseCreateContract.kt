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
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource

/**
 * 단계마다 쓰는 값은 각 단계 모델이 가지고, 단계를 오가도 값이 남도록 항상 함께 보관한다.
 *
 * @property step 지금 보여 주는 단계.
 * @property select STEP1(모임 선택) 본문이 그리는 값.
 * @property input STEP2(공약 상세) 본문이 그리는 값.
 * @property isCreating 공약 생성 요청 중인지 여부. 요청 중에는 시작 버튼을 다시 눌러도 무시한다.
 * @property completed 서버가 저장한 공약의 요약. 값이 있으면 입력 단계 대신 생성 완료 화면을 그린다.
 */
@Stable
internal data class CrewPromiseCreateUiState(
    val step: CrewPromiseCreateStep = CrewPromiseCreateStep.STEP1,
    val select: CrewPromiseSelectUiModel = CrewPromiseSelectUiModel(),
    val input: CrewPromiseInputUiModel = CrewPromiseInputUiModel(),
    val isCreating: Boolean = false,
    val completed: CrewPromiseCompleteUiModel? = null,
) {
    /** 현재 단계에서 다음 단계로 넘어갈 수 있는지 여부. */
    val canMoveNext: Boolean
        get() = step.next != null && (step != CrewPromiseCreateStep.STEP1 || select.isNextEnabled)

    /** STEP1에서 고른 모임. STEP2 상단에 보여 준다. */
    val selectedCrew: CrewPromiseSelectCrewUiModel?
        get() = select.crews.firstOrNull { it.crewId == select.selectedCrewId }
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
    /** 날짜가 바뀌었거나 서버가 첫 주를 보정해 저장된 기간이 화면에 보이던 기간과 달라졌음을 알리는 스낵바를 띄운다. */
    data object ShowPeriodChangedSnackbar : CrewPromiseCreateSideEffect

    data class ShowToast(val message: StringResource) : CrewPromiseCreateSideEffect

    /** 더 이상 모임 참여자가 아니거나 모임이 사라져 안내 스낵바를 띄우고 화면을 닫는다. */
    data object CloseAsNotMember : CrewPromiseCreateSideEffect
}
