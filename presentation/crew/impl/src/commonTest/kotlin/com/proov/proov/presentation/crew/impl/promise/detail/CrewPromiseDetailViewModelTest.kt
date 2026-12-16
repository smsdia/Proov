package com.proov.proov.presentation.crew.impl.promise.detail

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrewPromiseDetailViewModelTest {
    @Test
    fun `내 공약이면 공약 이름과 달성률을 보여 주고 더보기를 켠다`() {
        val state = CrewPromiseDetailViewModel(promiseId = "1").uiState.value

        assertEquals("매일 30분 독서", state.promiseName)
        assertEquals(60, state.achievementRate)
        assertTrue(state.isMine)
    }

    @Test
    fun `친구 공약이면 더보기를 켜지 않는다`() {
        val state = CrewPromiseDetailViewModel(promiseId = "3").uiState.value

        assertFalse(state.isMine)
    }

    @Test
    fun `응원 탭의 개수는 응원 종류별 횟수의 합이다`() {
        val state = CrewPromiseDetailViewModel(promiseId = "1").uiState.value

        assertEquals(state.cheers.values.sum(), state.cheerTotalCount)
    }
}
