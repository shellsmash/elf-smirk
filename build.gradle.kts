import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
val localIdePath = providers.gradleProperty("localIdePath").orNull

dependencies {
    testImplementation(libs.junit)

    intellijPlatform {
        if (localIdePath != null) {
            local(localIdePath)
        } else {
            // Replaces with the local Android Studio path.
            androidStudio("2026.2.3.1")
        }
        testFramework(TestFrameworkType.Platform)

        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("org.jetbrains.android")
        jetbrainsRuntime()
    }
}
