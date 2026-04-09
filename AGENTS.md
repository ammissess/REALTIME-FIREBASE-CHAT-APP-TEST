# Repository Guidelines

## Project Structure & Module Organization
This repository is a single-module Android app. Root Gradle files live at the top level: `build.gradle.kts`, `settings.gradle.kts`, and `gradle/libs.versions.toml`. App code is under `app/`.

Source files live in `app/src/main/java/com/example/chatapprealtime`, grouped by responsibility:
- `app/di` for dependency wiring
- `app/navigation` for routes and nav host
- `core` for shared utilities and integrations
- `domain/model` and `domain/repository` for app contracts
- `feature_*` packages for UI state, routes, and view models

Resources are in `app/src/main/res`. Unit tests live in `app/src/test`, and instrumentation tests live in `app/src/androidTest`.

## Build, Test, and Development Commands
Use the Gradle wrapper from the repository root.

- `./gradlew assembleDebug` or `gradlew.bat assembleDebug`: build a debug APK
- `./gradlew testDebugUnitTest`: run local JVM unit tests
- `./gradlew connectedDebugAndroidTest`: run device/emulator instrumentation tests
- `./gradlew lint`: run Android lint checks

Run commands from the root so version catalogs and module paths resolve correctly.

## Coding Style & Naming Conventions
Write Kotlin with 4-space indentation and keep files focused on one class or UI entry point. Follow existing naming patterns:
- `PascalCase` for classes, composables, and files such as `ChatListRoute.kt`
- `camelCase` for methods, properties, and state fields
- feature packages prefixed with `feature_`

Prefer immutable UI state objects, keep shared helpers in `core`, and place repository interfaces in `domain/repository`. No formatter config is committed here, so use Android Studio’s Kotlin formatter and organize imports before submitting.

## Testing Guidelines
Use JUnit 4 for unit tests and AndroidX instrumentation tooling for device tests. Name test files after the subject under test, for example `ChatIdFactoryTest.kt`. Keep fast logic tests in `app/src/test` and UI or framework-dependent tests in `app/src/androidTest`.

## Commit & Pull Request Guidelines
Git history is not available in this workspace, so follow a conservative convention: short imperative commit subjects such as `Add chat room UI state handling`. Keep commits scoped to one change.

Pull requests should include a clear summary, testing notes (`testDebugUnitTest`, emulator run, or both), linked issues, and screenshots or recordings for Compose UI changes. Avoid committing local machine files or secrets; review changes to `local.properties` and `app/google-services.json` carefully.

Project: Android Kotlin realtime 1-1 chat app

Stack:
- Kotlin
- Jetpack Compose
- MVVM
- Hilt
- Coroutines + Flow
- Firebase Authentication
- Firebase Realtime Database
- Cloudinary
- Navigation Compose
- Coil
- Material 3

Rules:
- Work in small verified steps
- Do not refactor unrelated files
- Show files changed before editing
- Prefer minimal working implementation first
- Run Gradle build after each stage
- Do not store image binary in Firebase Realtime Database
- Store only Cloudinary URL/publicId/metadata in Firebase
- Use deterministic direct chatId = sortedUid1_sortedUid2

Verification:
- Run Gradle build for compile check
- Explain errors before fixing