package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_title

/** 마이페이지 상단바. 탭 화면이라 뒤로 가기 없이 제목만 가운데에 둔다. */
@Composable
internal fun MyPageTopbar(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(Res.string.mypage_title),
        style = Proov.typography.label.l16,
        color = Proov.colors.neutral.n900,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = 15.dp,
                bottom = 19.dp
            ),
    )
}

@Preview(showBackground = true)
@Composable
private fun MyPageTopbarPreview() {
    ProovTheme {
        MyPageTopbar()
    }
}
