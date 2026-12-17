package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 시각을 돌려서 고르는 휠 피커. 플랫폼마다 구현이 달라 expect/actual로 둔다.
 * Android는 `wheelpicker` 라이브러리의 휠을, iOS는 시스템 `UIDatePicker`(시간, 휠 스타일)를 쓴다.
 *
 * @param hour 현재 시. 0~23
 * @param minute 현재 분. 0~59
 * @param onTimeChange 사용자가 휠을 돌려 시각이 바뀔 때 호출한다. 시는 24시간제다.
 */
@Composable
expect fun TimeWheelPicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
)
