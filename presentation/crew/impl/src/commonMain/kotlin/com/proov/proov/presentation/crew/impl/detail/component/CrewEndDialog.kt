package com.proov.proov.presentation.crew.impl.detail.component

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
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_dialog_cancel
import proov.presentation.crew.impl.generated.resources.crew_detail_end_confirm
import proov.presentation.crew.impl.generated.resources.crew_detail_end_description
import proov.presentation.crew.impl.generated.resources.crew_detail_end_title

/** 모임을 종료할지 확인하는 다이얼로그. 종료하기는 [onConfirm], 취소와 바깥 터치는 [onDismiss]로 전달한다. */
@Composable
internal fun CrewEndDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovDialog(
        title = stringResource(Res.string.crew_detail_end_title),
        confirmAction = ProovConfirmAction(
            text = stringResource(Res.string.crew_detail_end_confirm),
            onClick = onConfirm,
            tone = ProovButtonTone.Danger,
        ),
        onDismissRequest = onDismiss,
        modifier = modifier,
        description = AnnotatedString(stringResource(Res.string.crew_detail_end_description)),
        cancelAction = ProovCancelAction(
            text = stringResource(Res.string.crew_detail_dialog_cancel),
            onClick = onDismiss,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewEndDialogPreview() {
    ProovTheme {
        CrewEndDialog(onConfirm = {}, onDismiss = {})
    }
}
