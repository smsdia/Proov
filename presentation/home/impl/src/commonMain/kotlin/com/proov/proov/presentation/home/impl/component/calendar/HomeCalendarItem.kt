package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.calendar.ActivityLevel

private const val DIMMED_ALPHA = 0.3f

/** 캘린더 하루 칸. [weekday]가 `null`이면 요일 줄을 생략하고, [isDimmed]이면 월 캘린더의 다른 달 날짜처럼 흐리게 그린다. */
@Composable
internal fun HomeCalendarItem(
    isSelected: Boolean,
    weekday: String?,
    date: String,
    level: ActivityLevel,
    modifier: Modifier = Modifier,
    isDimmed: Boolean = false,
) {
    val textColor = if (isSelected) Proov.colors.neutral.n0 else Proov.colors.neutral.n500

    Column(
        modifier = modifier
            .alpha(if (isDimmed) DIMMED_ALPHA else 1f)
            .background(
                color = if (isSelected) Proov.colors.neutral.n800 else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(
                top = 4.dp,
                bottom = 8.dp
            )
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (weekday != null) {
            Text(
                text = weekday,
                style = Proov.typography.caption.c12,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.square(),
            )
        }
        Text(
            text = date,
            style = Proov.typography.label.l16,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.square(),
        )

        Spacer(modifier = Modifier.height(4.dp))

        ActivityMarker(
            level = level
        )
    }
}

private fun Modifier.square(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    val side = maxOf(placeable.width, placeable.height)
    val width = constraints.constrainWidth(side)
    val height = constraints.constrainHeight(side)

    layout(width, height) {
        placeable.place(
            x = (width - placeable.width) / 2,
            y = (height - placeable.height) / 2,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarItemPreview() {
    ProovTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeCalendarItem(
                isSelected = true,
                weekday = "월",
                date = "5",
                level = ActivityLevel.LEVEL_1,
            )
            HomeCalendarItem(
                isSelected = false,
                weekday = "화",
                date = "6",
                level = ActivityLevel.NONE,
            )
            HomeCalendarItem(
                isSelected = false,
                weekday = "수",
                date = "7",
                level = ActivityLevel.FUTURE,
            )
        }
    }
}
