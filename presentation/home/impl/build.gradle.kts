plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(libs.kotlinx.datetime)
            implementation(projects.presentation.home.api)
        }
    }
}
