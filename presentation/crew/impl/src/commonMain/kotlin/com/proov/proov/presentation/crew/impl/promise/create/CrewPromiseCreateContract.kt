package com.proov.proov.presentation.crew.impl.promise.create

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseInputUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectUiModel

/**
 * 단계마다 쓰는 값은 각 단계 모델이 가지고, 단계를 오가도 값이 남도록 항상 함께 보관한다.
 *
 * @property step 지금 보여 주는 단계.
 * @property select STEP1(모임 선택) 본문이 그리는 값.
 * @property input STEP2(공약 상세) 본문이 그리는 값.
 */
@Immutable
internal data class CrewPromiseCreateUiState(
    val step: CrewPromiseCreateStep = CrewPromiseCreateStep.STEP1,
    val select: CrewPromiseSelectUiModel = CrewPromiseSelectUiModel(),
    val input: CrewPromiseInputUiModel = CrewPromiseInputUiModel,
) {
    /** 현재 단계에서 다음 단계로 넘어갈 수 있는지 여부. */
    val canMoveNext: Boolean
        get() = step.next != null && (step != CrewPromiseCreateStep.STEP1 || select.isNextEnabled)
}

internal sealed interface CrewPromiseCreateAction {
    data object BackClick : CrewPromiseCreateAction

    data class CrewClick(val crewId: String) : CrewPromiseCreateAction

    data object NewCrewClick : CrewPromiseCreateAction

    data object NextClick : CrewPromiseCreateAction
}
