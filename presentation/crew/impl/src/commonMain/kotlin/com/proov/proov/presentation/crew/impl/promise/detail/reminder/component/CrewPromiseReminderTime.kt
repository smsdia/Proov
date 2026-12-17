package com.proov.proov.presentation.crew.impl.promise.detail.reminder.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import proov.core.designsystem.generated.resources.ic_clock
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_time_label
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewPromiseReminderTime(
    time: String,
    onClickTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.crew_promise_reminder_time_label),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700
        )

        CrewPromiseReminderTimeSelector(
            time = time,
            onClickTime = onClickTime,
        )
    }
}

@Composable
private fun CrewPromiseReminderTimeSelector(
    time: String,
    onClickTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp)
            )
            .noRippleClickable(
                onClick = onClickTime
            )
            .padding(vertical = 7.dp)
            .padding(start = 20.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = time,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n900
        )

        Spacer(modifier = Modifier.width(10.dp))

        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_clock),
            contentDescription = null,
            tint = Proov.colors.neutral.n700
        )
    }
}

@Preview
@Composable
private fun CrewPromiseReminderTimePreview() {
    ProovTheme {
        CrewPromiseReminderTime(time = "오전 09:00", onClickTime = {})
    }
}
