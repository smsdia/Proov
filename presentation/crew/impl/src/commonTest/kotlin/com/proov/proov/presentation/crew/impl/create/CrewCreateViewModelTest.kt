package com.proov.proov.presentation.crew.impl.create

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CrewCreateViewModelTest {
    @Test
    fun `초대 코드 다이얼로그를 닫으면 입력값이 지워진다`() {
        val viewModel = CrewCreateViewModel()

        viewModel.showInviteCodeDialog()
        viewModel.uiState.value.inviteCode.edit { append("ABCD1234") }
        assertEquals(true, viewModel.uiState.value.isInviteCodeDialogVisible)

        viewModel.dismissInviteCodeDialog()
        assertEquals(false, viewModel.uiState.value.isInviteCodeDialogVisible)
        assertEquals("", viewModel.uiState.value.inviteCode.text.toString())
    }

    @Test
    fun `멤버 수는 1명에서 10명 사이로 제한된다`() {
        val viewModel = CrewCreateViewModel()

        viewModel.changeMemberCount(-1)
        assertEquals(1, viewModel.uiState.value.crewMemberCount)

        viewModel.changeMemberCount(5)
        assertEquals(6, viewModel.uiState.value.crewMemberCount)

        viewModel.changeMemberCount(100)
        assertEquals(10, viewModel.uiState.value.crewMemberCount)
    }

    @Test
    fun `선택한 이미지가 생성 완료 정보까지 이어진다`() {
        val viewModel = CrewCreateViewModel()

        viewModel.changeCrewImage("content://media/1")
        viewModel.uiState.value.crewName.setTextAndPlaceCursorAtEnd("독서 모임")
        viewModel.createCrew()

        assertEquals("content://media/1", viewModel.uiState.value.createdCrew?.imageUri)
    }

    @Test
    fun `이름이 비어 있으면 모임이 생성되지 않는다`() {
        val viewModel = CrewCreateViewModel()

        viewModel.createCrew()

        assertNull(viewModel.uiState.value.createdCrew)
    }

    @Test
    fun `이름이 규칙에 맞으면 정규화된 이름으로 생성 완료 상태가 된다`() {
        val viewModel = CrewCreateViewModel()
        viewModel.uiState.value.crewName.edit { append("  루   부 ") }

        viewModel.createCrew()

        assertEquals("루 부", assertNotNull(viewModel.uiState.value.createdCrew).name)
    }

    @Test
    fun `유효한 초대 코드를 확인하면 다이얼로그가 닫히고 미리보기가 열린다`() {
        val viewModel = CrewCreateViewModel()
        viewModel.showInviteCodeDialog()

        viewModel.uiState.value.inviteCode.edit { append("abc") }
        viewModel.openInvitePreview()
        assertNull(viewModel.uiState.value.invitePreview)

        viewModel.uiState.value.inviteCode.edit { append("d1234") }
        viewModel.openInvitePreview()

        assertEquals("ABCD1234", assertNotNull(viewModel.uiState.value.invitePreview).inviteCode)
        assertEquals(false, viewModel.uiState.value.isInviteCodeDialogVisible)

        viewModel.closeInvitePreview()
        assertNull(viewModel.uiState.value.invitePreview)
    }

    @Test
    fun `초대 코드 형식에 따라 오류와 완료 버튼 상태가 결정된다`() {
        fun state(
            code: String,
        ) = CrewCreateUiState(inviteCode = TextFieldState(code))

        assertEquals(false, state("").isInviteCodeError)
        assertEquals(true, state("ABC").isInviteCodeError)
        assertEquals(true, state("abcd1234").isInviteCodeValid)
    }

    @Test
    fun `입장하기를 누르면 로딩 상태가 되고 뒤로 가면 해제된다`() {
        val viewModel = CrewCreateViewModel()

        viewModel.joinInvitedCrew()
        assertTrue(viewModel.uiState.value.isJoiningCrew)

        viewModel.cancelJoinCrew()
        assertFalse(viewModel.uiState.value.isJoiningCrew)
    }
}
