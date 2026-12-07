package com.proov.proov.presentation.auth.signup.impl.permission

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_notification_default
import proov.core.designsystem.generated.resources.img_mascot_eyes
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_confirm_action
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notice
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notification_description
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notification_title
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_subtitle
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_badge
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_line1
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_line2_prefix
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_suffix
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_topbar_title
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun SignupPermissionScreen(
    navigateUp: () -> Unit,
    onClickConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n70)
            .statusBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.signup_permission_topbar_title),
            onClickBack = navigateUp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            PermissionInfo()
            NotificationPermissionItem()
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.signup_permission_notice),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n500,
            )

            ProovButton(
                text = stringResource(Res.string.signup_permission_confirm_action),
                onClick = onClickConfirm,
                modifier = Modifier.fillMaxWidth(),
                size = ProovButtonSize.Large,
            )
        }
    }
}

@Composable
private fun PermissionInfo(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ProovTitleText(
                title = stringResource(Res.string.signup_permission_title_line1) + "\n" +
                    stringResource(Res.string.signup_permission_title_line2_prefix) + " ",
                badgeText = stringResource(Res.string.signup_permission_title_badge),
                suffix = stringResource(Res.string.signup_permission_title_suffix),
            )

            Text(
                text = stringResource(Res.string.signup_permission_subtitle),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Image(
            painter = painterResource(DesignRes.drawable.img_mascot_eyes),
            contentDescription = null,
        )
    }
}

@Composable
private fun NotificationPermissionItem(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Proov.colors.neutral.n0)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_notification_default),
            contentDescription = null,
            tint = Color.Unspecified,
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.signup_permission_notification_title),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n700,
            )
            Text(
                text = stringResource(Res.string.signup_permission_notification_description),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n700,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SignupPermissionScreenPreview() {
    ProovTheme {
        SignupPermissionScreen(
            navigateUp = {},
            onClickConfirm = {}
        )
    }
}
