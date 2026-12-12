# DevaMax

Modern Android HD Video & Hi-Fi Audio Media Player built with Kotlin, Jetpack Compose, Media3 (ExoPlayer), and Room.

## Download APK

Anyone can download and install the Android APK directly from GitHub:

1. Open the **Releases** tab on the right side of this GitHub repository (or `/releases/latest`).
2. Download **`DevaMax.apk`** and install it on Android 7.0+ (API 24+).
3. Alternatively, download the build artifact from **Actions -> Build DevaMax APK** or use `.build-outputs/app-debug.apk` if present in the repository.

## Build Locally

```bash
./gradlew :app:assembleDebug
```

Output APK path:
`app/build/outputs/apk/debug/app-debug.apk`
