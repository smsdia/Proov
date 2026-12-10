package com.proov.proov.presentation.crew.impl.detail.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.core.designsystem.generated.resources.ic_congratulation
import proov.core.designsystem.generated.resources.ic_fighting
import proov.core.designsystem.generated.resources.ic_good
import proov.core.designsystem.generated.resources.ic_like
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_almost
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_congratulation
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_fighting
import proov.presentation.crew.impl.generated.resources.crew_detail_cheer_great
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 응원 바텀시트에서 친구에게 보낼 수 있는 응원 종류. 선언 순서가 화면 노출 순서다. */
/** 순서대로 대단해, 축하해, 조금만 더, 파이팅 */
internal enum class CrewCheerType(val icon: DrawableResource, val label: StringResource) {
    GREAT(DesignRes.drawable.ic_good, Res.string.crew_detail_cheer_great),
    CONGRATULATION(DesignRes.drawable.ic_congratulation, Res.string.crew_detail_cheer_congratulation),
    ALMOST(DesignRes.drawable.ic_fighting, Res.string.crew_detail_cheer_almost),
    FIGHTING(DesignRes.drawable.ic_like, Res.string.crew_detail_cheer_fighting),
}
