# Android Timer App

A minimalist timer application for Android with an iOS 26-inspired liquid glass UI.

## Features

- **Countdown Timer** — Set hours, minutes, and seconds with a sleek picker
- **Glass Morphism UI** — Translucent cards, gradient backgrounds, animated orbs
- **Smooth Animations** — Rotating progress ring, floating background orbs, button transitions
- **Simple Controls** — Play, pause, and reset with glass-styled buttons

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **MVVM** architecture with ViewModel + StateFlow
- **Edge-to-edge** layout with transparent system bars
- **Gradle Kotlin DSL**

## Screenshots

> Dark gradient background with floating luminous orbs, a translucent glass circle displaying `HH:MM:SS`, animated progress ring, and glass-styled controls.

## Build

```bash
# Debug APK
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## CI/CD

GitHub Actions workflow (`.github/workflows/build.yml`) builds a debug APK on every push to `main` and on pull requests. The APK is uploaded as a downloadable artifact.

## License

MIT
