package com.proov.proov.presentation.auth.signup.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.signup.api.Signup

fun EntryProviderScope<NavKey>.signupEntry(
    navigator: Navigator,
) {
    entry<Signup> {
        SignupRoute()
    }
}
