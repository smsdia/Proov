package com.proov.proov.presentation.crew.impl.paging

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.CursorPage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CursorPagerTest {
    private var items: List<String> = emptyList()
    private var isLoadingMore = false
    private val errors = mutableListOf<Throwable>()
    private val requests = mutableListOf<String?>()

    private fun TestScope.pager(
        fetch: suspend (String?) -> Result<CursorPage<String>>,
    ) = CursorPager(
        scope = backgroundScope,
        fetch = { cursor ->
            requests += cursor
            fetch(cursor)
        },
        key = { it },
        onChange = { newItems, loading ->
            items = newItems
            isLoadingMore = loading
        },
        onError = { errors += it },
    )

    @Test
    fun `커서로 이어 붙이고 겹친 항목은 한 번만 두며 마지막 페이지 뒤에는 요청하지 않는다`() = runTest(UnconfinedTestDispatcher()) {
        val pager = pager { cursor ->
            Result.success(
                if (cursor == null) CursorPage(listOf("a", "b"), "c2") else CursorPage(listOf("b", "c"), null),
            )
        }

        pager.refresh()
        pager.loadMore()
        pager.loadMore()

        assertEquals(listOf("a", "b", "c"), items)
        assertEquals(listOf<String?>(null, "c2"), requests)
        assertFalse(isLoadingMore)
    }

    @Test
    fun `다음 페이지를 받는 중에는 다시 요청하지 않는다`() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        val pager = pager { cursor ->
            if (cursor != null) gate.await()
            Result.success(CursorPage(listOf("a"), "c2"))
        }
        pager.refresh()

        pager.loadMore()
        pager.loadMore()

        assertEquals(listOf<String?>(null, "c2"), requests)
        assertTrue(isLoadingMore)
    }

    @Test
    fun `다음 페이지를 받는 중 다시 불러오기가 실패해도 로딩 표시를 끄고 받은 항목을 둔다`() = runTest(UnconfinedTestDispatcher()) {
        val gate = CompletableDeferred<Unit>()
        var failRefresh = false
        val pager = pager { cursor ->
            when {
                cursor != null -> {
                    gate.await()
                    Result.success(CursorPage(listOf("b"), null))
                }
                failRefresh -> Result.failure(ProovException.NetworkUnavailable())
                else -> Result.success(CursorPage(listOf("a"), "c2"))
            }
        }
        pager.refresh()
        pager.loadMore()
        assertTrue(isLoadingMore)

        failRefresh = true
        pager.refresh()

        assertFalse(isLoadingMore)
        assertEquals(listOf("a"), items)
        assertEquals(1, errors.size)
    }

    @Test
    fun `seed로 받은 첫 페이지에서 이어 읽는다`() = runTest(UnconfinedTestDispatcher()) {
        val pager = pager { Result.success(CursorPage(listOf("b"), null)) }

        pager.seed(listOf("a"), "c2")
        pager.loadMore()

        assertEquals(listOf("a", "b"), items)
        assertEquals(listOf<String?>("c2"), requests)
    }
}
