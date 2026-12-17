package com.proov.proov.core.designsystem.platform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.sonms.wheelpicker.VerticalWheelPicker
import com.sonms.wheelpicker.state.rememberWheelPickerState
import org.jetbrains.compose.resources.stringResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.time_picker_am
import proov.core.designsystem.generated.resources.time_picker_pm

private val HOURS = (1..12).toList()
private val MINUTES = (0..59).toList()
private const val MAX_HOUR = 23
private const val MAX_MINUTE = 59

@Composable
actual fun TimeWheelPicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier,
) {
    val safeHour = hour.coerceIn(0, MAX_HOUR)
    val safeMinute = minute.coerceIn(0, MAX_MINUTE)
    // 휠 라이브러리가 첫 컴포지션의 콜백만 붙들고 있어 항상 최신 값을 읽도록 한다
    val latestHour by rememberUpdatedState(safeHour)
    val latestMinute by rememberUpdatedState(safeMinute)
    val latestOnTimeChange by rememberUpdatedState(onTimeChange)

    // 상태를 현재 값으로 키잡으면 휠을 돌릴 때마다 상태가 새로 만들어지므로 처음 값만 쓴다
    val initialHour = remember { safeHour }
    val initialMinute = remember { safeMinute }

    val am = stringResource(Res.string.time_picker_am)
    val pm = stringResource(Res.string.time_picker_pm)
    val meridiems = remember(am, pm) { listOf(am, pm) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VerticalWheelPicker(
            items = meridiems,
            modifier = Modifier.width(80.dp),
            state = rememberWheelPickerState(initialIndex = if (initialHour < 12) 0 else 1),
            infinite = false,
            onItemSelected = { index, _ ->
                latestOnTimeChange(latestHour % 12 + index * 12, latestMinute)
            },
        ) { item, isSelected -> WheelText(item, isSelected) }

        VerticalWheelPicker(
            items = HOURS,
            modifier = Modifier.width(64.dp),
            state = rememberWheelPickerState(initialIndex = (initialHour + 11) % 12),
            onItemSelected = { _, item ->
                latestOnTimeChange(item % 12 + latestHour / 12 * 12, latestMinute)
            },
        ) { item, isSelected -> WheelText(item.toString(), isSelected) }

        VerticalWheelPicker(
            items = MINUTES,
            modifier = Modifier.width(64.dp),
            state = rememberWheelPickerState(initialIndex = initialMinute),
            onItemSelected = { _, item -> latestOnTimeChange(latestHour, item) },
        ) { item, isSelected -> WheelText(item.toString().padStart(2, '0'), isSelected) }
    }
}

@Composable
private fun WheelText(
    text: String,
    isSelected: Boolean,
) {
    Text(
        text = text,
        style = Proov.typography.title.t18,
        color = if (isSelected) Proov.colors.neutral.n900 else Proov.colors.neutral.n400,
    )
}
