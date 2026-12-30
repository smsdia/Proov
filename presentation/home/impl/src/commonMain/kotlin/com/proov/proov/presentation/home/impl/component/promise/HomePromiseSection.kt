package com.proov.proov.presentation.home.impl.component.promise

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.tab.ProovSegmentedTab
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseListType
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

private const val PROMISE_SKELETON_COUNT = 5
private val EmptyVerticalPadding = 40.dp

/** 필터 바와 공약 리스트 아이템. [listType]에 따라 스켈레톤, 빈 상태, 탭이 빈 안내, 목록 중 하나를 그린다. */
internal fun LazyListScope.homePromiseSection(
    selectedFilter: HomePromiseFilter,
    counts: ImmutableMap<HomePromiseFilter, Int>,
    listType: HomePromiseListType,
    promises: ImmutableList<HomePromiseUiModel>,
    onSelectFilter: (HomePromiseFilter) -> Unit,
    onClickPromise: (HomePromiseUiModel) -> Unit,
    onClickCreatePledge: () -> Unit,
) {
    item(key = "promiseFilter") {
        ProovSegmentedTab(
            items = HomePromiseFilter.entries.toImmutableList(),
            selected = selectedFilter,
            onSelect = onSelectFilter,
            label = { stringResource(it.label) },
            count = { counts[it] ?: 0 },
        )

        Spacer(modifier = Modifier.height(2.dp))
    }

    when (listType) {
        HomePromiseListType.LOADING -> items(count = PROMISE_SKELETON_COUNT) {
            HomePromiseListItemSkeleton()
        }

        HomePromiseListType.EMPTY -> item(key = "promiseEmpty") {
            HomePromiseEmpty(
                onClickCreatePledge = onClickCreatePledge,
                modifier = Modifier.padding(vertical = EmptyVerticalPadding),
            )
        }

        HomePromiseListType.FILTER_EMPTY -> item(key = "promiseFilterEmpty") {
            val emptyMessage = selectedFilter.emptyMessage ?: return@item
            Text(
                text = stringResource(emptyMessage),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = EmptyVerticalPadding),
            )
        }

        HomePromiseListType.CONTENT -> items(
            items = promises,
            key = { it.promiseId },
        ) { promise ->
            HomePromiseListItem(
                promise = promise,
                onClick = { onClickPromise(promise) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePromiseSectionEmptyPreview() {
    ProovTheme {
        LazyColumn {
            homePromiseSection(
                selectedFilter = HomePromiseFilter.ALL,
                counts = persistentMapOf(),
                listType = HomePromiseListType.EMPTY,
                promises = persistentListOf(),
                onSelectFilter = {},
                onClickPromise = {},
                onClickCreatePledge = {},
            )
        }
    }
}
