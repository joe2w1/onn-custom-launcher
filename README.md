# Onn Custom Launcher

A minimal, ad-free home screen launcher for the **Onn 4K Google TV** box (and other Android TV / Google TV devices), built with Kotlin and Jetpack Compose for TV.

> **Status:** working debug build, tested on a Google TV emulator (`tv_1080p`, Android 14). Not yet verified on physical Onn hardware.

## Features

- Registers as a `HOME` + `LEANBACK_LAUNCHER` activity so it can replace the stock launcher
- Dark 10-foot UI, navigable entirely with the D-pad / remote (no touch-only controls)
- **Favorites** row with **EchoStreamTV** pinned first by default (a dimmed placeholder shows if it isn't installed)
- **All apps** grid of every installed TV app, updated live as apps are installed or removed
- Long-press **OK** or press **Menu** on any app: Open, Pin/Unpin, Move left/right, Hide, App info
- Settings → **Manage hidden apps** to bring hidden apps back
- Minimal top bar: clock, **VPN status chip** (placeholder for a future built-in VPN), Wi-Fi and Settings shortcuts

## Requirements

| Tool | Version |
|---|---|
| JDK | 17+ (21 recommended), set via `JAVA_HOME` |
| Android SDK | Platform 37.1 (compile) and build-tools 36+, set via `ANDROID_HOME` |
| Gradle | Not needed; use the bundled wrapper (`gradlew`) |
| adb | Android SDK `platform-tools` (on your `PATH`) |

## Build

```sh
./gradlew assembleDebug        # macOS / Linux / Git Bash
gradlew.bat assembleDebug      # Windows cmd / PowerShell
./gradlew testDebugUnitTest    # unit tests
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Install & set as default launcher

The commands below work the same in PowerShell, cmd, and Bash. Replace `192.168.1.50` with your box's IP address.

### 1. Enable adb on the Onn box

1. **Settings → System → About**, then click **Android TV OS build** 7 times until it says you're a developer.
2. **Settings → System → Developer options**, then turn on **USB debugging**. If your box also has **Wireless debugging**, turn that on too.
3. Find the box's IP address under **Settings → Network & Internet →** *(your network)*.

### 2. Connect from your computer

```sh
adb connect 192.168.1.50:5555
adb devices                      # should list 192.168.1.50:5555 as "device"
```

Approve the **Allow USB debugging?** prompt on the TV the first time (tick *Always allow*). If `adb devices` shows `unauthorized`, accept the prompt and run `adb connect` again.

> If your box only offers **Wireless debugging** (pairing code), use **Pair device with pairing code** on the TV and run `adb pair <ip>:<pairing-port>` with the code shown, then `adb connect <ip>:<port>` with the port on the Wireless debugging screen.

### 3. Sideload the launcher

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or build and install in one step with `./gradlew installDebug`. To also install the latest EchoStreamTV, use `./gradlew installAllDebug` (see [EchoStreamTV companion APK](#echostreamtv-companion-apk-optional)).

Check it launches before making it the default:

```sh
adb shell am start -n com.joe2w1.onnlauncher/.MainActivity
```

### 4. Make it the default home screen

Google TV sends the **Home** button to its own launcher (`com.google.android.apps.tv.launcherx`) even after another app becomes the default. You also have to **disable** the stock launcher. That's reversible, and no data is deleted.

```sh
adb shell cmd package set-home-activity com.joe2w1.onnlauncher/.MainActivity
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
```

Verify, then press **Home** on the remote:

```sh
adb shell cmd role get-role-holders android.app.role.HOME
# expected: com.joe2w1.onnlauncher
```

> **Before you disable the stock launcher:**
> - **Keep adb access working** (leave debugging on and note the IP). If the custom launcher ever misbehaves, adb is how you get the stock one back (step 5).
> - Anything built into the stock Google TV home screen (for example its recommendations) isn't available while it's disabled, and some system shortcuts that open it may do nothing. Test the things you rely on, and revert (step 5) if something you need breaks.
> - A system update may re-enable the stock launcher. If Home starts opening Google TV again, re-run the `pm disable-user` command.

### 5. Revert to the stock Google TV launcher

```sh
adb shell pm enable com.google.android.apps.tv.launcherx
adb shell cmd role add-role-holder android.app.role.HOME com.google.android.apps.tv.launcherx 0
adb shell cmd role get-role-holders android.app.role.HOME
# expected: com.google.android.apps.tv.launcherx
```

Press **Home**, and the stock Google TV home screen comes back. To remove the custom launcher completely, **revert first**, then:

```sh
adb uninstall com.joe2w1.onnlauncher
```

> ⚠️ Don't uninstall the custom launcher while the stock launcher is still disabled. The box would be left with no home screen (adb still works, so run step 5 to recover).

### Troubleshooting

| Symptom | Fix |
|---|---|
| Home still opens Google TV | Step 4's `pm disable-user` didn't run or was undone by an update. Re-run it. |
| `adb: no devices/emulators found` | Re-run `adb connect <ip>:5555`. Check the box and PC are on the same network and debugging is still on. |
| `more than one device/emulator` | Add `-s <ip>:5555` after `adb`, or set `ANDROID_SERIAL=<ip>:5555`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | An older copy was signed with a different key: `adb uninstall <package>` (clears its data) and install again. |
| EchoStreamTV shows twice | A debug build (`com.echostream.tv.debug`) is installed alongside the release. Only the release package is pinned by default; hide the debug one with **Menu → Hide**. |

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

## Customizing

- **Default favorites:** edit `app/src/main/java/com/joe2w1/onnlauncher/config/DefaultFavorites.kt`. Defaults are applied once, on first launch. Clear the launcher's data (`adb shell pm clear com.joe2w1.onnlauncher`) to re-apply them.
- **VPN integration (future phase):** implement `vpn/VpnController` (expose a `StateFlow<VpnState>` and `toggle()`, for example by wrapping an Android `VpnService`) and return it from `AppContainer.vpnController` in place of `NoOpVpnController`. The top-bar chip picks it up without any UI changes.

## Project layout

```
app/src/main/java/com/joe2w1/onnlauncher/
├── MainActivity.kt, LauncherApplication.kt, AppContainer.kt
├── config/DefaultFavorites.kt      # EchoStreamTV pinned by default
├── data/                           # installed-app query, favorites/hidden config, DataStore
├── ui/home/                        # HomeScreen, TopBar, VpnChip, FavoritesRow, AppGrid, AppCard, dialogs
├── ui/manage/ManageAppsScreen.kt   # restore hidden apps
├── ui/theme/                       # colors, typography, icons, overscan insets
└── vpn/                            # VpnController hook + NoOp placeholder
```

## License

[MIT](LICENSE)
