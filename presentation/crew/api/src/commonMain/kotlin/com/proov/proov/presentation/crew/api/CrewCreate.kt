package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/**
 * 모임 생성 흐름. 생성 폼과 생성 완료 화면을 이 키 하나로 처리한다.
 *
 * @property isOnboarding 회원가입 직후 처음 들어온 경우. 이때만 상단에 "나중에 하기"를 보여 준다
 */
@Serializable
data class CrewCreate(val isOnboarding: Boolean = false) : Route

fun Navigator.navigateToCrewCreate(
    isOnboarding: Boolean = false,
) = navigate(CrewCreate(isOnboarding))
