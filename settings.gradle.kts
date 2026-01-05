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
        maven { url = uri("https://jitpack.io") }
    }
    // Temporarily commented out version catalog
    // versionCatalogs {
    //     create("libs") {
    //         from(files("${rootDir}/gradle/libs.versions.toml"))
    //     }
    // }
}

rootProject.name = "HabitTracker1"
include(":app")
 