package com.proov.proov.presentation.crew.impl.promise.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.create.component.CrewPromiseCreateTopbar
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.step.CrewPromiseInputContent
import com.proov.proov.presentation.crew.impl.promise.create.step.CrewPromiseSelectContent
import dev.zacsweers.metrox.viewmodel.metroViewModel

@Composable
internal fun CrewPromiseCreateRoute(
    navigateUp: () -> Unit,
    navigateToCrewCreate: () -> Unit,
    viewModel: CrewPromiseCreateViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 첫 단계가 아니면 뒤로가기가 이전 단계로 돌아가고, 첫 단계에서는 화면을 나간다
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = uiState.step.previous != null,
        onBackCompleted = viewModel::moveToPreviousStep,
    )

    CrewPromiseCreateScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CrewPromiseCreateAction.BackClick ->
                    if (uiState.step.previous != null) viewModel.moveToPreviousStep() else navigateUp()
                is CrewPromiseCreateAction.CrewClick -> viewModel.selectCrew(action.crewId)
                CrewPromiseCreateAction.NewCrewClick -> navigateToCrewCreate()
                CrewPromiseCreateAction.NextClick -> viewModel.moveToNextStep()
            }
        },
    )
}

@Composable
private fun CrewPromiseCreateScreen(
    uiState: CrewPromiseCreateUiState,
    onAction: (CrewPromiseCreateAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70),
    ) {
        CrewPromiseCreateTopbar(
            step = uiState.step,
            onClickBack = { onAction(CrewPromiseCreateAction.BackClick) },
        )

        when (uiState.step) {
            CrewPromiseCreateStep.STEP1 -> CrewPromiseSelectContent(
                select = uiState.select,
                onCrewClick = { onAction(CrewPromiseCreateAction.CrewClick(it)) },
                onNewCrewClick = { onAction(CrewPromiseCreateAction.NewCrewClick) },
                onNextClick = { onAction(CrewPromiseCreateAction.NextClick) },
            )
            CrewPromiseCreateStep.STEP2 -> CrewPromiseInputContent(input = uiState.input)
        }
    }
}

@Preview
@Composable
private fun CrewPromiseCreateScreenPreview() {
    ProovTheme {
        CrewPromiseCreateScreen(
            uiState = CrewPromiseCreateUiState(),
            onAction = {},
        )
    }
}
