package com.proov.proov.presentation.crew.impl.promise.input.model

import kotlin.test.Test
import kotlin.test.assertEquals

class CrewPromiseFrequencyTest {
    @Test
    fun 주_7일은_매일_인증이다() {
        assertEquals(CrewPromiseFrequency.DAILY, CrewPromiseFrequency.from(weeklyDays = 7, dailyCount = 1))
        assertEquals(CrewPromiseFrequency.DAILY, CrewPromiseFrequency.from(weeklyDays = 7, dailyCount = 3))
    }

    @Test
    fun 주_n일에_하루_한_번이면_주간_인증이다() {
        assertEquals(CrewPromiseFrequency.WEEKLY, CrewPromiseFrequency.from(weeklyDays = 3, dailyCount = 1))
    }

    @Test
    fun 주_n일에_하루_여러_번이면_주간_하루_인증이다() {
        assertEquals(CrewPromiseFrequency.WEEKLY_DAILY, CrewPromiseFrequency.from(weeklyDays = 3, dailyCount = 2))
    }
}
