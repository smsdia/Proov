package com.proov.proov.presentation.crew.impl.promise.detail.reminder

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalTime

/**
 * 공약 인증 알림 시간을 화면 사이에서 공유하는 저장소. 상세, 수정, 알림 설정 화면이 같은 값을 읽고 저장 시점에 [save]로 갱신한다.
 */
// TODO: 서버 연동 시 공약 id별 서버 값을 읽고 쓰는 Repository로 교체
@Inject
@SingleIn(AppScope::class)
class CrewPromiseReminderStore {
    private val reminderTimeFlow = MutableStateFlow<LocalTime?>(LocalTime(hour = 8, minute = 0))

    /** 알림 시간. 알림을 껐으면 `null`이다. */
    internal val reminderTime: StateFlow<LocalTime?> = reminderTimeFlow.asStateFlow()

    /** 알림 시간을 [time]으로 저장한다. 알림을 끄려면 `null`을 넘긴다. */
    internal fun save(
        time: LocalTime?,
    ) {
        reminderTimeFlow.value = time
    }
}
