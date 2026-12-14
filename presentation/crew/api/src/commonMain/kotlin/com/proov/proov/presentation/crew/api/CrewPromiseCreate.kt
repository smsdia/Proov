package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 공약 만들기 흐름. 모임 선택, 공약 상세 입력, 생성 완료 화면을 이 키 하나로 처리한다. */
@Serializable
data object CrewPromiseCreate : Route

fun Navigator.navigateToCrewPromiseCreate() = navigate(CrewPromiseCreate)
