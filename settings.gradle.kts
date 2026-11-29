pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "EasyTopup"

include(":app")
include(":baselineprofile")
include(":core:common")
include(":core:ui")
include(":core:prefs")
include(":core:network")
include(":shared:trnx")
include(":feature:auth")
include(":feature:topup")
include(":feature:trnxhistory")
include(":feature:profile")
