package com.proov.proov.presentation.crew.impl.paging

import com.proov.proov.core.model.paging.CursorPage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 커서로 이어 읽는 목록 하나의 받은 항목, 다음 커서, 요청을 관리한다. ViewModel이 목록마다 하나씩 만들어 [scope]에서 돌린다.
 * 받은 항목이나 로딩 여부가 바뀔 때마다 [onChange]로 전체 목록을 넘기고, 실패는 [onError]로 넘긴다.
 * 실패해도 받은 항목은 그대로 두고 로딩 여부만 끈다.
 *
 * @param fetch [cursor]부터 한 페이지를 읽는다. `null`이면 첫 페이지다.
 * @param key 페이지가 겹칠 때 같은 항목을 한 번만 남기는 기준.
 */
internal class CursorPager<T>(
    private val scope: CoroutineScope,
    private val fetch: suspend (cursor: String?) -> Result<CursorPage<T>>,
    private val key: (T) -> Any,
    private val onChange: (items: List<T>, isLoadingMore: Boolean) -> Unit,
    private val onError: suspend (Throwable) -> Unit,
) {
    private var items: List<T> = emptyList()
    private var nextCursor: String? = null
    private var job: Job? = null

    /** 첫 페이지부터 다시 읽는다. 받는 중이던 다음 페이지는 취소한다. */
    fun refresh() {
        job?.cancel()
        job = scope.launch {
            fetch(null)
                .onSuccess { page -> replace(page.items, page.nextCursor) }
                .onFailure { fail(it) }
        }
    }

    /** 이미 받은 [items]와 [nextCursor]로 시작한다. 다른 응답에 첫 페이지가 함께 온 목록에 쓴다. */
    fun seed(
        items: List<T>,
        nextCursor: String?,
    ) {
        job?.cancel()
        replace(items, nextCursor)
    }

    /** 이미 받은 첫 [page]로 시작한다. */
    fun seed(
        page: CursorPage<T>,
    ) = seed(page.items, page.nextCursor)

    /** 다음 페이지를 이어 붙인다. 마지막 페이지이거나 이미 받는 중이면 무시한다. */
    fun loadMore() {
        val cursor = nextCursor ?: return
        if (job?.isActive == true) return
        onChange(items, true)
        job = scope.launch {
            fetch(cursor)
                .onSuccess { page -> replace((items + page.items).distinctBy(key), page.nextCursor) }
                .onFailure { fail(it) }
        }
    }

    private fun replace(
        newItems: List<T>,
        newCursor: String?,
    ) {
        items = newItems
        nextCursor = newCursor
        onChange(items, false)
    }

    private suspend fun fail(
        error: Throwable,
    ) {
        onChange(items, false)
        onError(error)
    }
}
