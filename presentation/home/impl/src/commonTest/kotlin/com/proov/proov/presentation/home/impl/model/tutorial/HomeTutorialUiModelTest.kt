package com.proov.proov.presentation.home.impl.model.tutorial

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeTutorialUiModelTest {
    @Test
    fun `현재 단계가 없으면 튜토리얼은 비어 있다`() {
        assertTrue(HomeTutorialUiModel.listFrom(null).isEmpty())
    }

    @Test
    fun `첫 단계면 첫 단계만 진행 중이고 나머지는 잠긴다`() {
        val statuses = HomeTutorialUiModel.listFrom(HomeTutorialStep.CREATE_CREW).map { it.status }

        assertEquals(
            listOf(HomeTutorialStatus.CURRENT, HomeTutorialStatus.LOCKED, HomeTutorialStatus.LOCKED),
            statuses,
        )
    }

    @Test
    fun `중간 단계면 앞은 완료 뒤는 잠긴다`() {
        val statuses = HomeTutorialUiModel.listFrom(HomeTutorialStep.CREATE_PLEDGE).map { it.status }

        assertEquals(
            listOf(HomeTutorialStatus.DONE, HomeTutorialStatus.CURRENT, HomeTutorialStatus.LOCKED),
            statuses,
        )
    }

    @Test
    fun `마지막 단계면 앞의 모든 단계가 완료된다`() {
        val statuses = HomeTutorialUiModel.listFrom(HomeTutorialStep.FIRST_VERIFICATION).map { it.status }

        assertEquals(
            listOf(HomeTutorialStatus.DONE, HomeTutorialStatus.DONE, HomeTutorialStatus.CURRENT),
            statuses,
        )
    }

    @Test
    fun `단계는 선언 순서대로 모두 포함된다`() {
        val steps = HomeTutorialUiModel.listFrom(HomeTutorialStep.CREATE_PLEDGE).map { it.step }

        assertEquals(HomeTutorialStep.entries, steps)
    }
}
