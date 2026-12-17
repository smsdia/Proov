package com.proov.proov.presentation.crew.impl.promise.detail.model

import org.jetbrains.compose.resources.StringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_delete
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_edit
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_history
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_reminder

/** 공약 상세 더보기 바텀시트의 메뉴. 선택하면 [label]에 해당하는 화면으로 이동한다. */
internal enum class CrewPromiseDetailMoreMenu(val label: StringResource) {
    HISTORY(Res.string.crew_promise_detail_more_history),
    REMINDER(Res.string.crew_promise_detail_more_reminder),
    EDIT(Res.string.crew_promise_detail_more_edit),
    DELETE(Res.string.crew_promise_detail_more_delete),
}
