package com.proov.proov.presentation.crew.impl.detail.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_end
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_leave
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_member

/** 모임 상세 더보기 아이콘을 눌렀을 때 뜨는 메뉴의 항목. [MEMBER_MANAGE]의 [label]은 인원수를 인자로 받는다. */
internal enum class CrewShareMenuItem(val label: StringResource) {
    MEMBER_MANAGE(Res.string.crew_detail_share_menu_member),
    END_CREW(Res.string.crew_detail_share_menu_end),
    LEAVE_CREW(Res.string.crew_detail_share_menu_leave),
    ;

    companion object {
        /**
         * 보는 사람의 역할에 따라 메뉴에 보여 줄 항목을 선언 순서대로 돌려준다. 멤버 관리는 모두에게, 모임 종료하기는 모임장에게만 보이고,
         * 모임 나가기는 모두에게 보이되 모임장 혼자뿐인 모임([memberCount]가 1)에서는 종료와 같은 결과라 숨긴다.
         * 모임장도 나갈 수 있다는 점은 기획 명세(6.2.3: 일반 멤버에게만 노출)와 다르게 정한 것이다.
         */
        fun visibleItems(
            isViewerLeader: Boolean,
            memberCount: Int,
        ): ImmutableList<CrewShareMenuItem> = entries.filter { item ->
            when (item) {
                MEMBER_MANAGE -> true
                END_CREW -> isViewerLeader
                LEAVE_CREW -> !(isViewerLeader && memberCount <= 1)
            }
        }.toImmutableList()
    }
}
