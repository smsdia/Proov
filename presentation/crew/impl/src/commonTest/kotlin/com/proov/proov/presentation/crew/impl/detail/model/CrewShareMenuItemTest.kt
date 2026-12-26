package com.proov.proov.presentation.crew.impl.detail.model

import kotlin.test.Test
import kotlin.test.assertEquals

class CrewShareMenuItemTest {
    @Test
    fun `모임장은 멤버 관리와 종료를 보고 나가기는 볼 수 없다`() {
        val items = CrewShareMenuItem.visibleItems(isViewerLeader = true)

        assertEquals(listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.END_CREW), items.toList())
    }

    @Test
    fun `일반 멤버는 멤버 관리와 나가기를 보고 종료는 볼 수 없다`() {
        val items = CrewShareMenuItem.visibleItems(isViewerLeader = false)

        assertEquals(listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.LEAVE_CREW), items.toList())
    }
}
