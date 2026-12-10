package com.proov.proov.presentation.crew.impl.detail.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_end
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_leave
import proov.presentation.crew.impl.generated.resources.crew_detail_share_menu_member

/** 모임 상세 공유 아이콘을 눌렀을 때 뜨는 메뉴의 항목. [MEMBER_MANAGE]의 [label]은 인원수를 인자로 받는다. */
internal enum class CrewShareMenuItem(val label: StringResource) {
    MEMBER_MANAGE(Res.string.crew_detail_share_menu_member),
    END_CREW(Res.string.crew_detail_share_menu_end),
    LEAVE_CREW(Res.string.crew_detail_share_menu_leave),
}
