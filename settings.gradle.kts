rootProject.name = "shelt-admin-panel"

pluginManagement {
    val nexusPluginsUrl = providers.gradleProperty("NEXUS_PLUGINS_URL")
        .orElse(providers.environmentVariable("NEXUS_PLUGINS_URL"))
        .orNull

    repositories {
        if (!nexusPluginsUrl.isNullOrBlank()) {
            maven(url = uri(nexusPluginsUrl))
        }

        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("android.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    val nexusMavenUrl = providers.gradleProperty("NEXUS_MAVEN_URL")
        .orElse(providers.environmentVariable("NEXUS_MAVEN_URL"))
        .orNull


    repositories {
        if (!nexusMavenUrl.isNullOrBlank()) {
            maven(url = uri(nexusMavenUrl))
        }

        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
                includeGroupByRegex("android.*")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
include(":desktopApp")
include(":shared")
include(":webApp")
