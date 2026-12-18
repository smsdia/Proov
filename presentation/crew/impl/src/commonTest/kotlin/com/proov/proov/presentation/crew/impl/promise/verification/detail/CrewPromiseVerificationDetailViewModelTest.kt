package com.proov.proov.presentation.crew.impl.promise.verification.detail

import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val VERIFICATION_ID = "1"

class CrewPromiseVerificationDetailViewModelTest {
    @Test
    fun `응원 보내기를 누르면 고른 응원 없이 바텀시트를 연다`() {
        val viewModel = CrewPromiseVerificationDetailViewModel(verificationId = VERIFICATION_ID)

        viewModel.openCheerBottomSheet()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `고른 응원이 없으면 보내지 않는다`() {
        val viewModel = CrewPromiseVerificationDetailViewModel(verificationId = VERIFICATION_ID)
        viewModel.openCheerBottomSheet()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertFalse(state.detail.isCheerSent)
    }

    @Test
    fun `응원을 보내면 받은 응원에 더하고 보낸 상태로 바꾸고 바텀시트를 닫는다`() {
        val viewModel = CrewPromiseVerificationDetailViewModel(verificationId = VERIFICATION_ID)
        val before = viewModel.uiState.value.detail.cheers[CrewCheerType.ALMOST] ?: 0
        viewModel.openCheerBottomSheet()
        viewModel.selectCheer(CrewCheerType.ALMOST)

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertEquals(before + 1, state.detail.cheers[CrewCheerType.ALMOST])
        assertTrue(state.detail.isCheerSent)
        assertFalse(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `이미 응원을 보냈으면 바텀시트를 다시 열지 않는다`() {
        val viewModel = CrewPromiseVerificationDetailViewModel(verificationId = VERIFICATION_ID)
        viewModel.openCheerBottomSheet()
        viewModel.selectCheer(CrewCheerType.GREAT)
        viewModel.sendCheer()

        viewModel.openCheerBottomSheet()

        assertFalse(viewModel.uiState.value.isCheerBottomSheetVisible)
    }

    @Test
    fun `바텀시트를 닫으면 고른 응원도 지운다`() {
        val viewModel = CrewPromiseVerificationDetailViewModel(verificationId = VERIFICATION_ID)
        viewModel.openCheerBottomSheet()
        viewModel.selectCheer(CrewCheerType.GREAT)

        viewModel.dismissCheerBottomSheet()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }
}
