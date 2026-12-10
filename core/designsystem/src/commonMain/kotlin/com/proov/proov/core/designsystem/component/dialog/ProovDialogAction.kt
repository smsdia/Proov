package com.proov.proov.core.designsystem.component.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.button.ProovButtonTone
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * [ProovDialog]의 하단 버튼 한 칸. 아무 컴포저블이나 들어오지 못하도록 [ProovConfirmAction]과 [ProovCancelAction]으로만 만든다.
 * 다이얼로그가 가로 폭을 나누어 줄 수 있도록 받은 `modifier`를 버튼에 그대로 적용해야 한다.
 */
fun interface ProovDialogAction {
    @Composable
    operator fun invoke(
        modifier: Modifier,
    )
}

/**
 * 다이얼로그가 묻는 일을 수행하는 버튼. 종료나 나가기처럼 되돌릴 수 없는 일은 [tone]을 [ProovButtonTone.Danger]로 둔다.
 *
 * @param enabled false이면 비활성 모양이 되고 눌러도 [onClick]이 호출되지 않는다.
 */
class ProovConfirmAction(
    private val text: String,
    private val onClick: () -> Unit,
    private val tone: ProovButtonTone = ProovButtonTone.Default,
    private val enabled: Boolean = true,
) : ProovDialogAction {
    @Composable
    override fun invoke(
        modifier: Modifier,
    ) {
        ProovButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            tone = tone,
            size = ProovButtonSize.Large,
            enabled = enabled,
        )
    }
}

/** 다이얼로그를 닫기만 하고 아무 일도 하지 않는 버튼. */
class ProovCancelAction(private val text: String, private val onClick: () -> Unit) : ProovDialogAction {
    @Composable
    override fun invoke(
        modifier: Modifier,
    ) {
        ProovButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            appearance = ProovButtonAppearance.Tonal,
            size = ProovButtonSize.Large,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovDialogActionPreview() {
    ProovTheme {
        ProovCancelAction(text = "취소", onClick = {}).invoke(Modifier)
    }
}
