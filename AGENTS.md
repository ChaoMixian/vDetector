# Repository Guidelines

## Project Structure & Module Organization
`vDetector` is a single-module Android app. The Gradle root contains shared build configuration in `build.gradle.kts`, `settings.gradle.kts`, and `gradle/libs.versions.toml`. App code lives under `app/`.

Primary source paths:
- `app/src/main/java/com/chaomixian/vdetector`: entry points and shared app logic.
- `app/src/main/java/com/chaomixian/vdetector/detection/*`: feature flows for `normal` and `accessibility_blocked`.
- `app/src/main/java/com/chaomixian/vdetector/components`, `model`, `service`, `ui/theme`, `utils`: reusable UI, data models, accessibility service code, theming, and helpers.
- `app/src/main/res`: strings, themes, XML configs, and launcher assets.
- `app/src/test` and `app/src/androidTest`: local JVM tests and device/instrumented tests.

## Build, Test, and Development Commands
- `./gradlew :app:compileDebugKotlin`: fast compile check for Kotlin and Compose sources.
- `./gradlew :app:assembleDebug`: build the debug APK.
- `./gradlew :app:testDebugUnitTest`: run local JVM unit tests.
- `./gradlew :app:connectedDebugAndroidTest`: run instrumented tests on a connected device or emulator.
- `./gradlew clean`: remove generated build outputs before a fresh build.

## Coding Style & Naming Conventions
Use Kotlin with 4-space indentation and standard Android Studio formatting. Keep class, object, enum, Activity, ViewModel, and Composable names in `PascalCase`; use `camelCase` for functions, properties, and state holders; keep resource names in `lower_snake_case` such as `accessibility_service_config.xml`.

Match the existing package layout under `com.chaomixian.vdetector`. Keep feature-specific code inside its detection package, and keep reusable UI in `components`. Prefer putting reusable text in `app/src/main/res/values/strings.xml` instead of duplicating literals.

## Testing Guidelines
Local tests use JUnit4 in `app/src/test`; instrumented tests use AndroidX JUnit/Espresso in `app/src/androidTest`. Name test files after the target class, for example `NormalDetectionViewModelTest.kt`. Add or update tests for behavior changes, especially around detection logic, risk classification, and accessibility-service interactions.

## Commit & Pull Request Guidelines
Git history is not available in this workspace, so follow a simple convention: short imperative commit subjects such as `Add blocked detection log view` or `Fix accessibility service state check`. Keep each commit focused on one change.

Pull requests should explain the user-visible impact, list validation steps (`:app:compileDebugKotlin`, `:app:testDebugUnitTest`), and include screenshots or screen recordings for Compose UI changes. Do not commit `build/`, `.gradle/`, or `local.properties`.
