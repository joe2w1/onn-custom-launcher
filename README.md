# Onn Custom Launcher

A minimal, ad-free home screen launcher for the **Onn 4K Google TV** box (and other Android TV / Google TV devices), built with Kotlin and Jetpack Compose for TV.

> **Status:** signed release build in daily use on an **onn 4K Pro** (Google TV, Android 14); also tested on a Google TV emulator.

## Features

- Takes over the remote's **Home** button on Google TV through a small, opt-in accessibility service (hold **Home** still opens the Google TV panel)
- Also registers as a `HOME` + `LEANBACK_LAUNCHER` activity, for Android TV devices that let you pick a default home app
- Dark 10-foot UI, navigable entirely with the D-pad / remote (no touch-only controls)
- **Favorites** row with **EchoStreamTV** pinned first by default (a dimmed placeholder shows if it isn't installed)
- **All apps** grid of every installed TV app, updated live as apps are installed or removed
- Long-press **OK** or press **Menu** on any app: Open, Pin/Unpin, Move left/right, Hide, App info
- Settings → **Manage hidden apps** to bring hidden apps back; Settings → **Home button** shows whether the Home takeover is on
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
./gradlew assembleRelease      # signed release build (see "Release signing"); macOS / Linux / Git Bash
gradlew.bat assembleRelease    # same, Windows cmd / PowerShell
./gradlew assembleDebug        # debug build
./gradlew testDebugUnitTest    # unit tests
```

| Build | APK | App ID | Use |
|---|---|---|---|
| Release | `app/build/outputs/apk/release/app-release.apk` | `com.joe2w1.onnlauncher` | The one to use day to day. Shrunk with R8 and signed with your release key. |
| Debug | `app/build/outputs/apk/debug/app-debug.apk` | `com.joe2w1.onnlauncher.debug` | Development. Installs **next to** the release build (shown as "Onn Launcher (debug)") instead of replacing it. |

Without a release key, `assembleRelease` still succeeds but produces `app-release-unsigned.apk`, which Android won't install.

### Release signing

Android only installs an update if it's signed with the **same key** as the installed copy. Create one key and keep it forever.

1. Create a keystore **outside the repo** (you'll be asked for a password):

   ```sh
   keytool -genkeypair -keystore ~/.android-keys/onn-launcher-release.jks -storetype PKCS12 -alias onn-launcher -keyalg RSA -keysize 4096 -validity 10950 -dname "CN=<your name>"
   ```

   Everyone who installs the APK can read the `-dname` text, so leave out email addresses and other personal details.

2. Create `keystore.properties` in the repo root. It's git-ignored; never commit it:

   ```properties
   storeFile=C:/Users/<you>/.android-keys/onn-launcher-release.jks
   storePassword=<password>
   keyAlias=onn-launcher
   keyPassword=<password>
   ```

   For PKCS12 keystores, `keyPassword` is the same as `storePassword`. Use forward slashes in the path, even on Windows.

3. Check the signature: `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk`

**Environment variables** `ONN_KEYSTORE_FILE`, `ONN_KEYSTORE_PASSWORD`, `ONN_KEY_ALIAS` and `ONN_KEY_PASSWORD` override the file (for CI).

> ⚠️ **Back up the `.jks` file and `keystore.properties` together** (for example, as attachments in your password manager). If you lose either one, future builds can't update the installed launcher. You'd have to uninstall it first, which resets favorites and hidden apps and turns off the Home-button service.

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
adb install -r app/build/outputs/apk/release/app-release.apk
```

Or build and install in one step with `./gradlew installRelease`. To also install the latest EchoStreamTV, use `./gradlew installAllRelease` (see [EchoStreamTV companion APK](#echostreamtv-companion-apk-optional)).

> **`INSTALL_FAILED_UPDATE_INCOMPATIBLE`?** The installed copy was signed with a different key (for example, an older build signed with the debug key). Uninstall it first with `adb uninstall com.joe2w1.onnlauncher`; this resets favorites and hidden apps. Then install again and redo step 4.

Check it launches before making it the default:

```sh
adb shell am start -n com.joe2w1.onnlauncher/.MainActivity
```

### 4. Make the Home button open the launcher

On Google TV, a third-party app **can't reliably become the system home screen**:
- setting it as the default (`cmd package set-home-activity`) is accepted but ignored;
- disabling the stock launcher (`launcherx`) makes things worse on real hardware. On an onn 4K Pro, Google's setup app jumps in with a recovery screen that relaunches itself in a loop, leaving the remote unresponsive. **Don't disable `launcherx`.**

Instead, the launcher includes an accessibility service, **Onn Launcher Home button**, that catches the remote's **Home** press and opens the launcher. Nothing in Google TV is disabled or changed.

| Press | Result |
|---|---|
| **Home** | Opens Onn Launcher (and jumps back to the top if it's already open) |
| Hold **Home** | Opens the Google TV panel (Wi-Fi, Bluetooth, all settings), the same as stock |
| Any other button | Passed through untouched |

After a reboot, Google TV's home screen shows first and Onn Launcher opens on its own a moment later, once Android starts the service.

**What the service can access:** Android passes an accessibility service that filters keys every remote button press. This one only acts on **Home**, doesn't log or store key presses, and has no network access. It also can't read screen content (`canRetrieveWindowContent="false"`). See `homekey/HomeKeyService.kt`.

First check that no other accessibility services are on:

```sh
adb shell settings get secure enabled_accessibility_services
# expected: null  (if it prints something else, see "Other accessibility services" below)
```

Turn the service on:

```sh
adb shell settings put secure enabled_accessibility_services com.joe2w1.onnlauncher/com.joe2w1.onnlauncher.homekey.HomeKeyService
adb shell settings put secure accessibility_enabled 1
```

These commands are for the release build. To try the Home button with a **debug** build, use `com.joe2w1.onnlauncher.debug/com.joe2w1.onnlauncher.homekey.HomeKeyService` instead. Turn on only one of the two at a time, since both would react to Home.

Press **Home** on the remote; Onn Launcher opens. In the launcher, **Settings → Home button** shows **On**.

> **Without adb:** on the box, go to **Settings → System → Accessibility**, scroll to the **Services** section at the bottom, and switch on **Onn Launcher Home button**. For sideloaded apps, Android may block this with a "restricted setting" message; the adb commands above always work.
>
> **Other accessibility services:** if the first command printed a list, keep it and add ours to the end with a `:`, for example
> `adb shell settings put secure enabled_accessibility_services com.example/.SomeService:com.joe2w1.onnlauncher/com.joe2w1.onnlauncher.homekey.HomeKeyService`.
> Note down the original list; you'll need it to revert.

### 5. Revert to stock Google TV behavior

Turn the service off (if it was the only accessibility service):

```sh
adb shell settings delete secure enabled_accessibility_services
adb shell settings put secure accessibility_enabled 0
```

If other services were on before step 4, put back the original list instead: `adb shell settings put secure enabled_accessibility_services <original list>`. Alternatively, switch it off under **Settings → System → Accessibility**.

**Home** opens the stock Google TV home screen again. Onn Launcher stays installed and can still be opened from the apps list. To remove it completely:

```sh
adb uninstall com.joe2w1.onnlauncher
```

Uninstalling also removes the service, so Home goes back to stock automatically.

### Troubleshooting

| Symptom | Fix |
|---|---|
| Home still opens Google TV | Check **Settings → Home button** in the launcher. If it says **Off**, re-run step 4. Android turns the service off when the app is **force-stopped** (including **Force stop** in App info), crashes repeatedly, or is reinstalled with a different signing key. |
| Remote stops responding; a blank Google setup screen keeps reappearing | The stock launcher was disabled (the old version of these instructions said to do that). Re-enable it: `adb shell pm enable com.google.android.apps.tv.launcherx`, then `adb shell cmd role add-role-holder android.app.role.HOME com.google.android.apps.tv.launcherx 0`. |
| Testing with `adb shell input keyevent KEYCODE_HOME` opens Google TV | Expected: keys injected with `input keyevent` skip accessibility services. Use the real remote. |
| `adb: no devices/emulators found` | Re-run `adb connect <ip>:5555`. Check the box and PC are on the same network and debugging is still on. |
| `more than one device/emulator` | Add `-s <ip>:5555` after `adb`, or set `ANDROID_SERIAL=<ip>:5555`. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | An older copy was signed with a different key: `adb uninstall <package>` (clears its data) and install again. |
| "Onn Launcher (debug)" shows in the app grid | A debug build is installed next to the release build. Hide it with **Menu → Hide**, or `adb uninstall com.joe2w1.onnlauncher.debug`. |
| EchoStreamTV shows twice | A debug build (`com.echostream.tv.debug`) is installed alongside the release. Only the release package is pinned by default; hide the debug one with **Menu → Hide**. |

## EchoStreamTV companion APK (optional)

EchoStreamTV is pinned as a default favorite. These **opt-in** Gradle tasks download its latest Android release and install it next to the launcher. They are never part of `assembleDebug`, so normal builds work offline and without access to the private EchoStreamTV repo.

Prerequisite: the [GitHub CLI](https://cli.github.com/), logged in (`gh auth login`) with access to the EchoStreamTV repo.

```sh
./gradlew fetchEchoStreamTV      # download latest *-android.apk into companion/ (git-ignored)
./gradlew installEchoStreamTV    # adb-install the APK already in companion/
./gradlew installAllRelease      # fetch + install EchoStreamTV, then install the signed release launcher
./gradlew installAllDebug        # same, with the debug launcher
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
├── homekey/                        # Home-button accessibility service, decision logic, status check
├── ui/home/                        # HomeScreen, TopBar, VpnChip, FavoritesRow, AppGrid, AppCard, dialogs
├── ui/manage/ManageAppsScreen.kt   # restore hidden apps
├── ui/theme/                       # colors, typography, icons, overscan insets
└── vpn/                            # VpnController hook + NoOp placeholder
```

## License

[MIT](LICENSE)
