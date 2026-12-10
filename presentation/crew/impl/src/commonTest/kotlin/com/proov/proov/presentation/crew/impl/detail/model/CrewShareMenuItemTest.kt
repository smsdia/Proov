package com.proov.proov.presentation.crew.impl.detail.model

import kotlin.test.Test
import kotlin.test.assertEquals

class CrewShareMenuItemTest {
    @Test
    fun `모임장은 멤버 관리와 종료, 나가기를 본다`() {
        val items = CrewShareMenuItem.visibleItems(isViewerLeader = true, memberCount = 3)

        assertEquals(
            listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.END_CREW, CrewShareMenuItem.LEAVE_CREW),
            items.toList(),
        )
    }

    @Test
    fun `일반 멤버는 종료를 볼 수 없다`() {
        val items = CrewShareMenuItem.visibleItems(isViewerLeader = false, memberCount = 3)

        assertEquals(listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.LEAVE_CREW), items.toList())
    }

    @Test
    fun `모임장 혼자뿐인 모임에서는 나가기를 숨기고 종료만 보여 준다`() {
        val items = CrewShareMenuItem.visibleItems(isViewerLeader = true, memberCount = 1)

        assertEquals(listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.END_CREW), items.toList())
    }
}
