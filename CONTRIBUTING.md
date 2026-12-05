# Contributing to BBT Manager

Thank you for contributing to **BBT Manager (BuildBetter / BBT)**. This repository hosts a multi-module Android + native C++ codebase licensed under the **Apache License 2.0**.

## Development Environment

### Prerequisites
- **JDK:** 21 (Eclipse Temurin / OpenJDK 21)
- **Android SDK:**
  - `platforms;android-36`
  - `build-tools;36.0.0`
  - `ndk;29.0.14206865`
  - `cmake;3.22.1`
- **Git Submodules:** The `:aidl`, `:api`, `:provider`, `:shared`, `:server-shared`, and `:axsh` modules live in the `api/` submodule.

### Clone & Setup
```bash
git clone --recurse-submodules https://github.com/Protik678/BBT-Manager.git
cd BBT-Manager
```

If you cloned without submodules:
```bash
git submodule update --init --recursive
```

To build against a local checkout of the `api` module, configure `local.properties` (gitignored):
```properties
api.useLocal=true
api.dir=../Axeron-API
```

### Build & Test Commands

Linux / macOS:
```bash
./gradlew :manager:testDebugUnitTest --no-daemon
./gradlew :manager:assembleDebug --no-daemon
```

Windows (PowerShell):
```powershell
.\gradlew.bat :manager:testDebugUnitTest --no-daemon
.\gradlew.bat :manager:assembleDebug --no-daemon
```

### Release Signing (Local Only)
Never commit keystores, passwords, or `local.properties`. Configure release signing locally in `local.properties`:
```properties
signing.storeFile=path/to/release.keystore
signing.storePassword=...
signing.keyAlias=...
signing.keyPassword=...
```
Then run `./gradlew :manager:assembleRelease` to produce per-ABI APKs (`arm64-v8a`, `armeabi-v7a`, `x86_64`, and `universal`) plus ProGuard/R8 mapping files in `out/mapping/`.

## Engineering Standards

1. **Privilege Separation:** Keep `root` (`UID 0`) and ADB `shell` (`UID 2000`) execution paths strictly separated. Never introduce implicit binder trust.
2. **Input & Archive Validation:** Validate external archives, script paths, and WebUI bridge arguments (see `PluginArchiveValidator` and `ModuleStudioEngine`).
3. **Code Style:** Follow official Kotlin coding conventions (`kotlin.code.style=official`) and `.editorconfig` formatting.
4. **Tests:** Add or update JVM unit tests in `manager/src/test/` for data validators, studio engines, terminal buffers, and package/setting helpers.
5. **Attribution & Licensing:** Maintain Apache-2.0 headers and preserve third-party attributions in `NOTICE` whenever modifying derived components or bundled binaries.

## Pull Request Process

1. Fork the repository and branch from `main`.
2. Verify `:manager:testDebugUnitTest` and `:manager:assembleDebug` pass.
3. Complete the checklist in `.github/PULL_REQUEST_TEMPLATE.md` and submit your PR.
