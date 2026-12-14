package com.proov.proov.core.designsystem.component.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.noRippleClickable
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * [items]를 같은 너비로 나눠 보여주는 세그먼트 탭.
 * [label]로 탭 이름을 만들고, [count]가 null이 아니면 이름 옆에 개수를 함께 표시한다.
 */
@Composable
fun <T> ProovSegmentedTab(
    items: ImmutableList<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    count: (T) -> Int? = { null },
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n150,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        items.forEach { item ->
            ProovSegmentedTabItem(
                label = label(item),
                count = count(item),
                isSelected = item == selected,
                onClick = { onSelect(item) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ProovSegmentedTabItem(
    label: String,
    count: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (isSelected) Proov.colors.neutral.n900 else Proov.colors.neutral.n400
    val backgroundColor = if (isSelected) Proov.colors.neutral.n0 else Proov.colors.neutral.n150
    Row(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(10.dp),
            )
            .noRippleClickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = Proov.typography.label.l14,
            color = color,
        )

        if (count != null) {
            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = count.toString(),
                style = Proov.typography.label.l14,
                color = color,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovSegmentedTabPreview() {
    ProovTheme {
        ProovSegmentedTab(
            items = persistentListOf("전체", "인증 전", "완료"),
            selected = "전체",
            onSelect = {},
            label = { it },
            count = { 12 },
        )
    }
}
