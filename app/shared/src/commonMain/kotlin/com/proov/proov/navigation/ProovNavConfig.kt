package com.proov.proov.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.proov.proov.presentation.auth.login.api.Login
import com.proov.proov.presentation.auth.signup.api.Signup
import com.proov.proov.presentation.crew.api.Crew
import com.proov.proov.presentation.crew.api.CrewCreate
import com.proov.proov.presentation.crew.api.CrewDetail
import com.proov.proov.presentation.crew.api.CrewMember
import com.proov.proov.presentation.crew.api.CrewPromiseCreate
import com.proov.proov.presentation.crew.api.CrewPromiseDetail
import com.proov.proov.presentation.home.api.Home
import com.proov.proov.presentation.mypage.api.MyPage
import com.proov.proov.presentation.notification.api.Notification
import com.proov.proov.presentation.splash.api.Splash
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * 백스택 저장·복원에 쓰는 설정. 리플렉션이 없는 iOS에서는 라우트를 명시해야 하므로,
 * presentation:*:api 모듈에 라우트를 추가하면 여기에도 등록한다.
 */
val ProovNavConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            // auth
            subclass(Splash::class)
            subclass(Login::class)
            subclass(Signup::class)

            // main
            subclass(Home::class)
            subclass(Crew::class)
            subclass(MyPage::class)

            // sub
            subclass(CrewCreate::class)
            subclass(CrewDetail::class)
            subclass(CrewMember::class)
            subclass(CrewPromiseCreate::class)
            subclass(CrewPromiseDetail::class)
            subclass(Notification::class)
        }
    }
}
