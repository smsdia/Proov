package com.proov.proov.presentation.crew.impl.detail.model

import com.proov.proov.domain.promise.cheer.model.CheerType
import kotlin.test.Test
import kotlin.test.assertEquals

class CrewCheerTypeTest {
    @Test
    fun `서버 응원 종류와 화면 응원 종류는 하나씩 짝지어 오간다`() {
        assertEquals(CheerType.entries.toSet(), CrewCheerType.entries.map { it.cheerType }.toSet())
        CheerType.entries.forEach { type -> assertEquals(type, type.toCrewCheerType().cheerType) }
    }
}
