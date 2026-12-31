package com.proov.proov.presentation.crew.impl.promise.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.proov.proov.core.designsystem.component.loading.ProovLoadingOverlay
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.core.trigger.model.SnackbarState
import com.proov.proov.presentation.crew.impl.promise.create.complete.CrewPromiseCreateCompleteScreen
import com.proov.proov.presentation.crew.impl.promise.create.component.CrewPromiseCreateTopbar
import com.proov.proov.presentation.crew.impl.promise.create.model.CrewPromiseCreateStep
import com.proov.proov.presentation.crew.impl.promise.create.step.CrewPromiseSelectContent
import com.proov.proov.presentation.crew.impl.promise.create.step.component.CrewPromiseCrewRow
import com.proov.proov.presentation.crew.impl.promise.input.CrewPromiseInputContent
import com.proov.proov.presentation.crew.impl.promise.input.model.currentLocalDate
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_not_member
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_changed
import proov.presentation.crew.impl.generated.resources.crew_promise_input_start

@Composable
internal fun CrewPromiseCreateRoute(
    crewId: String?,
    navigateUp: () -> Unit,
    navigateToCrewCreate: () -> Unit,
    navigateToHome: () -> Unit,
    viewModel: CrewPromiseCreateViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val completed = uiState.completed
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current

    LaunchedEffect(crewId) {
        viewModel.startWithCrew(crewId)
    }

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            CrewPromiseCreateSideEffect.ShowPeriodChangedSnackbar ->
                globalUiEventTrigger.showSnackbar(
                    SnackbarState.Info(getString(Res.string.crew_promise_complete_period_changed)),
                )
            is CrewPromiseCreateSideEffect.ShowToast -> globalUiEventTrigger.showToast(getString(sideEffect.message))
            CrewPromiseCreateSideEffect.CloseAsNotMember -> {
                globalUiEventTrigger.showSnackbar(SnackbarState.Info(getString(Res.string.crew_detail_not_member)))
                navigateUp()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.loadCrews()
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

    Box(modifier = Modifier.fillMaxSize()) {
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
                    is CrewPromiseCreateAction.ReminderTimeChange -> viewModel.changeReminderTime(action.time)
                    CrewPromiseCreateAction.StartClick -> viewModel.startPromise(currentLocalDate())
                }
            },
        )

        ProovLoadingOverlay(visible = uiState.isCreating)
    }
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
                input = uiState.input,
                buttonText = stringResource(Res.string.crew_promise_input_start),
                onFrequencyClick = { onAction(CrewPromiseCreateAction.FrequencyClick(it)) },
                onWeeklyDaysChange = { onAction(CrewPromiseCreateAction.WeeklyDaysChange(it)) },
                onDailyCountChange = { onAction(CrewPromiseCreateAction.DailyCountChange(it)) },
                onPeriodOptionClick = { onAction(CrewPromiseCreateAction.PeriodOptionClick(it)) },
                onVerifyMethodClick = { onAction(CrewPromiseCreateAction.VerifyMethodClick(it)) },
                onReminderToggle = { onAction(CrewPromiseCreateAction.ReminderToggle(it)) },
                onReminderTimeChange = { onAction(CrewPromiseCreateAction.ReminderTimeChange(it)) },
                onStartClick = { onAction(CrewPromiseCreateAction.StartClick) },
                header = {
                    uiState.selectedCrew?.let { crew ->
                        CrewPromiseCrewRow(
                            crew = crew,
                            onChangeClick = { onAction(CrewPromiseCreateAction.CrewChangeClick) },
                        )
                    }
                },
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
