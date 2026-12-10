package com.proov.proov.presentation.crew.impl.detail.member.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

/** 모임장, 멤버 같은 구역의 제목. [count]가 있으면 제목 옆에 인원수를 함께 보여 준다. */
@Composable
internal fun CrewMemberSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700,
        )

        if (count != null) {
            Text(
                text = count.toString(),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n400,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewMemberSectionTitlePreview() {
    ProovTheme {
        CrewMemberSectionTitle(title = "멤버", count = 2)
    }
}
