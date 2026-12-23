package com.proov.proov.presentation.crew.impl.component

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
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_main_title

/** 모임 탭 루트 화면의 상단 제목. 뒤로 가기가 없는 탭 화면이라 [ProovTopbar][com.proov.proov.core.designsystem.component.topbar.ProovTopbar] 대신 제목만 가운데에 둔다. */
@Composable
internal fun CrewMainTabTopbar(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(Res.string.crew_main_title),
        style = Proov.typography.label.l16,
        color = Proov.colors.neutral.n900,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 15.dp, bottom = 19.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewMainTabTopbarPreview() {
    ProovTheme {
        CrewMainTabTopbar()
    }
}
