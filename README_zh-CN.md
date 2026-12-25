# Fonts

[English](README.md) | **简体中文**

面向 **Google Fonts** 与 **Material Symbols** 的原生 Android 开源客户端，基于 Jetpack Compose 与 Material 3 Expressive 构建。旨在弥补移动端浏览器体验不足，提供实时可变字体渲染、真实 UI 排版预览、开发者代码导出与零 API Key 开箱即用体验。

> **免责声明**：本应用为独立、非官方的开源客户端，与 Google LLC 无任何隶属、背书、赞助或官方合作关系；“Google”、“Google Fonts”、“Material Symbols”、“Material Icons”、“Noto”与“Android”均为 Google LLC 的商标。

## 核心特性

- **Material Symbols & Material Icons**：在线浏览完整图标库，支持可变轴实时调节（`FILL`、`wght`、`GRAD`、`opsz`）、风格切换（Outlined / Rounded / Sharp / Classic）以及导出静态 SVG、Android VectorDrawable XML、Jetpack Compose `ImageVector` 与 PNG。
- **Google Fonts 与排版实验室**：浏览全部 Google Fonts 字体并实时渲染真实 TTF，支持自定义预览文本、可变字体轴调节、行高（`lineHeight`）与字距（`letterSpacing`）微调，以及文章、卡片、标题+正文配对等真实 UI 场景预览。
- **并排对比与 Noto 专题**：支持多款字体同屏对比，并内置 **Noto** 全球多语言书写系统专题页与对应文字样本。
- **离线排版知识库（Knowledge）**：内置中英双语排版指南、专业术语表与常见问题，离线随时查阅。
- **收藏库与购物袋（Library & Selection Bag）**：收藏常用图标与字体、回溯浏览历史，并通过购物袋一键生成 Web（`<link>` / `@import` / CSS）与 Jetpack Compose（`FontFamily`）代码片段。
- **自适应大屏与外接键盘**：严格 Edge-to-Edge、Dynamic Color 动态取色与深/浅色手动切换；平板/折叠屏自动切换 `NavigationRail` 与双栏详情，支持外接键盘快捷键（`Ctrl+K` 搜索、`Esc` 返回/关闭弹窗、`Ctrl+1/2/3` 切换主 Tab）。
- **隐私与开源合规**：全链路仅使用 HTTPS（`usesCleartextTraffic="false"`）、仅申请 `INTERNET` 单一权限，内置三类缓存容量统计与一键清理，以及独立的“开放源代码许可”页面。

## 功能截图

| 图标首页 | 图标详情 | 字体浏览 |
| :---: | :---: | :---: |
| ![图标首页](docs/screenshots/01_icons_home.jpg) | ![图标详情](docs/screenshots/02_icon_detail.jpg) | ![字体浏览](docs/screenshots/03_font_home.jpg) |

| 字体详情与排版实验室 | 字体并排对比 | 排版知识库（深色模式） |
| :---: | :---: | :---: |
| ![字体详情](docs/screenshots/04_font_detail.jpg) | ![字体并排对比](docs/screenshots/05_font_comparison.jpg) | ![排版知识库深色模式](docs/screenshots/06_dark_knowledge.jpg) |

## 运行环境

- **系统要求**：Android 13+（API 33+，仅 `arm64-v8a`）
- **应用语言**：中英双语，支持 Android 13+ 系统级应用内语言切换
- **双版本共存**：Debug 变体包名为 `dev.iamqwert.fonts.debug`（桌面显示 `Fonts Debug`），可与 Release 正式版（`dev.iamqwert.fonts`）同机共存。

## 从源码构建

环境要求：**JDK 17+** 与 Android SDK（`compileSdk 37.2`）。

```powershell
# 运行单元测试并构建 Debug 与 Release APK
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon --warning-mode=summary
```

### Release 签名配置（可选）

若项目根目录不存在 `keystore.properties`，Release 构建将自动回退使用 debug 密钥签名。如需正式签名，可在根目录创建 `keystore.properties`（已加入 `.gitignore`，不会提交至 Git）：

```properties
storeFile=release.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

## 技术栈

- **语言与构建**：Kotlin 2.5、AGP 9.5、Gradle 9.9
- **界面与动效**：Jetpack Compose、Material 3 Expressive（`1.5.0`）、Adaptive Navigation Suite（`WindowSizeClass`）、Navigation 3
- **数据与网络**：OkHttp 5、Kotlinx Serialization、Coroutines、DataStore Preferences
- **性能优化**：R8 全量混淆、资源压缩、Baseline Profile（`ProfileInstaller`）

## 开源许可与第三方声明

本项目采用 **Apache License 2.0** 开源协议，完整条款与免责声明见 [LICENSE](LICENSE) 与 [NOTICE](NOTICE)。

- **Material Symbols & Material Icons**：版权归 Google LLC 所有，采用 Apache-2.0 许可。
- **Google Fonts & Noto 字体**：按需从 Google Fonts 拉取，各字体由对应设计师与字厂分别授权（主要为 SIL Open Font License 1.1、Apache-2.0 或 Ubuntu Font License 1.0）；商用再分发前请确认对应字体的具体许可条款。
