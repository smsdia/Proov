package com.proov.proov.presentation.home.impl.component.crew

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewListType
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

private const val CREW_SKELETON_COUNT = 5
private val EmptyVerticalPadding = 40.dp

/** 필터 바와 공약 리스트를 아이템으로 추가한다. [listType]에 따라 스켈레톤, 빈 상태, 목록 중 하나를 그린다. */
internal fun LazyListScope.homeCrewSection(
    selectedFilter: HomeCrewFilter,
    counts: ImmutableMap<HomeCrewFilter, Int>,
    listType: HomeCrewListType,
    crews: ImmutableList<HomeCrewUiModel>,
    onSelectFilter: (HomeCrewFilter) -> Unit,
    onClickCreatePledge: () -> Unit,
) {
    item(key = "crewFilter") {
        HomeCrewTopbar(
            selectedFilter = selectedFilter,
            counts = counts,
            onSelectFilter = onSelectFilter,
        )

        Spacer(modifier = Modifier.height(2.dp))
    }

    when (listType) {
        HomeCrewListType.LOADING -> items(count = CREW_SKELETON_COUNT) {
            HomeCrewListItemSkeleton()
        }

        HomeCrewListType.EMPTY -> item(key = "crewEmpty") {
            HomeCrewEmpty(
                onClickCreatePledge = onClickCreatePledge,
                modifier = Modifier.padding(vertical = EmptyVerticalPadding),
            )
        }

        HomeCrewListType.CONTENT -> items(
            items = crews,
            key = { it.crewId },
        ) { crew ->
            HomeCrewListItem(homeCrewUiModel = crew)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCrewSectionEmptyPreview() {
    ProovTheme {
        LazyColumn {
            homeCrewSection(
                selectedFilter = HomeCrewFilter.ALL,
                counts = persistentMapOf(),
                listType = HomeCrewListType.EMPTY,
                crews = persistentListOf(),
                onSelectFilter = {},
                onClickCreatePledge = {},
            )
        }
    }
}
