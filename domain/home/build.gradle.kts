plugins {
    alias(libs.plugins.proov.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            // 회원 시간대의 달력 날짜(LocalDate)
            api(libs.kotlinx.datetime)
        }
    }
}
