package com.proov.proov.presentation.crew.impl.promise.create

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectCrewUiModel
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseSelectUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseCreateViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(
        CrewPromiseCreateUiState(select = CrewPromiseSelectUiModel(crews = CrewPromiseSelectCrewUiModel.fakes())),
    )
    internal val uiState: StateFlow<CrewPromiseCreateUiState> = uiStateFlow.asStateFlow()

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
}
