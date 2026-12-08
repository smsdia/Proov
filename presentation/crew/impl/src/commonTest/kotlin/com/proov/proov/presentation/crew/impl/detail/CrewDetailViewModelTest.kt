package com.proov.proov.presentation.crew.impl.detail

import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val CREW_ID = "1"

class CrewDetailViewModelTest {
    @Test
    fun `넘겨받은 모임 id의 이름을 보여 준다`() {
        val state = CrewDetailViewModel(crewId = CREW_ID).uiState.value

        assertEquals("푸루루루부", state.crewName)
    }

    @Test
    fun `처음에는 나의 공약만 보여 준다`() {
        val state = CrewDetailViewModel(crewId = CREW_ID).uiState.value

        assertEquals(CrewPromiseFilter.MINE, state.selectedFilter)
        assertTrue(state.promises.isNotEmpty())
        assertTrue(state.promises.all { it.filter == CrewPromiseFilter.MINE })
    }

    @Test
    fun `친구의 공약 필터를 고르면 친구 공약만 보여 준다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.selectFilter(CrewPromiseFilter.FRIEND)

        val state = viewModel.uiState.value
        assertEquals(CrewPromiseFilter.FRIEND, state.selectedFilter)
        assertTrue(state.promises.isNotEmpty())
        assertTrue(state.promises.all { it.filter == CrewPromiseFilter.FRIEND })
    }

    @Test
    fun `필터별 개수는 목록 길이와 같다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)
        val counts = viewModel.uiState.value.promiseCounts

        CrewPromiseFilter.entries.forEach { filter ->
            viewModel.selectFilter(filter)
            assertEquals(counts[filter], viewModel.uiState.value.promises.size)
        }
    }
}
