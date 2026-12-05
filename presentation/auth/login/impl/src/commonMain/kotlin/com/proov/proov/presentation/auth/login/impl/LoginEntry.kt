package com.proov.proov.presentation.auth.login.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.login.api.Login

fun EntryProviderScope<NavKey>.loginEntry(
    navigator: Navigator,
) {
    entry<Login> {
        LoginRoute()
    }
}
