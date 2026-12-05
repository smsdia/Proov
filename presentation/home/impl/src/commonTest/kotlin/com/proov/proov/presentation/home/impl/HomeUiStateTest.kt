package com.proov.proov.presentation.home.impl

import com.proov.proov.presentation.home.impl.model.calendar.HomeCalendarUiModel
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewListType
import com.proov.proov.presentation.home.impl.model.crew.HomeCrewUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeUiStateTest {
    private val calendar = HomeCalendarUiModel.from(LocalDate(2026, 12, 3))

    @Test
    fun `로딩 중이면 공약이 있어도 로딩 상태이다`() {
        val state = HomeUiState(
            calendar = calendar,
            crews = persistentListOf(HomeCrewUiModel(crewId = "1")),
            isCrewLoading = true,
        )

        assertEquals(HomeCrewListType.LOADING, state.crewListType)
    }

    @Test
    fun `로딩이 끝났고 공약이 없으면 빈 상태이다`() {
        val state = HomeUiState(calendar = calendar)

        assertEquals(HomeCrewListType.EMPTY, state.crewListType)
    }

    @Test
    fun `로딩이 끝났고 공약이 있으면 목록 상태이다`() {
        val state = HomeUiState(
            calendar = calendar,
            crews = persistentListOf(HomeCrewUiModel(crewId = "1")),
        )

        assertEquals(HomeCrewListType.CONTENT, state.crewListType)
    }
}
