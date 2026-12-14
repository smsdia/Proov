package com.proov.proov.core.designsystem.component.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.proov.proov.core.designsystem.component.button.ProovButtonTone
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 제목, 본문, 하단 버튼으로 이루어진 다이얼로그 틀. 버튼은 [ProovDialogAction] 구현체만 받아 원버튼과 투버튼을 타입으로 구분한다.
 *
 * 본문은 [description]으로 규격에 맞게 그리고, 입력창처럼 특수한 본문은 [content]로 채운다. [content]는 [description] 바로 아래에 간격 없이 붙고
 * 버튼과는 14dp 떨어진다. 둘 사이의 간격은 호출하는 쪽이 정한다.
 *
 * @param title 다이얼로그 제목
 * @param confirmAction 묻는 일을 수행하는 버튼. 가장 오른쪽에 놓인다.
 * @param onDismissRequest 뒤로 가기나 바깥 터치로 닫기를 요청했을 때의 동작
 * @param description 제목 아래에 그릴 안내 문구. 일부만 굵게 하려면 [AnnotatedString]의 스타일을 쓴다.
 * @param cancelAction 닫기만 하는 버튼. 있으면 [confirmAction] 왼쪽에 같은 폭으로 놓이고, 없으면 [confirmAction]이 전체 폭을 쓴다.
 * @param dismissible false이면 뒤로 가기와 바깥 터치로 닫히지 않는다.
 * @param content 안내 문구 아래에 그릴 본문. 없으면 제목, 안내 문구, 버튼만 표시한다.
 */
@Composable
fun ProovDialog(
    title: String,
    confirmAction: ProovDialogAction,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    description: AnnotatedString? = null,
    cancelAction: ProovDialogAction? = null,
    dismissible: Boolean = true,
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
            confirmAction = confirmAction,
            description = description,
            cancelAction = cancelAction,
            modifier = modifier,
            content = content,
        )
    }
}

@Composable
private fun ProovDialogContent(
    title: String,
    confirmAction: ProovDialogAction,
    description: AnnotatedString?,
    cancelAction: ProovDialogAction?,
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
                shape = RoundedCornerShape(12.dp),
            )
            .padding(20.dp),
    ) {
        Text(
            text = title,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        if (description != null) {
            Text(
                text = description,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        content()

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            cancelAction?.invoke(Modifier.weight(1f))
            confirmAction(Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovDialogPreview() {
    ProovTheme {
        ProovDialogContent(
            title = "인터넷 연결이 끊겼어요",
            confirmAction = ProovConfirmAction(text = "재시도", onClick = {}),
            description = AnnotatedString("연결 상태를 확인한 뒤 다시 시도해 주세요."),
            cancelAction = null,
            content = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovDialogTwoButtonPreview() {
    ProovTheme {
        ProovDialogContent(
            title = "멤버를 내보낼까요?",
            confirmAction = ProovConfirmAction(text = "내보내기", onClick = {}, tone = ProovButtonTone.Danger),
            description = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("가나디 안경 빡빡빡 닦아주기") }
                append("님의\n해당 모임 공약과 인증 기록이 모두 삭제돼요.")
            },
            cancelAction = ProovCancelAction(text = "취소", onClick = {}),
            content = {},
        )
    }
}
