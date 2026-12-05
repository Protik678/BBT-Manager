# <Icon name="info" /> What is BBT Manager?

::: warning BBT Manager 3.0 Security Architecture
Every external app requesting BBT Manager's privileged shell or Shizuku-compatible binder must be approved and bound to its APK signing certificate. See **[Security in 3.0](./security.md)**.
:::

BBT Manager (by **BuildBetter / BBT**, developed by **Protik Mondal (MIKEY)**, India) is a fork of [AxManager](https://github.com/fahrez182/AxManager) (Apache License 2.0) focused on inclusive Android control.
Instead of being strictly tied to root access, BBT Manager focuses on ADB/Non-Root mode so it can run on a wider range of devices, while still allowing optional root execution, unrooted modules, Module Studio, and interactive QuickShell & WebUI tools.

### Why BBT Manager?

- Most “manager” apps in Android rely heavily on Root or custom kernels.

- Many users and developers want advanced control, but can’t (or don’t want to) root their devices.

- BBT Manager fills this gap by making Non-Root/ADB first-class citizens, while still offering optional root features if available.

### Key Capabilities

- Shell Executor: Run commands directly in ADB or Root context.

- Any Terminal: Use the same shell from Termux or any other terminal app, with a full interactive terminal. [Learn More](./axsh)

- Plugin Support: Extend functionality through unrooted modules. [Learn More](../plugin/what-is-plugin)

- Web-based Shell UI: Interact with the device over a browser interface.

- Hybrid Execution: Works the same in both Non-Root and Root environments.

### Philosophy

BBT Manager is not just a utility but also an engineering platform. The project explores Android internals, certificate-bound IPC (Inter-Process Communication), and practical ways to provide system-level capabilities without breaking device integrity.
