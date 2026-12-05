package com.proov.proov.presentation.notification.impl.model

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** 알림 시각을 지금 기준으로 표시하는 단위. 문구는 UI에서 리소스로 만든다. */
internal sealed interface RelativeTime {
    data object JustNow : RelativeTime

    data class Minutes(val value: Int) : RelativeTime

    data class Hours(val value: Int) : RelativeTime

    data class Days(val value: Int) : RelativeTime

    companion object {
        /** 1분 미만은 방금 전, 1시간 미만은 분, 하루 미만은 시간, 그 이상은 일 단위이다. 미래 시각은 방금 전으로 본다. */
        fun between(
            createdAt: Instant,
            now: Instant,
        ): RelativeTime {
            val elapsed = now - createdAt
            return when {
                elapsed < 1.minutes -> JustNow
                elapsed < 1.hours -> Minutes(elapsed.inWholeMinutes.toInt())
                elapsed < 1.days -> Hours(elapsed.inWholeHours.toInt())
                else -> Days(elapsed.inWholeDays.toInt())
            }
        }
    }
}
