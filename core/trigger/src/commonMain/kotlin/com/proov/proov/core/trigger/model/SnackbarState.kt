package com.proov.proov.core.trigger.model

import androidx.compose.runtime.Immutable

private const val DEFAULT_BOTTOM_PADDING = 30

/** 화면 아래에 띄우는 스낵바의 내용. [bottomPadding]은 바닥에서 띄우는 간격(dp)이다. */
@Immutable
sealed interface SnackbarState {
    val message: String
    val bottomPadding: Int

    /** 기본 안내. 아이콘 없이 문구만 보여준다. */
    data class Info(override val message: String, override val bottomPadding: Int = DEFAULT_BOTTOM_PADDING) :
        SnackbarState

    /** 작업이 잘 끝났음을 알린다. */
    data class Success(override val message: String, override val bottomPadding: Int = DEFAULT_BOTTOM_PADDING) :
        SnackbarState

    /** 문제가 생겼음을 알린다. [actionLabel]이 있으면 동작 버튼이 붙고 누르면 [onAction]이 호출된다. */
    data class Error(
        override val message: String,
        val actionLabel: String? = null,
        val onAction: () -> Unit = {},
        override val bottomPadding: Int = DEFAULT_BOTTOM_PADDING,
    ) : SnackbarState
}
