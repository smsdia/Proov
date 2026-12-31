package com.proov.proov.presentation.crew.api

import com.proov.proov.core.navigation.Navigator
import com.proov.proov.core.navigation.Route
import kotlinx.serialization.Serializable

/**
 * 공약 만들기 흐름. 모임 선택, 공약 상세 입력, 생성 완료 화면을 이 키 하나로 처리한다.
 *
 * @property crewId 미리 고른 모임. 있으면 그 모임을 고른 채 공약 상세 입력부터 시작하고, 없으면 모임 선택부터 시작한다.
 */
@Serializable
data class CrewPromiseCreate(val crewId: String? = null) : Route

fun Navigator.navigateToCrewPromiseCreate(
    crewId: String? = null,
) = navigate(CrewPromiseCreate(crewId))
