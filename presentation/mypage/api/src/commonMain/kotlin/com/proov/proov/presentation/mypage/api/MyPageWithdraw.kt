package com.proov.proov.presentation.mypage.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 마이페이지 메뉴 카드의 탈퇴하기 메뉴로 여는 탈퇴 화면. */
@Serializable
data object MyPageWithdraw : Route

fun Navigator.navigateToMyPageWithdraw() = navigate(MyPageWithdraw)
