package com.proov.proov.presentation.auth.signup.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

@Serializable
data object Signup : Route

/** 신규 계정의 프로필 설정(회원가입) 화면. 로그인 자격 정보는 `data:auth`가 보관하므로 인자가 없다. */
fun Navigator.navigateToSignup() = navigate(Signup)
