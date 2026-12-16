package com.proov.proov.presentation.notification.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** 이 모듈의 [NavKey]를 백스택 저장과 복원에 쓰도록 등록한 모듈. 키를 추가하면 여기에 함께 등록한다. */
val NotificationNavSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Notification::class)
    }
}
