plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.crew)
            implementation(projects.domain.promise)
            implementation(projects.core.common)
            implementation(projects.core.trigger)

            implementation(projects.presentation.home.api)
            implementation(projects.presentation.crew.api)

            implementation(libs.coil.compose)
            implementation(libs.compottie.lite)
            implementation(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
