# BBT Manager (BuildBetter) — Build, Feature & Testing Report

## 1. Project Identity & Licensing
- **Application Name:** BBT Manager
- **Brand:** BuildBetter (BBT)
- **Application ID:** `com.buildbetter.manager` (side-by-side installable alongside `frb.axeron.manager`)
- **Version:** `v3.0.0.r513` (`versionCode = 30000`)
- **Upstream Base:** [fahrez182/AxManager](https://github.com/fahrez182/AxManager) (`HEAD` `7ed7f50`, matching supplied `AxManager_v3.0.0.r509_30000-release-arm64-v8a_2610291719.apk` at `1b08f1c` + 4 upstream commits) and submodule `api` ([Axeron-API](https://github.com/fahrez182/Axeron-API)).
- **License & Attribution:** Apache License 2.0 (`LICENSE` and `NOTICE` preserved with original `FahrezRB`, `RikkaApps`, `topjohnwu`, and `AOSP` notices plus BBT fork modification notice).

---

## 2. Build Instructions
### Prerequisites
- **JDK:** 21 (`EclipseAdoptium.Temurin.21.JDK` / `21.0.13`)
- **Android SDK:** `platforms;android-36`, `build-tools;36.0.0`, `ndk;29.0.14206865`, `cmake;3.22.1`
- **Submodules:** Cloned with `git clone --recurse-submodules`

### Build & Test Commands (Windows PowerShell)
```powershell
cd BBT-Manager
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :manager:testDebugUnitTest :manager:assembleDebug --no-daemon
```
- Primary APK output: `BBT-Manager.apk` (workspace root and `BBT-Manager/manager/build/outputs/apk/debug/BBT-Manager.apk`, copied from `BBT-Manager_v3.0.0.r513_30000-debug_2612050850.apk`).
- Release builds: configure `signing.storeFile`, `signing.storePassword`, `signing.keyAlias`, `signing.keyPassword` in `local.properties` (never commit private keystores) and run `.\gradlew.bat :manager:assembleRelease`.

---

## 3. Feature Implementation Report

| Area | Status | Notes & Privilege Behavior |
|---|---|---|
| **BBT Branding & Identity** | Implemented | `BBT Manager` label, adaptive vector launcher icon (`ic_bbt_launcher_*`), cyan-teal technical theme (`#38BDF8`), `BuildBetter` About sheet, localized `strings.xml` (`en`, `in`, `zh-rCN`), disabled upstream AxManager update feed. |
| **Activation & Connection Engine** | Implemented & Upgraded | Real 8-state machine (`Disconnected`, `Pairing`, `Connecting`, `Connected`, `Starting Server`, `Server Running`, `Connection Lost`, `Activation Failed`), Wireless Debugging status & Wi-Fi `NetworkCallback` loss detection, in-app manual 6-digit Pairing Code + Pairing Port + Connection Port pairing (`AdbStarter.pairWireless`), Start/Stop/Restart Server, live `ActivationLog` viewer, and Troubleshooting guide. Root vs ADB Shell (`uid 2000`) strictly separated. |
| **Privilege Manager** | Preserved & Verified | Per-app `Allowed` / `Ask` / `Denied` grants bound to verified signing certificate + UID (`AxeronService` + `AxeronClientManager`), Installed / System / Shizuku filters, immediate client disconnect on revoke, Stealth Mode. |
| **App Manager** | Preserved & Verified | Force Stop, Clear Cache (distinguishes shell external cache vs root internal+external cache), Clear Data, Enable/Disable, Uninstall (`-k`, `--user`), Runtime/Dev Permissions, Battery Optimization, Background Activity, Special Access & App Ops (`PackageControl`). |
| **QuickShell** | Upgraded | `axsh` + `libbusybox.so` interactive shell, unlimited file-spooled `TerminalBuffer`, output search, copy/save logs, snippets/bookmarks, process cancellation, real execution duration + exit code logging, persisted command history sheet, explicit `ROOT` / `SHELL` privilege pill. |
| **Plugin & Module Engine** | Preserved & Hardened | Compatible with `module.prop`, `customize.sh`, `post-fs-data.sh`, `service.sh`, `system.prop`, `action.sh`, `uninstall.sh`, `system/bin/`, `webroot/`. Added pre-flash `PluginArchiveValidator` blocking Zip Slip traversal and validating `module.prop` & script inventory before flashing. |
| **BBT Module Studio** | Newly Implemented | Studio Dashboard, Creation Wizard (`ModuleSpec`), 6 real starter templates (`Basic`, `Utility`, `WebUI`, `System Info`, `QuickShell Script`, `Developer Test`), multi-language code editor (Shell, JS, JSON, Properties, HTML, CSS, Markdown) with line numbers, syntax highlighting, Search & Replace, Undo/Redo, file tree (create/rename/delete/save), real project validator (CRLF, JSON, ID, API checks), ZIP builder, SAF export, and direct in-app Test flash. |
| **BBT WebUI Engine** | Upgraded | Isolated origins (`ax://plugin.local`, `bbt://plugin.local`, `https://mui.kernelsu.org`), external URL redirection guard, `Axeron`, `ksu`, and new `BBT` (`assets/js/bbt.js` / `BbtWebInterface`) bridges with plugin identity validation and developer-mode Eruda/WebView debugging. |
| **Shizuku Compatibility** | Preserved | Shizuku binder intercept (`ShizukuServiceIntercept`), permission prompts, and warning when legacy apps require the Shizuku app installed. |
| **Settings Editor** | Upgraded | Global / Secure / System / Android Properties / BBT Environment tabs with read -> permission check -> validate -> apply -> re-read persistence verification and clear error reasons. |
| **Home Dashboard & Settings** | Upgraded | Live Server/Mode card, Wireless ADB / ADB Link / Root telemetry card, Active/Total Plugins counter, Quick Actions grid, Recent Activity feed, real Device Info grid, and Reset App Settings action. |

---

## 4. Testing Report (Observed Results)
- **Gradle Debug Build (`.\gradlew.bat :manager:assembleDebug --no-daemon`):** `BUILD SUCCESSFUL` (all modules `:aidl`, `:shared`, `:provider`, `:reignite`, `:axsh`, `:api`, `:adb`, `:server`, `:manager`, including all 4 NDK/CMake ABIs `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`).
- **JVM Unit Tests (`.\gradlew.bat :manager:testDebugUnitTest --no-daemon`):** **35 / 35 passed, 0 failed, 0 skipped**:
  - `PackageControlTest`: 4 passed
  - `PluginArchiveValidatorTest`: 4 passed (valid ZIP, Zip Slip `../` traversal rejection, backslash/leading slash rejection, incompatible API rejection)
  - `QuickSettingSliderTest`: 3 passed
  - `ModuleStudioEngineTest`: 2 passed (all 6 templates create + validate + build valid ZIPs passing `PluginArchiveValidator`; CRLF & invalid JSON rejection)
  - `ReleaseApkSelectorTest`: 4 passed
  - `TerminalBufferTest`: 18 passed
- **Live Device / Emulator Runtime Tests:** **Not executed** — `adb devices -l` showed no attached Android device or emulator during this session. Live wireless ADB pairing, root/shell server execution, plugin flashing on-device, WebUI rendering, and Android 8–15 OEM matrix verification require a connected target device.
