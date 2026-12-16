package com.proov.proov.presentation.notification.impl.model

import org.jetbrains.compose.resources.DrawableResource
import proov.core.designsystem.generated.resources.ic_alarm
import proov.core.designsystem.generated.resources.ic_check_circle
import proov.core.designsystem.generated.resources.ic_clap
import proov.core.designsystem.generated.resources.ic_fire
import proov.core.designsystem.generated.resources.ic_wave
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 알림 종류. 종류마다 목록에 보이는 아이콘이 정해진다. */
// TODO: 서버 스펙이 나오면 종류별 의미(반응, 마감 임박 등)와 매핑을 확정
internal enum class NotificationType(val icon: DrawableResource) {
    FIRE(DesignRes.drawable.ic_fire),
    ALARM(DesignRes.drawable.ic_alarm),
    CHECK(DesignRes.drawable.ic_check_circle),
    WAVE(DesignRes.drawable.ic_wave),
    CLAP(DesignRes.drawable.ic_clap),
}
