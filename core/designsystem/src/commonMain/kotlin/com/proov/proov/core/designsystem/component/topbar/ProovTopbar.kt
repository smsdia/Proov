package com.proov.proov.core.designsystem.component.topbar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.ic_left

@Composable
fun ProovTopbar(
    topBarTitle: String,
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 10.dp,
                end = 20.dp
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.ic_left),
            contentDescription = null,
            tint = Proov.colors.neutral.n900,
            modifier = Modifier
                .clickable(
                    onClick = onClickBack
                )
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = topBarTitle,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900
        )

        Spacer(modifier = Modifier.weight(1f))

        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovTopbarPreview() {
    ProovTheme {
        ProovTopbar(
            topBarTitle = "프로필 설정",
            onClickBack = {}
        )
    }
}
