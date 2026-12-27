package com.proov.proov.presentation.crew.impl.promise.detail.history

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.model.CursorPage
import com.proov.proov.presentation.crew.impl.promise.FakeVerificationRepository
import com.proov.proov.presentation.crew.impl.promise.group
import com.proov.proov.presentation.crew.impl.promise.record
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseHistoryViewModelTest {
    private val repository = FakeVerificationRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedViewModel() = CrewPromiseHistoryViewModel(repository).apply { loadGroups() }

    @Test
    fun `공약 묶음은 커서로 이어 붙이고 마지막 페이지 뒤에는 요청하지 않는다`() {
        val cursors = mutableListOf<String?>()
        repository.myVerifications = { cursor ->
            cursors += cursor
            when (cursor) {
                null -> Result.success(CursorPage(listOf(group("P1"), group("P2")), nextCursor = "C2"))
                else -> Result.success(CursorPage(listOf(group("P2"), group("P3")), nextCursor = null))
            }
        }
        val viewModel = loadedViewModel()

        viewModel.loadMoreGroups()
        viewModel.loadMoreGroups()

        assertEquals(listOf("P1", "P2", "P3"), viewModel.uiState.value.groups.map { it.id })
        assertEquals(listOf<String?>(null, "C2"), cursors)
        assertFalse(viewModel.uiState.value.isLoadingMore)
    }

    @Test
    fun `헤더를 누르면 펼치고 다시 누르면 접는다`() {
        repository.myVerifications = { Result.success(CursorPage(listOf(group("P1")), nextCursor = null)) }
        val viewModel = loadedViewModel()

        viewModel.toggleGroup("P1")
        assertTrue(viewModel.uiState.value.groups.single().isExpanded)

        viewModel.toggleGroup("P1")
        assertFalse(viewModel.uiState.value.groups.single().isExpanded)
    }

    @Test
    fun `다시 불러와도 펼쳐 둔 공약은 펼친 채로 둔다`() {
        repository.myVerifications = { Result.success(CursorPage(listOf(group("P1"), group("P2")), nextCursor = null)) }
        val viewModel = loadedViewModel()
        viewModel.toggleGroup("P2")

        viewModel.loadGroups()

        assertEquals(listOf(false, true), viewModel.uiState.value.groups.map { it.isExpanded })
    }

    @Test
    fun `펼친 공약의 기록은 공약별 커서로 공약별 인증 기록을 이어 읽는다`() {
        repository.myVerifications = {
            Result.success(CursorPage(listOf(group("P1", nextRecordsCursor = "R2")), nextCursor = null))
        }
        repository.promiseVerifications = { Result.success(CursorPage(listOf(record("P1-2")), nextCursor = null)) }
        val viewModel = loadedViewModel()
        viewModel.toggleGroup("P1")

        viewModel.loadMoreRecords("P1")
        viewModel.loadMoreRecords("P1")

        assertEquals(listOf<Pair<String, String?>>("P1" to "R2"), repository.promiseVerificationRequests)
        val group = viewModel.uiState.value.groups.single()
        assertEquals(listOf("P1-1", "P1-2"), group.entries.map { it.id })
        assertFalse(group.isLoadingMore)
    }

    @Test
    fun `기록을 더 받지 못하면 받은 기록을 두고 안내한다`() = runTest {
        repository.myVerifications = {
            Result.success(CursorPage(listOf(group("P1", nextRecordsCursor = "R2")), nextCursor = null))
        }
        repository.promiseVerifications = { Result.failure(ProovException.NetworkUnavailable()) }
        val viewModel = loadedViewModel()

        viewModel.loadMoreRecords("P1")

        assertEquals(listOf("P1-1"), viewModel.uiState.value.groups.single().entries.map { it.id })
        assertIs<CrewPromiseHistorySideEffect.ShowToast>(viewModel.sideEffect.first())
    }
}
