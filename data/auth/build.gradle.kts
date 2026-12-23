import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
    alias(libs.plugins.proov.kmp.serialization)
    alias(libs.plugins.buildkonfig)
}

// 소셜 SDK 키는 추적하지 않는 local.properties에서 주입한다. 앱에 포함되는 공개 식별자다
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load)
}
val kakaoNativeAppKey: String = localProperties.getProperty("kakao.native.app.key", "")
val googleWebClientId: String = localProperties.getProperty("google.web.client.id", "")

// CI에는 local.properties가 없으므로 빌드는 막지 않고, 해당 수단으로 로그인할 때 실패시킨다
if (kakaoNativeAppKey.isBlank() || googleWebClientId.isBlank()) {
    logger.warn("local.properties에 kakao.native.app.key 또는 google.web.client.id가 없습니다. 해당 소셜 로그인이 실패합니다.")
}

buildkonfig {
    packageName = "com.proov.proov.data.auth"
    defaultConfigs {
        buildConfigField(STRING, "KAKAO_NATIVE_APP_KEY", kakaoNativeAppKey)
        buildConfigField(STRING, "GOOGLE_WEB_CLIENT_ID", googleWebClientId)
    }
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.auth)
            implementation(projects.core.common)
            implementation(projects.core.crypto)
            implementation(projects.core.network)
            implementation(libs.kermit)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        androidMain.dependencies {
            implementation(libs.kakao.sdk.user)
            implementation(libs.androidx.credentials)
            // Android 13 이하에서 Credential Manager가 Google Play 서비스로 동작하는 데 필요하다
            implementation(libs.androidx.credentials.playServicesAuth)
            implementation(libs.googleid)
            // 앱 시작 시 카카오 SDK 초기화와 현재 Activity 추적을 이 모듈 안에서 끝내기 위해 쓴다
            implementation(libs.androidx.startup)
        }
    }
}
