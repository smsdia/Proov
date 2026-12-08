package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 모임 생성 흐름. 생성 폼과 생성 완료 화면을 이 키 하나로 처리한다. */
@Serializable
data object CrewCreate : Route

fun Navigator.navigateToCrewCreate() = navigate(CrewCreate)
