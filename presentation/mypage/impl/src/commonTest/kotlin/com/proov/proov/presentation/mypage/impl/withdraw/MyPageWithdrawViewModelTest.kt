package com.proov.proov.presentation.mypage.impl.withdraw

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MyPageWithdrawViewModelTest {
    @Test
    fun `사유를 고르고 안내를 확인해야 탈퇴 버튼이 켜진다`() {
        val viewModel = MyPageWithdrawViewModel()
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.selectReason(MyPageWithdrawReason.NOT_USING)
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.toggleNoticeCheck()
        assertTrue(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.toggleNoticeCheck()
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)
    }

    @Test
    fun `기타는 15자 이상 적어야 탈퇴 버튼이 켜진다`() {
        val viewModel = MyPageWithdrawViewModel()
        viewModel.selectReason(MyPageWithdrawReason.OTHER)
        viewModel.toggleNoticeCheck()
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.uiState.value.otherReason.setTextAndPlaceCursorAtEnd("가".repeat(OtherReasonRule.min - 1))
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.uiState.value.otherReason.setTextAndPlaceCursorAtEnd("가".repeat(OtherReasonRule.min))
        assertTrue(viewModel.uiState.value.isWithdrawEnabled)

        viewModel.uiState.value.otherReason.setTextAndPlaceCursorAtEnd("가".repeat(OtherReasonRule.max + 1))
        assertFalse(viewModel.uiState.value.isWithdrawEnabled)
    }

    @Test
    fun `기타 사유는 비어 있으면 오류가 아니고 14자 이하는 짧음, 300자 초과는 김 오류다`() {
        val state = MyPageWithdrawUiState(selectedReason = MyPageWithdrawReason.OTHER)
        assertNull(state.otherReasonError)

        state.otherReason.setTextAndPlaceCursorAtEnd("짧아요")
        assertEquals(TextLengthError.TOO_SHORT, state.otherReasonError)

        state.otherReason.setTextAndPlaceCursorAtEnd(" ".repeat(OtherReasonRule.min))
        assertNull(state.otherReasonError)

        state.otherReason.setTextAndPlaceCursorAtEnd("가".repeat(OtherReasonRule.max + 1))
        assertEquals(TextLengthError.TOO_LONG, state.otherReasonError)
    }

    @Test
    fun `탈퇴하면 완료 이벤트를 보낸다`() = runTest {
        val viewModel = MyPageWithdrawViewModel()
        viewModel.selectReason(MyPageWithdrawReason.FREQUENT_ERROR)
        viewModel.toggleNoticeCheck()

        viewModel.withdraw()

        assertEquals(MyPageWithdrawSideEffect.Withdrawn, viewModel.sideEffect.first())
    }
}
