package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

@Composable
actual fun rememberAppSettingsOpener(): AppSettingsOpener = remember {
    AppSettingsOpener {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return@AppSettingsOpener
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }
}
