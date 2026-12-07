pluginManagement {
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

rootProject.name = "SpinWheel"
include(":app")
include(":core:data")
include(":core:datastore")
include(":core:ui")
include(":feature:home")
include(":core:designsystem")
include(":core:model")
include(":core:database")
include(":domain")
include(":build-logic:convention")
include(":feature:roulette")
include(":core:utils")
include(":core:exception")
include(":feature:touch")
include(":feature:party")
