package com.proov.proov.core.designsystem.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberTextCopier(): TextCopier {
    val context = LocalContext.current
    return remember(context) {
        object : TextCopier {
            // Android 13부터 시스템이 클립보드 복사 알림을 띄운다
            override val showsSystemFeedback: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

            override fun copy(
                text: String,
            ) = context.copyToClipboard(text)
        }
    }
}

/** [TextSharer]가 앱을 열기 전에 문구를 복사할 때도 쓴다. */
internal fun Context.copyToClipboard(
    text: String,
) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(null, text))
}
