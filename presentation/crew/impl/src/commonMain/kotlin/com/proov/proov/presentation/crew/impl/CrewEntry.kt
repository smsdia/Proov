package com.proov.proov.presentation.crew.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.crew.api.CrewCreate
import com.proov.proov.presentation.crew.api.CrewDetail
import com.proov.proov.presentation.crew.api.CrewPromiseDetail
import com.proov.proov.presentation.crew.api.navigateToCrewDetail
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseDetail
import com.proov.proov.presentation.crew.impl.create.CrewCreateRoute
import com.proov.proov.presentation.crew.impl.detail.CrewDetailRoute
import com.proov.proov.presentation.crew.impl.detail.promise.CrewPromiseDetailRoute
import com.proov.proov.presentation.home.api.Home

fun EntryProviderScope<NavKey>.crewEntries(
    navigator: Navigator,
) {
    entry<Crew> {
        CrewRoute(navigateToCrewDetail = navigator::navigateToCrewDetail)
    }

    entry<CrewCreate> {
        CrewCreateRoute(
            navigateUp = navigator::goBack,
            // 가입부터 이어진 화면이 백스택에 남지 않도록 모두 비우고 홈을 시작점으로 삼는다
            navigateToHome = { navigator.navigateAndClear(Home) },
        )
    }

    entry<CrewDetail> { key ->
        CrewDetailRoute(
            crewId = key.crewId,
            navigateUp = navigator::goBack,
            navigateToPromiseDetail = navigator::navigateToCrewPromiseDetail,
        )
    }

    entry<CrewPromiseDetail> {
        CrewPromiseDetailRoute(navigateUp = navigator::goBack)
    }
}
