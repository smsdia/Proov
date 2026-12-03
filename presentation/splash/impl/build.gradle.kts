plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.presentation.splash.api)
            implementation(projects.presentation.home.api)
        }
    }
}
