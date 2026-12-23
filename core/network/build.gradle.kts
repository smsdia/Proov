import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
    alias(libs.plugins.proov.kmp.library)
    alias(libs.plugins.proov.kmp.serialization)
    alias(libs.plugins.buildkonfig)
}

// 서버 주소는 추적하지 않는 local.properties의 base.url로 주입한다
val baseUrl: String = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.reader()?.use(::load)
}.getProperty("base.url", "")

// CI에는 local.properties가 없으므로 빌드는 막지 않고, 실행 시 createHttpClient가 실패시킨다
if (baseUrl.isBlank()) {
    logger.warn("local.properties에 base.url이 없습니다. 앱 실행 시 HttpClient 생성이 실패합니다.")
}

buildkonfig {
    packageName = "com.proov.proov.core.network"
    defaultConfigs {
        buildConfigField(STRING, "BASE_URL", baseUrl)
    }
}

kotlin {
    android {
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            // HttpClient가 공개 API에 노출되므로 api로 전이한다
            api(libs.ktor.client.core)
            // 실패를 ProovException으로 바꿔 던지므로 data 모듈도 같은 타입을 본다
            api(projects.core.model)
            implementation(projects.core.crypto)
            implementation(libs.bundles.ktor.common)
            implementation(libs.kermit)
            implementation(libs.kotlinx.coroutines.core)
        }
        // 엔진은 HttpClient()가 클래스패스에서 자동으로 고르므로 expect/actual이 필요 없다
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
