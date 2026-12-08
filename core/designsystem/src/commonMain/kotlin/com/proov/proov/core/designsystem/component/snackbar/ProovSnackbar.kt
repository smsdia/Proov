package com.proov.proov.core.designsystem.component.snackbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.ic_check_circle
import proov.core.designsystem.generated.resources.ic_error_circle

private val SnackbarShape = RoundedCornerShape(12.dp)

/** [ProovSnackbar]의 종류. */
enum class ProovSnackbarType {
    /** 기본 안내. 아이콘과 버튼 없이 문구만 보여준다. */
    Info,

    /** 작업이 잘 끝났음을 알린다. 되돌릴 동작이 없으므로 버튼이 없다. */
    Success,

    /** 문제가 생겼음을 알린다. 다시 시도 같은 동작 버튼을 붙일 수 있다. */
    Error,
}

/**
 * 어두운 배경에 아이콘과 문구를 보여주는 스낵바. 높이는 아이콘과 여백으로 정해진다.
 *
 * @param message 표시할 문구
 * @param type 스낵바 종류. 종류에 따라 아이콘이 달라지며 [ProovSnackbarType.Info]는 아이콘이 없다
 * @param actionLabel 동작 버튼 문구. [ProovSnackbarType.Error]에서만 쓰이며 null이면 버튼을 그리지 않는다
 * @param onActionClick 동작 버튼을 눌렀을 때의 동작
 */
@Composable
fun ProovSnackbar(
    message: String,
    type: ProovSnackbarType,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: () -> Unit = {},
) {
    val icon = when (type) {
        ProovSnackbarType.Info -> null
        ProovSnackbarType.Success -> Res.drawable.ic_check_circle
        ProovSnackbarType.Error -> Res.drawable.ic_error_circle
    }
    val iconTint = when (type) {
        ProovSnackbarType.Success -> Proov.colors.system.success400
        else -> Proov.colors.system.danger400
    }
    // 성공에는 동작 버튼을 두지 않는다
    val action = actionLabel.takeIf { type == ProovSnackbarType.Error }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n500, SnackbarShape)
            // 아이콘이 없으면 아이콘이 만들던 높이를 세로 여백으로 채워 다른 종류와 높이를 맞춘다
            .padding(
                horizontal = 12.dp,
                vertical = if (icon == null) 18.dp else 8.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = vectorResource(icon),
                contentDescription = null,
                tint = iconTint,
            )
        }

        Text(
            text = message,
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n0,
            modifier = Modifier.weight(1f),
        )

        if (action != null) {
            ProovButton(
                text = action,
                onClick = onActionClick,
                appearance = ProovButtonAppearance.Inverted,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovSnackbarPreview() {
    ProovTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ProovSnackbar(
                message = "네트워크 오류가 발생했어요.",
                type = ProovSnackbarType.Error,
                actionLabel = "다시 시도",
            )
            ProovSnackbar(
                message = "네트워크 오류가 발생했어요.",
                type = ProovSnackbarType.Error,
            )
            ProovSnackbar(
                message = "작업이 완료됐어요.",
                type = ProovSnackbarType.Success,
            )
            ProovSnackbar(
                message = "한 번 더 누르면 앱이 종료돼요",
                type = ProovSnackbarType.Info,
            )
        }
    }
}
