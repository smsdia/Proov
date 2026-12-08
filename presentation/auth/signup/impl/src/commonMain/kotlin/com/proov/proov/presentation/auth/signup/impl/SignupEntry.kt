package com.proov.proov.presentation.auth.signup.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.auth.signup.api.Signup
import com.proov.proov.presentation.crew.api.navigateToCrewCreate

fun EntryProviderScope<NavKey>.signupEntry(
    navigator: Navigator,
) {
    entry<Signup> {
        SignupRoute(
            navigateUp = navigator::goBack,
            navigateToCrew = navigator::navigateToCrewCreate,
        )
    }
}
