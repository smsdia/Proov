package com.proov.proov.presentation.home.impl

import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeViewModelTest {
    @Test
    fun `초기 상태는 전체 필터이고 개수가 합산된다`() {
        val state = HomeViewModel().uiState.value

        assertEquals(HomeCrewFilter.ALL, state.selectedCrewFilter)
        assertEquals(state.crews.size, state.crewCounts[HomeCrewFilter.ALL])
        assertEquals(
            state.crewCounts[HomeCrewFilter.ALL],
            state.crewCounts.getValue(HomeCrewFilter.BEFORE_VERIFICATION) +
                state.crewCounts.getValue(HomeCrewFilter.COMPLETED),
        )
    }

    @Test
    fun `완료 필터를 선택하면 완료된 크루만 남는다`() {
        val viewModel = HomeViewModel()

        viewModel.selectCrewFilter(HomeCrewFilter.COMPLETED)

        val state = viewModel.uiState.value
        assertEquals(HomeCrewFilter.COMPLETED, state.selectedCrewFilter)
        assertTrue(state.crews.isNotEmpty())
        assertTrue(state.crews.all { it.isCompleted })
    }

    @Test
    fun `인증 전 필터를 선택하면 미완료 크루만 남고 개수는 유지된다`() {
        val viewModel = HomeViewModel()
        val counts = viewModel.uiState.value.crewCounts

        viewModel.selectCrewFilter(HomeCrewFilter.BEFORE_VERIFICATION)

        val state = viewModel.uiState.value
        assertTrue(state.crews.all { !it.isCompleted })
        assertEquals(counts, state.crewCounts)
    }
}
