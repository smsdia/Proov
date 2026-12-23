plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        commonMain.dependencies {
            implementation(projects.domain.auth)
            implementation(projects.presentation.home.api)
            implementation(projects.presentation.splash.api)
            implementation(projects.presentation.auth.login.api)
            implementation(libs.compottie.lite)
        }
    }
}
