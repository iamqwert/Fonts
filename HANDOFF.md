# Fonts (Google Fonts Native Android) — Agent 交付文档

> 更新时间：2026-12-25  
> 原始需求：[新建项目.md](新建项目.md)

## 1. 项目概览与已锁定决策

一款弥补 Android Chrome PWA 体验不足的原生 **Google Fonts & Material Symbols** 客户端。

| 项目 | 值 |
| --- | --- |
| 应用名称 | `Fonts` |
| 包名 / `applicationId` | `dev.iamqwert.fonts` |
| 默认启动页 | **Icons**（对应 `https://fonts.google.com/icons`） |
| 核心模块 | `Icons`（Material Symbols）、`Fonts`（Google Fonts）、`Selection Bag`（购物袋） |
| 导航布局 | 手机竖屏：悬浮胶囊双 Tab 底栏（`Icons` / `Fonts`）+ 顶部搜索栏、主题切换、带角标购物袋图标；大屏/横屏（`>= 600.dp`）：`NavigationRail` |
| 视觉规范 | 严格 Edge-to-Edge、Material 3 Expressive、Dynamic Color（含深/浅色手动切换）、Predictive Back、触感反馈 |
| 语言 | 中英双语跟随系统（`values/strings.xml` + `values-zh-rCN/strings.xml`），字体名与技术术语保留英文 |
| SDK | `minSdk 33` / `targetSdk 37` / `compileSdk 37.2` |
| 桌面图标 | 自适应图标（彩色几何前景 + Material You 单色 `monochrome` 层） |

## 2. 技术栈与当前版本（最新稳定版）

版本集中管理于 `gradle/libs.versions.toml` 与 `gradle/wrapper/gradle-wrapper.properties`：

- **Gradle Wrapper**: `9.9.4`
- **AGP**: `9.5.3`（原生支持 `compileSdk 37.2`，无需 `suppressUnsupportedCompileSdk`）
- **Kotlin**: `2.5.0`（`jvmToolchain(17)`）
- **Compose BOM**: `2026.12.00`
- **Material 3 / Adaptive Navigation Suite**: `1.5.0`
- **Material Icons Extended**: `1.7.8`
- **Navigation 3**: `1.2.2`（`navigation3-runtime` / `navigation3-ui`）
- **Lifecycle / ViewModel / Navigation3 ViewModel**: `2.11.1`
- **NavigationEvent**: `1.2.0`
- **Core KTX**: `1.20.0`
- **Activity Compose**: `1.13.1`
- **DataStore Preferences**: `1.3.0`
- **Coroutines**: `1.11.0`
- **kotlinx-serialization-json**: `1.13.0`
- **OkHttp**: `5.5.1`（注意：`response.body` 为非空 `ResponseBody`）
- **JUnit**: `4.13.2`

## 3. 代码结构

