package com.proov.proov.presentation.crew.impl.detail.member

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val CREW_ID = "1"

class CrewMemberViewModelTest {
    @Test
    fun `모임장을 뺀 멤버와 전체 참여 인원을 보여 준다`() {
        val state = CrewMemberViewModel(crewId = CREW_ID).uiState.value

        assertTrue(state.leader.isLeader)
        assertTrue(state.members.none { it.isLeader })
        assertEquals(state.members.size + 1, state.participantCount)
    }

    @Test
    fun `멤버를 골라 내보내기 다이얼로그를 열고 닫는다`() {
        val viewModel = CrewMemberViewModel(crewId = CREW_ID)
        val member = viewModel.uiState.value.members.first()

        viewModel.openKickDialog(member.memberId)
        assertEquals(member, viewModel.uiState.value.kickTarget)

        viewModel.dismissKickDialog()
        assertNull(viewModel.uiState.value.kickTarget)
    }

    @Test
    fun `없는 멤버는 내보내기 다이얼로그를 열지 않는다`() {
        val viewModel = CrewMemberViewModel(crewId = CREW_ID)

        viewModel.openKickDialog("unknown")

        assertNull(viewModel.uiState.value.kickTarget)
    }

    @Test
    fun `내보내기를 확인하면 멤버를 목록에서 제거한다`() {
        val viewModel = CrewMemberViewModel(crewId = CREW_ID)
        val member = viewModel.uiState.value.members.first()
        val before = viewModel.uiState.value.members.size

        viewModel.openKickDialog(member.memberId)
        viewModel.kickMember()

        val state = viewModel.uiState.value
        assertEquals(before - 1, state.members.size)
        assertFalse(state.members.any { it.memberId == member.memberId })
        assertNull(state.kickTarget)
    }

    @Test
    fun `고른 멤버가 없으면 내보내지 않는다`() {
        val viewModel = CrewMemberViewModel(crewId = CREW_ID)
        val before = viewModel.uiState.value.members.size

        viewModel.kickMember()

        assertEquals(before, viewModel.uiState.value.members.size)
    }

    @Test
    fun `초대 바텀시트를 열고 닫는다`() {
        val viewModel = CrewMemberViewModel(crewId = CREW_ID)

        viewModel.openInviteSheet()
        assertTrue(viewModel.uiState.value.isInviteSheetVisible)

        viewModel.dismissInviteSheet()
        assertFalse(viewModel.uiState.value.isInviteSheetVisible)
    }
}
