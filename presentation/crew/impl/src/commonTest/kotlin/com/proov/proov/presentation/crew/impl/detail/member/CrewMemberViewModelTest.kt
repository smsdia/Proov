package com.proov.proov.presentation.crew.impl.detail.member

import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.crewDetail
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
}
