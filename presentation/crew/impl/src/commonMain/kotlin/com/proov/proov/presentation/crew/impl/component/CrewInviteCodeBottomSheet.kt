package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.component.toast.ProovToast
import com.proov.proov.core.designsystem.platform.rememberTextCopier
import com.proov.proov.core.designsystem.platform.rememberTextSharer
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.model.CrewInviteSheetMessage
import com.proov.proov.presentation.crew.impl.model.CrewInviteSns
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_refresh
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_dialog_cancel
import proov.presentation.crew.impl.generated.resources.crew_invite_close
import proov.presentation.crew.impl.generated.resources.crew_invite_code_copied
import proov.presentation.crew.impl.generated.resources.crew_invite_description
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue_confirm
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue_dialog_description
import proov.presentation.crew.impl.generated.resources.crew_invite_reissue_dialog_title
import proov.presentation.crew.impl.generated.resources.crew_invite_share_text
import kotlin.time.Duration.Companion.seconds
import proov.core.designsystem.generated.resources.Res as DesignRes

private val TOAST_DURATION = 2.seconds

/**
 * 모임 초대 코드를 보여 주고 공유하는 바텀시트. 복사하기를 누르면 [inviteCode]를 클립보드에 복사하고,
 * 공유 대상을 누르면 [crewName]과 [inviteCode]를 담은 초대 문구를 해당 앱이나 시스템 공유 시트로 보낸다.
 *
 * @param onReissue 확인 다이얼로그에서 재발급을 골랐을 때 호출한다. `null`이면 재발급 버튼을 숨긴다(모임장이 아닐 때).
 * @param message 시트 안에 띄울 안내. 새 인스턴스가 올 때마다 한 번 띄운다.
 */
@Composable
internal fun CrewInviteCodeBottomSheet(
    crewName: String,
    inviteCode: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onReissue: (() -> Unit)? = null,
    message: CrewInviteSheetMessage? = null,
) {
    val textSharer = rememberTextSharer()
    val textCopier = rememberTextCopier()
    val shareText = stringResource(Res.string.crew_invite_share_text, crewName, inviteCode)
    var toast by remember { mutableStateOf<CrewInviteSheetMessage?>(null) }
    var isReissueDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message != null) toast = message
    }

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(TOAST_DURATION)
            toast = null
        }
    }

    ProovBottomSheet(
        modifier = modifier,
        onDismiss = onDismiss,
    ) {
        Box {
            CrewInviteCodeContent(
                crewName = crewName,
                inviteCode = inviteCode,
                onClickCopy = {
                    textCopier.copy(inviteCode)
                    if (!textCopier.showsSystemFeedback) {
                        toast =
                            CrewInviteSheetMessage(Res.string.crew_invite_code_copied)
                    }
                },
                onClickReissue = onReissue?.let { { isReissueDialogVisible = true } },
                onClickSns = { sns -> textSharer.share(shareText, sns.app) },
                onClickClose = onDismiss,
            )

            // 모달 시트가 전역 토스트를 가리므로 시트 안에 직접 띄운다.
            // TODO: 시트 안 토스트가 더 필요해지면 ProovBottomSheet가 자체 토스트 영역을 두고 LocalGlobalUiEventTrigger를 바꿔 끼우는 방식으로 일반화
            toast?.let { shown ->
                ProovToast(
                    text = stringResource(shown.message),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 90.dp),
                )
            }
        }
    }

    if (isReissueDialogVisible && onReissue != null) {
        CrewInviteReissueDialog(
            onConfirm = {
                isReissueDialogVisible = false
                onReissue()
            },
            onDismiss = { isReissueDialogVisible = false },
        )
    }
}

@Composable
private fun CrewInviteCodeContent(
    crewName: String,
    inviteCode: String,
    onClickCopy: () -> Unit,
    onClickReissue: (() -> Unit)?,
    onClickSns: (CrewInviteSns) -> Unit,
    onClickClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 30.dp)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CreateInviteHeader(crewName = crewName)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CrewInviteCode(
                inviteCode = inviteCode,
                onClickCopy = onClickCopy,
            )

            if (onClickReissue != null) {
                CrewInviteReissueButton(
                    onClick = onClickReissue,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .align(Alignment.End)
                )
            }
        }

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
private fun CrewInviteReissueButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_refresh),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Proov.colors.neutral.n500,
        )

        Text(
            text = stringResource(Res.string.crew_invite_reissue),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

/** 재발급하면 이전 코드를 못 쓰게 되므로 한 번 더 확인하는 다이얼로그. */
@Composable
private fun CrewInviteReissueDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ProovDialog(
        title = stringResource(Res.string.crew_invite_reissue_dialog_title),
        confirmAction = ProovConfirmAction(
            text = stringResource(Res.string.crew_invite_reissue_confirm),
            onClick = onConfirm,
        ),
        onDismissRequest = onDismiss,
        description = AnnotatedString(stringResource(Res.string.crew_invite_reissue_dialog_description)),
        cancelAction = ProovCancelAction(
            text = stringResource(Res.string.crew_detail_dialog_cancel),
            onClick = onDismiss,
        ),
    )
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
            onClickReissue = {},
            onClickSns = {},
            onClickClose = {},
        )
    }
}
