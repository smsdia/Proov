package com.proov.proov.presentation.crew.impl.detail.member

import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewMember
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.crewDetail
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended
import proov.presentation.crew.impl.generated.resources.crew_invite_reissued
import proov.presentation.crew.impl.generated.resources.crew_member_kick_error_ended
import proov.presentation.crew.impl.generated.resources.crew_member_kick_error_not_found
import proov.presentation.crew.impl.generated.resources.crew_member_kick_failed
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewMemberViewModelTest {
    private val repository = FakeCrewRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedViewModel() = CrewMemberViewModel(crewId = "G1", crewRepository = repository).apply {
        loadMembers()
    }

    @Test
    fun `모임장을 뺀 멤버와 전체 참여 인원을 보여 준다`() {
        val state = loadedViewModel().uiState.value

        val leader = assertNotNull(state.leader)
        assertEquals("꾸준한 너구리", leader.nickname)
        assertTrue(leader.isLeader)
        assertEquals(listOf("M2"), state.members.map { it.memberId })
        assertEquals(2, state.participantCount)
    }

    @Test
    fun `모임장 참여가 없으면 모임장 없이 실제 인원만 센다`() {
        val withoutOwner = crewDetail(myRole = CrewRole.MEMBER).let { detail ->
            detail.copy(members = detail.members.filter { it.role == CrewRole.MEMBER })
        }
        repository.detail = Result.success(withoutOwner)

        val state = loadedViewModel().uiState.value

        assertNull(state.leader)
        assertEquals(1, state.participantCount)
        assertFalse(state.isViewerLeader)
    }

    @Test
    fun `내 참여 ID로 본인을 표시한다`() {
        repository.detail = Result.success(crewDetail(myRole = CrewRole.MEMBER))

        val state = loadedViewModel().uiState.value

        assertFalse(state.isViewerLeader)
        assertTrue(state.members.single().isMe)
    }

    @Test
    fun `모임장은 멤버를 골라 내보내기 다이얼로그를 열고 닫는다`() {
        val viewModel = loadedViewModel()

        viewModel.openKickDialog("M2")
        assertEquals("M2", viewModel.uiState.value.kickTarget?.memberId)

        viewModel.dismissKickDialog()
        assertNull(viewModel.uiState.value.kickTarget)
    }

    @Test
    fun `일반 멤버와 없는 멤버는 내보내기 다이얼로그를 열지 않는다`() {
        val viewModel = loadedViewModel()
        viewModel.openKickDialog("unknown")
        assertNull(viewModel.uiState.value.kickTarget)

        repository.detail = Result.success(crewDetail(myRole = CrewRole.MEMBER))
        val memberViewModel = loadedViewModel()
        memberViewModel.openKickDialog("M2")
        assertNull(memberViewModel.uiState.value.kickTarget)
    }

    @Test
    fun `내보내기를 확인하면 멤버를 목록에서 제거한다`() {
        val viewModel = loadedViewModel()

        viewModel.openKickDialog("M2")
        viewModel.kickMember()

        val state = viewModel.uiState.value
        assertTrue(state.members.isEmpty())
        assertNull(state.kickTarget)
    }

    @Test
    fun `참여자가 아니면 화면을 닫는다`() = runTest {
        repository.detail = Result.failure(CrewException.NotFound())

        val viewModel = loadedViewModel()

        assertEquals(CrewMemberSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `초대 코드를 받아 온 뒤 초대 바텀시트를 연다`() {
        val viewModel = loadedViewModel()

        viewModel.openInviteSheet()
        assertEquals("K7QX2M9P", viewModel.uiState.value.inviteCode)

        viewModel.dismissInviteSheet()
        assertNull(viewModel.uiState.value.inviteCode)
    }

    @Test
    fun `모임장이 재발급하면 열린 시트의 코드를 바꾸고 시트 안에 알린다`() {
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        val state = viewModel.uiState.value
        assertEquals("N3WC0D3X", state.inviteCode)
        assertEquals(Res.string.crew_invite_reissued, state.inviteSheetMessage?.message)
    }

    @Test
    fun `모임장이 아니면 재발급을 요청하지 않는다`() {
        repository.detail = Result.success(crewDetail(myRole = CrewRole.MEMBER))
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        assertEquals(0, repository.reissueCount)
        assertEquals("K7QX2M9P", viewModel.uiState.value.inviteCode)
    }

    @Test
    fun `재발급 응답 전에 시트를 닫으면 시트를 다시 열지 않는다`() {
        val gate = CompletableDeferred<Unit>()
        repository.reissueGate = gate
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()
        viewModel.reissueInviteCode()
        viewModel.dismissInviteSheet()
        gate.complete(Unit)

        assertEquals(1, repository.reissueCount)
        assertNull(viewModel.uiState.value.inviteCode)
        assertNull(viewModel.uiState.value.inviteSheetMessage)
    }

    @Test
    fun `종료된 모임이면 코드를 두고 시트 안에 안내한다`() {
        repository.reissued = Result.failure(CrewException.Ended())
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        val state = viewModel.uiState.value
        assertEquals("K7QX2M9P", state.inviteCode)
        assertEquals(Res.string.crew_invite_code_error_ended, state.inviteSheetMessage?.message)
    }

    @Test
    fun `재발급하다 참여자가 아니면 화면을 닫는다`() = runTest {
        repository.reissued = Result.failure(CrewException.NotFound())
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        assertEquals(CrewMemberSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `내보내기는 고른 멤버의 참여 id로 요청한다`() {
        val viewModel = loadedViewModel()
        viewModel.openKickDialog("M2")

        viewModel.kickMember()

        assertEquals(listOf("M2"), repository.kickedMemberIds)
    }

    @Test
    fun `이미 나간 멤버면 목록에서 빼고 안내한다`() = runTest {
        repository.kicked = Result.failure(CrewException.MemberNotFound())
        val viewModel = loadedViewModel()
        viewModel.openKickDialog("M2")

        viewModel.kickMember()

        assertEquals(
            CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_error_not_found),
            viewModel.sideEffect.first(),
        )
        assertTrue(viewModel.uiState.value.members.isEmpty())
    }

    @Test
    fun `내보내기에 실패하면 목록을 두고 이유에 맞게 안내한다`() = runTest {
        val cases = listOf(
            CrewException.Ended() to CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_error_ended),
            IllegalStateException() to CrewMemberSideEffect.ShowToast(Res.string.crew_member_kick_failed),
        )
        cases.forEach { (error, expected) ->
            repository.kicked = Result.failure(error)
            val viewModel = loadedViewModel()
            viewModel.openKickDialog("M2")

            viewModel.kickMember()

            assertEquals(expected, viewModel.sideEffect.first())
            assertEquals(listOf("M2"), viewModel.uiState.value.members.map { it.memberId })
            assertNull(viewModel.uiState.value.kickTarget)
        }
    }

    @Test
    fun `앞선 내보내기가 끝나기 전에도 다른 멤버를 내보낼 수 있고 같은 멤버는 한 번만 보낸다`() {
        val detail = crewDetail()
        repository.detail = Result.success(
            detail.copy(
                members =
                detail.members + CrewMember(memberId = "M3", nickname = "다정한 여우", role = CrewRole.MEMBER)
            ),
        )
        repository.manageGate = CompletableDeferred()
        val viewModel = loadedViewModel()

        viewModel.openKickDialog("M2")
        viewModel.kickMember()
        viewModel.openKickDialog("M2")
        viewModel.kickMember()
        viewModel.openKickDialog("M3")
        viewModel.kickMember()

        assertEquals(listOf("M2", "M3"), repository.kickedMemberIds)
        assertNull(viewModel.uiState.value.kickTarget)
    }

    @Test
    fun `내보내는 중에는 내보내기 중으로 두고 끝나면 해제한다`() {
        repository.manageGate = CompletableDeferred()
        val viewModel = loadedViewModel()
        viewModel.openKickDialog("M2")

        viewModel.kickMember()
        assertTrue(viewModel.uiState.value.isKicking)

        repository.manageGate?.complete(Unit)
        assertFalse(viewModel.uiState.value.isKicking)
    }
}
