pluginManagement {
  repositories {
    // NOTE: Google Maven (maven.google.com / dl.google.com) and Maven Central
    // are required to resolve Android Gradle Plugin, AndroidX, Hilt, Room,
    // Coil, Media3, SQLCipher, and other Android dependencies. They are
    // unreachable from this sandbox, so dependency resolution and compilation
    // cannot be verified here. On a machine with network access to those hosts
    // this file works unchanged.
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

dependencyResolutionManagement {
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "cloudvault"

include(":app")
include(":domain")
include(":data")
include(":core:model")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:settings")
include(":core:telegram")
include(":tdlib-bindings")
