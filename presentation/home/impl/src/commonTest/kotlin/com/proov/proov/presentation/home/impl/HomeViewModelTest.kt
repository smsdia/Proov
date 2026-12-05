package com.proov.proov.presentation.home.impl

import com.proov.proov.presentation.home.impl.model.crew.HomeCrewFilter
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialAction
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStatus
import com.proov.proov.presentation.home.impl.model.tutorial.HomeTutorialStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeViewModelTest {
    @Test
    fun `초기 상태는 전체 필터이고 개수가 합산된다`() {
        val state = HomeViewModel().uiState.value

        assertEquals(HomeCrewFilter.ALL, state.selectedCrewFilter)
        assertFalse(state.isCrewLoading)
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

    @Test
    fun `초기 상태는 튜토리얼 첫 단계가 진행 중이다`() {
        val tutorials = HomeViewModel().uiState.value.tutorials

        assertEquals(HomeTutorialStep.entries.size, tutorials.size)
        assertEquals(HomeTutorialStatus.CURRENT, tutorials.first().status)
    }

    @Test
    fun `기본 버튼을 누르면 다음 튜토리얼 단계로 넘어간다`() {
        val viewModel = HomeViewModel()

        viewModel.onClickTutorialAction(HomeTutorialAction.CREATE_CREW)

        assertEquals(
            listOf(HomeTutorialStatus.DONE, HomeTutorialStatus.CURRENT, HomeTutorialStatus.LOCKED),
            viewModel.uiState.value.tutorials.map { it.status },
        )
    }

    @Test
    fun `보조 버튼을 눌러도 튜토리얼 단계는 그대로이다`() {
        val viewModel = HomeViewModel()
        val before = viewModel.uiState.value.tutorials

        viewModel.onClickTutorialAction(HomeTutorialAction.ENTER_INVITE_CODE)

        assertEquals(before, viewModel.uiState.value.tutorials)
    }

    @Test
    fun `마지막 단계의 기본 버튼을 누르면 튜토리얼이 끝난다`() {
        val viewModel = HomeViewModel()

        viewModel.onClickTutorialAction(HomeTutorialAction.CREATE_CREW)
        viewModel.onClickTutorialAction(HomeTutorialAction.CREATE_PLEDGE)
        viewModel.onClickTutorialAction(HomeTutorialAction.VERIFY)

        assertTrue(viewModel.uiState.value.tutorials.isEmpty())
    }
}