```text
app/src/main/
├── AndroidManifest.xml                   # INTERNET, enableOnBackInvokedCallback="true", adjustResize, FileProvider
├── kotlin/dev/iamqwert/fonts/
│   ├── FontsApp.kt                       # Application 容器，持有 Api / Cache / Repo / PreferencesStore
│   ├── MainActivity.kt                   # enableEdgeToEdge(), isNavigationBarContrastEnforced=false, FontsTheme
│   ├── NavigationKeys.kt                 # HomeRoute, FontDetailRoute, BagRoute
│   ├── Navigation.kt                     # Navigation 3 NavDisplay + 自适应 Rail/FloatingNavBar + StatusBarProtection + Snackbar
│   ├── data/
│   │   ├── model/
│   │   │   ├── FontModels.kt             # FontFamilyItem, FontAxis, AxisRegistryEntry, FontFilterState, Sort/ViewMode
│   │   │   ├── IconModels.kt             # SymbolStyle, SymbolAxes, SymbolIconItem, IconFilterState, IconViewMode
│   │   │   └── BagModels.kt              # ThemeMode, BagFontItem, BagIconItem, SelectionBagState
│   │   ├── local/
│   │   │   ├── PreferencesStore.kt       # DataStore: 主题模式 / 购物袋 JSON / 预览文本
│   │   │   └── BaselineCatalog.kt        # 精简离线基线（防止冷启动空白）
│   │   ├── remote/
│   │   │   └── GoogleFontsApi.kt         # 免 Key 拉取 metadata/fonts、metadata/icons、css2 TTF、GitHub 可变 TTF、静态 SVG
│   │   ├── cache/
│   │   │   ├── MetadataCache.kt          # cacheDir/metadata JSON 磁盘缓存
│   │   │   └── TypefaceCache.kt          # 内存 LRU + 磁盘 TTF 缓存、SymbolFontStatus、FontVariationAxis 构建
│   │   └── repository/
│   │       ├── FontsRepository.kt        # 3 天 TTL 刷新
│   │       ├── IconsRepository.kt        # 7 天 TTL 刷新
│   │       └── BagRepository.kt          # 购物袋增删清
│   ├── export/
│   │   ├── CodeGenerators.kt             # Web <link>/@import/CSS、Compose FontFamily、VectorDrawable XML、Compose ImageVector
│   │   └── FileExporter.kt               # 剪贴板、MediaStore Downloads 保存、FileProvider 分享、可变 Typeface -> PNG
│   └── ui/
│       ├── theme/                        # Color.kt, Theme.kt (MaterialExpressiveTheme + MotionScheme.expressive()), Type.kt
│       ├── components/
│       │   ├── ExpressiveSlider.kt       # 基于 SliderState + rememberSliderState(trackRange=...) 的无弃用封装
│       │   ├── FloatingNavBar.kt         # 悬浮胶囊底栏（不透明 surfaceContainerHigh + 弹性指示动画）
│       │   ├── TopSearchHeader.kt        # 新版 TextFieldState BasicTextField + 品牌标识 + 主题切换 + 角标购物袋
│       │   ├── StatusBarProtection.kt    # 状态栏渐变保护层
│       │   ├── SymbolGlyph.kt            # nativeCanvas + Variable TTF 实时渲染 Material Symbols
│       │   ├── FontPreviewText.kt        # 异步加载真实 TTF 预览文本
│       │   └── CodeSnippetCard.kt        # 等宽代码卡片 + 一键复制 + 触感反馈
│       ├── icons/                        # IconsViewModel.kt, IconsScreen.kt, IconDetailSheet.kt
│       ├── fonts/                        # FontsViewModel.kt, FontsScreen.kt, FontDetailScreen.kt
│       └── bag/                          # BagViewModel.kt, BagScreen.kt
└── res/
    ├── values/strings.xml                # 英文
    ├── values-zh-rCN/strings.xml         # 简体中文
    ├── values/themes.xml
    ├── drawable/ic_launcher_{background,foreground,monochrome}.xml
    ├── mipmap-anydpi-v26/ic_launcher{,_round}.xml
    └── xml/file_paths.xml                # FileProvider 共享目录 (cache/exports, cache/fonts)
app/src/test/kotlin/dev/iamqwert/fonts/
└── CodeGeneratorsTest.kt                 # SymbolAxes URL 段、负 viewBox 偏移、ImageVector DSL、Web link 单元测试
```

## 4. 关键技术细节（后续 Agent 必读）

1. **数据源与 URL 约定（均无需 API Key）**：
   - Fonts 元数据：`https://fonts.google.com/metadata/fonts`（实测 1,961 款字体）。**默认排序必须使用 `defaultSort` 升序**（不是 `trending` 升序，否则 `Playwrite` 指南字体会排在 `Roboto` 前面）。
   - Icons 元数据：`https://fonts.google.com/metadata/icons?key=material_symbols&incomplete=true`（实测 3,949 个图标，响应开头带 XSSI 前缀 `)]}'\n`，已用 `stripXssiPrefix` 去除）。
   - Material Symbols 可变 TTF：从 `google/material-design-icons` GitHub `variablefont/` 下载并缓存在 `cacheDir/symbols/`（Outlined ~10.7MB / Rounded ~15.2MB / Sharp ~8.9MB）。
   - Google Fonts 静态 TTF 预览：请求 `fonts.googleapis.com/css2?...` 时必须携带非 WOFF2 `User-Agent`（当前使用 `curl/7.68.0`），服务端会返回 `.ttf` 直链；详情页优先从 `google/fonts` GitHub `ofl/apache/ufl` 下载完整可变 `.ttf` 以支持实时轴拖动。
   - Material Symbols 静态 SVG：`https://fonts.gstatic.com/s/i/short-term/release/materialsymbols{style}/{name}/{axes}/{size}px.svg`
     - `wght=400`、`GRAD=0`、`FILL=0` **必须省略**（全默认时用 `default`）；负数 `GRAD` 用 `gradN25` / `gradN50`。
     - SVG `viewBox` 为 `0 -960 960 960`（负 `minY`），`CodeGenerators` 已自动包裹 `translateY="960"` / `group(translationY = 960f)`，否则导出图标会裁切不可见。
2. **Material 3 `1.5.0` / Compose BOM `2026.12.00` API 约定（已无编译警告）**：
   - `Slider` 使用 `ExpressiveSlider`（内部使用 `rememberSliderState(value, steps, trackRange = valueRange)`，**参数名是 `trackRange` 不是 `valueRange`**）。
   - `ModalBottomSheet` 状态使用 `rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))`。
   - `TopSearchHeader` 搜索框已迁移至 `BasicTextField(state: TextFieldState, lineLimits = TextFieldLineLimits.SingleLine, onKeyboardAction = ...)`。
   - `FontDetailScreen` 样张 `lineHeight` 为 `specimenSizeSp * 1.38f`，避免手写/花体字体上下指南线重叠。
   - `TopSearchHeader` 的主题切换图标接收解析后的 `isDarkTheme: Boolean`（而非 `ThemeMode`），确保 `SYSTEM` 深色模式下正确显示太阳图标。

