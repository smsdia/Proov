package com.proov.proov.core.designsystem.component.toast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/**
 * 잠깐 띄우는 짧은 안내 문구. 전역 토스트와, 전역 토스트가 가려지는 모달 시트 안의 토스트가 함께 써서 모양을 맞춘다.
 * 표시 시간은 띄우는 쪽이 정한다.
 */
@Composable
fun ProovToast(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = Proov.typography.caption.c12,
        color = Proov.colors.neutral.n0,
        modifier = modifier
            .background(Proov.colors.neutral.n900, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

@Preview
@Composable
private fun ProovToastPreview() {
    ProovTheme {
        ProovToast(text = "초대 코드를 복사했어요.")
    }
}
