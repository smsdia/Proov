package com.proov.proov.presentation.notification.impl.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@Immutable
internal data class NotificationUiModel(
    val id: String,
    val type: NotificationType,
    val message: String,
    val createdAt: Instant,
    val isRead: Boolean = false,
) {
    companion object {
        private const val FAKE_MESSAGE = "달리는 판다님이 내 인증에 반응했어요"

        // TODO: 서버 연동 시 알림 목록을 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 알림 목록. [now] 기준으로 12분 전부터 6일 전까지 읽음과 안 읽음이 섞여 있다. */
        fun fakes(
            now: Instant,
        ): ImmutableList<NotificationUiModel> = persistentListOf(
            NotificationUiModel("0", NotificationType.FIRE, FAKE_MESSAGE, now - 12.minutes),
            NotificationUiModel("1", NotificationType.ALARM, FAKE_MESSAGE, now - 40.minutes),
            NotificationUiModel("2", NotificationType.CHECK, FAKE_MESSAGE, now - 3.hours, isRead = true),
            NotificationUiModel("3", NotificationType.WAVE, FAKE_MESSAGE, now - 5.hours),
            NotificationUiModel("4", NotificationType.CLAP, FAKE_MESSAGE, now - 1.days, isRead = true),
            NotificationUiModel("5", NotificationType.CLAP, FAKE_MESSAGE, now - 2.days),
            NotificationUiModel("6", NotificationType.ALARM, FAKE_MESSAGE, now - 6.days),
        )
    }
}
