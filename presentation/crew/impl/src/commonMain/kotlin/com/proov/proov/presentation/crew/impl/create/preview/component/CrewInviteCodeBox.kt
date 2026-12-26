package com.proov.proov.presentation.crew.impl.create.preview.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_code_label

/** 조회한 초대 코드를 보여 주는 라벨과 상자. 상자를 누르면 [onClick]으로 코드를 다시 입력한다. */
@Composable
internal fun CrewInviteCodeBox(
    inviteCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(Res.string.crew_create_invite_preview_code_label),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700,
        )

        Text(
            text = inviteCode,
            style = Proov.typography.body.b16,
            color = Proov.colors.neutral.n900,
            maxLines = 1,
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .background(color = Proov.colors.neutral.n0, shape = RoundedCornerShape(12.dp))
                .border(width = 1.dp, color = Proov.colors.neutral.n400, shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteCodeBoxPreview() {
    ProovTheme {
        CrewInviteCodeBox(inviteCode = "238W1PE2", onClick = {})
    }
}
