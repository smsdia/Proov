package com.proov.proov.presentation.crew.impl.detail.model

import com.proov.proov.domain.promise.cheer.model.CheerType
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

/**
 * 응원 바텀시트에서 친구에게 보낼 수 있는 응원 종류. 선언 순서가 화면 노출 순서다(대단해, 축하해, 조금만 더, 파이팅).
 * [cheerType]은 서버와 주고받는 같은 응원이며, 두 방향 변환은 이 대응 하나만 쓴다.
 */
internal enum class CrewCheerType(val icon: DrawableResource, val label: StringResource, val cheerType: CheerType) {
    GREAT(DesignRes.drawable.ic_good, Res.string.crew_detail_cheer_great, CheerType.GREAT_JOB),
    CONGRATULATION(
        DesignRes.drawable.ic_congratulation,
        Res.string.crew_detail_cheer_congratulation,
        CheerType.CONGRATULATIONS,
    ),
    ALMOST(DesignRes.drawable.ic_fighting, Res.string.crew_detail_cheer_almost, CheerType.KEEP_GOING),
    FIGHTING(DesignRes.drawable.ic_like, Res.string.crew_detail_cheer_fighting, CheerType.CHEER_UP),
}
