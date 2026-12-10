package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard

@Composable
actual fun rememberTextSharer(): TextSharer = remember { TextSharer(::share) }

private fun share(
    text: String,
    app: ShareApp?,
) {
    if (app != null) {
        UIPasteboard.generalPasteboard.string = text
        val url = NSURL.URLWithString(app.urlScheme)
        val application = UIApplication.sharedApplication
        if (url != null && application.canOpenURL(url)) {
            application.openURL(url, options = emptyMap<Any?, Any>()) { opened ->
                if (!opened) presentShareSheet(text)
            }
            return
        }
    }
    presentShareSheet(text)
}

private fun presentShareSheet(
    text: String,
) {
    val controller = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
    topViewController()?.presentViewController(controller, animated = true, completion = null)
}

private val ShareApp.urlScheme: String
    get() = when (this) {
        ShareApp.KAKAO_TALK -> "kakaotalk://"
        ShareApp.MESSAGE -> "sms:"
        ShareApp.INSTAGRAM -> "instagram://"
    }
