package com.proov.proov.core.designsystem.component.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.ic_right_16

@Composable
fun ProovListItem(
    itemText: String,
    onClickItem: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = Proov.typography.label.l16,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                vertical = 12.dp
            )
            .then(
                if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier
            )
            .clickable(
                onClick = onClickItem
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = itemText,
            style = textStyle,
            color = Proov.colors.neutral.n900,
        )

        Icon(
            imageVector = vectorResource(Res.drawable.ic_right_16),
            contentDescription = null,
            tint = Color.Unspecified
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovListItemPreview() {
    ProovTheme {
        ProovListItem(
            itemText = "프로필 설정",
            onClickItem = {}
        )
    }
}
