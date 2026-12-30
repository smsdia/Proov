package com.proov.proov.presentation.home.impl

import com.proov.proov.presentation.home.impl.model.promise.HomePromiseFilter
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseListType
import com.proov.proov.presentation.home.impl.model.promise.HomePromiseUiModel
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class HomeUiStateTest {
    private val promise = HomePromiseUiModel("P1", "책 읽기", "G1", "매일 한 걸음", isCompleted = false)

    @Test
    fun `온보딩을 정하기 전에는 공약이 있어도 로딩 상태이다`() {
        val state = HomeUiState(today = serverToday, allPromises = persistentListOf(promise))

        assertEquals(HomePromiseListType.LOADING, state.promiseListType)
    }

    @Test
    fun `공약을 불러오기 전에는 로딩 상태이다`() {
        val state = HomeUiState(today = serverToday, isOnboardingLoaded = true)

        assertEquals(HomePromiseListType.LOADING, state.promiseListType)
    }

    @Test
    fun `불러왔고 공약이 없으면 빈 상태이다`() {
        val state = HomeUiState(today = serverToday, allPromises = persistentListOf(), isOnboardingLoaded = true)

        assertEquals(HomePromiseListType.EMPTY, state.promiseListType)
    }

    @Test
    fun `공약은 있지만 고른 탭이 비었으면 탭이 빈 상태이다`() {
        val state = HomeUiState(
            today = serverToday,
            selectedPromiseFilter = HomePromiseFilter.COMPLETED,
            allPromises = persistentListOf(promise),
            isOnboardingLoaded = true,
        )

        assertEquals(HomePromiseListType.FILTER_EMPTY, state.promiseListType)
    }

    @Test
    fun `불러왔고 공약이 있으면 목록 상태이다`() {
        val state = HomeUiState(today = serverToday, allPromises = persistentListOf(promise), isOnboardingLoaded = true)

        assertEquals(HomePromiseListType.CONTENT, state.promiseListType)
    }
}
