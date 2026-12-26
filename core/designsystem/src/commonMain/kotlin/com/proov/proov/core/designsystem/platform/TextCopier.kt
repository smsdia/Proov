package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable

/** 텍스트를 시스템 클립보드에 복사하는 동작. [rememberTextCopier]로 만든다. */
interface TextCopier {
    /** 복사하면 시스템이 직접 알림을 띄우는지 여부. `false`면 화면이 복사했음을 따로 알린다. */
    val showsSystemFeedback: Boolean

    fun copy(
        text: String,
    )
}

/**
 * 시스템 클립보드에 쓰는 [TextCopier]를 만든다. Compose의 `ClipEntry`는 플랫폼마다 만드는 방법이 달라
 * [rememberTextSharer]처럼 expect/actual로 둔다. 복사 알림은 Android 13 이상만 시스템이 띄운다.
 */
@Composable
expect fun rememberTextCopier(): TextCopier
