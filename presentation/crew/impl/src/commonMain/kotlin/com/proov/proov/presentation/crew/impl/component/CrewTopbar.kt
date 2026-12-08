package com.proov.proov.presentation.crew.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.tab.ProovSegmentedTab
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

/** 모임 목록의 필터 탭. [counts]에 없는 필터는 0건으로 표시한다. */
@Composable
internal fun CrewTopbar(
    selectedFilter: CrewFilter,
    counts: ImmutableMap<CrewFilter, Int>,
    onSelectFilter: (CrewFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovSegmentedTab(
        items = CrewFilter.entries.toImmutableList(),
        selected = selectedFilter,
        onSelect = onSelectFilter,
        label = { stringResource(it.label) },
        count = { counts[it] ?: 0 },
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewTopbarPreview() {
    ProovTheme {
        CrewTopbar(
            selectedFilter = CrewFilter.COMPLETED,
            counts = persistentMapOf(
                CrewFilter.IN_PROGRESS to 4,
                CrewFilter.COMPLETED to 1,
            ),
            onSelectFilter = {},
        )
    }
}
