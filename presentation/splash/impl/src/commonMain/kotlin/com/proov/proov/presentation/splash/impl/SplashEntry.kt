package com.proov.proov.presentation.splash.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.splash.api.Splash

fun EntryProviderScope<NavKey>.splashEntry(
    navigator: Navigator,
) {
    entry<Splash> {
        // TODO: 토큰 자동 로그인이 생기면 토큰이 유효할 때 Home으로 바로 이동
        SplashRoute(onFinished = { navigator.navigateAndClear(Login) })
    }
}
