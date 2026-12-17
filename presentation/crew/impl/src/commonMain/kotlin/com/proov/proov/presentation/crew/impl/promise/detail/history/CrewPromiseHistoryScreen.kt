package com.proov.proov.presentation.crew.impl.promise.detail.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.history.component.CrewPromiseHistoryExpandableGroup
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryGroupUiModel
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_history

// TODO: 화면에 보여 줄 데이터가 정해지면 공약 id를 받는 ViewModel과 UiState를 추가
@Composable
internal fun CrewPromiseHistoryRoute(
    navigateUp: () -> Unit,
) {
    // TODO: 서버 연결 후 ViewModel의 UiState로 교체
    CrewPromiseHistoryScreen(groups = CrewPromiseHistoryGroupUiModel.fakes(), onClickBack = navigateUp)
}

@Composable
private fun CrewPromiseHistoryScreen(
    groups: ImmutableList<CrewPromiseHistoryGroupUiModel>,
    onClickBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.crew_promise_detail_more_history),
            onClickBack = onClickBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(groups, key = { it.id }) {
                CrewPromiseHistoryExpandableGroup(promiseName = it.promiseName, items = it.entries)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseHistoryScreenPreview() {
    ProovTheme {
        CrewPromiseHistoryScreen(groups = CrewPromiseHistoryGroupUiModel.fakes(), onClickBack = {})
    }
}
