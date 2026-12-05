package com.proov.proov.presentation.notification.impl.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class RelativeTimeTest {
    private val now = Instant.fromEpochSeconds(1_800_000_000)

    private fun ago(
        duration: Duration,
    ) = RelativeTime.between(now - duration, now)

    @Test
    fun `1분 미만은 방금 전이다`() {
        assertEquals(RelativeTime.JustNow, ago(59.seconds))
    }

    @Test
    fun `미래 시각은 방금 전이다`() {
        assertEquals(RelativeTime.JustNow, RelativeTime.between(now + 5.minutes, now))
    }

    @Test
    fun `1시간 미만은 분 단위로 내림한다`() {
        assertEquals(RelativeTime.Minutes(1), ago(1.minutes))
        assertEquals(RelativeTime.Minutes(59), ago(59.minutes + 59.seconds))
    }

    @Test
    fun `하루 미만은 시간 단위로 내림한다`() {
        assertEquals(RelativeTime.Hours(1), ago(1.hours))
        assertEquals(RelativeTime.Hours(23), ago(23.hours + 59.minutes))
    }

    @Test
    fun `하루 이상은 일 단위로 내림한다`() {
        assertEquals(RelativeTime.Days(1), ago(1.days))
        assertEquals(RelativeTime.Days(29), ago(29.days + 23.hours))
    }
}
