package com.proov.proov.presentation.crew.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.crew.api.Crew

fun EntryProviderScope<NavKey>.crewEntry(
    navigator: Navigator,
) {
    entry<Crew> {
        CrewRoute()
    }
}
