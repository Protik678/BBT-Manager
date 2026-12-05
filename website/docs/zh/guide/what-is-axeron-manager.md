# <Icon name="info" /> 什么是 BBT Manager？

::: warning BBT Manager 3.0 安全架构
在 3.0 架构中，所有访问 BBT Manager 特权 Shell 或 Shizuku 兼容服务的外部应用都必须经过用户授权并绑定其 APK 签名证书。参见 **[3.0 的安全更新](./security.md)**。
:::

BBT Manager（由印度独立开发者 **Protik Mondal (MIKEY)** 在 **BuildBetter / BBT** 下维护开发，基于 Apache License 2.0 协议的 [AxManager](https://github.com/fahrez182/AxManager) 分支构建）是一个面向更广泛设备的 Android 系统与应用管理工具。
BBT Manager 将非 Root / ADB 模式作为一等公民，同时保留可选的 Root 执行、非 Root 插件模块、Module Studio、QuickShell 与 WebUI 界面。

### 为什么选择 BBT Manager？

- Android 中的大多数“管理器”应用都严重依赖 Root 或自定义内核。

- 许多用户和开发者希望获得高级控制，但无法（或不想）对设备进行 root。

- BBT Manager 通过将非 Root/ADB 作为核心功能来填补这一空白，同时如果可用，仍提供可选的 root 功能。

### 核心能力

- Shell 执行器：在 ADB 或 Root 上下文中直接运行命令。

- 任意终端：在 Termux 或其他任意终端应用中使用同一个 shell，并获得完整的交互式终端。[了解更多](./axsh)

- 插件支持：通过非 Root 模块扩展功能。[了解更多](../plugin/what-is-plugin)

- 基于 Web 的 Shell UI：通过浏览器界面与设备交互。

- 混合执行：在非 Root 和 Root 环境中以相同的方式工作。

### 设计理念

BBT Manager 不仅是一个实用工具，也是一个系统工程平台。该项目探索 Android 内部机制、基于签名证书的 IPC（进程间通信）以及在保持设备完整性的同时提供系统级功能的方法。