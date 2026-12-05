plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(libs.kotlinx.datetime)
            implementation(projects.presentation.home.api)
            implementation(projects.presentation.notification.api)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
