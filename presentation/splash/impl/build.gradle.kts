plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.presentation.splash.api)
            implementation(projects.presentation.auth.login.api)
            implementation(libs.compottie.lite)
        }
    }
}
