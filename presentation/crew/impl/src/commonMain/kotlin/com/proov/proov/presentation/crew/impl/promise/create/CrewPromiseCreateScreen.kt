package com.proov.proov.presentation.crew.impl.promise.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.proov.proov.core.common.extension.collectSideEffect
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.promise.create.complete.CrewPromiseCreateCompleteScreen
import com.proov.proov.presentation.crew.impl.promise.create.component.CrewPromiseCreateTopbar
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.model.currentLocalDate
import com.proov.proov.presentation.crew.impl.promise.create.step.CrewPromiseInputContent
import com.proov.proov.presentation.crew.impl.promise.create.step.CrewPromiseSelectContent
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.getString
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_changed

@Composable
internal fun CrewPromiseCreateRoute(
    navigateUp: () -> Unit,
    navigateToCrewCreate: () -> Unit,
    navigateToHome: () -> Unit,
    viewModel: CrewPromiseCreateViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val completed = uiState.completed
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar ->
                globalUiEventTrigger.showSnackbar(
                    SnackbarState.Info(getString(Res.string.crew_promise_complete_period_changed)),
                )
        }
    }

    // 화면을 켜 둔 채 자정이 지났을 수 있어 앱으로 돌아올 때마다 오늘 날짜로 기간을 다시 계산한다
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshToday(currentLocalDate())
    }

    // 시작 후 뒤로 가면 같은 공약이 다시 만들어질 수 있는 폼으로 돌아가므로 홈으로 보낸다.
    // 그 전에는 첫 단계가 아니면 이전 단계로 돌아가고, 첫 단계에서는 화면을 나간다
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = completed != null || uiState.step.previous != null,
        onBackCompleted = if (completed != null) navigateToHome else viewModel::moveToPreviousStep,
    )

    if (completed != null) {
        CrewPromiseCreateCompleteScreen(
            completed = completed,
            navigateToHome = navigateToHome,
        )
        return
    }

    CrewPromiseCreateScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                CrewPromiseCreateAction.BackClick ->
                    if (uiState.step.previous != null) viewModel.moveToPreviousStep() else navigateUp()
                is CrewPromiseCreateAction.CrewClick -> viewModel.selectCrew(action.crewId)
                CrewPromiseCreateAction.NewCrewClick -> navigateToCrewCreate()
                CrewPromiseCreateAction.NextClick -> viewModel.moveToNextStep()
                CrewPromiseCreateAction.CrewChangeClick -> viewModel.moveToPreviousStep()
                is CrewPromiseCreateAction.FrequencyClick -> viewModel.selectFrequency(action.frequency)
                is CrewPromiseCreateAction.WeeklyDaysChange -> viewModel.changeWeeklyDays(action.days)
                is CrewPromiseCreateAction.DailyCountChange -> viewModel.changeDailyCount(action.count)
                is CrewPromiseCreateAction.PeriodOptionClick -> viewModel.selectPeriodOption(action.option)
                is CrewPromiseCreateAction.VerifyMethodClick -> viewModel.toggleVerifyMethod(action.method)
                is CrewPromiseCreateAction.ReminderToggle -> viewModel.toggleReminder(action.enabled)
                CrewPromiseCreateAction.StartClick -> viewModel.startPromise(currentLocalDate())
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
            CrewPromiseCreateStep.STEP2 -> CrewPromiseInputContent(
                crew = uiState.selectedCrew,
                input = uiState.input,
                onCrewChangeClick = { onAction(CrewPromiseCreateAction.CrewChangeClick) },
                onFrequencyClick = { onAction(CrewPromiseCreateAction.FrequencyClick(it)) },
                onWeeklyDaysChange = { onAction(CrewPromiseCreateAction.WeeklyDaysChange(it)) },
                onDailyCountChange = { onAction(CrewPromiseCreateAction.DailyCountChange(it)) },
                onPeriodOptionClick = { onAction(CrewPromiseCreateAction.PeriodOptionClick(it)) },
                onVerifyMethodClick = { onAction(CrewPromiseCreateAction.VerifyMethodClick(it)) },
                onReminderToggle = { onAction(CrewPromiseCreateAction.ReminderToggle(it)) },
                onStartClick = { onAction(CrewPromiseCreateAction.StartClick) },
            )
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
