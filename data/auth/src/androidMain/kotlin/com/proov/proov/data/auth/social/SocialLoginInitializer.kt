package com.proov.proov.data.auth.social

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.startup.Initializer
import co.touchlab.kermit.Logger
import com.kakao.sdk.common.KakaoSdk
import com.proov.proov.data.auth.BuildKonfig

/**
 * 앱 시작 시 androidx.startup이 자동으로 실행하는 소셜 로그인 준비.
 * 카카오 SDK를 초기화하고 [CurrentActivityHolder]를 등록하므로 앱 모듈은 따로 호출하지 않는다.
 */
internal class SocialLoginInitializer : Initializer<Unit> {
    override fun create(
        context: Context,
    ) {
        val application = context.applicationContext as Application
        application.registerActivityLifecycleCallbacks(CurrentActivityHolder)

        // startup은 Application.onCreate의 로깅 설정보다 먼저 실행되므로, 설정이 끝난 뒤에 출력되도록 미룬다
        Handler(Looper.getMainLooper()).post { SocialLoginKeyLogger.log(application) }

        if (BuildKonfig.KAKAO_NATIVE_APP_KEY.isBlank()) {
            Logger.withTag("SocialLogin").w { "kakao.native.app.key가 없어 카카오 SDK를 초기화하지 않는다" }
            return
        }
        KakaoSdk.init(application, BuildKonfig.KAKAO_NATIVE_APP_KEY)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
