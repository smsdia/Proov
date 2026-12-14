package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.platform.rememberTextSharer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.model.CrewInviteSns
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_invite_close
import proov.presentation.crew.impl.generated.resources.crew_invite_description
import proov.presentation.crew.impl.generated.resources.crew_invite_share_text

/**
 * 모임 초대 코드를 보여 주고 공유하는 바텀시트. 코드 복사는 [onCopyClick]으로 전달하고,
 * 공유 대상을 누르면 [crewName]과 [inviteCode]를 담은 초대 문구를 해당 앱이나 시스템 공유 시트로 보낸다.
 */
@Composable
internal fun CrewInviteCodeBottomSheet(
    crewName: String,
    inviteCode: String,
    onDismiss: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textSharer = rememberTextSharer()
    val shareText = stringResource(Res.string.crew_invite_share_text, crewName, inviteCode)

    ProovBottomSheet(
        modifier = modifier,
        onDismiss = onDismiss,
    ) {
        CrewInviteCodeContent(
            crewName = crewName,
            inviteCode = inviteCode,
            onClickCopy = onCopyClick,
            onClickSns = { sns -> textSharer.share(shareText, sns.app) },
            onClickClose = onDismiss,
        )
    }
}

@Composable
private fun CrewInviteCodeContent(
    crewName: String,
    inviteCode: String,
    onClickCopy: () -> Unit,
    onClickSns: (CrewInviteSns) -> Unit,
    onClickClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 30.dp)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CreateInviteHeader(crewName = crewName)

        CrewInviteCode(
            inviteCode = inviteCode,
            onClickCopy = onClickCopy,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            CrewInviteSns.entries.forEach { sns ->
                CrewInviteSNSCard(
                    sns = sns,
                    onClick = { onClickSns(sns) },
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_invite_close),
            onClick = onClickClose,
            modifier = Modifier.fillMaxWidth(),
            size = ProovButtonSize.Large,
            appearance = ProovButtonAppearance.Outlined,
        )
    }
}

@Composable
private fun CreateInviteHeader(
    crewName: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = crewName,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(Res.string.crew_invite_description),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Composable
private fun CrewInviteSNSCard(
    sns: CrewInviteSns,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Proov.colors.neutral.n700,
                    shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(sns.icon),
                contentDescription = null,
                tint = Color.Unspecified,
            )
        }

        Text(
            text = stringResource(sns.label),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Preview
@Composable
private fun CrewInviteCodeContentPreview() {
    ProovTheme {
        CrewInviteCodeContent(
            crewName = "아침 러닝 크루",
            inviteCode = "238W1PE2",
            onClickCopy = {},
            onClickSns = {},
            onClickClose = {},
        )
    }
}
