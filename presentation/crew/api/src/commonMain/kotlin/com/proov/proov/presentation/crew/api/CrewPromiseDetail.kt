package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 모임 상세 안에서 여는 공약 상세 화면. [promiseId]로 어떤 공약인지 구분한다. */
@Serializable
data class CrewPromiseDetail(val promiseId: String) : Route

fun Navigator.navigateToCrewPromiseDetail(
    promiseId: String,
) = navigate(CrewPromiseDetail(promiseId))
