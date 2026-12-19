package com.proov.proov.presentation.mypage.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 마이페이지 내 정보 카드의 수정 버튼으로 여는 프로필 수정 화면. */
@Serializable
data object MyPageProfileEdit : Route

fun Navigator.navigateToMyPageProfileEdit() = navigate(MyPageProfileEdit)
