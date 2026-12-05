package com.proov.proov.presentation.notification.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_left
import proov.presentation.notification.impl.generated.resources.Res
import proov.presentation.notification.impl.generated.resources.notification_back_a11y
import proov.presentation.notification.impl.generated.resources.notification_read_all
import proov.presentation.notification.impl.generated.resources.notification_title
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun NotificationTopbar(
    onClickBack: () -> Unit,
    onClickAllRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_left),
            contentDescription = stringResource(Res.string.notification_back_a11y),
            tint = Proov.colors.neutral.n900,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clickable(
                    onClick = onClickBack
                )
        )

        Text(
            text = stringResource(Res.string.notification_title),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .align(Alignment.Center)
        )

        Text(
            text = stringResource(Res.string.notification_read_all),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n400,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable(
                    onClick = onClickAllRead
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationTopbarPreview() {
    ProovTheme {
        NotificationTopbar(
            onClickBack = {},
            onClickAllRead = {}
        )
    }
}
