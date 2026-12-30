package com.proov.proov.presentation.home.impl.component.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_down
import proov.core.designsystem.generated.resources.ic_up
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_calendar_collapse_a11y
import proov.presentation.home.impl.generated.resources.home_calendar_expand_a11y
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 캘린더 제목. 누르면 주 캘린더와 월 캘린더를 오가고, [isExpanded]이면 위 화살표를 보인다. */
@Composable
internal fun HomeCalendarHeader(
    title: String,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.noRippleClickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
        Icon(
            imageVector = vectorResource(if (isExpanded) DesignRes.drawable.ic_up else DesignRes.drawable.ic_down),
            contentDescription = stringResource(
                if (isExpanded) Res.string.home_calendar_collapse_a11y else Res.string.home_calendar_expand_a11y,
            ),
            tint = Proov.colors.neutral.n600,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarHeaderPreview() {
    ProovTheme {
        HomeCalendarHeader(
            title = "12월 1주차",
            isExpanded = false,
            onClick = {},
        )
    }
}
