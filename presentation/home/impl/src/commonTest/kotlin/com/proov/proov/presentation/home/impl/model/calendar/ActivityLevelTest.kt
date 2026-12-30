package com.proov.proov.presentation.home.impl.model.calendar

import kotlin.test.Test
import kotlin.test.assertEquals

class ActivityLevelTest {
    @Test
    fun `달성률은 0과 25퍼센트포인트씩 네 구간으로 나눈다`() {
        val levels = listOf(0, 1, 25, 26, 50, 51, 75, 76, 100).map { ActivityLevel.fromAchievementRate(it) }

        assertEquals(
            listOf(
                ActivityLevel.NONE,
                ActivityLevel.LEVEL_1,
                ActivityLevel.LEVEL_1,
                ActivityLevel.LEVEL_2,
                ActivityLevel.LEVEL_2,
                ActivityLevel.LEVEL_3,
                ActivityLevel.LEVEL_3,
                ActivityLevel.LEVEL_4,
                ActivityLevel.LEVEL_4,
            ),
            levels,
        )
    }

    @Test
    fun `오늘 이후는 달성률과 관계없이 FUTURE이다`() {
        assertEquals(ActivityLevel.FUTURE, ActivityLevel.fromAchievementRate(100, isFuture = true))
    }
}
