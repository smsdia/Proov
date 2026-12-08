package com.proov.proov.presentation.crew.impl.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_filter_completed
import proov.presentation.crew.impl.generated.resources.crew_filter_in_progress

internal enum class CrewFilter(val label: StringResource) {
    IN_PROGRESS(Res.string.crew_filter_in_progress),
    COMPLETED(Res.string.crew_filter_completed),
}
