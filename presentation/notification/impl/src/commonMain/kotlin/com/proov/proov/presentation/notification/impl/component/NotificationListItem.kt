package com.proov.proov.presentation.notification.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.notification.impl.model.NotificationUiModel
import com.proov.proov.presentation.notification.impl.model.RelativeTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.notification.impl.generated.resources.Res
import proov.presentation.notification.impl.generated.resources.notification_time_days
import proov.presentation.notification.impl.generated.resources.notification_time_hours
import proov.presentation.notification.impl.generated.resources.notification_time_just_now
import proov.presentation.notification.impl.generated.resources.notification_time_minutes
import kotlin.time.Clock
import kotlin.time.Instant

private val IconBoxSize = 40.dp
private val IconBoxShape = RoundedCornerShape(12.dp)
private val UnreadDotSize = 6.dp

@Composable
internal fun NotificationListItem(
    notification: NotificationUiModel,
    now: Instant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRead = notification.isRead

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (isRead) Proov.colors.neutral.n150 else Proov.colors.neutral.n70)
            .bottomBorder(color = Proov.colors.neutral.n200)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(IconBoxSize)
                .background(
                    color = if (isRead) Proov.colors.neutral.n200 else Proov.colors.neutral.n150,
                    shape = IconBoxShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(notification.type.icon),
                contentDescription = null,
                tint = if (isRead) Proov.colors.neutral.n500 else Proov.colors.neutral.n700,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = notification.message,
            style = Proov.typography.label.l14,
            color = if (isRead) Proov.colors.neutral.n400 else Proov.colors.neutral.n900,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            modifier = Modifier.fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isRead) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Top)
                        .padding(top = 2.dp)
                        .size(UnreadDotSize)
                        .background(Proov.colors.primary.green400, CircleShape),
                )
            }

            Text(
                text = relativeTimeText(RelativeTime.between(notification.createdAt, now)),
                style = Proov.typography.caption.c12,
                color = if (isRead) Proov.colors.neutral.n300 else Proov.colors.neutral.n400,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun relativeTimeText(
    relativeTime: RelativeTime,
): String = when (relativeTime) {
    RelativeTime.JustNow -> stringResource(Res.string.notification_time_just_now)
    is RelativeTime.Minutes -> stringResource(Res.string.notification_time_minutes, relativeTime.value)
    is RelativeTime.Hours -> stringResource(Res.string.notification_time_hours, relativeTime.value)
    is RelativeTime.Days -> stringResource(Res.string.notification_time_days, relativeTime.value)
}

@Preview(showBackground = true)
@Composable
private fun NotificationListItemPreview() {
    val now = Clock.System.now()

    ProovTheme {
        Column {
            listOf(false, true).forEach { isRead ->
                NotificationListItem(
                    notification = NotificationUiModel.fakes(now).first { it.isRead == isRead },
                    now = now,
                    onClick = {},
                )
            }
        }
    }
}
