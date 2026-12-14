package com.proov.proov.core.designsystem.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val KAKAO_TALK_PACKAGE = "com.kakao.talk"
private const val INSTAGRAM_PACKAGE = "com.instagram.android"

@Composable
actual fun rememberTextSharer(): TextSharer {
    val context = LocalContext.current
    return remember(context) {
        TextSharer { text, app -> context.share(text, app) }
    }
}

private fun Context.share(
    text: String,
    app: ShareApp?,
) {
    if (app != null) {
        copyToClipboard(text)
        if (launch(app)) return
    }
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}

private fun Context.copyToClipboard(
    text: String,
) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(null, text))
}

private fun Context.launch(
    app: ShareApp,
): Boolean {
    val packageName = when (app) {
        ShareApp.KAKAO_TALK -> KAKAO_TALK_PACKAGE
        ShareApp.INSTAGRAM -> INSTAGRAM_PACKAGE
        ShareApp.MESSAGE -> Telephony.Sms.getDefaultSmsPackage(this)
    } ?: return false
    val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
