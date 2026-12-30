package com.proov.proov.presentation.home.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.crew.api.navigateToCrewCreate
import com.proov.proov.presentation.crew.api.navigateToCrewDetail
import com.proov.proov.presentation.crew.api.navigateToCrewPromiseCreate
import com.proov.proov.presentation.home.api.Home
import com.proov.proov.presentation.notification.api.Notification

fun EntryProviderScope<NavKey>.homeEntry(
    navigator: Navigator,
) {
    entry<Home> {
        HomeRoute(
            navigateToNotification = { navigator.navigate(Notification) },
            navigateToCrewDetail = navigator::navigateToCrewDetail,
            navigateToCrewCreate = { startWithInviteCode ->
                navigator.navigateToCrewCreate(startWithInviteCode = startWithInviteCode)
            },
            navigateToPromiseCreate = navigator::navigateToCrewPromiseCreate,
            // 튜토리얼 인증 단계: 진행 중인 모임 탭
            navigateToCrewTab = { navigator.navigate(Crew) },
        )
    }
}
