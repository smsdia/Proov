package com.proov.proov.presentation.crew.impl.promise.detail.edit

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
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.edit.component.CrewPromiseEditNotice
import com.proov.proov.presentation.crew.impl.promise.input.CrewPromiseInputContent
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriodOption
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.model.currentLocalDate
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_edit
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_save

@Composable
internal fun CrewPromiseEditRoute(
    navigateUp: () -> Unit,
    viewModel: CrewPromiseEditViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 화면을 켜 둔 채 자정이 지났을 수 있어 앱으로 돌아올 때마다 오늘 날짜로 기간을 다시 계산한다
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshToday(currentLocalDate())
    }

    CrewPromiseEditScreen(
        uiState = uiState,
        onClickBack = navigateUp,
        onFrequencyClick = viewModel::selectFrequency,
        onWeeklyDaysChange = viewModel::changeWeeklyDays,
        onDailyCountChange = viewModel::changeDailyCount,
        onPeriodOptionClick = viewModel::selectPeriodOption,
        onVerifyMethodClick = viewModel::toggleVerifyMethod,
        onReminderToggle = viewModel::toggleReminder,
        onReminderTimeChange = viewModel::changeReminderTime,
        onSaveClick = {
            viewModel.save()
            navigateUp()
        },
    )
}

@Composable
private fun CrewPromiseEditScreen(
    uiState: CrewPromiseEditUiState,
    onClickBack: () -> Unit,
    onFrequencyClick: (CrewPromiseFrequency) -> Unit,
    onWeeklyDaysChange: (Int) -> Unit,
    onDailyCountChange: (Int) -> Unit,
    onPeriodOptionClick: (CrewPromisePeriodOption) -> Unit,
    onVerifyMethodClick: (CrewPromiseVerifyMethod) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onReminderTimeChange: (LocalTime) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_promise_detail_more_edit),
            onClickBack = onClickBack,
        )

        CrewPromiseInputContent(
            input = uiState.input,
            buttonText = stringResource(Res.string.crew_promise_edit_save),
            onFrequencyClick = onFrequencyClick,
            onWeeklyDaysChange = onWeeklyDaysChange,
            onDailyCountChange = onDailyCountChange,
            onPeriodOptionClick = onPeriodOptionClick,
            onVerifyMethodClick = onVerifyMethodClick,
            onReminderToggle = onReminderToggle,
            onReminderTimeChange = onReminderTimeChange,
            onStartClick = onSaveClick,
            header = { CrewPromiseEditNotice(remainingCount = uiState.remainingCount) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseEditScreenPreview() {
    ProovTheme {
        CrewPromiseEditScreen(
            uiState = CrewPromiseEditUiState(remainingCount = 3),
            onClickBack = {},
            onFrequencyClick = {},
            onWeeklyDaysChange = {},
            onDailyCountChange = {},
            onPeriodOptionClick = {},
            onVerifyMethodClick = {},
            onReminderToggle = {},
            onReminderTimeChange = {},
            onSaveClick = {},
        )
    }
}
