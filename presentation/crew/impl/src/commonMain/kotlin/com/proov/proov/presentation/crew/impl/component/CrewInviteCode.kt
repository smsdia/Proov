package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_complete_invite_code_copy

@Composable
internal fun CrewInviteCode(
    inviteCode: String,
    onClickCopy: () -> Unit,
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
                color = Proov.colors.neutral.n400,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(
                top = 7.dp,
                bottom = 7.dp,
                end = 7.dp,
                start = 21.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = inviteCode,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n600,
            modifier = Modifier.weight(1f)
        )

        ProovButton(
            text = stringResource(Res.string.crew_create_complete_invite_code_copy),
            onClick = onClickCopy,
        )
    }
}

@Preview
@Composable
private fun CrewInviteCodePreview() {
    ProovTheme {
        CrewInviteCode(
            inviteCode = "1234567890",
            onClickCopy = {}
        )
    }
}
