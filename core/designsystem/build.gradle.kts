plugins {
    alias(libs.plugins.proov.kmp.compose)
}

kotlin {
    android {
        // 폰트 같은 Compose Resources를 Android 라이브러리에 패키징하려면 필요
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            // Res 클래스 생성과 Font(Res.font.xxx) 사용에 필요
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            // ProovOutlinedText의 inlineContent를 ImmutableMap으로 받아 공개 시그니처에 노출되므로 api로 둔다
            api(libs.kotlinx.immutable)
        }
        androidMain.dependencies {
            // 시스템 사진 선택기(PickVisualMedia)를 컴포지션에서 쓰기 위해 필요
            implementation(libs.androidx.activity.compose)
            // TimeWheelPicker의 Android 구현(휠 피커)에 필요. iOS는 시스템 UIDatePicker를 쓴다
            implementation(libs.wheelpicker)
        }
    }
}

compose.resources {
    // 아이콘 같은 공용 리소스를 다른 모듈에서 Res.drawable.xxx로 쓰려면 필요
    publicResClass = true
}
