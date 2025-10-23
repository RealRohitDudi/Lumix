# Lumix Developer Guide

## Setup

-   Android Studio Hedgehog or newer
-   JDK 17+
-   Latest stable Kotlin and Android Gradle Plugin
-   Clone repo and open `/lumix` in Android Studio

## Updating Dependencies

-   Check Maven Central for latest versions
-   Update `app/build.gradle.kts` and module build files
-   Keep Media3 versions consistent across modules

## Adding Features/Modules

-   Add new modules under `/modules` or `/features`
-   Update `settings.gradle.kts` to include new modules
-   Add a README.md in each new module/feature directory

## MVP Flow

1. MainActivity: Import video via file picker
2. EditorActivity: Preview, trim, export
3. EditorViewModel: Handles trim/export logic

## Testing

-   Run unit tests in `/app/src/test`
-   Manual test on Android 12+ device

## Future Expansion

-   Add features in `/features` (filters, transitions, etc.)
-   Use modular architecture for scalability

## Contribution

-   Follow Clean Architecture and MVVM
-   Use Hilt for DI, Coroutines/Flow for async
-   Document new modules/features in `/docs`
