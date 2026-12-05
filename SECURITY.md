# Security Policy

## Security Architecture Overview

BBT Manager (`com.buildbetter.manager`) manages privileged Android IPC over ADB (`shell` UID `2000`) or `root` (`UID 0`). The v3.0 architecture enforces strict identity, archive, and origin boundaries:

- **Certificate-Bound Client Access:** Grants (`Allowed` / `Ask` / `Denied`) in `AxeronService` and `AxeronClientManager` are bound to each client application's verified APK signing certificate and UID. Revoking access immediately disconnects active clients.
- **Legacy `axsh` Isolation:** Clients built against pre-3.0 Axeron APIs cannot connect to the v3.0 server.
- **AX-Stealth Mode:** When enabled, unapproved apps (including Shizuku-API clients) receive neither permission dialogs nor responses.
- **Plugin Archive Hardening (`PluginArchiveValidator`):** Plugin ZIP archives are validated prior to flashing to reject Zip Slip path traversal (`../`), leading slashes/backslashes, malformed `module.prop` metadata, and incompatible API versions.
- **Isolated WebUI Origins:** Plugin WebUIs run under scoped origins (`ax://plugin.local`, `bbt://plugin.local`, `https://mui.kernelsu.org`), validate plugin identity in `BbtWebInterface`, and redirect external links out of the privileged WebView.
- **Process Lifecycle Tracking:** Processes spawned by plugins carry `AXERON_PLUGIN=<id>` so disabling or uninstalling a plugin terminates its child processes and daemons cleanly (`SIGTERM`, followed by `SIGKILL`).

## Supported Versions

| Version | Supported | Notes |
|---|---|---|
| `3.0.x` (`versionCode 30000+`) | Yes | Active security & feature branch |
| `< 3.0.0` | No | Legacy IPC model; upgrade to `3.0.x` |

## Reporting a Vulnerability

**Do not open a public GitHub issue for security vulnerabilities.**

Report suspected vulnerabilities privately to the maintainer:

- **Email:** [protikmondal453@gmail.com](mailto:protikmondal453@gmail.com)
- **Maintainer:** Protik Mondal (`MIKEY`) — BuildBetter (BBT)

Please include:
1. Affected module/component (`:server`, `:adb`, `:manager`, `:reignite`, or WebUI).
2. Android version, execution mode (`shell` vs `root`), and exact reproduction steps or proof-of-concept.
3. Impact assessment (privilege escalation, binder spoofing, path traversal, or WebView bridge exposure).

We aim to acknowledge reports within 48 hours and coordinate a fix before public disclosure.
