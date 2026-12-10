package com.proov.proov.presentation.crew.impl.detail

import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewPromiseUiModel
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val CREW_ID = "1"
private val FRIEND_PROMISE_ID = CrewPromiseUiModel.fakes().first { it.filter == CrewPromiseFilter.FRIEND }.promiseId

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

    @Test
    fun `응원 버튼을 누르면 고른 응원 없이 바텀시트를 연다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openCheerBottomSheet(promiseId = FRIEND_PROMISE_ID)

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertEquals(FRIEND_PROMISE_ID, state.cheerTargetPromise?.promiseId)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `응원을 고르면 고른 응원으로 바뀐다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)
        viewModel.openCheerBottomSheet(promiseId = FRIEND_PROMISE_ID)

        viewModel.selectCheer(CrewCheerType.GREAT)
        viewModel.selectCheer(CrewCheerType.FIGHTING)

        assertEquals(CrewCheerType.FIGHTING, viewModel.uiState.value.selectedCheerType)
    }

    @Test
    fun `바텀시트를 닫으면 고른 응원도 지운다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)
        viewModel.openCheerBottomSheet(promiseId = FRIEND_PROMISE_ID)
        viewModel.selectCheer(CrewCheerType.GREAT)

        viewModel.dismissCheerBottomSheet()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `없는 공약 id로는 응원 바텀시트를 열지 않는다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openCheerBottomSheet(promiseId = "unknown")

        assertFalse(viewModel.uiState.value.isCheerBottomSheetVisible)
    }

    @Test
    fun `모임의 참여 인원을 보여 준다`() {
        val state = CrewDetailViewModel(crewId = CREW_ID).uiState.value

        assertEquals(3, state.memberCount)
    }

    @Test
    fun `공유 메뉴를 열고 닫는다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openShareMenu()
        assertTrue(viewModel.uiState.value.isShareMenuVisible)

        viewModel.dismissShareMenu()
        assertFalse(viewModel.uiState.value.isShareMenuVisible)
    }

    @Test
    fun `초대 바텀시트를 열고 닫는다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openInviteSheet()
        assertTrue(viewModel.uiState.value.isInviteSheetVisible)

        viewModel.dismissInviteSheet()
        assertFalse(viewModel.uiState.value.isInviteSheetVisible)
    }

    @Test
    fun `모임장 화면의 더보기 메뉴에는 멤버 관리와 종료, 나가기가 보인다`() {
        val state = CrewDetailViewModel(crewId = CREW_ID).uiState.value

        assertEquals(CrewShareMenuItem.entries.toList(), state.shareMenuItems.toList())
    }

    @Test
    fun `모임 종료하기 다이얼로그를 열고 닫는다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openEndDialog()
        assertTrue(viewModel.uiState.value.isEndDialogVisible)

        viewModel.dismissEndDialog()
        assertFalse(viewModel.uiState.value.isEndDialogVisible)
    }

    @Test
    fun `모임 나가기 바텀시트는 확인을 체크해야 하고 닫으면 체크가 풀린다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openLeaveSheet()
        assertTrue(viewModel.uiState.value.isLeaveSheetVisible)
        assertFalse(viewModel.uiState.value.isLeaveChecked)

        viewModel.toggleLeaveCheck()
        assertTrue(viewModel.uiState.value.isLeaveChecked)

        viewModel.dismissLeaveSheet()
        assertFalse(viewModel.uiState.value.isLeaveSheetVisible)
        assertFalse(viewModel.uiState.value.isLeaveChecked)
    }

    @Test
    fun `모임 나가기 바텀시트를 다시 열면 이전 체크가 남지 않는다`() {
        val viewModel = CrewDetailViewModel(crewId = CREW_ID)

        viewModel.openLeaveSheet()
        viewModel.toggleLeaveCheck()
        viewModel.openLeaveSheet()

        assertFalse(viewModel.uiState.value.isLeaveChecked)
    }
}
