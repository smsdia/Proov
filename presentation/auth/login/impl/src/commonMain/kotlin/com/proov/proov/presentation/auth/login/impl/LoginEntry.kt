package com.proov.proov.presentation.auth.login.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.auth.signup.api.navigateToSignup
import com.proov.proov.presentation.home.api.Home

fun EntryProviderScope<NavKey>.loginEntry(
    navigator: Navigator,
) {
    entry<Login> {
        LoginRoute(
            navigateToHome = { navigator.navigateAndClear(Home) },
            navigateToSignup = navigator::navigateToSignup,
        )
    }
}
