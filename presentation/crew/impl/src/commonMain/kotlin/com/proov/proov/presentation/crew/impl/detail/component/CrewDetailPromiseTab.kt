package com.proov.proov.presentation.crew.impl.detail.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.tab.ProovSegmentedTab
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

/** 나의 공약과 친구의 공약을 나누는 필터 탭. [counts]에 없는 필터는 0건으로 표시한다. */
@Composable
internal fun CrewDetailPromiseTab(
    selectedFilter: CrewDetailPromiseFilter,
    counts: ImmutableMap<CrewDetailPromiseFilter, Int>,
    onSelectFilter: (CrewDetailPromiseFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovSegmentedTab(
        items = CrewDetailPromiseFilter.entries.toImmutableList(),
        selected = selectedFilter,
        onSelect = onSelectFilter,
        label = { stringResource(it.label) },
        count = { counts[it] ?: 0 },
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewDetailPromiseTabPreview() {
    ProovTheme {
        CrewDetailPromiseTab(
            selectedFilter = CrewDetailPromiseFilter.MINE,
            counts = persistentMapOf(
                CrewDetailPromiseFilter.MINE to 2,
                CrewDetailPromiseFilter.FRIEND to 3,
            ),
            onSelectFilter = {},
        )
    }
}
