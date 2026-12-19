package com.proov.proov.presentation.mypage.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 마이페이지 메뉴 카드의 알림 설정 메뉴로 여는 알림 설정 화면. */
@Serializable
data object MyPageAlarmSetting : Route

fun Navigator.navigateToMyPageAlarmSetting() = navigate(MyPageAlarmSetting)
