package com.proov.proov.presentation.crew.impl.create.invite

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_dialog_confirm
import proov.presentation.crew.impl.generated.resources.crew_create_invite_dialog_description
import proov.presentation.crew.impl.generated.resources.crew_create_invite_dialog_error
import proov.presentation.crew.impl.generated.resources.crew_create_invite_dialog_placeholder
import proov.presentation.crew.impl.generated.resources.crew_create_invite_dialog_title

/**
 * 친구에게 받은 초대 코드를 입력하는 다이얼로그. 바깥을 누르면 [onDismissRequest]가 호출된다.
 *
 * @param code 입력 중인 코드. [InviteCodeInputTransformation]이 대문자 변환과 링크에서 코드 추출을 처리한다.
 * @param isError 입력 필드 테두리와 오류 문구를 빨간색으로 표시할지 여부
 * @param isConfirmEnabled 유효한 코드가 입력되어 입력 완료 버튼을 누를 수 있는지 여부
 */
@Composable
internal fun CrewInviteCodeDialog(
    code: TextFieldState,
    isError: Boolean,
    isConfirmEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovDialog(
        title = stringResource(Res.string.crew_create_invite_dialog_title),
        confirmAction = ProovConfirmAction(
            text = stringResource(Res.string.crew_create_invite_dialog_confirm),
            onClick = onConfirm,
            enabled = isConfirmEnabled,
        ),
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        description = AnnotatedString(stringResource(Res.string.crew_create_invite_dialog_description)),
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        ProovTextField(
            state = code,
            placeholder = stringResource(Res.string.crew_create_invite_dialog_placeholder),
            isError = isError,
            inputTransformation = InviteCodeInputTransformation,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth(),
        )

        if (isError) {
            Text(
                text = stringResource(Res.string.crew_create_invite_dialog_error),
                style = Proov.typography.body.b14,
                color = Proov.colors.system.danger800,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteCodeDialogPreview() {
    ProovTheme {
        CrewInviteCodeDialog(
            code = TextFieldState(),
            isError = false,
            isConfirmEnabled = false,
            onConfirm = {},
            onDismissRequest = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteCodeDialogErrorPreview() {
    ProovTheme {
        CrewInviteCodeDialog(
            code = TextFieldState(initialText = "ABC12"),
            isError = true,
            isConfirmEnabled = false,
            onConfirm = {},
            onDismissRequest = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInviteCodeDialogValidPreview() {
    ProovTheme {
        CrewInviteCodeDialog(
            code = TextFieldState(initialText = "ABCD1234"),
            isError = false,
            isConfirmEnabled = true,
            onConfirm = {},
            onDismissRequest = {},
        )
    }
}