## 5. 构建、测试与真机调试命令

环境信息：
- OS：Windows（PowerShell 5.1）
- Android SDK：`C:\Users\Shaw\AppData\Local\Android\Sdk`（已装 `android-35 / 36 / 37.0 / 37.2`、`build-tools 36.0.0 / 37.0.0`）
- `android` CLI：可用（`C:\Users\Shaw\AppData\Local\Android\Sdk\cmdline-tools\latest\bin\android.exe`）
- Java：系统默认 JDK `27.0.1.1`，Android Studio JBR `25.0.4.1`（Gradle 通过 foojay 自动解析 `jvmToolchain(17)`）

常用命令：

```powershell
# 构建 Debug APK 并运行单元测试（零 Kotlin/AGP/Gradle 警告）
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --warning-mode=summary

# Release 构建（已开启 R8 isMinifyEnabled = true）
.\gradlew.bat assembleRelease --no-daemon

# 安装并启动到已连接设备
android run --apks="app\build\outputs\apk\debug\app-debug.apk" --activity="dev.iamqwert.fonts.MainActivity"

# 强杀重开 & 截图（注意：本机测试真机分辨率为 1200x2608）
adb shell am force-stop dev.iamqwert.fonts
adb shell am start -n dev.iamqwert.fonts/.MainActivity
android screen capture -o .\screen.png
```

## 6. 当前状态与验证结果

- **编译与警告**：`.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon --warning-mode=summary` **通过**（`BUILD SUCCESSFUL in 18s`，0 条 Kotlin/AGP/Gradle 警告；仅保留 JDK 启动器自身对 Gradle native-platform 的 `--enable-native-access` 提示）。
- **单元测试**：`CodeGeneratorsTest` 全部通过。
- **真机验证**：已在 1200×2608 无线 ADB 真机验证以下流程（无崩溃日志）：
  - `Icons` 首页（深色 / 浅色 Edge-to-Edge、3,949 图标实时渲染、可变轴面板）
  - `IconDetailSheet`（预览卡对比度、单行 `SVG / PNG 512 / XML` 导出按钮、新 `rememberBottomSheetState` + `ExpressiveSlider`）
  - `Fonts` 列表（1,961 字体实时 TTF 预览、`defaultSort` 排序 `Roboto` 居首、紧凑 `VF · 2` 角标）
  - `FontDetailScreen`（`Roboto` 可变 TTF 样张与可变轴区）
- **产物**：`app/build/outputs/apk/debug/app-debug.apk`（Debug 未混淆约 67 MB，主因 `material-icons-extended`）。

## 7. 已知限制与推荐后续工作

### 已知限制
- `PreferencesStore.previewText` 已定义但尚未与 `FontsViewModel` 的预览文字双向持久化绑定。
- `FontsScreen` 的 `OutlinedTextField`（自定义预览文本）和 `FontDetailScreen` 的 `OutlinedTextField` 仍使用 `value/onValueChange` 重载（当前 BOM 下暂未报警告，后续 M3 升级时可按需迁移至 `TextFieldState`）。
- 导出文件目前走 `MediaStore.Downloads`（免权限）+ `FileProvider` 系统分享；未接入自定义目录的 SAF `CreateDocument` 选择器。
- `BagScreen` 的空态/非空态及端到端导出（真实写入 Downloads 并打开分享面板）尚未在真机自动化测试中逐一验证。
- `android layout` 在当前真机上曾出现 instrumentation server 通信错误，UI 核验主要依赖 `android screen capture` + 人工坐标点击。
- Release 签名配置（`signingConfig`）尚未配置；若要发布正式包需补充 keystore 与 ProGuard 规则核验（尤其 `kotlinx-serialization` + `OkHttp` + R8）。
- 尚未初始化 Git 仓库或提交记录。

### 推荐下一步（按优先级）
1. **完善端到端验收**：在真机测试 `Selection Bag` 增删与汇总代码复制、`Fonts` 筛选弹窗、搜索输入/清除、以及 SVG/PNG/XML/TTF 实际写入 Downloads。
2. **Release 包验证**：执行 `assembleRelease` 验证 R8 规则与最终安装包体积（预计相比 Debug 显著下降）。
3. **补齐体验细节**：
   - 将自定义预览文本接入 `PreferencesStore.previewText` 持久化；
   - `Icons` 与 `Fonts` 详情页在宽屏（`>= 600.dp`）下升级为真双栏 `ListDetailPaneScaffold`；
   - `SymbolGlyph` 可按需增加 `opsz`/颜色选择器导出自定义配色 PNG。
4. **扩展模块（原始 PWA 对齐）**：按需补齐 `Noto` 字体专题筛选、`Knowledge` 排版文章、`FAQ`、多字体并排对比视图与收藏历史。
5. **版本控制与清理**：确认需要后执行 `git init` 建立基线提交（注意将 `local.properties`、`build/` 保持在 `.gitignore`）。
