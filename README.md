# AndroidStudioPreviewExporter

[![Twitter Follow](https://img.shields.io/badge/follow-%40JBPlatform-1DA1F2?logo=twitter)](https://twitter.com/JBPlatform)
[![Developers Forum](https://img.shields.io/badge/JetBrains%20Platform-Join-blue)][jb:forum]

> **Work in Progress / Still in Testing:** `AndroidStudioPreviewExporter` is actively under development and testing. Preview surface discovery, image extraction, and scale normalization rely on IDE preview internals that may behave differently across Android Studio versions and are subject to change.

## Overview

This repository implements an Android Studio / IntelliJ Platform plugin (`QuickExportAction`) designed to export already-rendered preview images from the active preview surface into a user-selected folder at normal (1.0x) size without requiring an external CLI.

Currently, the plugin is **still in testing**—expect rough edges, version-specific preview panel behavior, and ongoing iteration as capture accuracy and edge cases are verified.

## What It Does (In Testing)

Instead of invoking external CLI tools or taking raw zoomed viewport screenshots, the action attempts to:
1. Prompt for an output folder and locate rendered preview surfaces/scene views in the active editor or tool windows.
2. Extract rendered bitmaps (or fall back to painting the preview component) and normalize scale back toward normal size.
3. Save individual `.png` files into the chosen directory and refresh the file system.

## Version Compatibility

| Item | Details |
| --- | --- |
| **Tested Android Studio version** | **Android Studio Rabbit 3** |
| **Configured build target** | Local Android Studio install via `local("/Applications/Android Studio.app")` in `build.gradle.kts` (`intellijIdea("2026.2.4")` is currently commented out) |
| **Pinned build range** | Not yet set (`sinceBuild` / `untilBuild` are not configured in `build.gradle.kts` or `src/main/resources/META-INF/plugin.xml`) |
| **Required platform/plugins** | `com.intellij.modules.platform`, `org.jetbrains.android`, `org.jetbrains.kotlin` |
| **Kotlin plugin mode** | K2 supported (`<supportsKotlinPluginMode supportsK2="true"/>`) |

> [!NOTE]
> Because preview extraction relies on internal Android Studio preview APIs and no `sinceBuild`/`untilBuild` bounds are pinned yet, other Android Studio versions may work differently or fail to locate preview surfaces.

## Installation (Android Studio)

### 1. Build the plugin from source

Ensure `build.gradle.kts` points to your local Android Studio installation if you are not on macOS or if Android Studio is installed in a different path:

```kotlin
local("/Applications/Android Studio.app")
```

Then build the distributable plugin archive:

- **macOS / Linux:**
  ```bash
  ./gradlew buildPlugin
  ```
- **Windows:**
  ```bat
  gradlew.bat buildPlugin
  ```

The generated archive will be in `build/distributions/`, named `AndroidStudioPreviewExporter-<version>.zip` (currently `AndroidStudioPreviewExporter-1.0.0-SNAPSHOT.zip`).

### 2. Install from disk in Android Studio

1. Open Android Studio.
2. Go to **Settings** (or **Android Studio → Settings** on macOS) → **Plugins**.
3. Click the gear icon (**⚙**) and select **Install Plugin from Disk...**.
4. Choose `build/distributions/AndroidStudioPreviewExporter-1.0.0-SNAPSHOT.zip`.
5. Click **OK** and restart Android Studio when prompted.

## Usage

After installing and restarting Android Studio, open a file with rendered previews and look for the download/export icon in the main toolbar (right side, next to the device selector):

![Quick Export icon in the Android Studio toolbar](./img.png)

The plugin also attempts to inject the same export action (`QuickExportAction`) into active preview (`SceneView`) toolbars via `PreviewToolbarStartupActivity`. Clicking the icon prompts you to choose an output folder where rendered previews are saved as `.png` files.

## Plugin structure

A generated project contains the following content structure:

```
.
├── .run/                   Predefined Run/Debug Configurations
├── gradle
│   ├── wrapper/            Gradle Wrapper
│   ├── libs.versions.toml  Version catalog
├── src                     Plugin sources
│   └── main
│       ├── kotlin/         Kotlin production sources
│       └── resources/      Plugin resources
│           ├── META-INF/   Plugin configuration file and logo
│           └── messages/   Message bundles
├── .gitignore              Git ignoring rules
├── build.gradle.kts        Gradle build configuration
├── gradle.properties       Gradle configuration properties
├── gradlew                 *nix Gradle Wrapper script
├── gradlew.bat             Windows Gradle Wrapper script
├── README.md               This file
└── settings.gradle.kts     Gradle project settings
```

In addition to the configuration files, the most crucial part is the `src` directory, which contains our implementation
and the manifest for our plugin – [plugin.xml][file:plugin.xml].

> [!NOTE]
> To use Java in your plugin, create the `/src/main/java` directory.

The plugin logo is placed in `src/main/resources/META-INF/pluginIcon.svg`. See [Plugin Logo][docs:logo] for more
information and logo requirements.

## Build script

The [build.gradle.kts][file:build.gradle.kts] is the core of the project definition. It applies three Gradle plugins:

| Plugin                            | Description                                                                      |
|-----------------------------------|----------------------------------------------------------------------------------|
| `org.jetbrains.kotlin.jvm`        | Adds Kotlin support                                                              |
| `org.jetbrains.changelog`         | Simplifies patching the [CHANGELOG.md][file:CHANGELOG.md] file                   |
| `org.jetbrains.intellij.platform` | The [IntelliJ Platform Gradle Plugin][docs:intellij-platform-gradle-plugin-docs] |

The `intellijPlatform` dependencies block configures the target/sandbox IDE and testing framework (for example, pointing `local(...)` at an Android Studio installation when running `:runIde` against Android Studio):

```kotlin
intellijIdea("2026.2.4")
```

See [Target Versions][docs:target-version] for more information.

The `intellijPlatform` dependencies block also contains a dependency on the platform testing framework:

```kotlin
testFramework(TestFrameworkType.Platform)
```

See [Testing][docs:testing] for more information

## Plugin configuration file

The plugin configuration file is a [plugin.xml][file:plugin.xml] file located in the `src/main/resources/META-INF`
directory. It provides general information about the plugin, its dependencies, extensions, and listeners.

You can read more about this file in the [Plugin Configuration File][docs:plugin.xml] section of our documentation.

### Plugin ID and name

Generated plugin ID and name may require adjustment.

These values are generated based on _Group ID_ and _Artifact ID_ provided in the IDE Plugin wizard. It is recommended to
review `<id>` and `<name>` elements in the plugin.xml file, and adjust them if needed.

Please note that Gradle properties `rootProject.name` and `project.group` don't need to match the `<id>` and `<name>`
elements. There is no IntelliJ Platform-related reason they should as they serve different functions.

## Predefined Run/Debug configurations

Within the default project structure, there is a `.run` directory provided containing predefined *Run/Debug
configurations* that expose corresponding Gradle tasks:

| Configuration name  | Description                                                                                                                                                                           |
|---------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Run IDE with Plugin | Runs [`:runIde`][docs:intellij-platform-gradle-plugin-runIde] IntelliJ Platform Gradle Plugin task. Use the *Debug* icon for plugin debugging.                                        |
| Run Tests           | Runs [`:check`][gradle:lifecycle-tasks] Gradle task.                                                                                                                                  |
| Run Verifications   | Runs [`:verifyPlugin`][docs:intellij-platform-gradle-plugin-verifyPlugin] IntelliJ Platform Gradle Plugin task to check the plugin compatibility against the specified IntelliJ IDEs. |

> [!NOTE]
> You can find the logs from the running task in the `idea.log` tab.
