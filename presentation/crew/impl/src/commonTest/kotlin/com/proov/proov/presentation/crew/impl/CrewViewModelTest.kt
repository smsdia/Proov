package com.proov.proov.presentation.crew.impl

import com.proov.proov.presentation.crew.impl.model.CrewFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CrewViewModelTest {
    @Test
    fun `처음에는 진행 중인 모임만 보여 준다`() {
        val state = CrewViewModel().uiState.value

        assertEquals(CrewFilter.IN_PROGRESS, state.selectedFilter)
        assertTrue(state.crews.isNotEmpty())
        assertTrue(state.crews.none { it.isCompleted })
    }

    @Test
    fun `종료 필터를 고르면 종료된 모임만 보여 준다`() {
        val viewModel = CrewViewModel()

        viewModel.selectFilter(CrewFilter.COMPLETED)

        val state = viewModel.uiState.value
        assertEquals(CrewFilter.COMPLETED, state.selectedFilter)
        assertTrue(state.crews.isNotEmpty())
        assertTrue(state.crews.all { it.isCompleted })
    }

    @Test
    fun `필터별 개수는 목록 길이와 같다`() {
        val viewModel = CrewViewModel()
        val counts = viewModel.uiState.value.crewCounts

        CrewFilter.entries.forEach { filter ->
            viewModel.selectFilter(filter)
            assertEquals(counts[filter], viewModel.uiState.value.crews.size)
        }
    }
}
