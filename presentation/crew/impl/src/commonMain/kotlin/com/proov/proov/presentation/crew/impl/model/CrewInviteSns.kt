package com.proov.proov.presentation.crew.impl.model

import com.proov.proov.core.designsystem.platform.ShareApp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.core.designsystem.generated.resources.ic_email
import proov.core.designsystem.generated.resources.ic_instagram
import proov.core.designsystem.generated.resources.ic_kakao
import proov.core.designsystem.generated.resources.ic_more
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_invite_sns_instagram
import proov.presentation.crew.impl.generated.resources.crew_invite_sns_kakao
import proov.presentation.crew.impl.generated.resources.crew_invite_sns_message
import proov.presentation.crew.impl.generated.resources.crew_invite_sns_more
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 초대 코드 바텀시트의 공유 대상. 선언 순서가 화면 노출 순서이며, [app]이 `null`이면 시스템 공유 시트를 연다. */
internal enum class CrewInviteSns(val icon: DrawableResource, val label: StringResource, val app: ShareApp?) {
    KAKAO(DesignRes.drawable.ic_kakao, Res.string.crew_invite_sns_kakao, ShareApp.KAKAO_TALK),
    MESSAGE(DesignRes.drawable.ic_email, Res.string.crew_invite_sns_message, ShareApp.MESSAGE),
    INSTAGRAM(DesignRes.drawable.ic_instagram, Res.string.crew_invite_sns_instagram, ShareApp.INSTAGRAM),
    MORE(DesignRes.drawable.ic_more, Res.string.crew_invite_sns_more, null),
}
