plugins {
    alias(libs.plugins.proov.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            // 공약 기간은 시간대 없는 달력 날짜라 LocalDate로 주고받는다
            api(libs.kotlinx.datetime)
        }
    }
}
