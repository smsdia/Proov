package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import kotlinx.coroutines.flow.filter

/**
 * 목록 끝에서 [threshold]개 앞의 항목이 보이면 [onLoadMore]를 부르는 무한 스크롤 효과.
 * 끝에 닿았는지와 항목 수를 함께 보고, 둘 중 하나가 바뀔 때만 다시 부른다.
 * - 이어 받은 페이지가 화면을 채우지 못해도 항목 수가 늘었으므로 바로 다음 페이지를 부른다.
 * - 받기에 실패하면 항목 수가 그대로라 다시 부르지 않고, 위로 갔다가 끝으로 돌아오면 다시 시도한다.
 * 중복 요청과 마지막 페이지 판단은 [onLoadMore]를 받는 쪽이 맡는다.
 *
 * @param isLoadingMore 목록 끝에 로딩 표시 항목을 붙였는지 여부. 이 항목은 수에서 빼서, 표시가 붙고 빠질 때 다시 부르지 않게 한다.
 */
@Composable
internal fun LazyListState.LoadMoreEffect(
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    threshold: Int = 3,
) {
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val currentIsLoadingMore by rememberUpdatedState(isLoadingMore)
    LaunchedEffect(this, threshold) {
        // snapshotFlow는 이전과 같은 값을 내보내지 않으므로 distinctUntilChanged가 필요 없다
        snapshotFlow {
            val info = layoutInfo
            val itemCount = info.totalItemsCount - if (currentIsLoadingMore) 1 else 0
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index
            val isAtEnd = lastVisible != null && itemCount > 0 && lastVisible >= itemCount - 1 - threshold
            isAtEnd to itemCount
        }
            .filter { (isAtEnd, _) -> isAtEnd }
            .collect { currentOnLoadMore() }
    }
}

/** 다음 페이지를 받는 동안 목록 끝에 보여 주는 로딩 표시. */
@Composable
internal fun CrewLoadingFooter(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CrewLoadingIndicator()
    }
}

/** 모임 화면이 받는 중에 보여 주는 `green400` 원형 로딩 표시. 놓을 자리는 부르는 쪽이 정한다. */
@Composable
internal fun CrewLoadingIndicator(
    modifier: Modifier = Modifier,
) {
    CircularProgressIndicator(
        modifier = modifier.size(24.dp),
        color = Proov.colors.primary.green400,
        strokeWidth = 2.dp,
    )
}
