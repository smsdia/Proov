@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.mypage.impl.setting

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.mypage.impl.setting.model.MyPageAlarmSettingType
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf

/**
 * 알림 설정 화면이 그리는 값.
 *
 * @property checkedTypes 켜져 있는 알림 종류.
 */
@Immutable
internal data class MyPageAlarmSettingUiState(
    val checkedTypes: ImmutableSet<MyPageAlarmSettingType> = persistentSetOf(),
)
