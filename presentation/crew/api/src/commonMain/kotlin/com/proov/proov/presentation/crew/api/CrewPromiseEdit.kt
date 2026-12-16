package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 공약 상세에서 여는 공약 수정 화면. [promiseId]로 어떤 공약인지 구분한다. */
@Serializable
data class CrewPromiseEdit(val promiseId: String) : Route

fun Navigator.navigateToCrewPromiseEdit(
    promiseId: String,
) = navigate(CrewPromiseEdit(promiseId))
