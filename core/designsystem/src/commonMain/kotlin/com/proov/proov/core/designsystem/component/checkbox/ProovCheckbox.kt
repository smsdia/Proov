package com.proov.proov.core.designsystem.component.checkbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.ic_check

/**
 * 초록 체크박스. 크기는 [modifier]로 정하며, 체크 아이콘은 [contentPadding]을 뺀 영역에 맞춰진다.
 * 상태를 바꾸는 동작은 없고 모양만 그리므로, 누르는 동작은 감싸는 쪽에서 붙인다.
 *
 * @param checked true이면 초록 배경에 체크 아이콘을, false이면 테두리만 그린다.
 * @param shape 체크박스 배경 모양
 * @param contentPadding 배경과 체크 아이콘 사이 여백
 */
@Composable
fun ProovCheckbox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    contentPadding: Dp = 6.dp,
    checked: Boolean = true,
) {
    Box(
        modifier = modifier
            .then(
                if (checked) {
                    Modifier.background(color = Proov.colors.primary.green400, shape = shape)
                } else {
                    Modifier.border(width = 1.dp, color = Proov.colors.neutral.n400, shape = shape)
                },
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_check),
                contentDescription = null,
                tint = Proov.colors.neutral.n0,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovCheckboxPreview() {
    ProovTheme {
        ProovCheckbox()
    }
}
