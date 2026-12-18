package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable

/** 시스템 설정의 이 앱 화면을 여는 동작. [rememberAppSettingsOpener]로 만든다. */
fun interface AppSettingsOpener {
    fun open()
}

/** 거부한 권한을 사용자가 직접 허용하도록 앱 설정 화면을 여는 [AppSettingsOpener]를 만든다. */
@Composable
expect fun rememberAppSettingsOpener(): AppSettingsOpener
