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
    fun `모임 종료하기 다이얼로그를 열고 닫는다`() {
        val state = CrewDetailScreenState()

        state.openEndDialog()
        assertTrue(state.isEndDialogVisible)

        state.closeEndDialog()
        assertFalse(state.isEndDialogVisible)
    }

    @Test
    fun `나가기 확인 체크를 토글하고 다시 열 때 해제한다`() {
        val state = CrewDetailScreenState()

        state.toggleLeaveCheck()
        assertTrue(state.isLeaveChecked)

        state.resetLeaveCheck()
        assertFalse(state.isLeaveChecked)
    }
}
