package com.proov.proov.presentation.crew.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** 이 모듈의 [NavKey]를 백스택 저장과 복원에 쓰도록 등록한 모듈. 키를 추가하면 여기에 함께 등록한다. */
val CrewNavSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(Crew::class)
        subclass(CrewCreate::class)
        subclass(CrewDetail::class)
        subclass(CrewMember::class)
        subclass(CrewPromiseCreate::class)
        subclass(CrewPromiseDetail::class)
        subclass(CrewPromiseHistory::class)
        subclass(CrewPromiseReminder::class)
        subclass(CrewPromiseEdit::class)
        subclass(CrewPromiseVerification::class)
        subclass(CrewPromiseVerificationDetail::class)
    }
}
