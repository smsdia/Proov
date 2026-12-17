package com.proov.proov.presentation.crew.impl.promise.detail.reminder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.component.bottomsheet.ProovTimePickerBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.component.CrewPromiseReminderNotification
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.component.CrewPromiseReminderTime
import com.proov.proov.presentation.crew.impl.promise.input.util.toReminderTimeText
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_reminder
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_permission_notice
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_time_confirm
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_time_label

@Composable
internal fun CrewPromiseReminderRoute(
    navigateUp: () -> Unit,
    viewModel: CrewPromiseReminderViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        ProovTimePickerBottomSheet(
            hour = uiState.reminderTime.hour,
            minute = uiState.reminderTime.minute,
            title = stringResource(Res.string.crew_promise_reminder_time_label),
            confirmText = stringResource(Res.string.crew_promise_reminder_time_confirm),
            onConfirm = { hour, minute ->
                viewModel.changeReminderTime(LocalTime(hour = hour, minute = minute))
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    CrewPromiseReminderScreen(
        isReminderEnabled = uiState.isReminderEnabled,
        reminderTime = uiState.reminderTime,
        onReminderToggle = viewModel::toggleReminder,
        onClickTime = { showTimePicker = true },
        onClickBack = navigateUp,
        onClickSave = {
            viewModel.save()
            navigateUp()
        },
    )
}

@Composable
private fun CrewPromiseReminderScreen(
    isReminderEnabled: Boolean,
    reminderTime: LocalTime,
    onReminderToggle: (Boolean) -> Unit,
    onClickTime: () -> Unit,
    onClickBack: () -> Unit,
    onClickSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 16.dp)
            .navigationBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_promise_detail_more_reminder),
            onClickBack = onClickBack,
        )

        Spacer(modifier = Modifier.height(12.dp))

        CrewPromiseReminderNotification(
            isChecked = isReminderEnabled,
            onCheckedChange = onReminderToggle,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        if (isReminderEnabled) {
            Spacer(modifier = Modifier.height(20.dp))

            CrewPromiseReminderTime(
                time = reminderTime.toReminderTimeText(),
                onClickTime = onClickTime,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(
                    color = Proov.colors.neutral.n150,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(vertical = 13.dp, horizontal = 12.dp)
        ) {
            Text(
                text = stringResource(Res.string.crew_promise_reminder_permission_notice),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        ProovButton(
            text = "저장하기",
            onClick = onClickSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            size = ProovButtonSize.Large
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseReminderScreenPreview() {
    ProovTheme {
        CrewPromiseReminderScreen(
            isReminderEnabled = true,
            reminderTime = LocalTime(hour = 8, minute = 0),
            onReminderToggle = {},
            onClickTime = {},
            onClickBack = {},
            onClickSave = {},
        )
    }
}
