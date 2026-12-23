plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain.auth)
            implementation(projects.presentation.auth.login.api)
            implementation(projects.presentation.home.api)
            implementation(projects.core.common)
            implementation(projects.core.trigger)
            implementation(projects.presentation.auth.signup.api)
            implementation(projects.presentation.crew.api)

            implementation(libs.coil.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlin.test)
        }
    }
}
