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

rootProject.name = "VocabQuiz"
include(":app")
include(":feature-auth")
include(":feature-splash")
include(":common-utils")
include(":feature-main")
include(":core-model")
include(":data-remote")
include(":data-local")
include(":core-network")
include(":core-navigation")
