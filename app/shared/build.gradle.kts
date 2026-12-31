import java.util.Properties

plugins {
    alias(libs.plugins.proov.kmp.compose)
}

kotlin {
    // 타깃 선언은 convention plugin이 하고, iOS Framework는 우산 모듈인 여기서만 만든다
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
            // Swift가 IosSocialLoginBridge를 구현하므로 접두어 없는 이름으로 내보낸다
            export(projects.data.auth)
        }
    }

    android {
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        iosMain.dependencies {
            // framework export 대상은 api여야 한다
            api(projects.data.auth)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            // AppGraph, MainTab의 공개 타입이므로 androidApp/iosApp까지 api로 전이한다
            api(projects.core.navigation)
            api(libs.metrox.viewmodel)
            api(libs.coil)

            implementation(projects.core.common)
            implementation(projects.core.crypto)
            implementation(projects.core.designsystem)
            implementation(projects.core.localstorage)
            implementation(projects.core.model)
            implementation(projects.core.network)
            implementation(projects.core.trigger)
            implementation(projects.domain.auth)
            implementation(projects.data.auth)
            implementation(projects.domain.crew)
            implementation(projects.data.crew)
            implementation(projects.domain.promise)
            implementation(projects.data.promise)
            implementation(projects.domain.home)
            implementation(projects.data.home)
            implementation(projects.domain.user)
            implementation(projects.data.user)
            implementation(projects.presentation.home.api)
            implementation(projects.presentation.home.impl)
            implementation(projects.presentation.crew.api)
            implementation(projects.presentation.crew.impl)
            implementation(projects.presentation.mypage.api)
            implementation(projects.presentation.mypage.impl)
            implementation(projects.presentation.notification.api)
            implementation(projects.presentation.notification.impl)
            implementation(projects.presentation.splash.impl)
            implementation(projects.presentation.auth.login.impl)
            implementation(projects.presentation.auth.signup.impl)
            implementation(projects.presentation.splash.api)
            implementation(projects.presentation.auth.login.api)
            implementation(projects.presentation.auth.signup.api)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
            implementation(libs.cloudy)
            implementation(libs.kermit)
            implementation(libs.bundles.compose.feature)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// local.properties를 단일 소스로 두고, Info.plist가 읽을 iOS 소셜 키를 추적하지 않는 xcconfig로 만든다.
// Xcode는 빌드 시작 시 xcconfig를 읽으므로 키를 바꾸면 다음 빌드부터 반영되고, 처음 한 번은 직접 실행한다.
val iosSecrets: Map<String, String> = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load)
}.let { properties ->
    val iosClientId = properties.getProperty("google.ios.client.id", "")
    mapOf(
        "KAKAO_APP_KEY" to properties.getProperty("kakao.native.app.key", ""),
        "GOOGLE_IOS_CLIENT_ID" to iosClientId,
        // Google 로그인 복귀 URL scheme은 iOS client ID를 점 단위로 뒤집은 값이다
        "GOOGLE_REVERSED_CLIENT_ID" to iosClientId.split(".").reversed().joinToString("."),
        "GOOGLE_SERVER_CLIENT_ID" to properties.getProperty("google.web.client.id", ""),
    )
}
val iosSecretsFile = rootProject.file("app/iosApp/Configuration/Secrets.xcconfig")

val generateIosSecrets by tasks.registering {
    group = "ios"
    description = "local.properties의 소셜 로그인 키로 app/iosApp/Configuration/Secrets.xcconfig를 만든다"
    // 구성 캐시가 스크립트 객체를 붙잡지 않도록 지역 값으로 옮겨 쓴다
    val secrets = iosSecrets
    val output = iosSecretsFile
    inputs.properties(secrets)
    outputs.file(output)
    doLast {
        output.writeText(
            buildString {
                appendLine("// generateIosSecrets가 local.properties로 만든 파일이다. 직접 수정하지 않는다")
                secrets.forEach { (key, value) -> appendLine("$key = $value") }
            },
        )
    }
}

tasks.matching { it.name == "embedAndSignAppleFrameworkForXcode" }.configureEach {
    dependsOn(generateIosSecrets)
}
