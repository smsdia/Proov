package com.proov.proov.presentation.mypage.impl.setting

import com.proov.proov.presentation.mypage.impl.setting.model.MyPageAlarmSettingType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MyPageAlarmSettingViewModelTest {
    @Test
    fun `모든 알림을 켠 채로 연다`() {
        val state = MyPageAlarmSettingViewModel().uiState.value

        assertEquals(MyPageAlarmSettingType.entries.toSet(), state.checkedTypes)
    }

    @Test
    fun `끈 알림만 꺼지고 다시 켜면 켜진다`() {
        val viewModel = MyPageAlarmSettingViewModel()

        viewModel.changeChecked(MyPageAlarmSettingType.RECEIVED_CHEER, false)
        val checkedTypes = viewModel.uiState.value.checkedTypes
        assertFalse(MyPageAlarmSettingType.RECEIVED_CHEER in checkedTypes)
        assertTrue(MyPageAlarmSettingType.VERIFICATION_DEADLINE in checkedTypes)
        assertTrue(MyPageAlarmSettingType.CREW_NEWS in checkedTypes)

        viewModel.changeChecked(MyPageAlarmSettingType.RECEIVED_CHEER, true)
        assertTrue(MyPageAlarmSettingType.RECEIVED_CHEER in viewModel.uiState.value.checkedTypes)
    }
}
