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
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_calendar_week_a11y
import proov.presentation.home.impl.generated.resources.home_calendar_week_title
import proov.core.designsystem.generated.resources.Res as DesignSystemRes

@Composable
internal fun HomeCalendarHeader(
    month: Int,
    weekOfMonth: Int,
    onClickWeek: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.noRippleClickable(onClick = onClickWeek),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(Res.string.home_calendar_week_title, month, weekOfMonth),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
        Icon(
            imageVector = vectorResource(DesignSystemRes.drawable.ic_down),
            contentDescription = stringResource(Res.string.home_calendar_week_a11y),
            tint = Proov.colors.neutral.n600,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCalendarHeaderPreview() {
    ProovTheme {
        HomeCalendarHeader(
            month = 12,
            weekOfMonth = 1,
            onClickWeek = {},
        )
    }
}
