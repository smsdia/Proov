package com.proov.proov.presentation.home.impl.model.crew

import org.jetbrains.compose.resources.StringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_crew_filter_all
import proov.presentation.home.impl.generated.resources.home_crew_filter_before_verification
import proov.presentation.home.impl.generated.resources.home_crew_filter_completed

internal enum class HomeCrewFilter(val label: StringResource) {
    ALL(Res.string.home_crew_filter_all),
    BEFORE_VERIFICATION(Res.string.home_crew_filter_before_verification),
    COMPLETED(Res.string.home_crew_filter_completed),
}
