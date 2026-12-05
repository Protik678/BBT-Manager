# BBT Manager (BuildBetter)

[![Android CI](https://github.com/Protik678/BBT-Manager/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Protik678/BBT-Manager/actions/workflows/android-ci.yml)
[![Official Website](https://img.shields.io/badge/Website-bbt--manager-0EA5E9)](https://bbt-manager.protikmondal453.workers.dev/)
[![Latest Release](https://img.shields.io/github/v/release/Protik678/BBT-Manager?label=Release&color=38BDF8)](https://github.com/Protik678/BBT-Manager/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Protik678/BBT-Manager/total?label=Downloads&color=22C55E)](https://github.com/Protik678/BBT-Manager/releases)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![Android API](https://img.shields.io/badge/Android-API%2026%2B-3DDC84.svg)](https://developer.android.com/about/versions/oreo)
[![Kotlin & NDK](https://img.shields.io/badge/Stack-Kotlin%20%7C%20C%2B%2B20%20NDK%2029-7F52FF.svg)](build.gradle.kts)

**BBT Manager** (`com.buildbetter.manager`) is an industrial-grade privileged environment for Android that runs on **ADB (`shell` UID 2000)** permissions, or on **root (`UID 0`)** when available. It maintains a background IPC server (`axeron_server`) and provides unrooted Magisk-style plugins with isolated WebUIs, an integrated **BBT Module Studio**, certificate-bound per-app privilege control, a Shizuku-compatible binder layer, **QuickShell**, and a verified system settings editor.

[简体中文](README_cn.md) · [Architecture](docs/ARCHITECTURE.md) · [Changelog](CHANGELOG.md) · [Security Policy](SECURITY.md) · [Contributing](CONTRIBUTING.md)

- **Official Portal & WebADB:** [bbt-manager.protikmondal453.workers.dev](https://bbt-manager.protikmondal453.workers.dev/)
- **Maintainer:** Protik Mondal (`MIKEY`) — BuildBetter (BBT), India
- **Repository:** [github.com/Protik678/BBT-Manager](https://github.com/Protik678/BBT-Manager)
- **Contact:** [protikmondal453@gmail.com](mailto:protikmondal453@gmail.com)
- **Community:** [Telegram (@BuildBetters)](https://t.me/BuildBetters) · [Support (@BuildBetterDEV)](https://t.me/BuildBetterDEV) · [YouTube (@bbtweaks)](https://youtube.com/@bbtweaks?si=Z07bLmCavpGu-wgg)

> **Security architecture:** Every client app receives scoped server access bound to its APK signing certificate and UID, immediately terminated on revocation. Clients built on pre-3.0 `axsh` APIs are rejected; `Shizuku-API` clients remain compatible. Plugin ZIPs are checked by `PluginArchiveValidator` against Zip Slip traversal prior to flashing. See [Security Policy](SECURITY.md) and [Security & Architecture](https://bbt-manager.protikmondal453.workers.dev/#/guide/security).

## What it is

BBT Manager (`com.buildbetter.manager`) starts its own server process, either as the `shell` user (through Wireless Debugging, a computer, browser WebADB, or another phone over OTG) or as `root`. The app, plugins, their WebUIs and the other apps you allow all work through that server. Most features need no root; with root they run with root's reach.

## Features

### Activation
- **Root**: start directly from the app.
- **Wireless Debugging** (Android 11+): pair and start on the device itself, without a computer. It waits for Wi-Fi, and switches developer options, USB debugging and wireless debugging on together.
- **TCP debugging**, with a configurable port.
- **Computer**: start it with one `adb shell` command.
- **Browser**: start it over USB from [bbt-manager.protikmondal453.workers.dev/#/activate](https://bbt-manager.protikmondal453.workers.dev/#/activate) in Chrome or Edge, without installing `adb`.
- **OTG**: use this phone as the computer and start BBT Manager on another phone over a USB cable.
- **Start as Shell**: run in shell mode even on a rooted device.
- **Start on boot**: root, or ADB on Android 11+ (experimental), through a service that waits for Wi-Fi and shows each step in a notification.
- An activation log streams each step, so a failure says where it stopped.

### Home
- Server status, how it was started (root, root as shell, or ADB) and whether it starts on boot.
- A signature badge (Match, Mismatch or Unverified) that says whether the running server was started by this BBT Manager, by its signing certificate rather than a package name; tap it for the details.
- A wakelock switch that keeps the server from being suspended.
- Device details: model, Android version, security patch, kernel, supported ABIs, SELinux context.
- An update notice when a newer release is out.

### Privilege
- Grant or deny BBT Manager access per app, with filters for installed, system and Shizuku-API apps.
- An app that isn't allowed yet asks through BBT Manager's permission dialog. A permission belongs to the app's signing certificate: the same app signed with another key, or another app that later gets its uid, is asked again.
- **Shizuku compatibility**: apps built on [Shizuku-API](https://github.com/RikkaApps/Shizuku-API) connect to BBT Manager without Shizuku running. Some older apps still require the Shizuku app to be installed (not running), and Settings warns you when it isn't.
- **Per-app detail**:
  - Force stop, clear cache, clear data, and uninstall (system apps for the current user).
  - Battery optimization, background activity, and enabling or disabling the app.
  - Special access as app-op modes (allow, foreground, ignore, deny, default): display over other apps, usage access, all files access, install unknown apps, alarms, and more.
  - Grant or revoke runtime and development permissions; every other permission is listed read-only.
  - The page refreshes when you come back, so changes made elsewhere show up.

### Plugins (unrooted modules)
Modules in the familiar Magisk/KernelSU layout, run by BBT Manager's server instead of a root daemon. See the [plugin docs](https://bbt-manager.protikmondal453.workers.dev/#/plugin/what-is-plugin).
- `module.prop`, `customize.sh`, `post-fs-data.sh`, `service.sh`, `system.prop`, `action.sh`, `uninstall.sh`, and `system/bin` (linked into `$AXERONXBIN`, which is on `PATH`).
- A full BusyBox (with Standalone Mode), `resetprop`, and the `AXERON`, `AXERONVER`, `AXERONDIR`, `AXERONBIN`, `AXERONXBIN` and `TMPDIR` environment variables.
- **WebUI** with a KernelSU-compatible `ksu` JavaScript API and BBT/Axeron JS APIs. Any plugin's WebUI can be pinned to the home screen with its own name and icon. A WebUI shows only the plugin's own pages: other sites open in the browser and can't reach those APIs.
- **Process lifecycle**: every process a plugin starts (from its scripts, its action or its WebUI) carries an `AXERON_PLUGIN=<id>` marker. Disabling or removing the plugin stops all of them, daemons included: SIGTERM first, SIGKILL after 3 seconds.
- `post-fs-data.sh` and `uninstall.sh` can block for 40 seconds at most; their output is kept in `$AXERONDIR/logs`.
- Plugins keep running when the server stops, unless you turn on **Stop plugins with the server**.
- Install several zips at once, filter and sort the list, and re-ignite from the page.
- **Developer mode** adds a card with the server's paths, version and plugin counts, as plugin scripts see them.

### QuickShell
- Run commands with the server's privileges (shell or root, depending on how it was started).
- Save commands and whole scripts as snippets, also from selected text anywhere in the app ("Save snippet" in the selection menu).
- Find in output, unlimited output, a key event blocker, and a compatibility mode that starts sessions through BusyBox.
- `axsh` brings the same privileges to a terminal app: run the manager's `libaxsh.so` with plain `sh` arguments (`axsh -c 'id'`), nothing to install in that app.

### Settings Editor
- Browse, search and edit the `system`, `secure` and `global` settings tables, and add or remove entries.
- **Quick Settings**: keep the values you change often in one list and switch them in one tap.

### Settings and appearance
- **AX-Stealth Mode**: apps you haven't allowed get no dialog and no answer, as if BBT Manager weren't installed, Shizuku clients included. You allow new apps from Privilege instead.
- Environment: the Shizuku intercept, stopping plugins with the server, and preferring the system's binaries over BusyBox on `PATH`.
- Start on boot, and re-ignite plugins every time the app reconnects to the server (by default only on the first connection after the server starts).
- Reset per mode (root, shell, or both).
- A theme that follows the system, dynamic color or a custom palette, and the app language (English, Indonesian, Chinese).
- Developer mode and WebView debugging for plugin WebUIs.

## Where things live

Root and shell mode each keep their own folder, so files made as root never block shell mode.

| Mode | Folder |
|---|---|
| Root | `/data/adb/axeron` |
| Shell | `/data/user_de/0/com.android.shell/axeron` |

Each one holds:

| Folder | Contents |
|---|---|
| `plugins/` | Installed plugins |
| `bin/` | BusyBox and the bundled tools, rebuilt on every start |
| `xbin/` | Links to the plugins' `system/bin` |
| `cache/` | `$TMPDIR` |
| `logs/` | Output of `post-fs-data.sh` and `uninstall.sh` |

Root mode used to live in `/data/user_de/0/android/axeron`; it moves to `/data/adb/axeron` automatically the first time the server starts as root.

## Requirements
- Android 8.0 (API 26) or newer.
- Wireless Debugging activation needs Android 11 or newer.

## Install

Download the latest universal Android APK directly from GitHub Releases or the official portal:

- **GitHub Releases (Direct APK):** [Download Latest Release (`v3.0.0.r513`)](https://github.com/Protik678/BBT-Manager/releases/latest)
  - Direct Universal APK (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`): [`BBT-Manager_v3.0.0.r513_30000-universal_2612050850.apk`](https://github.com/Protik678/BBT-Manager/releases/download/v3.0.0.r513/BBT-Manager_v3.0.0.r513_30000-universal_2612050850.apk)
  - SHA-256 Checksum: `9E3E405689B11E97FCDB25066A1870430FC75A290519307A1D9BBB786EC77729` (also published in [`SHA256SUMS.txt`](https://github.com/Protik678/BBT-Manager/releases/download/v3.0.0.r513/SHA256SUMS.txt))
- **Official Web Portal:** [bbt-manager.protikmondal453.workers.dev/#/download](https://bbt-manager.protikmondal453.workers.dev/#/download)
- **Telegram Channel:** [@BuildBetters](https://t.me/BuildBetters)

After installing, follow the [User Manual](https://bbt-manager.protikmondal453.workers.dev/#/guide/user-manual) to activate the server.

## Build

Prerequisites: **JDK 21**, Android SDK (`platforms;android-36`, `build-tools;36.0.0`, `ndk;29.0.14206865`, `cmake;3.22.1`).

Clone with the `api` submodule:
```bash
git clone --recurse-submodules https://github.com/Protik678/BBT-Manager.git
cd BBT-Manager
```

Run unit tests and build the debug APK:
```bash
# Linux / macOS
./gradlew :manager:testDebugUnitTest :manager:assembleDebug --no-daemon

# Windows PowerShell
.\gradlew.bat :manager:testDebugUnitTest :manager:assembleDebug --no-daemon
```

Install the debug build:
```bash
adb install -r manager/build/outputs/apk/debug/BBT-Manager_v*.apk
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for release signing setup (`local.properties`) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for full system design.

| Module | What it is |
|---|---|
| `manager` | Android app (`com.buildbetter.manager`), Jetpack Compose UI, Module Studio, QuickShell, Settings Editor, WebUI host |
| `server` | Privileged server (`axeron_server`), native C++ starter, `AxeronService`, `ShizukuServiceIntercept`, BusyBox & `resetprop` |
| `reignite` | Plugin igniter (`libaxreignite.so`), a dex executed in `app_process` to manage plugin lifecycles |
| `adb` | Native BoringSSL Wireless Debugging pairing and ADB client (`AdbClient`, `UsbAdbTransport`) |
| `api` *(submodule)* | `:aidl`, `:api`, `:provider`, `:shared`, `:server-shared`, and `:axsh` (`libaxsh.so`) |
| `website` / `cloudflare-worker-site` | VitePress documentation portal and browser-based WebUSB ADB activator |

## Documentation
Everything is on [bbt-manager.protikmondal453.workers.dev](https://bbt-manager.protikmondal453.workers.dev/):
- [What is BBT Manager?](https://bbt-manager.protikmondal453.workers.dev/#/guide/what-is-bbt-manager)
- [User manual](https://bbt-manager.protikmondal453.workers.dev/#/guide/user-manual)
- [Security & Architecture](https://bbt-manager.protikmondal453.workers.dev/#/guide/security)
- [Browser WebADB Activate](https://bbt-manager.protikmondal453.workers.dev/#/activate)
- [Plugins](https://bbt-manager.protikmondal453.workers.dev/#/plugin/what-is-plugin)
- [Re-ignite](https://bbt-manager.protikmondal453.workers.dev/#/plugin/re-ignite)
- [FAQ](https://bbt-manager.protikmondal453.workers.dev/#/guide/faq)

## Credits & Upstream Attribution
- **[AxManager](https://github.com/fahrez182/AxManager)** by FahrezRB: upstream Apache License 2.0 foundation that BBT Manager is forked from.
- **[Magisk](https://github.com/topjohnwu/Magisk)**: BusyBox, `resetprop`, and the module system that plugins are modelled on.
- **[Shizuku](https://github.com/RikkaApps/Shizuku) / [Shizuku-API](https://github.com/RikkaApps/Shizuku-API)**: the starting point and reference for Android IPC and ADB-based permissions.
- **[KernelSU](https://github.com/tiann/KernelSU) / [KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)**: inspiration for the UI and the WebUI.

## License
Licensed under the [Apache License 2.0](LICENSE). Third-party code, bundled binaries and libraries are listed with their licenses in [NOTICE](NOTICE).

BBT Manager is developed by Protik Mondal (MIKEY) under BuildBetter (BBT), and is not affiliated with Shizuku.
