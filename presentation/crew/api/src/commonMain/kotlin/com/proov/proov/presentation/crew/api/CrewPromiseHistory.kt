package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 공약 상세에서 여는 나의 인증 기록 화면. 내 모든 공약의 인증을 공약별로 묶어 보여 준다. */
@Serializable
data object CrewPromiseHistory : Route

fun Navigator.navigateToCrewPromiseHistory() = navigate(CrewPromiseHistory)
