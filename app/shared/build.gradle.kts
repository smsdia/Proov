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
// Xcode는 빌드 시작 시 xcconfig를 읽으므로 iosApp 스킴의 빌드 Pre-action이 빌드 전에 만들고,
// 빌드 단계에서도 한 번 더 만들어 Pre-action이 실패해도 다음 빌드에는 반영되게 한다
val iosSecrets: Map<String, String> = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load)
}.let { properties ->
    // Properties는 따옴표를 값으로 읽으므로 감싼 따옴표를 벗긴다. 남기면 URL scheme이 따옴표 두 글자("")가 되어 업로드가 거부된다
    fun read(
        key: String,
    ) = properties.getProperty(key, "").trim().removeSurrounding("\"").removeSurrounding("'")
    val iosClientId = read("google.ios.client.id")
    mapOf(
        "KAKAO_APP_KEY" to read("kakao.native.app.key"),
        "GOOGLE_IOS_CLIENT_ID" to iosClientId,
        // Google 로그인 복귀 URL scheme은 iOS client ID를 점 단위로 뒤집은 값이다
        "GOOGLE_REVERSED_CLIENT_ID" to iosClientId.split(".").reversed().joinToString("."),
        "GOOGLE_SERVER_CLIENT_ID" to read("google.web.client.id"),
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

// Release(Archive) 빌드에서 키가 비었거나, Xcode가 빌드 시작 때 읽은 값이 local.properties와 다르면 실패시킨다.
// 키 없는 빌드나 이전 키로 만든 빌드가 TestFlight에 올라가는 것을 막는다. 값은 로그에 남기지 않는다
val checkIosSecrets by tasks.registering {
    group = "ios"
    description = "Release 빌드의 iOS 소셜 로그인 키가 비어 있지 않고 Xcode 빌드 설정과 같은지 확인한다"
    val secrets = iosSecrets
    val xcodeValues = secrets.keys.associateWith { providers.environmentVariable(it).orElse("") }
    doLast {
        // TODO: iOS Google 로그인을 붙이면 GOOGLE_IOS_CLIENT_ID와 GOOGLE_REVERSED_CLIENT_ID도 필수로 검사한다
        val optional = setOf("GOOGLE_IOS_CLIENT_ID", "GOOGLE_REVERSED_CLIENT_ID")
        val missing = secrets.filter { (key, value) -> key !in optional && value.isBlank() }.keys
        check(missing.isEmpty()) { "local.properties에 iOS 소셜 로그인 키가 없다: $missing" }
        val stale = secrets.filter { (key, value) -> xcodeValues.getValue(key).get() != value }.keys
        check(stale.isEmpty()) {
            "Xcode가 이전 Secrets.xcconfig로 빌드했다: $stale. 다시 빌드(Archive)하면 새 값이 반영된다"
        }
    }
}

tasks.matching { it.name == "embedAndSignAppleFrameworkForXcode" }.configureEach {
    dependsOn(generateIosSecrets)
    if (providers.environmentVariable("CONFIGURATION").orNull == "Release") dependsOn(checkIosSecrets)
}
