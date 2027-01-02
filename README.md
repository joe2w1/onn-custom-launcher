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

## EchoStreamTV companion APK (optional)

EchoStreamTV is pinned as a default favorite. These **opt-in** Gradle tasks download its latest Android release and install it next to the launcher. They are never part of `assembleDebug`, so normal builds work offline and without access to the private EchoStreamTV repo.

Prerequisite: the [GitHub CLI](https://cli.github.com/), logged in (`gh auth login`) with access to the EchoStreamTV repo.

```sh
./gradlew fetchEchoStreamTV      # download latest *-android.apk into companion/ (git-ignored)
./gradlew installEchoStreamTV    # adb-install the APK already in companion/
./gradlew installAllDebug        # fetch + install EchoStreamTV, then install the launcher
```

- Pick a specific release: `-Pechostream.tag=v1.7.1` (default: latest)
- Use a different repo: `-Pechostream.repo=owner/name`
- Several devices connected? Set `ANDROID_SERIAL=<ip>:5555` first.
- The fetch checks that the APK's package is `com.echostream.tv` and deletes it otherwise.
- `INSTALL_FAILED_UPDATE_INCOMPATIBLE` means the installed copy was signed with a different key; `adb uninstall com.echostream.tv` (clears its data) and retry.

## Install & set as default launcher

_Exact `adb` commands to sideload, make this the default home app, and revert to the stock Google TV launcher will be added here._

## License

[MIT](LICENSE)
