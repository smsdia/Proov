package com.proov.proov.presentation.crew.impl.promise.detail

import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseDetailViewModelTest {
    @BeforeTest
    fun setUp() {
        // init에서 viewModelScope로 알림 시간을 구독하므로 Main 디스패처를 테스트용으로 바꾼다
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `내 공약이면 공약 이름과 달성률을 보여 주고 더보기를 켠다`() {
        val state = createViewModel(promiseId = "1").uiState.value

        assertEquals("매일 30분 독서", state.promiseName)
        assertEquals(60, state.achievementRate)
        assertTrue(state.isMine)
    }

    @Test
    fun `친구 공약이면 더보기를 켜지 않는다`() {
        val state = createViewModel(promiseId = "3").uiState.value

        assertFalse(state.isMine)
    }

    @Test
    fun `응원 탭의 개수는 응원 종류별 횟수의 합이다`() {
        val state = createViewModel(promiseId = "1").uiState.value

        assertEquals(state.cheers.values.sum(), state.cheerTotalCount)
    }

    @Test
    fun `저장소의 알림 시간이 바뀌면 상세 정보에 반영한다`() {
        val reminderStore = CrewPromiseReminderStore()
        val viewModel = createViewModel(promiseId = "1", reminderStore = reminderStore)

        reminderStore.save(null)

        assertEquals(null, viewModel.uiState.value.info.reminderTime)
    }

    private fun createViewModel(
        promiseId: String,
        reminderStore: CrewPromiseReminderStore = CrewPromiseReminderStore(),
    ) = CrewPromiseDetailViewModel(promiseId = promiseId, reminderStore = reminderStore)
}
