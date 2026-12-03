package com.proov.proov.presentation.home.impl.component.crew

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
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeCrewTopbar(
    selectedFilter: HomeCrewFilter,
    counts: ImmutableMap<HomeCrewFilter, Int>,
    onSelectFilter: (HomeCrewFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n150,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        HomeCrewFilter.entries.forEach { filter ->
            HomeCrewTopbarItem(
                filter = filter,
                count = counts[filter] ?: 0,
                isSelected = filter == selectedFilter,
                onClick = { onSelectFilter(filter) },
                modifier = Modifier
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun HomeCrewTopbarItem(
    filter: HomeCrewFilter,
    count: Int,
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
                shape = RoundedCornerShape(10.dp)
            )
            .noRippleClickable(
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(filter.label),
            style = Proov.typography.label.l14,
            color = color,
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = count.toString(),
            style = Proov.typography.label.l14,
            color = color,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCrewTopbarPreview() {
    ProovTheme {
        HomeCrewTopbar(
            selectedFilter = HomeCrewFilter.ALL,
            counts = persistentMapOf(
                HomeCrewFilter.ALL to 12,
                HomeCrewFilter.BEFORE_VERIFICATION to 5,
                HomeCrewFilter.COMPLETED to 7,
            ),
            onSelectFilter = {},
        )
    }
}
