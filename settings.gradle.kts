rootProject.name = "Proov"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":app:androidApp")
include(":app:shared")

include(
    ":core:common",
    ":core:crypto",
    ":core:designsystem",
    ":core:localstorage",
    ":core:navigation",
    ":core:network",
    ":core:trigger",
    ":core:model"
)
include(
    ":presentation:home:api",
    ":presentation:home:impl",
    ":presentation:crew:api",
    ":presentation:crew:impl",
    ":presentation:notification:api",
    ":presentation:notification:impl",
    ":presentation:mypage:api",
    ":presentation:mypage:impl",
    ":presentation:splash:api",
    ":presentation:splash:impl",
    ":presentation:auth:login:api",
    ":presentation:auth:login:impl",
    ":presentation:auth:signup:api",
    ":presentation:auth:signup:impl",
)
