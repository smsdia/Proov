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
            implementation(projects.core.trigger)
            implementation(projects.presentation.auth.signup.api)
            implementation(projects.presentation.crew.api)

            implementation(libs.coil.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
