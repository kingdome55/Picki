<div align="center">

<img src="media/logo.png" alt="取取 logo" width="120">

# 取取 · Picki

> 一个直通各大平台取件码的 Android 工具，免去逐个打开 App 扫码的繁琐。

[![Version](https://img.shields.io/badge/version-1.3.8-gold.svg)](https://github.com/kingdome55/Picki/releases)
[![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-green.svg)](https://www.android.com)
[![License](https://img.shields.io/badge/license-All%20rights%20reserved-lightgrey.svg)](LICENSE)

</div>

## 预览 · Screenshots

| 待取快递 | 取件码 | 身份码 |
|:---:|:---:|:---:|
| ![首页](media/home.png) | ![取件码](media/pickup.png) | ![身份码](media/identity.png) |

> 截图来自设计稿预览（基于已落地的 Design Token），真机效果以此为准。

## 特性 · Features

- **多平台取件码直通**：聚合主流快递平台的取件信息，无需逐个打开 App 扫码。
- **身份码快速展示**：常驻身份码页面，到柜前一键出示。
- **三 Tab 导航**：待取快递 / 身份码 / 我的，常用功能一步直达。
- **深色模式**：完整深色主题适配，夜间取件不刺眼。
- **无障碍适配**：关键交互支持无障碍服务，照顾不同使用习惯。
- **全功能免费**：去除会员与登录限制，所有功能开放使用。
- **安全加固**：R8 混淆、资源裁剪、禁止备份与明文流量、签名口令外置。
- **纯净体验**：移除广告位干扰，协议与隐私政策本地可读。

## 安装 · Install

从 [Releases](https://github.com/kingdome55/Picki/releases) 下载最新 APK 安装。

| 版本 | 说明 |
|---|---|
| `Picki-1.3.8-harden.apk` | 加固版（R8 混淆 + 资源裁剪），推荐日常使用 |
| `Picki-1.3.8-release.apk` | 标准 release 版，体积较大 |

Android 8.0+（minSdk 26）。首次安装需允许「安装未知来源应用」。

## 快速开始 · Quick Start / Build from Source

### 环境要求

- JDK 17
- Android SDK Platform 35（compileSdk 35 / minSdk 26 / targetSdk 33）
- Gradle 8.12（项目已包含 wrapper）

### 构建命令

```bash
git clone https://github.com/kingdome55/Picki.git
cd Picki
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/`。

### 签名配置

签名口令不入库。在 `keystore/keystore.properties` 中配置（该文件已被 `.gitignore` 忽略）：

```properties
storePassword=your_store_password
keyPassword=your_key_password
```

### 中文路径适配

工程路径含非 ASCII 字符时，构建脚本自动把 buildDir 重定向到 ASCII 路径，避免 Gradle 测试 worker 无法加载类的问题。

## 项目结构 · Structure

```
.
├── app/
│   └── src/main/
│       ├── java/           # 业务代码
│       └── res/            # 资源与设计系统 token
├── media/                  # README 用的 logo 与截图
├── keystore/               # 签名材料（口令外置）
├── tools/                  # 辅助脚本
└── build.gradle            # 根构建脚本
```

## 开发路线 · Roadmap

- [x] M0 工程可编译与三方 SDK 门面化
- [x] M1 设计系统地基（token / 组件 / 主题）
- [x] M2 底部三导航
- [x] M4 小组件与通知
- [x] M5 深色模式 / 无障碍 / 三态
- [x] M7 日历主题化 + 弹窗全局主题适配
- [x] M8 全页面主题归一 + 去会员制
- [x] M9 二级页全量重构 + 品牌改名 + 全站主题归一
- [x] P0 安全基线加固

## 文档 · Documentation

- `M0-REPORT.md`、`M1-REPORT.md`、`M2-REPORT.md`、`M4-REPORT.md`、`M5-FINAL-REPORT.md`、`M7-REPORT.md`：各里程碑交付报告。

## 贡献 · Contributing

个人项目，暂不接受外部贡献。欢迎提 issue 反馈问题。

## 安全 · Security

如发现安全问题，请通过 issue 私下反馈。详见 [SECURITY.md](SECURITY.md)。

## 许可 · License

Copyright © 2026 kingdome55. All rights reserved.

本项目仅供个人学习与研究使用。详见 [LICENSE](LICENSE)。
