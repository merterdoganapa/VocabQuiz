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
        maven("https://jitpack.io")
    }
}

rootProject.name = "VocabQuiz"
include(":app")
include(":feature-auth")
include(":feature-splash")
include(":feature-main")
include(":core-network")
include(":core-navigation")
include(":core-data")
include(":feature-quiz")
include(":feature-flashcards")
