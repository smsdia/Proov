package com.proov.proov.core.designsystem.platform

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDate
import platform.Foundation.NSSelectorFromString
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.darwin.NSObject

private val PICKER_HEIGHT = 216.dp
private const val MAX_HOUR = 23
private const val MAX_MINUTE = 59
private val HOUR_AND_MINUTE = NSCalendarUnitHour or NSCalendarUnitMinute

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun TimeWheelPicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier,
) {
    val safeHour = hour.coerceIn(0, MAX_HOUR)
    val safeMinute = minute.coerceIn(0, MAX_MINUTE)
    val currentOnTimeChange by rememberUpdatedState(onTimeChange)
    // 휠을 돌릴 때마다 만들지 않도록 달력은 한 번만 가져온다
    val calendar = remember { NSCalendar.currentCalendar }
    // UIControl은 target을 약한 참조로 들고 있어 컴포지션이 강하게 붙들어야 한다
    val target = remember(calendar) { DatePickerTarget(calendar) { h, m -> currentOnTimeChange(h, m) } }

    UIKitView(
        factory = {
            UIDatePicker().apply {
                datePickerMode = UIDatePickerMode.UIDatePickerModeTime
                preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
                addTarget(target, NSSelectorFromString("onValueChanged:"), UIControlEventValueChanged)
            }
        },
        modifier = modifier.fillMaxWidth().height(PICKER_HEIGHT),
        update = { picker ->
            // 사용자가 돌린 값과 같으면 date를 다시 넣지 않아 휠이 튀지 않게 한다
            val current = calendar.components(HOUR_AND_MINUTE, fromDate = picker.date)
            if (current.hour.toInt() != safeHour || current.minute.toInt() != safeMinute) {
                picker.date = calendar.dateBySettingHour(
                    h = safeHour.toLong(),
                    minute = safeMinute.toLong(),
                    second = 0,
                    ofDate = NSDate(),
                    options = 0u,
                ) ?: picker.date
            }
        },
    )
}

@OptIn(ExperimentalForeignApi::class)
private class DatePickerTarget(
    private val calendar: NSCalendar,
    private val onChange: (hour: Int, minute: Int) -> Unit,
) : NSObject() {
    @OptIn(BetaInteropApi::class)
    @ObjCAction
    fun onValueChanged(
        sender: UIDatePicker,
    ) {
        val picked = calendar.components(HOUR_AND_MINUTE, fromDate = sender.date)
        onChange(picked.hour.toInt(), picked.minute.toInt())
    }
}
