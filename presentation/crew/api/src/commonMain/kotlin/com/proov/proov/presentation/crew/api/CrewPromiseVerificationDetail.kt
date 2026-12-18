package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/** 인증 한 건의 상세 화면. 모임 상세의 오늘의 인증 내역, 공약 상세의 인증 내역, 인증 완료 화면에서 연다. */
@Serializable
data class CrewPromiseVerificationDetail(val verificationId: String) : Route

fun Navigator.navigateToCrewPromiseVerificationDetail(
    verificationId: String,
) = navigate(CrewPromiseVerificationDetail(verificationId))
