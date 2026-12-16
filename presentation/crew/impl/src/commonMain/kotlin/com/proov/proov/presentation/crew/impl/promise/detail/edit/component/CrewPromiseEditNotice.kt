package com.proov.proov.presentation.crew.impl.promise.detail.edit.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_notice
import proov.presentation.crew.impl.generated.resources.crew_promise_edit_remaining

/** 공약 수정 화면 상단 안내. [remainingCount]는 이 공약을 더 고칠 수 있는 횟수이다. */
@Composable
internal fun CrewPromiseEditNotice(
    remainingCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Proov.colors.neutral.n150, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(Res.string.crew_promise_edit_remaining, remainingCount),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n700,
        )

        Text(
            text = stringResource(Res.string.crew_promise_edit_notice),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n700,
        )
    }
}

@Preview
@Composable
private fun CrewPromiseEditNoticePreview() {
    ProovTheme {
        CrewPromiseEditNotice(remainingCount = 3)
    }
}
