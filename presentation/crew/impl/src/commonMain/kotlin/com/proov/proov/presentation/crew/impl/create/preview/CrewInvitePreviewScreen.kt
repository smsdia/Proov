package com.proov.proov.presentation.crew.impl.create.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.model.CrewInvitePreviewUiModel
import com.proov.proov.presentation.crew.impl.create.model.CrewInviteStatus
import com.proov.proov.presentation.crew.impl.create.preview.component.CrewInviteCodeBox
import com.proov.proov.presentation.crew.impl.create.preview.component.CrewInvitePreviewCard
import com.proov.proov.presentation.crew.impl.create.preview.component.CrewInviteStatusMessage
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_create_action
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_enter_action
import proov.presentation.crew.impl.generated.resources.crew_create_invite_preview_topbar_title

/**
 * 초대 코드로 조회한 모임을 입장 전에 보여 주는 화면. [CrewInviteStatus]에 따라 안내 문구와 버튼이 달라진다.
 *
 * @param onClickInviteCode 코드 상자를 눌러 초대 코드를 다시 입력하는 동작
 * @param onClickEnter 입장하기 버튼 동작. 입장할 수 없는 상태면 버튼이 비활성이라 호출되지 않는다.
 * @param onClickCreate 입장할 수 없는 모임에서 모임 생성 화면으로 돌아가는 동작
 */
@Composable
internal fun CrewInvitePreviewScreen(
    preview: CrewInvitePreviewUiModel,
    onClickBack: () -> Unit,
    onClickInviteCode: () -> Unit,
    onClickEnter: () -> Unit,
    onClickCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_create_invite_preview_topbar_title),
            onClickBack = onClickBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp),
        ) {
            CrewInviteCodeBox(inviteCode = preview.inviteCode, onClick = onClickInviteCode)

            CrewInvitePreviewCard(
                preview = preview,
                modifier = Modifier.padding(top = 24.dp),
            )

            CrewInviteStatusMessage(
                status = preview.status,
                modifier = Modifier.padding(top = 8.dp),
            )

            if (preview.status.showsCreateAction) {
                ProovButton(
                    text = stringResource(Res.string.crew_create_invite_preview_create_action),
                    onClick = onClickCreate,
                    modifier = Modifier.padding(top = 8.dp),
                    size = ProovButtonSize.Small,
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_create_invite_preview_enter_action),
            onClick = onClickEnter,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .fillMaxWidth(),
            size = ProovButtonSize.Large,
            enabled = preview.status.isEnterEnabled,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewInvitePreviewJoinablePreview() {
    ProovTheme {
        CrewInvitePreviewScreen(CrewInvitePreviewUiModel.fake("238W1PE2"), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewInvitePreviewJoinedPreview() {
    ProovTheme {
        CrewInvitePreviewScreen(
            CrewInvitePreviewUiModel.fake("238W1PE2", status = CrewInviteStatus.AlreadyJoined),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewInvitePreviewFullPreview() {
    ProovTheme {
        CrewInvitePreviewScreen(
            CrewInvitePreviewUiModel.fake("238W1PE2", status = CrewInviteStatus.Full, memberCount = 10),
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CrewInvitePreviewCodeChangedPreview() {
    ProovTheme {
        CrewInvitePreviewScreen(
            CrewInvitePreviewUiModel.fake("238W1PE2", status = CrewInviteStatus.CodeChanged),
            {},
            {},
            {},
            {},
        )
    }
}
