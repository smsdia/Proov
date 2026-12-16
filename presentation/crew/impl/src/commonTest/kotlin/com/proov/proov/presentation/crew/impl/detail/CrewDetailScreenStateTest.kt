package com.proov.proov.presentation.crew.impl.detail

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrewDetailScreenStateTest {
    @Test
    fun `더보기 메뉴를 열고 닫는다`() {
        val state = CrewDetailScreenState()

        state.openShareMenu()
        assertTrue(state.isShareMenuVisible)

        state.closeShareMenu()
        assertFalse(state.isShareMenuVisible)
    }

    @Test
    fun `초대 바텀시트를 열고 닫는다`() {
        val state = CrewDetailScreenState()

        state.openInviteSheet()
        assertTrue(state.isInviteSheetVisible)

        state.closeInviteSheet()
        assertFalse(state.isInviteSheetVisible)
    }

    @Test
    fun `모임 종료하기 다이얼로그를 열고 닫는다`() {
        val state = CrewDetailScreenState()

        state.openEndDialog()
        assertTrue(state.isEndDialogVisible)

        state.closeEndDialog()
        assertFalse(state.isEndDialogVisible)
    }

    @Test
    fun `모임 나가기 바텀시트는 닫으면 체크가 풀린다`() {
        val state = CrewDetailScreenState()

        state.openLeaveSheet()
        assertTrue(state.isLeaveSheetVisible)
        assertFalse(state.isLeaveChecked)

        state.toggleLeaveCheck()
        assertTrue(state.isLeaveChecked)

        state.closeLeaveSheet()
        assertFalse(state.isLeaveSheetVisible)
        assertFalse(state.isLeaveChecked)
    }

    @Test
    fun `모임 나가기 바텀시트를 다시 열면 이전 체크가 남지 않는다`() {
        val state = CrewDetailScreenState()

        state.openLeaveSheet()
        state.toggleLeaveCheck()
        state.openLeaveSheet()

        assertFalse(state.isLeaveChecked)
    }
}
