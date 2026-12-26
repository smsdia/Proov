package com.proov.proov.presentation.crew.impl

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.presentation.crew.impl.model.CrewFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewViewModelTest {
    private val repository = FakeCrewRepository().apply {
        crews = { status ->
            Result.success(
                when (status) {
                    CrewStatus.ONGOING -> listOf(crew("1"), crew("2"))
                    CrewStatus.ENDED -> listOf(crew("3", endedAt = fixedNow))
                },
            )
        }
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `불러오면 두 상태의 목록과 개수를 함께 채운다`() {
        val viewModel = CrewViewModel(repository, fixedClock)

        viewModel.loadCrews()

        val state = viewModel.uiState.value
        assertEquals(mapOf(CrewFilter.IN_PROGRESS to 2, CrewFilter.COMPLETED to 1), state.crewCounts)
        assertEquals(listOf("1", "2"), state.crews.map { it.crewId })
    }

    @Test
    fun `종료 필터를 고르면 다시 요청하지 않고 종료된 모임을 보여 준다`() {
        var requestCount = 0
        val original = repository.crews
        repository.crews = { status ->
            requestCount++
            original(status)
        }
        val viewModel = CrewViewModel(repository, fixedClock)
        viewModel.loadCrews()

        viewModel.selectFilter(CrewFilter.COMPLETED)

        val state = viewModel.uiState.value
        assertEquals(2, requestCount)
        assertEquals(listOf("3"), state.crews.map { it.crewId })
        assertTrue(state.crews.all { it.isCompleted })
    }

    @Test
    fun `하나라도 실패하면 이전 목록을 두고 안내한다`() = runTest {
        val viewModel = CrewViewModel(repository, fixedClock)
        viewModel.loadCrews()
        repository.crews = { status ->
            if (status ==
                CrewStatus.ENDED
            ) {
                Result.failure(ProovException.NetworkUnavailable())
            } else {
                Result.success(emptyList())
            }
        }

        viewModel.loadCrews()

        assertEquals(CrewSideEffect.ShowToast(Res.string.crew_error_network), viewModel.sideEffect.first())
        assertEquals(2, viewModel.uiState.value.crews.size)
    }
}
