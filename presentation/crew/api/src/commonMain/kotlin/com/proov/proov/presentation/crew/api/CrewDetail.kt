package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 모임 상세 화면. [crewId]로 어떤 모임인지 구분한다. */
@Serializable
data class CrewDetail(val crewId: String) : Route

fun Navigator.navigateToCrewDetail(
    crewId: String,
) = navigate(CrewDetail(crewId))
