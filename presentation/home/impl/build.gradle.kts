plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.home)
            implementation(projects.core.common)
            implementation(projects.core.trigger)
            implementation(libs.kotlinx.datetime)
            implementation(projects.presentation.home.api)
            implementation(projects.presentation.crew.api)
            implementation(projects.presentation.notification.api)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
