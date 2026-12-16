package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 공약 상세에서 여는 인증 알림 설정 화면. [promiseId]로 어떤 공약인지 구분한다. */
@Serializable
data class CrewPromiseReminder(val promiseId: String) : Route

fun Navigator.navigateToCrewPromiseReminder(
    promiseId: String,
) = navigate(CrewPromiseReminder(promiseId))
