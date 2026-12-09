pluginManagement {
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

rootProject.name = "Vyra"

include(":core-ui")
include(":core-data")
include(":feature-auth")
include(":feature-live")
include(":app-mobile")
include(":app-tv")
