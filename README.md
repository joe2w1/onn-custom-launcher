# Onn Custom Launcher

A minimal, ad-free home screen launcher for the **Onn 4K Google TV** box (and other Android TV / Google TV devices), built with Kotlin and Jetpack Compose for TV.

> **Status:** early scaffold. The home UI, app grid, favorites (with EchoStreamTV pinned by default), and the VPN status hook are in progress.

## Features (planned)

- Registers as a `HOME` + `LEANBACK_LAUNCHER` activity so it can replace the stock launcher
- Dark 10-foot UI, navigable entirely with the D-pad / remote
- Favorites row (EchoStreamTV pinned by default) and a grid of all installed TV apps
- Pin, reorder, and hide apps
- Minimal top bar: clock, Wi-Fi and Settings shortcuts, and a placeholder for a future VPN status/toggle

## Requirements

| Tool | Version |
|---|---|
| JDK | 17+ (21 recommended), set via `JAVA_HOME` |
| Android SDK | Platform 37.1 (compile) and build-tools 36+, set via `ANDROID_HOME` |
| Gradle | Not needed; use the bundled wrapper (`gradlew`) |

## Build

```sh
./gradlew assembleDebug        # macOS / Linux / Git Bash
gradlew.bat assembleDebug      # Windows cmd / PowerShell
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Install & set as default launcher

_Exact `adb` commands to sideload, make this the default home app, and revert to the stock Google TV launcher will be added here._

## License

[MIT](LICENSE)
