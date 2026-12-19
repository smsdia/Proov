package com.proov.proov.presentation.mypage.impl.setting.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.core.designsystem.generated.resources.ic_alarm
import proov.core.designsystem.generated.resources.ic_clap
import proov.core.designsystem.generated.resources.ic_wave
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_cheer_description
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_cheer_title
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_crew_description
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_crew_title
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_deadline_description
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_deadline_title
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 알림 설정 카드의 알림 종류. 선언 순서가 화면 노출 순서이고, 종류마다 켜고 끌 수 있다. */
// TODO: 서버 스펙이 나오면 알림 설정 필드와 매핑
internal enum class MyPageAlarmSettingType(
    val icon: DrawableResource,
    val title: StringResource,
    val description: StringResource,
) {
    VERIFICATION_DEADLINE(
        icon = DesignRes.drawable.ic_alarm,
        title = Res.string.mypage_alarm_setting_deadline_title,
        description = Res.string.mypage_alarm_setting_deadline_description,
    ),
    RECEIVED_CHEER(
        icon = DesignRes.drawable.ic_clap,
        title = Res.string.mypage_alarm_setting_cheer_title,
        description = Res.string.mypage_alarm_setting_cheer_description,
    ),
    CREW_NEWS(
        icon = DesignRes.drawable.ic_wave,
        title = Res.string.mypage_alarm_setting_crew_title,
        description = Res.string.mypage_alarm_setting_crew_description,
    ),
}
