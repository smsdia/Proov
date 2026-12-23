package com.proov.proov.presentation.splash.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.home.api.Home
import com.proov.proov.presentation.splash.api.Splash

fun EntryProviderScope<NavKey>.splashEntry(
    navigator: Navigator,
) {
    entry<Splash> {
        SplashRoute(
            navigateToHome = { navigator.navigateAndClear(Home) },
            navigateToLogin = { navigator.navigateAndClear(Login) },
        )
    }
}
