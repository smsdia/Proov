package com.proov.proov.presentation.mypage.impl.setting

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.mypage.impl.setting.model.MyPageAlarmSettingType
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 알림 설정 화면에서 알림 종류별 켜짐 여부를 관리하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageAlarmSettingViewModel : ViewModel() {
    // TODO: 서버 연동 시 내 알림 설정을 조회해 초기값을 만든다
    private val uiStateFlow = MutableStateFlow(
        MyPageAlarmSettingUiState(checkedTypes = MyPageAlarmSettingType.entries.toPersistentSet()),
    )
    internal val uiState: StateFlow<MyPageAlarmSettingUiState> = uiStateFlow.asStateFlow()

    /** [type] 알림을 [checked]에 맞춰 켜거나 끈다. */
    internal fun changeChecked(
        type: MyPageAlarmSettingType,
        checked: Boolean,
    ) {
        // TODO: 서버 연동 시 알림 설정 변경 API를 호출하고 실패하면 되돌린다
        uiStateFlow.update { state ->
            val checkedTypes = state.checkedTypes.toPersistentSet()
            state.copy(checkedTypes = if (checked) checkedTypes.adding(type) else checkedTypes.removing(type))
        }
    }
}
