package com.proov.proov.presentation.crew.impl.detail.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_filter_friend
import proov.presentation.crew.impl.generated.resources.crew_detail_promise_filter_mine

internal enum class CrewDetailPromiseFilter(val label: StringResource) {
    MINE(Res.string.crew_detail_promise_filter_mine),
    FRIEND(Res.string.crew_detail_promise_filter_friend),
}
