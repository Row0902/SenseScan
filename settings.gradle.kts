pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SenseScan"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":core:design-system")
include(":guidance-core")
include(":feedback-android")
include(":scanner-android")
include(":ui-android")
include(":app")
