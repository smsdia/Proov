package com.proov.proov.core.designsystem.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 제목, 본문 slot, 확인 버튼으로 이루어진 다이얼로그 틀. 입력창이나 안내 문구 같은 본문은 [content]로 채운다.
 *
 * [content]는 제목 바로 아래에 간격 없이 붙고 확인 버튼과는 14dp 떨어진다. 제목과 본문 사이의 간격은 호출하는 쪽이 정한다.
 *
 * @param title 다이얼로그 제목
 * @param confirmText 확인 버튼 문구
 * @param onConfirm 확인 버튼을 눌렀을 때의 동작. [confirmEnabled]가 false이면 호출되지 않는다.
 * @param onDismissRequest 뒤로 가기나 바깥 터치로 닫기를 요청했을 때의 동작
 * @param dismissible false이면 뒤로 가기와 바깥 터치로 닫히지 않는다.
 * @param confirmEnabled false이면 확인 버튼이 비활성 모양이 되고 눌러도 반응하지 않는다.
 * @param content 제목 아래에 그릴 본문. 없으면 제목과 버튼만 표시한다.
 */
@Composable
fun ProovDialog(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible,
            usePlatformDefaultWidth = false,
        ),
    ) {
        ProovDialogContent(
            title = title,
            confirmText = confirmText,
            onConfirm = onConfirm,
            confirmEnabled = confirmEnabled,
            modifier = modifier,
            content = content,
        )
    }
}

@Composable
private fun ProovDialogContent(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .imePadding()
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n50,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(20.dp),
    ) {
        Text(
            text = title,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        content()

        Spacer(modifier = Modifier.height(14.dp))

        ProovButton(
            text = confirmText,
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            appearance = if (confirmEnabled) ProovButtonAppearance.Filled else ProovButtonAppearance.Disabled,
            size = ProovButtonSize.Large,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovDialogPreview() {
    ProovTheme {
        ProovDialogContent(
            title = "인터넷 연결이 끊겼어요",
            confirmText = "재시도",
            onConfirm = {},
            confirmEnabled = true,
            content = {
                Text(
                    text = "연결 상태를 확인한 뒤 다시 시도해 주세요.",
                    style = Proov.typography.body.b14,
                    color = Proov.colors.neutral.n500,
                    modifier = Modifier.padding(top = 2.dp),
                )
            },
        )
    }
}
