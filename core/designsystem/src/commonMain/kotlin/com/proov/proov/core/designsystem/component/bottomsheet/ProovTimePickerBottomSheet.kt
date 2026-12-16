package com.proov.proov.core.designsystem.component.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.platform.TimeWheelPicker
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 시각을 고르는 바텀시트. 휠을 돌리는 동안에는 시트 안에서만 값을 들고 있다가, 확인 버튼을 눌러야 [onConfirm]으로 내보낸다.
 *
 * @param hour 처음 보여 줄 시. 0~23
 * @param minute 처음 보여 줄 분. 0~59
 * @param title 시트 제목
 * @param confirmText 확인 버튼 문구
 * @param onConfirm 확인을 눌렀을 때 선택한 시(24시간제)와 분
 */
@Composable
fun ProovTimePickerBottomSheet(
    hour: Int,
    minute: Int,
    title: String,
    confirmText: String,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(onDismiss = onDismiss, modifier = modifier) {
        ProovTimePickerContent(
            hour = hour,
            minute = minute,
            title = title,
            confirmText = confirmText,
            onConfirm = onConfirm,
        )
    }
}

@Composable
private fun ProovTimePickerContent(
    hour: Int,
    minute: Int,
    title: String,
    confirmText: String,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedHour by remember { mutableStateOf(hour.coerceIn(0, 23)) }
    var selectedMinute by remember { mutableStateOf(minute.coerceIn(0, 59)) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = title,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        TimeWheelPicker(
            hour = selectedHour,
            minute = selectedMinute,
            onTimeChange = { newHour, newMinute ->
                selectedHour = newHour
                selectedMinute = newMinute
            },
            modifier = Modifier.fillMaxWidth(),
        )

        ProovButton(
            text = confirmText,
            onClick = { onConfirm(selectedHour, selectedMinute) },
            size = ProovButtonSize.Large,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview
@Composable
private fun ProovTimePickerBottomSheetPreview() {
    ProovTheme {
        ProovTimePickerBottomSheet(
            hour = 8,
            minute = 0,
            title = "알림 시간",
            confirmText = "확인",
            onConfirm = { _, _ -> },
            onDismiss = {},
        )
    }
}
