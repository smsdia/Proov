package com.proov.proov.presentation.crew.impl.promise.detail.reminder.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.toggle.ProovSwitch
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_notification_description
import proov.presentation.crew.impl.generated.resources.crew_promise_reminder_notification_title

@Composable
internal fun CrewPromiseReminderNotification(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(Res.string.crew_promise_reminder_notification_title),
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = stringResource(Res.string.crew_promise_reminder_notification_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        ProovSwitch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseReminderNotificationPreview() {
    ProovTheme {
        CrewPromiseReminderNotification(
            isChecked = true,
            onCheckedChange = {},
        )
    }
}
