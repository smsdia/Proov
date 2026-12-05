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
