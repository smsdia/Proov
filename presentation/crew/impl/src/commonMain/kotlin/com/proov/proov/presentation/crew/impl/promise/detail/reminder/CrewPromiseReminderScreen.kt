package com.proov.proov.presentation.crew.impl.promise.detail.reminder

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovTimePickerBottomSheet
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.component.CrewPromiseReminderNotification
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.component.CrewPromiseReminderTime
import com.proov.proov.presentation.crew.impl.promise.input.util.toReminderTimeText
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_reminder
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_time_confirm
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_time_label

// TODO: 화면에 보여 줄 데이터가 정해지면 공약 id를 받는 ViewModel과 UiState를 추가
@Composable
internal fun CrewPromiseReminderRoute(
    navigateUp: () -> Unit,
) {
    // TODO: 서버 연동 시 ViewModel의 UiState로 교체
    val info = remember { CrewPromiseDetailInfoUiModel.fake() }
    var reminderTime by remember { mutableStateOf(info.reminderTime) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        val time = reminderTime ?: LocalTime(hour = 8, minute = 0)
        ProovTimePickerBottomSheet(
            hour = time.hour,
            minute = time.minute,
            title = stringResource(Res.string.crew_promise_reminder_time_label),
            confirmText = stringResource(Res.string.crew_promise_reminder_time_confirm),
            onConfirm = { hour, minute ->
                reminderTime = LocalTime(hour = hour, minute = minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    CrewPromiseReminderScreen(
        isReminderEnabled = reminderTime != null,
        reminderTime = reminderTime ?: LocalTime(hour = 8, minute = 0),
        onReminderToggle = { reminderTime = if (it) LocalTime(hour = 8, minute = 0) else null },
        onClickTime = { showTimePicker = true },
        onClickBack = navigateUp,
    )
}

@Composable
private fun CrewPromiseReminderScreen(
    isReminderEnabled: Boolean,
    reminderTime: LocalTime,
    onReminderToggle: (Boolean) -> Unit,
    onClickTime: () -> Unit,
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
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
        )
    }
}
