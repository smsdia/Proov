package com.proov.proov.presentation.splash.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.home.api.Home
import com.proov.proov.presentation.splash.api.Splash

fun EntryProviderScope<NavKey>.splashEntry(
    navigator: Navigator,
) {
    entry<Splash> {
        SplashRoute(onFinished = { navigator.navigateAndClear(Home) })
    }
}
