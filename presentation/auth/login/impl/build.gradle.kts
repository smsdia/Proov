plugins {
    alias(libs.plugins.proov.kmp.feature)
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.presentation.auth.login.api)
            implementation(projects.presentation.home.api)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
