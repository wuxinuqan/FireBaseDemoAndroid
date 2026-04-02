# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Kotlin Android application named **FireBaseDemoAndroid** that uses Jetpack Compose for the UI. The project is configured with Firebase integration (google-services.json present in app/ directory) and uses Material3 design components.

### Build System

- **Build Tool**: Gradle (Kotlin DSL - *.gradle.kts files)
- **Dependency Management**: Version Catalog (gradle/libs.versions.toml)
- **Minimum SDK**: 24
- **Target SDK**: 35
- **Compile SDK**: 35

### Tech Stack

- **Language**: Kotlin 2.0.0
- **UI Framework**: Jetpack Compose with Compose BOM 2024.04.01
- **Material Design**: Material3
- **Architecture**: Single Activity with Compose components

### Key Directories

- `app/src/main/java/com/example/firebasedemoandroid/` - Main Kotlin source code
- `app/src/main/java/com/example/firebasedemoandroid/ui/theme/` - Compose theme configuration
- `app/src/test/` - Local unit tests
- `app/src/androidTest/` - Instrumented tests
- `gradle/libs.versions.toml` - Version catalog for dependency management

### Common Commands

```bash
# Build the project
./gradlew build

# Clean build artifacts
./gradlew clean

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Install debug APK to connected device
./gradlew installDebug
```

### Build Configuration Notes

- Project uses Maven mirror repositories (Aliyun) in settings.gradle.kts for faster builds in China
- Compose is enabled via `buildFeatures { compose = true }`
- Uses non-transitive R class: `android.nonTransitiveRClass=true`
- Kotlin code style is set to "official"

### Firebase Integration

- `google-services.json` is present in the app directory
- To add Firebase services, add dependencies in app/build.gradle.kts and apply the google-services plugin in the project-level build.gradle.kts
- Note: The google-services plugin is not currently applied in the build files

### Testing

- **Unit Tests**: JUnit 4.13.2 (local JVM tests)
- **Instrumented Tests**: JUnit 1.1.5 + Espresso 3.5.1
- **Compose Tests**: UI testing with Compose Test libraries
- Test runner: `androidx.test.runner.AndroidJUnitRunner`

### UI Structure

- The app follows a single-activity architecture
- `MainActivity.kt` is the entry point that sets up the Compose content
- Theme configuration is in `ui/theme/` directory with dynamic color support for Android 12+
- Edge-to-edge display is enabled via `enableEdgeToEdge()`
