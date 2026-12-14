package com.proov.proov.presentation.crew.impl.detail.member.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.button.ProovButtonTone
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_member_kick
import proov.presentation.crew.impl.generated.resources.crew_member_kick_cancel
import proov.presentation.crew.impl.generated.resources.crew_member_kick_description
import proov.presentation.crew.impl.generated.resources.crew_member_kick_title

/**
 * [memberName] 멤버를 내보낼지 확인하는 다이얼로그. 안내 문구에서 멤버 이름만 굵게 보여 준다.
 * 내보내기는 [onConfirm], 취소와 바깥 터치는 [onDismiss]로 전달한다.
 */
@Composable
internal fun CrewKickDialog(
    memberName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = stringResource(Res.string.crew_member_kick_description, memberName)

    ProovDialog(
        title = stringResource(Res.string.crew_member_kick_title),
        confirmAction = ProovConfirmAction(
            text = stringResource(Res.string.crew_member_kick),
            onClick = onConfirm,
            tone = ProovButtonTone.Danger,
        ),
        onDismissRequest = onDismiss,
        modifier = modifier,
        description = message.boldFirst(memberName),
        cancelAction = ProovCancelAction(
            text = stringResource(Res.string.crew_member_kick_cancel),
            onClick = onDismiss,
        ),
    )
}

private fun String.boldFirst(
    target: String,
): AnnotatedString = buildAnnotatedString {
    val start = indexOf(target)
    if (start < 0) {
        append(this@boldFirst)
        return@buildAnnotatedString
    }
    append(substring(0, start))
    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(target) }
    append(substring(start + target.length))
}

@Preview(showBackground = true)
@Composable
private fun CrewKickDialogPreview() {
    ProovTheme {
        CrewKickDialog(
            memberName = "가나디 안경 빡빡빡 닦아주기",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
