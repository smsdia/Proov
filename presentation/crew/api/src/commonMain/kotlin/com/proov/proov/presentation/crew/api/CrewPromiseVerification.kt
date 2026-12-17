package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 모임 상세에서 여는 공약 인증 흐름. 인증 입력과 완료 화면을 이 키 하나로 처리하고, 완료 후 돌아갈 모임을 [crewId]로 안다. */
@Serializable
data class CrewPromiseVerification(val crewId: String, val promiseId: String) : Route

fun Navigator.navigateToCrewPromiseVerification(
    crewId: String,
    promiseId: String,
) = navigate(CrewPromiseVerification(crewId, promiseId))
