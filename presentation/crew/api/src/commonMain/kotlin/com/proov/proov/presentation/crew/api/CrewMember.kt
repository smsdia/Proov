package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 모임 상세 안에서 여는 멤버 관리 화면. [crewId]로 어떤 모임인지 구분한다. */
@Serializable
data class CrewMember(val crewId: String) : Route

fun Navigator.navigateToCrewMember(
    crewId: String,
) = navigate(CrewMember(crewId))
