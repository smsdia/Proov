package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.button.ProovButtonTone
import com.proov.proov.core.designsystem.component.dialog.ProovCancelAction
import com.proov.proov.core.designsystem.component.dialog.ProovConfirmAction
import com.proov.proov.core.designsystem.component.dialog.ProovDialog
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_logout_dialog_cancel
import proov.presentation.mypage.impl.generated.resources.mypage_logout_dialog_confirm
import proov.presentation.mypage.impl.generated.resources.mypage_logout_dialog_description
import proov.presentation.mypage.impl.generated.resources.mypage_logout_dialog_title

/** 로그아웃할지 확인하는 다이얼로그. 로그아웃은 [onConfirm], 취소와 바깥 터치는 [onDismiss]로 전달한다. */
@Composable
internal fun MyPageLogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovDialog(
        title = stringResource(Res.string.mypage_logout_dialog_title),
        confirmAction = ProovConfirmAction(
            text = stringResource(Res.string.mypage_logout_dialog_confirm),
            onClick = onConfirm,
            tone = ProovButtonTone.Danger,
        ),
        onDismissRequest = onDismiss,
        modifier = modifier,
        description = AnnotatedString(stringResource(Res.string.mypage_logout_dialog_description)),
        cancelAction = ProovCancelAction(
            text = stringResource(Res.string.mypage_logout_dialog_cancel),
            onClick = onDismiss,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun MyPageLogoutDialogPreview() {
    ProovTheme {
        MyPageLogoutDialog(onConfirm = {}, onDismiss = {})
    }
}
