package com.proov.proov.presentation.home.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_notification_active
import proov.core.designsystem.generated.resources.ic_notification_default
import proov.core.designsystem.generated.resources.img_alternate_logo
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_notification_a11y
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun HomeTopbar(
    isNotificationActive: Boolean,
    onClickNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_alternate_logo),
            contentDescription = null,
            modifier = Modifier.size(
                width = 80.dp,
                height = 30.dp
            )
        )

        Icon(
            imageVector = vectorResource(
                if (isNotificationActive) {
                    DesignRes.drawable.ic_notification_active
                } else {
                    DesignRes.drawable.ic_notification_default
                }
            ),
            contentDescription = stringResource(Res.string.home_notification_a11y),
            tint = Color.Unspecified,
            modifier = Modifier
                .noRippleClickable(
                    onClick = onClickNotification
                )
        )
    }
}

@Preview
@Composable
private fun HomeTopbarPreview() {
    ProovTheme {
        HomeTopbar(
            isNotificationActive = true,
            onClickNotification = {}
        )
    }
}
