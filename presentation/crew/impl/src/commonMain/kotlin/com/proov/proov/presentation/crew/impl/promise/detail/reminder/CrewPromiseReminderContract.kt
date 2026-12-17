@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.crew.impl.promise.detail.reminder

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalTime

/**
 * 인증 알림 설정 화면이 그리는 값.
 *
 * @property reminderTime 고른 알림 시간. 알림을 꺼도 다시 켤 때 쓰도록 값을 유지한다.
 */
@Immutable
internal data class CrewPromiseReminderUiState(val isReminderEnabled: Boolean, val reminderTime: LocalTime)
