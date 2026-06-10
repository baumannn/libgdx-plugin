# libgdx-plugin

A collection of Gradle convention plugins for multi-platform [libGDX](https://libgdx.com/) projects written in Kotlin. Each plugin configures a specific platform target so individual subprojects stay lean.

## Plugins

| Plugin ID | Platform | What it sets up |
|---|---|---|
| `libgdx.core` | Shared core | Kotlin/JVM + serialization, libGDX + KTX dependencies, JUnit/Kotest/MockK for tests |
| `libgdx.desktop` | Desktop (LWJGL3) | LWJGL3 backend, fat-jar `dist` task, cross-platform native distributions via [Construo](https://github.com/fourlastor-jams/construo) |
| `libgdx.android` | Android | Android application plugin, native `.so` extraction, `run` task via ADB |
| `libgdx.ios` | iOS | RoboVM plugin, signing/provisioning config |
| `libgdx.teavm` | Web (TeaVM) | TeaVM backend, `buildJavaScriptAndRun` transpile task |

## Usage

Add the plugin project as an `includeBuild` in your game's `settings.gradle.kts`:

```kotlin
pluginManagement {
    includeBuild("../libgdx-plugin")
}
```

Then apply the relevant plugin in each subproject:

```kotlin
// core/build.gradle.kts
plugins {
    id("libgdx.core")
}

// desktop/build.gradle.kts
plugins {
    id("libgdx.desktop")
}

libgdxDesktop {
    mainClass = "com.example.game.desktop.DesktopLauncher"
    appName = "MyGame"
}

// android/build.gradle.kts
plugins {
    id("libgdx.android")
}

// ios/build.gradle.kts
plugins {
    id("libgdx.ios")
}

libgdxIos {
    mainClass = "com.example.game.ios.IOSLauncher"
    isIosSkipSigning = true // for simulator builds
}

// web/build.gradle.kts
plugins {
    id("libgdx.teavm")
}

libgdxTeaVm {
    mainClass = "com.example.game.web.WebLauncher"
}
```

## Dependency versions

Versions are centralized in `LibGdxVersions.kt`:

| Library | Version |
|---|---|
| libGDX | 1.14.2 |
| KTX | 1.13.1-rc1 |
| gdx-teavm | 1.5.6 |
| Kotlin | 2.4.0 |
| kotlinx-serialization | 1.9.0 |
| JUnit Jupiter | 6.1.0 |
| Kotest | 6.1.11 |
| MockK | 1.14.11 |

## Desktop distribution

The `libgdx.desktop` plugin pre-configures Construo targets for Linux x64, macOS ARM64 (Apple Silicon), macOS x64, and Windows x64. Run `./gradlew :desktop:dist` for a fat JAR or the Construo tasks for self-contained native packages.

## Requirements

- JDK 17+
- Gradle 8+
- For Android: Android SDK with `sdk.dir` set in `local.properties` or `ANDROID_SDK_ROOT` env var
