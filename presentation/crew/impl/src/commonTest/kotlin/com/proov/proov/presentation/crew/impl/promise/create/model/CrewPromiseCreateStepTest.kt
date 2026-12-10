package com.proov.proov.presentation.crew.impl.promise.create.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CrewPromiseCreateStepTest {
    @Test
    fun `첫 단계는 절반, 마지막 단계는 끝까지 채운다`() {
        assertEquals(0.5f, CrewPromiseCreateStep.STEP1.progress)
        assertEquals(1f, CrewPromiseCreateStep.STEP2.progress)
    }

    @Test
    fun `첫 단계는 이전이 없고 마지막 단계는 다음이 없다`() {
        assertNull(CrewPromiseCreateStep.STEP1.previous)
        assertEquals(CrewPromiseCreateStep.STEP2, CrewPromiseCreateStep.STEP1.next)
        assertEquals(CrewPromiseCreateStep.STEP1, CrewPromiseCreateStep.STEP2.previous)
        assertNull(CrewPromiseCreateStep.STEP2.next)
    }
}
