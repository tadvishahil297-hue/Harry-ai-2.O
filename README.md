# HARRY AI 2.0

Android personal-assistant app starter built with Kotlin and Jetpack Compose.

## Current foundation
- Dark purple / lavender visual theme based on the supplied 15-page UI reference.
- Login / guest entry screen.
- Home dashboard.
- Animated assistant screen.
- Chat and image-prompt UI shell.
- Settings and live-recording animation preview.
- App branding: **HARRY AI 2.0** — Design by Shahil.

## Build
Open this repository in Android Studio (JDK 17, Android SDK 35), allow Gradle sync, then run the `:app` configuration on an Android device or emulator.

## Not yet connected
This is the first UI foundation commit, not a finished AI assistant or APK. Authentication, an AI backend/API, image generation provider, text-to-speech, speech recognition, a dedicated always-on wake-word engine, Android default-assistant integration, and persistent settings still require implementation and testing. The supplied PDF itself leaves wake-word matching and image generation as future work.

Never put API keys in source control. Use a backend or local secure configuration for secrets.

## Target
TECNO Spark 50 5G / Android 16; test on device before release.
