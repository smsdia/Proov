package com.proov.proov.presentation.auth.signup.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.auth.signup.api.Signup
import com.proov.proov.presentation.crew.api.navigateToCrewCreate
import com.proov.proov.presentation.home.api.Home

fun EntryProviderScope<NavKey>.signupEntry(
    navigator: Navigator,
) {
    entry<Signup> {
        SignupRoute(
            navigateUp = navigator::goBack,
            // 끝난 가입 화면으로 돌아가지 않도록 홈을 시작점으로 두고 첫 모임 만들기를 연다
            navigateToCrewCreate = {
                navigator.navigateAndClear(Home)
                navigator.navigateToCrewCreate(isOnboarding = true)
            },
            navigateToLogin = { navigator.navigateAndClear(Login) },
        )
    }
}
