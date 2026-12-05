# Changelog

All notable changes to **BBT Manager (BuildBetter / BBT)** are documented in this file.

## [v3.0.0.r513] — Build `30000`

### Added
- **BuildBetter (BBT) Identity & Branding:** Application ID `com.buildbetter.manager` (side-by-side installable with `frb.axeron.manager`), adaptive vector launcher icon, cyan-teal theme (`#38BDF8`), `BuildBetterMetadata`, and localized strings (`en`, `in`, `zh-rCN`).
- **BBT Module Studio:** Full in-app module authoring environment (`ModuleStudioEngine`, `ModuleStudioScreen`, `ModuleEditorScreen`) featuring:
  - Creation wizard (`ModuleSpec`) with 6 starter templates (`Basic`, `Utility`, `WebUI`, `System Info`, `QuickShell Script`, `Developer Test`).
  - Multi-language editor (Shell, JS, JSON, Properties, HTML, CSS, Markdown) with line numbers, syntax highlighting, Search & Replace, Undo/Redo, and file tree management.
  - Project validator (CRLF, JSON syntax, module ID, API level checks), ZIP packaging, SAF export, and direct in-app test flashing.
- **BBT WebUI Bridge (`BbtWebInterface` / `assets/js/bbt.js`):** Dedicated `BBT` JavaScript interface alongside `Axeron` and `ksu` bridges with plugin identity validation and developer-mode WebView debugging.
- **Cloudflare Worker Web Portal (`cloudflare-worker-site/`) & VitePress Docs (`website/`):** Hosted documentation and browser-based WebUSB ADB activation (`bbt-manager.protikmondal453.workers.dev`).

### Changed & Upgraded
- **8-State Activation & Connection Engine (`ActivateViewModel`, `AdbStarter`):** Explicit state machine (`Disconnected`, `Pairing`, `Connecting`, `Connected`, `Starting Server`, `Server Running`, `Connection Lost`, `Activation Failed`), Wi-Fi loss monitoring via `NetworkCallback`, manual 6-digit wireless pairing, live `ActivationLog` viewer, and strict separation of Root vs ADB Shell (`uid 2000`).
- **QuickShell:** Unlimited file-spooled `TerminalBuffer`, output search, command history sheet, execution duration/exit code logging, process cancellation, snippets, and explicit `ROOT` / `SHELL` privilege indicator.
- **Settings Editor:** Tabbed editing for `Global`, `Secure`, `System`, Android Properties, and BBT Environment with read -> permission check -> validate -> apply -> re-read persistence verification.
- **Home Dashboard:** Telemetry cards for server mode, Wireless ADB/Root status, active/total plugin counters, quick actions, and device diagnostics.

### Security
- **Pre-Flash Archive Validation (`PluginArchiveValidator`):** Blocks Zip Slip path traversal (`../`), backslash/leading-slash entries, invalid `module.prop` declarations, and incompatible API targets prior to flashing.
- **Disabled Upstream Update Feed:** `Downloader.checkNewVersion()` intentionally returns empty `LatestVersionInfo()` so BBT Manager never pulls `frb.axeron.manager` upstream APKs.
- **Certificate-Bound IPC & AX-Stealth Mode:** Inherited and preserved from AxManager 3.0 upstream (`AxeronService`, `AxeronClientManager`, `ShizukuServiceIntercept`).

### Upstream Foundation
- Based on [AxManager](https://github.com/fahrez182/AxManager) (`7ed7f50`, Apache License 2.0) and [Axeron-API](https://github.com/fahrez182/Axeron-API) (`3.0.0`, MIT / Apache-2.0).
