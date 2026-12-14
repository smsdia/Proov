package com.proov.proov.presentation.crew.impl.create.preview.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.model.CrewInviteStatus
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_full
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_joinable
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_status_joined

/** 모임의 입장 가능 여부를 설명하는 안내 문구. */
@Composable
internal fun CrewInviteStatusMessage(
    status: CrewInviteStatus,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(status.messageRes()),
        style = Proov.typography.body.b14,
        color = Proov.colors.neutral.n500,
        modifier = modifier,
    )
}

private fun CrewInviteStatus.messageRes(): StringResource = when (this) {
    CrewInviteStatus.Joinable -> Res.string.crew_create_invite_preview_status_joinable
    CrewInviteStatus.AlreadyJoined -> Res.string.crew_create_invite_preview_status_joined
    CrewInviteStatus.Full -> Res.string.crew_create_invite_preview_status_full
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteStatusMessagePreview() {
    ProovTheme {
        CrewInviteStatusMessage(status = CrewInviteStatus.Full)
    }
}
