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
            implementation(projects.domain.user)
            implementation(projects.core.common)
            implementation(projects.core.trigger)

            implementation(projects.presentation.mypage.api)
            implementation(projects.presentation.auth.login.api)

            implementation(libs.coil.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
