# Trivo-M — Android App

Native Android WebView wrapper for the Trivo-M on-demand cleaning experience.

## What this app does

- Launches a branded Trivo-M splash screen and native shell.
- Loads the bundled Trivo-M web app from `app/src/main/assets/www/index.html` for a fast, offline-capable, native-feeling experience.
- Keeps sign-in, booking, chat, and loyalty flows inside the app; opens unrelated external links in the appropriate app.
- Falls back to an offline error state with a retry button if the bundled experience cannot load.

## Project details

- **Package:** `com.meraki.hotels` (kept stable for existing installs)
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 35
- **Stack:** Kotlin, AndroidX, Material 3, WebView

## Build locally (Android Studio)

1. Open the `android/` folder in Android Studio.
2. Let Gradle sync finish.
3. Run on a device/emulator, or build an APK via **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Debug APK output:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

## Build with command line

Requires JDK 17 and the Android SDK:

```bash
cd android
gradle assembleDebug
```

## GitHub Actions

Push to GitHub or run **Actions > Build Android APK > Run workflow**. Download the `*-debug-apk` artifact when the build completes.

## Update the web experience

The app bundles a copy of the root site. After changing `index.html`, sync it in both places:

```bash
Copy-Item index.html bonvoy-app/index.html -Force
Copy-Item index.html android/app/src/main/assets/www/index.html -Force
```

Keep relative asset paths (`./favicon.svg`, `./site.webmanifest`) so the bundled copy works from Android assets.

## Release notes

- Configure a signing keystore and a release signing config before publishing.
- Update `versionCode` / `versionName` in `app/build.gradle.kts`.
- Set `REMOTE_URL` in `MainActivity.kt` if you switch to loading a hosted build.
