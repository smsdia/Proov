package com.proov.proov.presentation.notification.impl

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationViewModelTest {
    @Test
    fun `초기 상태에는 안 읽은 알림이 있다`() {
        val notifications = NotificationViewModel().uiState.value.notifications

        assertTrue(notifications.isNotEmpty())
        assertTrue(notifications.any { !it.isRead })
    }

    @Test
    fun `알림을 누르면 그 알림만 읽음이 된다`() {
        val viewModel = NotificationViewModel()
        val before = viewModel.uiState.value.notifications
        val target = before.first { !it.isRead }

        viewModel.readNotification(target.id)

        val after = viewModel.uiState.value.notifications
        assertTrue(after.first { it.id == target.id }.isRead)
        assertEquals(
            before.filter { it.id != target.id }.map { it.isRead },
            after.filter { it.id != target.id }.map { it.isRead },
        )
    }

    @Test
    fun `모두 읽음을 누르면 모든 알림이 읽음이 된다`() {
        val viewModel = NotificationViewModel()

        viewModel.readAll()

        assertFalse(viewModel.uiState.value.notifications.any { !it.isRead })
    }
}
