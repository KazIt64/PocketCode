pluginManagement {
    repositories {
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "pocketcode-native"

include(":app")
include(":core")
include(":editor")
include(":terminal")
include(":linux")
include(":project")