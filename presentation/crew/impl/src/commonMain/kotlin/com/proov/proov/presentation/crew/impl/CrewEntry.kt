package com.proov.proov.presentation.crew.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.crew.api.CrewCreate
import com.proov.proov.presentation.crew.api.CrewDetail
import com.proov.proov.presentation.crew.api.CrewMember
import com.proov.proov.presentation.crew.api.CrewPromiseCreate
import com.proov.proov.presentation.crew.api.CrewPromiseDetail
import com.proov.proov.presentation.crew.api.CrewPromiseEdit
import com.proov.proov.presentation.crew.api.CrewPromiseHistory
import com.proov.proov.presentation.crew.api.CrewPromiseReminder
import com.proov.proov.presentation.crew.api.navigateToCrewCreate
import com.proov.proov.presentation.crew.api.navigateToCrewDetail
import com.proov.proov.presentation.crew.api.navigateToCrewMember
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseCreate
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseDetail
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseEdit
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseHistory
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseReminder
import com.proov.proov.presentation.crew.impl.create.CrewCreateRoute
import com.proov.proov.presentation.crew.impl.detail.CrewDetailRoute
import com.proov.proov.presentation.crew.impl.detail.member.CrewMemberRoute
import com.proov.proov.presentation.crew.impl.promise.create.CrewPromiseCreateRoute
import com.proov.proov.presentation.crew.impl.promise.detail.CrewPromiseDetailRoute
import com.proov.proov.presentation.crew.impl.promise.detail.edit.CrewPromiseEditRoute
import com.proov.proov.presentation.crew.impl.promise.detail.history.CrewPromiseHistoryRoute
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderRoute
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
            navigateToMember = navigator::navigateToCrewMember,
            navigateToPromiseCreate = navigator::navigateToCrewPromiseCreate,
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

    entry<CrewPromiseCreate> {
        CrewPromiseCreateRoute(
            navigateUp = navigator::goBack,
            navigateToCrewCreate = navigator::navigateToCrewCreate,
            // 완료 화면이 백스택에 남아 다시 돌아오지 않도록 모두 비우고 홈을 시작점으로 삼는다
            navigateToHome = { navigator.navigateAndClear(Home) },
        )
    }

    entry<CrewPromiseDetail> { key ->
        CrewPromiseDetailRoute(
            promiseId = key.promiseId,
            navigateUp = navigator::goBack,
            navigateToHistory = navigator::navigateToCrewPromiseHistory,
            navigateToReminder = navigator::navigateToCrewPromiseReminder,
            navigateToEdit = navigator::navigateToCrewPromiseEdit,
        )
    }

    entry<CrewPromiseHistory> {
        CrewPromiseHistoryRoute(navigateUp = navigator::goBack)
    }

    entry<CrewPromiseReminder> {
        CrewPromiseReminderRoute(navigateUp = navigator::goBack)
    }

    entry<CrewPromiseEdit> {
        CrewPromiseEditRoute(navigateUp = navigator::goBack)
    }
}
