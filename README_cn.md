# BBT Manager (BuildBetter)

[![Android CI](https://github.com/Protik678/BBT-Manager/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Protik678/BBT-Manager/actions/workflows/android-ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/Protik678/BBT-Manager?label=Release&color=38BDF8)](https://github.com/Protik678/BBT-Manager/releases/latest)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)

**BBT Manager**（`com.buildbetter.manager`）是一个运行在 **ADB（`shell` UID 2000）权限**或 **Root（`UID 0`）权限**上的 Android 特权系统管理环境。它在后台运行特权服务（`axeron_server`），并提供支持隔离 WebUI 的非 Root 模块、内置 **BBT Module Studio**、绑定签名证书的应用权限控制、Shizuku 兼容层、**QuickShell** 以及系统设置编辑器。

[English](README.md) · [系统架构](docs/ARCHITECTURE.md) · [更新日志](CHANGELOG.md) · [安全策略](SECURITY.md) · [贡献指南](CONTRIBUTING.md)

- **官方网站与 WebADB：** [bbt-manager.protikmondal453.workers.dev](https://bbt-manager.protikmondal453.workers.dev/)
- **开发者：** Protik Mondal (`MIKEY`) — BuildBetter (BBT), India
- **代码仓库：** [github.com/Protik678/BBT-Manager](https://github.com/Protik678/BBT-Manager)
- **联系邮箱：** [protikmondal453@gmail.com](mailto:protikmondal453@gmail.com)
- **社区支持：** [Telegram (@BuildBetters)](https://t.me/BuildBetters) · [技术支持 (@BuildBetterDEV)](https://t.me/BuildBetterDEV)

> **安全架构：** 每个外部应用对服务端的访问均绑定其 APK 签名证书与 UID，撤销授权后立即断开连接。3.0 之前的 `axsh` 客户端无法连接；`Shizuku-API` 应用保持兼容。刷入模块前会通过 `PluginArchiveValidator` 校验 ZIP 路径遍历（Zip Slip）风险。详见 [安全策略](SECURITY.md)。

## 核心功能

- **8 状态激活引擎：** 支持 Root、无线调试（Android 11+）、TCP 调试、电脑 `adb`、浏览器 WebADB、OTG 互启以及开机自启，并提供实时 `ActivationLog` 遥测。
- **权限管理与 Shizuku 兼容：** 按应用与签名证书授予 `Allowed` / `Ask` / `Denied`，支持 `AX-Stealth` 隐身模式、应用详情管理与 `ShizukuServiceIntercept` 兼容。
- **非 Root 插件与 Module Studio：** 支持标准 `module.prop` / `customize.sh` / `post-fs-data.sh` / `service.sh` / `system.prop` / `action.sh` / `uninstall.sh` / `webroot/`，并内置多语言代码编辑器、6 套工程模板、校验器与一键打包刷入测试。
- **WebUI 引擎：** 隔离在 `ax://plugin.local` 与 `bbt://plugin.local` 域下运行，提供 `ksu`、`Axeron` 与 `BBT` JS 桥接接口。
- **QuickShell 与 `axsh`：** 支持无限行缓冲、输出搜索、命令片段、历史记录与终端桥接。
- **设置编辑器：** 支持 `global` / `secure` / `system`、Android 属性与 BBT 环境变量编辑及持久化回读校验。

## 下载与安装

可直接从 GitHub Releases 下载通用安装包（支持 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64`）：

- **GitHub Releases：** [下载最新版本 (`v3.0.0.r513`)](https://github.com/Protik678/BBT-Manager/releases/latest)
- **官方网站：** [bbt-manager.protikmondal453.workers.dev/#/download](https://bbt-manager.protikmondal453.workers.dev/#/download)

## 构建说明

前置环境：**JDK 21**、Android SDK（`platforms;android-36`、`build-tools;36.0.0`、`ndk;29.0.14206865`、`cmake;3.22.1`）。

```bash
git clone --recurse-submodules https://github.com/Protik678/BBT-Manager.git
cd BBT-Manager
./gradlew :manager:testDebugUnitTest :manager:assembleDebug --no-daemon
```

## 致谢与上游声明

- **[AxManager](https://github.com/fahrez182/AxManager)**（FahrezRB）：BBT Manager 基于其 Apache License 2.0 代码库分支开发。
- **[Magisk](https://github.com/topjohnwu/Magisk)**：BusyBox、`resetprop` 与模块生命周期规范参考。
- **[Shizuku](https://github.com/RikkaApps/Shizuku) / [Shizuku-API](https://github.com/RikkaApps/Shizuku-API)**：Android IPC 与 ADB 权限模型参考。
- **[KernelSU](https://github.com/tiann/KernelSU) / [KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)**：UI 与 WebUI 接口灵感来源。

## 许可协议

遵循 [Apache License 2.0](LICENSE) 开源协议，第三方组件与预编译二进制许可详见 [NOTICE](NOTICE)。BBT Manager 由 Protik Mondal (`MIKEY`) 在 BuildBetter (BBT) 下维护，与 Shizuku 无官方关联。
