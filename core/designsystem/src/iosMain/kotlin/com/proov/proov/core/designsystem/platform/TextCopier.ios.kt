package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberTextCopier(): TextCopier = remember {
    object : TextCopier {
        override val showsSystemFeedback: Boolean = false

        override fun copy(
            text: String,
        ) {
            UIPasteboard.generalPasteboard.string = text
        }
    }
}
