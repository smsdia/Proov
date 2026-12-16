package com.proov.proov.presentation.crew.impl.create.complete.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewInviteCode
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_share
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_complete_invite_code_label
import proov.presentation.crew.impl.generated.resources.crew_create_complete_invite_code_share
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewCompleteInviteCode(
    inviteCode: String,
    onClickCopy: () -> Unit,
    onClickShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(Res.string.crew_create_complete_invite_code_label),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n600,
        )

        Spacer(modifier = Modifier.height(8.dp))

        CrewInviteCode(
            inviteCode = inviteCode,
            onClickCopy = onClickCopy
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClickShare),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_share),
                contentDescription = null,
                tint = Proov.colors.neutral.n300,
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(Res.string.crew_create_complete_invite_code_share),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n300,
            )
        }
    }
}

@Preview
@Composable
private fun CrewCompleteInviteCodePreview() {
    ProovTheme {
        CrewCompleteInviteCode(
            inviteCode = "1234567890",
            onClickCopy = {},
            onClickShare = {}
        )
    }
}
