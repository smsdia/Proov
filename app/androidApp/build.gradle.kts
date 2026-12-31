import java.util.Properties

plugins {
    alias(libs.plugins.proov.android.application)
}

// 매니페스트의 카카오 로그인 복귀 scheme(kakao{키})을 채운다
val kakaoNativeAppKey: String = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load)
}.getProperty("kakao.native.app.key", "")

android {
    namespace = "com.proov.proov"

    // 마이페이지의 앱 버전을 deprecated PackageManager 대신 versionName에서 읽는다
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.proov.proov"
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders["KAKAO_NATIVE_APP_KEY"] = kakaoNativeAppKey
    }
}

dependencies {
    implementation(projects.app.shared)
}
