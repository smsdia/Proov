package com.proov.proov.presentation.crew.impl.detail.model

import kotlin.test.Test
import kotlin.test.assertEquals

class CrewPromiseUiModelTest {
    @Test
    fun 내_공약은_인증하기_버튼을_보여_준다() {
        val promise = CrewPromiseUiModel(filter = CrewDetailPromiseFilter.MINE, isCheeredToday = true)

        assertEquals(CrewPromiseAction.VERIFY, promise.action)
    }

    @Test
    fun 응원하지_않은_친구_공약은_응원_버튼을_보여_준다() {
        val promise = CrewPromiseUiModel(filter = CrewDetailPromiseFilter.FRIEND)

        assertEquals(CrewPromiseAction.CHEER, promise.action)
    }

    @Test
    fun 오늘_응원한_친구_공약은_응원_완료_버튼을_보여_준다() {
        val promise = CrewPromiseUiModel(filter = CrewDetailPromiseFilter.FRIEND, isCheeredToday = true)

        assertEquals(CrewPromiseAction.CHEERED, promise.action)
    }
}
