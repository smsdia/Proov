package com.proov.proov.navigation

import androidx.savedstate.serialization.SavedStateConfiguration
import com.proov.proov.presentation.auth.login.api.LoginNavSerializersModule
import com.proov.proov.presentation.auth.signup.api.SignupNavSerializersModule
import com.proov.proov.presentation.crew.api.CrewNavSerializersModule
import com.proov.proov.presentation.home.api.HomeNavSerializersModule
import com.proov.proov.presentation.mypage.api.MyPageNavSerializersModule
import com.proov.proov.presentation.notification.api.NotificationNavSerializersModule
import com.proov.proov.presentation.splash.api.SplashNavSerializersModule
import kotlinx.serialization.modules.SerializersModule

/**
 * 백스택 저장·복원에 쓰는 설정. 라우트 등록은 각 `presentation:*:api` 모듈의 `<Feature>NavSerializersModule`이 맡고,
 * 여기서는 모듈을 합치기만 한다. 새 api 모듈을 만들면 그 모듈을 여기에 `include`한다.
 */
val ProovNavConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        include(SplashNavSerializersModule)
        include(LoginNavSerializersModule)
        include(SignupNavSerializersModule)
        include(HomeNavSerializersModule)
        include(CrewNavSerializersModule)
        include(MyPageNavSerializersModule)
        include(NotificationNavSerializersModule)
    }
}
