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

rootProject.name = "MLord"

include(
    ":app",
    ":core:designsystem",
    ":core:common",
    ":domain",
    ":data",
    ":feature:history",
    ":feature:library",
    ":feature:feed",
    ":feature:settings",
    ":feature:details",
    ":feature:search",
)
