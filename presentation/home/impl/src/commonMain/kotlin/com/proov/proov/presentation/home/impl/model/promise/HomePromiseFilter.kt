package com.proov.proov.presentation.home.impl.model.promise

import org.jetbrains.compose.resources.StringResource
import proov.presentation.home.impl.generated.resources.Res
import proov.presentation.home.impl.generated.resources.home_promise_filter_all
import proov.presentation.home.impl.generated.resources.home_promise_filter_before_verification
import proov.presentation.home.impl.generated.resources.home_promise_filter_completed
import proov.presentation.home.impl.generated.resources.home_promise_filter_empty_before_verification
import proov.presentation.home.impl.generated.resources.home_promise_filter_empty_completed

/**
 * 오늘 공약 탭. 서버의 `isCompleted`로 나누므로 [matches]가 서버의 탭 구분과 같다.
 *
 * @property emptyMessage 다른 탭에는 공약이 있는데 이 탭만 비었을 때 보여 주는 문구. 전체 탭은 비면 빈 상태 화면이라 없다
 */
internal enum class HomePromiseFilter(val label: StringResource, val emptyMessage: StringResource?) {
    ALL(Res.string.home_promise_filter_all, emptyMessage = null),
    BEFORE_VERIFICATION(
        Res.string.home_promise_filter_before_verification,
        Res.string.home_promise_filter_empty_before_verification,
    ),
    COMPLETED(Res.string.home_promise_filter_completed, Res.string.home_promise_filter_empty_completed),
    ;

    /** [promise]가 이 탭에 속하는지 여부. */
    fun matches(
        promise: HomePromiseUiModel,
    ): Boolean = when (this) {
        ALL -> true
        BEFORE_VERIFICATION -> !promise.isCompleted
        COMPLETED -> promise.isCompleted
    }
}
