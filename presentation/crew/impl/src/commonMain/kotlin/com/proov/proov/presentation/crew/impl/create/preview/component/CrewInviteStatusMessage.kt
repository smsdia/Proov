package com.proov.proov.presentation.crew.impl.create.preview.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.model.CrewInviteStatus
import org.jetbrains.compose.resources.stringResource

/** 모임의 입장 가능 여부를 설명하는 안내 문구. 사유는 빨간 글씨, 이어서 할 일은 회색 글씨로 보여 준다. */
@Composable
internal fun CrewInviteStatusMessage(
    status: CrewInviteStatus,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        status.reason?.let { reason ->
            Text(
                text = stringResource(reason),
                style = Proov.typography.body.b14,
                color = Proov.colors.system.danger600,
            )
        }

        status.guide?.let { guide ->
            Text(
                text = stringResource(guide),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteStatusMessagePreview() {
    ProovTheme {
        Column {
            CrewInviteStatus.entries.forEach { CrewInviteStatusMessage(status = it) }
        }
    }
}
