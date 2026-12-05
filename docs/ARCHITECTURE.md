# BBT Manager Architecture

BBT Manager (`com.buildbetter.manager`) is a multi-module Android application and privileged IPC system built on **Kotlin / Jetpack Compose**, **Java**, **JNI / C++20 (NDK 29)**, and **VitePress / WebUSB**.

## 1. Repository & Module Topology

| Module / Directory | Responsibility |
|---|---|
| `manager/` | Android application (`com.buildbetter.manager`), Jetpack Compose UI, `ModuleStudioEngine`, `PluginArchiveValidator`, QuickShell, Settings Editor, and WebUI host (`WebUIActivity`). |
| `server/` | Privileged background daemon (`axeron_server`), native starter (`starter.cpp`, `selinux.cpp`, `cgroup.cpp`), `AxeronService`, `AxeronClientManager`, `ShizukuServiceIntercept`, and bundled `libbusybox.so` / `libresetprop.so` (`arm64-v8a`, `armeabi-v7a`, `x86_64`). |
| `adb/` | Native C++ BoringSSL pairing (`adb_pairing.cpp`) and Kotlin ADB protocol client (`AdbClient`, `AdbPairingClient`, `AdbMdns`, `UsbAdbTransport`, `AdbWifiGate`). |
| `reignite/` | Plugin lifecycle igniter (`libaxreignite.so`), executed via `app_process` (`Igniter.kt`, `SystemProp.kt`) to start/stop module scripts and system properties. |
| `api/` *(git submodule)* | Sub-modules `:aidl`, `:api`, `:provider`, `:shared`, `:server-shared`, and `:axsh` (`libaxsh.so` terminal bridge and Shizuku-compatible IPC contracts). |
| `plugins/` | Reference plugin structure (`test_function`) and packaging helper (`build.py`). |
| `website/` | VitePress multilingual documentation site with browser-based WebUSB activation (`WebActivate.vue`) and GitHub Releases integration (`DownloadRelease.vue`). |
| `cloudflare-worker-site/` | Static/bundled portal assets (`rolldown.config.mjs` + WebADB IIFE bundle) served at `bbt-manager.protikmondal453.workers.dev`. |
| `fastlane/` | Android app store metadata and automated release changelog storage. |

## 2. Privilege & IPC Boundaries

```text
+-------------------------------------------------------------------+
|                        BBT Manager App                            |
|  UI (Compose)  |  Module Studio  |  QuickShell  |  WebUI Host     |
+--------+---------------+----------------+--------------+----------+
         |               |                |              |
         | Binder / AIDL |                |              | JS Bridge
         v               v                v              v
+-------------------------------------------------------------------+
|                   Privileged Server (axeron_server)               |
|   Shell Mode (UID 2000 via ADB/WebUSB/OTG)  OR  Root Mode (UID 0) |
|   - AxeronService & AxeronClientManager (cert + UID verification) |
|   - ShizukuServiceIntercept (Shizuku-API compatibility layer)     |
|   - AxshServer (authorized terminal & external app command relay) |
+--------+---------------------------------------+------------------+
         |                                       |
         | app_process (libaxreignite.so)        | AXERON_PLUGIN=<id>
         v                                       v
+-----------------------+             +-----------------------------+
|  Module Lifecycle     |             |  BusyBox & resetprop        |
|  post-fs-data / svc   |             |  Scoped bin/ & xbin/ PATH   |
+-----------------------+             +-----------------------------+
```

### Mode Isolation
Root and Shell modes maintain strictly separated runtime directories so root-owned artifacts never block non-root ADB execution:

| Mode | Runtime Directory |
|---|---|
| Root (`UID 0`) | `/data/adb/axeron` |
| Shell (`UID 2000`) | `/data/user_de/0/com.android.shell/axeron` |

Each runtime directory stores `plugins/`, `bin/` (BusyBox & tools rebuilt on startup), `xbin/` (plugin `system/bin` symlinks), `cache/` (`$TMPDIR`), and `logs/`.

## 3. Activation Engine State Machine

`ActivateViewModel` models server startup and connection health as an 8-state lifecycle:

`Disconnected` -> `Pairing` -> `Connecting` -> `Connected` -> `Starting Server` -> `Server Running`, with explicit error/recovery transitions to `Connection Lost` (monitored via `ConnectivityManager.NetworkCallback` for Wi-Fi loss) and `Activation Failed`.

## 4. Security Controls

1. **Signing Certificate Binding:** Client access decisions are bound to the caller's APK signing certificate digest and UID; re-signed or recycled-UID apps require re-authorization.
2. **Zip Slip Prevention:** `PluginArchiveValidator` inspects every archive entry before extraction, rejecting path traversal (`..`), backslashes, and absolute paths.
3. **WebUI Sandboxing:** `WebUIActivity` isolates plugin assets to dedicated virtual origins (`ax://plugin.local`, `bbt://plugin.local`) and blocks third-party sites from accessing `ksu`, `Axeron`, or `BBT` JavaScript bridges.
