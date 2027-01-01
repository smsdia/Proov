package com.proov.proov.presentation.crew.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.crew.api.CrewCreate
import com.proov.proov.presentation.crew.api.CrewDetail
import com.proov.proov.presentation.crew.api.CrewMember
import com.proov.proov.presentation.crew.api.CrewPromiseCreate
import com.proov.proov.presentation.crew.api.navigateToCrewDetail
import com.proov.proov.presentation.crew.api.navigateToCrewMember
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseCreate
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseDetail
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseVerification
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseVerificationDetail
import com.proov.proov.presentation.crew.impl.create.CrewCreateRoute
import com.proov.proov.presentation.crew.impl.detail.CrewDetailRoute
import com.proov.proov.presentation.crew.impl.detail.member.CrewMemberRoute
import com.proov.proov.presentation.crew.impl.promise.crewPromiseEntries
import com.proov.proov.presentation.home.api.Home

fun EntryProviderScope<NavKey>.crewEntries(
    navigator: Navigator,
) {
    entry<Crew> {
        CrewRoute(navigateToCrewDetail = navigator::navigateToCrewDetail)
    }

    entry<CrewCreate> { key ->
        CrewCreateRoute(
            isOnboarding = key.isOnboarding,
            startWithInviteCode = key.startWithInviteCode,
            navigateUp = navigator::goBack,
            // 가입부터 이어진 화면이 백스택에 남지 않도록 모두 비우고 홈을 시작점으로 삼는다
            navigateToHome = { navigator.navigateAndClear(Home) },
            // 입장을 마친 초대 코드 화면으로 돌아오지 않도록 이 화면을 모임 상세로 바꾼다
            navigateToCrewDetail = { crewId -> navigator.replace(CrewDetail(crewId)) },
            // 생성 완료 화면으로 돌아오지 않도록 이 화면을 방금 만든 모임의 공약 만들기로 바꾼다
            navigateToPromiseCreate = { crewId -> navigator.replace(CrewPromiseCreate(crewId)) },
        )
    }

    entry<CrewDetail> { key ->
        CrewDetailRoute(
            crewId = key.crewId,
            navigateUp = navigator::goBack,
            navigateToPromiseDetail = navigator::navigateToCrewPromiseDetail,
            navigateToPromiseVerification = { promiseId ->
                navigator.navigateToCrewPromiseVerification(key.crewId, promiseId)
            },
            navigateToVerificationDetail = navigator::navigateToCrewPromiseVerificationDetail,
            navigateToMember = navigator::navigateToCrewMember,
            navigateToPromiseCreate = { navigator.navigateToCrewPromiseCreate(key.crewId) },
            // 상세 화면들이 쌓인 모임 탭을 루트까지 되돌려 모임 목록으로 돌아간다
            navigateToCrewList = { navigator.navigate(Crew) },
        )
    }

    entry<CrewMember> { key ->
        CrewMemberRoute(
            crewId = key.crewId,
            navigateUp = navigator::goBack,
        )
    }

    crewPromiseEntries(navigator)
}
