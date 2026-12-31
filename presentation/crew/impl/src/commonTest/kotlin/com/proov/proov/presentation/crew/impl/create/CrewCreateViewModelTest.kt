package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.create.model.CrewInviteStatus
import com.proov.proov.presentation.crew.impl.invitation
import kotlinx.coroutines.CompletableDeferred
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
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewCreateViewModelTest {
    private val repository = FakeCrewRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = CrewCreateViewModel(repository)

    private fun CrewCreateViewModel.openPreview(
        code: String = "ABCD1234",
    ) {
        showInviteCodeDialog()
        uiState.value.inviteCode.setTextAndPlaceCursorAtEnd(code)
        openInvitePreview()
    }

    @Test
    fun `초대 코드 다이얼로그를 닫으면 입력값이 지워진다`() {
        val viewModel = viewModel()

        viewModel.showInviteCodeDialog()
        viewModel.uiState.value.inviteCode.edit { append("ABCD1234") }
        assertEquals(true, viewModel.uiState.value.isInviteCodeDialogVisible)

        viewModel.dismissInviteCodeDialog()
        assertEquals(false, viewModel.uiState.value.isInviteCodeDialogVisible)
        assertEquals("", viewModel.uiState.value.inviteCode.text.toString())
    }

    @Test
    fun `멤버 수는 1명에서 10명 사이로 제한된다`() {
        val viewModel = viewModel()

        viewModel.changeMemberCount(-1)
        assertEquals(1, viewModel.uiState.value.crewMemberCount)

        viewModel.changeMemberCount(5)
        assertEquals(6, viewModel.uiState.value.crewMemberCount)

        viewModel.changeMemberCount(100)
        assertEquals(10, viewModel.uiState.value.crewMemberCount)
    }

    @Test
    fun `정규화한 이름과 정원으로 만들고 응답의 이름과 코드로 완료 화면을 채운다`() {
        val viewModel = viewModel()
        viewModel.changeCrewImage("content://media/1")
        viewModel.changeMemberCount(3)
        viewModel.uiState.value.crewName.edit { append("  매일   한 걸음 ") }

        viewModel.createCrew()

        assertEquals("매일 한 걸음" to 4, repository.createdWith)
        val created = assertNotNull(viewModel.uiState.value.createdCrew)
        assertEquals("G1", created.crewId)
        assertEquals("매일 한 걸음", created.name)
        assertEquals("K7QX2M9P", created.inviteCode)
        assertEquals("content://media/1", created.imageUri)
    }

    @Test
    fun `이름이 비어 있으면 모임을 만들지 않는다`() {
        val viewModel = viewModel()

        viewModel.createCrew()

        assertNull(repository.createdWith)
        assertNull(viewModel.uiState.value.createdCrew)
    }

    @Test
    fun `생성에 실패하면 폼에 머물고 안내한다`() = runTest {
        repository.created = Result.failure(ProovException.NetworkUnavailable())
        val viewModel = viewModel()
        viewModel.uiState.value.crewName.edit { append("독서 모임") }

        viewModel.createCrew()

        assertEquals(CrewCreateSideEffect.ShowToast(Res.string.crew_error_network), viewModel.sideEffect.first())
        assertNull(viewModel.uiState.value.createdCrew)
        assertFalse(viewModel.uiState.value.isCreatingCrew)
    }

    @Test
    fun `조회에 성공하면 다이얼로그를 닫고 응답으로 미리보기를 연다`() {
        val viewModel = viewModel()

        viewModel.openPreview("abcd1234")

        assertEquals("ABCD1234", repository.invitationCode)
        val preview = assertNotNull(viewModel.uiState.value.invitePreview)
        assertEquals("ABCD1234", preview.inviteCode)
        assertEquals("G1", preview.crewId)
        assertEquals(CrewInviteStatus.Joinable, preview.status)
        assertFalse(viewModel.uiState.value.isInviteCodeDialogVisible)
    }

    @Test
    fun `이미 참여 중이면 만석이어도 이미 참여 중 상태로 보여 준다`() {
        repository.invitation = Result.success(invitation(isAlreadyJoined = true, isFull = true))
        val viewModel = viewModel()

        viewModel.openPreview()

        assertEquals(CrewInviteStatus.AlreadyJoined, viewModel.uiState.value.invitePreview?.status)
    }

    @Test
    fun `일치하는 모임이 없으면 다이얼로그에 머물고 같은 코드인 동안 오류를 보여 준다`() {
        repository.invitation = Result.failure(CrewException.InviteCodeNotFound())
        val viewModel = viewModel()

        viewModel.openPreview()

        val state = viewModel.uiState.value
        assertTrue(state.isInviteCodeDialogVisible)
        assertNull(state.invitePreview)
        assertTrue(state.isInviteCodeError)
        assertFalse(state.isInviteCodeConfirmEnabled)

        state.inviteCode.setTextAndPlaceCursorAtEnd("ABCD1235")
        assertFalse(viewModel.uiState.value.isInviteCodeError)
    }

    @Test
    fun `이름을 입력하기 전에는 오류를 보이지 않지만 만들기는 막는다`() {
        val state = CrewCreateUiState()

        assertNull(state.crewNameError)
        assertFalse(state.isCreateEnabled)
    }

    @Test
    fun `공백만 입력하면 너무 짧다는 오류를 보이고 만들기를 막는다`() {
        val state = CrewCreateUiState(crewName = TextFieldState("   "))

        assertEquals(TextLengthError.TOO_SHORT, state.crewNameError)
        assertFalse(state.isCreateEnabled)
    }

    @Test
    fun `초대 코드 형식에 따라 오류와 완료 버튼 상태가 결정된다`() {
        fun state(
            code: String,
        ) = CrewCreateUiState(inviteCode = TextFieldState(code))

        assertEquals(false, state("").isInviteCodeError)
        assertEquals(true, state("ABC").isInviteCodeError)
        assertEquals(true, state("abcd1234").isInviteCodeValid)
        assertEquals(
            false,
            CrewCreateUiState(
                inviteCode = TextFieldState("ABCD1234"),
                isCheckingInviteCode = true
            ).isInviteCodeConfirmEnabled
        )
    }

    @Test
    fun `조회 중에 다이얼로그를 닫으면 응답이 와도 미리보기를 열지 않는다`() {
        val gate = CompletableDeferred<Unit>()
        repository.invitationGate = gate
        val viewModel = viewModel()
        viewModel.openPreview()

        viewModel.dismissInviteCodeDialog()
        gate.complete(Unit)

        val state = viewModel.uiState.value
        assertNull(state.invitePreview)
        assertFalse(state.isCheckingInviteCode)
    }

    @Test
    fun `조회 중에 코드를 고치면 이전 코드의 결과를 버리고 고친 입력을 남긴다`() {
        val gate = CompletableDeferred<Unit>()
        repository.invitationGate = gate
        val viewModel = viewModel()
        viewModel.openPreview("ABCD1234")

        viewModel.uiState.value.inviteCode.setTextAndPlaceCursorAtEnd("ABCD1235")
        gate.complete(Unit)

        val state = viewModel.uiState.value
        assertNull(state.invitePreview)
        assertEquals("ABCD1235", state.inviteCode.text.toString())
        assertFalse(state.isCheckingInviteCode)
    }

    @Test
    fun `입장에 성공하면 응답의 모임 상세로 이동한다`() = runTest {
        val viewModel = viewModel()
        viewModel.openPreview()

        viewModel.joinInvitedCrew()

        assertEquals("G1" to "ABCD1234", repository.joinedWith)
        assertEquals(CrewCreateSideEffect.NavigateToCrewDetail("G1"), viewModel.sideEffect.first())
        assertFalse(viewModel.uiState.value.isJoiningCrew)
    }

    @Test
    fun `입장이 거절되면 미리보기에 머물러 사유에 맞는 상태로 바꾼다`() {
        val cases = mapOf(
            CrewException.CapacityReached() to CrewInviteStatus.Full,
            CrewException.InviteCodeChanged() to CrewInviteStatus.CodeChanged,
            CrewException.Ended() to CrewInviteStatus.Deleted,
            CrewException.NotFound() to CrewInviteStatus.Deleted,
        )
        cases.forEach { (error, status) ->
            repository.joined = Result.failure(error)
            val viewModel = viewModel()
            viewModel.openPreview()

            viewModel.joinInvitedCrew()

            val preview = assertNotNull(viewModel.uiState.value.invitePreview)
            assertEquals(status, preview.status)
            assertFalse(preview.status.isEnterEnabled)
        }
    }

    @Test
    fun `미리보기에서 코드를 다시 입력하면 지금 코드를 미리 채운다`() {
        val viewModel = viewModel()
        viewModel.openPreview()

        viewModel.showInviteCodeDialog()

        assertEquals("ABCD1234", viewModel.uiState.value.inviteCode.text.toString())
        assertTrue(viewModel.uiState.value.isInviteCodeDialogVisible)
    }
}
