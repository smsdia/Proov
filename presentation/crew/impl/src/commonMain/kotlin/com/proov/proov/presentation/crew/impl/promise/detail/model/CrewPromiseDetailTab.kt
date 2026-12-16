package com.proov.proov.presentation.crew.impl.promise.detail.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_tab_cheer
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_tab_info
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_tab_verification

/** 공약 상세 화면의 탭 종류. [label]은 탭 이름으로 표시한다. */
internal enum class CrewPromiseDetailTab(val label: StringResource) {
    INFO(Res.string.crew_promise_detail_tab_info),
    VERIFICATION(Res.string.crew_promise_detail_tab_verification),
    CHEER(Res.string.crew_promise_detail_tab_cheer),
}
