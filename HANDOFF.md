# Fonts (Google Fonts Native Android) — Agent 交付文档

> 更新时间：2026-12-26  
> 开源协议：Apache License 2.0（根目录 `LICENSE` 与 `NOTICE` 含非官方客户端与商标免责声明）

## 1. 项目概览与已锁定决策

一款弥补 Android Chrome PWA 体验不足的原生 **Google Fonts & Material Symbols** 独立开源客户端（不计划上架 Google Play）。

| 项目 | 值 |
| --- | --- |
| 应用名称 | `Fonts`（Debug 变体：`Fonts Debug`） |
| 包名 / `applicationId` | `dev.iamqwert.fonts`（Debug 变体：`dev.iamqwert.fonts.debug`，可与 Release 共存） |
| 默认启动页 | **Icons**（对应 Google Fonts Icons） |
| 核心模块 | `Icons`（Material Symbols / Material Icons）、`Fonts`（Google Fonts + 并排对比 + 真实 UI 场景预览 + Noto 专题）、`Knowledge`（离线双语排版指南/术语/FAQ）、`Library`（收藏与浏览历史）、`Selection Bag`（购物袋）、`Storage & About` + 独立 `Open-source licenses` 页 |
| 导航与自适应 | 手机竖屏：悬浮胶囊三 Tab 底栏（`Icons` / `Fonts` / `Knowledge`）+ 固定顶部搜索栏、品牌入口（存储与关于）、主题切换、收藏与带角标购物袋图标；中大屏（`WindowSizeClass` `Medium` / `Expanded`）：`NavigationSuiteScaffold`（`NavigationRail`）+ 自适应宽度双栏详情；外接键盘快捷键：`Ctrl+K` 聚焦搜索、`Esc` 关闭弹窗/返回、`Ctrl+1/2/3` 切换主 Tab |
| 视觉与动效 | 严格 Edge-to-Edge、Material 3 Expressive（`MaterialTheme.motionScheme` 弹簧动效）、Dynamic Color（含深/浅色手动切换）、Android 13+ 原生 Splash Screen、Navigation 3 预测性返回与全入口共享元素转场、触感反馈 |
| 语言 | 中英双语跟随系统并支持 Android 13+ 系统级应用内语言切换（`generateLocaleConfig = true` + `resources.properties`），字体名与技术术语保留英文 |
| SDK / ABI | `minSdk 33` / `targetSdk 37` / `compileSdk 37.2`；仅保留 `arm64-v8a` |
| 桌面图标 | 自适应图标（Material Symbols `brand_family` 谷歌四色前景 + Material You 单色 `monochrome` 层，顶栏同步复用 `ic_brand_family.xml`） |

## 2. 技术栈与当前版本

版本集中管理于 `gradle/libs.versions.toml` 与 `gradle/wrapper/gradle-wrapper.properties`：

- **Gradle Wrapper**: `9.9.4`
- **AGP**: `9.5.3`（原生支持 `compileSdk 37.2`）
- **Kotlin**: `2.5.0`（`jvmToolchain(17)`）
- **Compose BOM**: `2026.12.00`
- **Material 3 / Adaptive Navigation Suite**: `1.5.0`（`currentWindowAdaptiveInfoV2` + `WindowSizeClass`）
- **Material Icons Extended**: `1.7.8`
- **Navigation 3**: `1.2.2`（`navigation3-runtime` / `navigation3-ui`）
- **Lifecycle / ViewModel / Navigation3 ViewModel**: `2.11.1`
- **NavigationEvent**: `1.2.0`
- **Core KTX**: `1.20.0`
- **Activity Compose**: `1.13.1`
- **DataStore Preferences**: `1.3.0`
- **ProfileInstaller**: `1.4.1`（配合 `app/src/main/baseline-prof.txt` 自动编译进 Release `baseline.prof`）
- **Coroutines / Coroutines Test**: `1.11.0`
- **kotlinx-serialization-json**: `1.13.0`
- **OkHttp**: `5.5.1`（`response.body` 为非空 `ResponseBody`）
- **JUnit**: `4.13.2`

## 3. 代码结构

```text
LICENSE / NOTICE                          # Apache-2.0 协议与非官方客户端/商标免责声明
app/src/main/
├── AndroidManifest.xml                   # INTERNET, usesCleartextTraffic="false", singleTop, Deep Links, App Shortcuts, FileProvider
├── kotlin/dev/iamqwert/fonts/
│   ├── FontsApp.kt                       # Application 容器，全量 lazy 初始化（零主线程冷启动 I/O）
│   ├── DeepLinkParser.kt                 # fonts.google.com 深度链接与桌面快捷方式解析器
│   ├── MainActivity.kt                   # 原生 SplashScreen 退出动效、enableEdgeToEdge()、onNewIntent 路由、FontsTheme
│   ├── NavigationKeys.kt                 # HomeRoute, FontDetailRoute, FontCompareRoute, LibraryRoute, BagRoute, NotoRoute, LicensesRoute
│   ├── Navigation.kt                     # Navigation 3 NavDisplay（M3E 弹簧转场 + 预测性返回 + 全路由共享元素）+ NavigationSuiteScaffold + 键盘快捷键
│   ├── data/
│   │   ├── model/                        # FontModels, IconModels, BagModels, LibraryModels（全量 @Immutable）
│   │   ├── local/
│   │   │   ├── PreferencesStore.kt       # PreferencesDataSource + DataStore（主题 / 购物袋 / 收藏历史 / 预览文本，含损坏恢复）
│   │   │   ├── BaselineCatalog.kt        # 精简离线基线（防止冷启动空白）
│   │   │   ├── KnowledgeCatalog.kt       # 离线中英双语排版指南、术语表与常见问题
│   │   │   ├── NotoCatalog.kt            # Noto 全球多语言专题目录与书写系统样本
│   │   │   └── OpenSourceLicensesCatalog.kt # 完整第三方依赖、版权、SPDX 与 Apache-2.0 / SIL OFL 1.1 全文
│   │   ├── remote/
│   │   │   └── GoogleFontsApi.kt         # 免 Key 拉取 metadata/fonts、metadata/icons、css2 TTF、GitHub 可变 TTF、静态 SVG（30 MB 上限）
│   │   ├── cache/
│   │   │   ├── CacheStats.kt             # CacheSizeBreakdown 与字节容量格式化
│   │   │   ├── MetadataCache.kt          # cacheDir/metadata JSON 磁盘缓存、容量统计与清理
│   │   │   └── TypefaceCache.kt          # SymbolFontStatusSource + 内存 LRU + 120 MB 磁盘 LRU 缓存、清理与 Locale.US 可变轴构建
│   │   └── repository/                   # FontsRepository (FontsCatalogSource), IconsRepository (IconsCatalogSource), BagRepository, LibraryRepository
│   ├── export/
│   │   ├── CodeGenerators.kt             # Web <link>/@import/CSS、Compose FontFamily、VectorDrawable XML、Compose ImageVector
│   │   └── FileExporter.kt               # 剪贴板、MediaStore Downloads 保存、FileProvider 分享、路径穿越防护、可变 Typeface -> PNG
│   └── ui/
│       ├── theme/                        # Color.kt, Theme.kt (MaterialExpressiveTheme + MotionScheme.expressive()), Type.kt
│       ├── components/
│       │   ├── ExpressiveSlider.kt       # 基于 SliderState + rememberSliderState(trackRange=...) 的无弃用封装
│       │   ├── FloatingNavBar.kt         # 三 Tab 悬浮胶囊底栏（Icons / Fonts / Knowledge）
│       │   ├── TopSearchHeader.kt        # 固定顶部搜索栏（TextFieldState + FocusRequester + 品牌存储关于入口 + 主题 + 收藏 + 购物袋）
│       │   ├── StorageAboutDialog.kt     # 轻量存储与关于弹窗（三类缓存统计、一键清理缓存、独立开源许可页入口）
│       │   ├── KeyboardShortcuts.kt      # LocalSearchFocusTrigger 全局搜索聚焦信号
│       │   ├── StatusBarProtection.kt    # 状态栏渐变保护层
│       │   ├── SymbolGlyph.kt            # nativeCanvas + Variable TTF 无闪烁实时渲染
│       │   ├── FontPreviewText.kt        # 同步内存首帧命中 + 异步加载真实 TTF 预览文本
│       │   ├── SharedTransitionLocals.kt # Navigation 3 共享元素转场作用域与 sharedFontTitle 修饰符
│       │   └── CodeSnippetCard.kt        # M3E 代码卡片（统一容器描边、换行开关、折叠展开、一键复制）
│       ├── about/                        # LicensesScreen.kt（独立开源许可页：商标免责、资产说明、可搜索依赖表、许可证全文弹窗）
│       ├── icons/                        # IconsViewModel.kt, IconsScreen.kt, IconDetailSheet.kt（顶部固定自适应预览）
│       ├── fonts/                        # FontsViewModel.kt, FontsScreen.kt, FontDetailScreen.kt（含行高/字距与 UI 场景预览）, FontPairingHelper.kt, FontCompareScreen.kt, NotoScreen.kt
│       ├── knowledge/                    # KnowledgeScreen.kt (Guides / Glossary / FAQ + Article Sheet)
│       ├── library/                      # LibraryViewModel.kt, LibraryScreen.kt
│       └── bag/                          # BagViewModel.kt, BagScreen.kt
├── baseline-prof.txt                     # Release AOT 基准配置文件
└── res/
    ├── values/ & values-zh-rCN/          # strings.xml 中英双语
    ├── values/ & values-night/           # themes.xml, colors.xml (深/浅色原生 SplashScreen)
    ├── resources.properties              # AGP 自动生成 localeConfig 基准语言声明 (en-US)
    ├── drawable/ic_brand_family.xml, ic_launcher_*.xml & ic_shortcut_*.xml
    ├── mipmap-anydpi-v26/ic_launcher{,_round}.xml
    └── xml/{file_paths,shortcuts,data_extraction_rules}.xml
app/src/debug/res/                        # Debug 变体独立桌面名 (Fonts Debug) 与 .debug 快捷方式
app/src/test/kotlin/dev/iamqwert/fonts/   # 16 组本地单元测试（含 ViewModel/Repository 协程单测与开源合规单测）
app/src/androidTest/kotlin/dev/iamqwert/fonts/
└── MainFlowSmokeTest.kt                  # Compose UI 仪器冒烟测试（v2 API，双语自适应）
```

## 4. 关键技术细节（后续 Agent 必读）

1. **数据源与导出约定（均无需 API Key）**：
   - Fonts 元数据默认排序使用 `defaultSort` 升序；Icons 元数据已通过 `stripXssiPrefix` 去除 XSSI 前缀。
   - Material Symbols 静态 SVG `wght=400`、`GRAD=0`、`FILL=0` 省略（全默认时用 `default`）；负数 `GRAD` 用 `gradN25` / `gradN50`；SVG 负 `minY` 已由 `CodeGenerators` 自动 `translateY="960"` 修正。
   - `FileExporter.saveToDownloads` 写入系统 `MediaStore.Downloads` 并返回 `/Download/<subDir>/<fileName>`。
2. **Material 3 `1.5.0` / Compose BOM `2026.12.00` / Kotlin `2.5.0` 避坑与规范（0 警告）**：
   - 自适应窗口尺寸使用 `currentWindowAdaptiveInfoV2().windowSizeClass.isWidthAtLeastBreakpoint(...)`（旧版 `currentWindowAdaptiveInfo` 已弃用）。
   - `ModalBottomSheet` 状态使用 `rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))`（旧版 `rememberModalBottomSheetState` 已弃用），并配合 `contentWindowInsets = { WindowInsets(0.dp) }` + 边界 `NestedScrollConnection` + `LocalOverscrollFactory provides null` 规避嵌套滚动抖动（`b/486562294`）。
   - Kotlin 2.5 开启未使用返回值检查，忽略异常时避免直接丢弃 `runCatching { ... }` 返回值，应使用 `try / catch`。
   - 方向性图标统一使用 `Icons.AutoMirrored.Rounded.*`；`PullToRefreshBox` 使用 M3E `PullToRefreshDefaults.LoadingIndicator`。
   - `IconDetailSheet` 内置独立 `SnackbarHost` 浮层，且 `selectedIconAxes` 与首页 `filter.axes` 完全隔离。
3. **R8、签名与 JDK 27 静音配置**：
   - `app/proguard-rules.pro` 保持 `kotlinx-serialization` 模型、Navigation 3 `@Serializable` 路由键及 OkHttp/Okio 规则；`gradle.properties` 与 `gradlew` 已配置 `--enable-native-access=ALL-UNNAMED`。
   - 根目录 `release.jks` 与 `keystore.properties` 已加入 `.gitignore`，不提交至 Git。

## 5. 构建、测试与真机调试命令

- OS：Windows（PowerShell 5.1；命令串联使用 `;` 而非 `&&`）
- 协作约定：由开发者在本地执行 Gradle 编译、单测与真机装机，并将警告/错误反馈给 Agent 修复（项目根目录 `warning.txt` 仅用于临时传递编译警告，不提交至 Git）。

```powershell
# 构建 Debug/Release APK 并运行单元测试（零 Kotlin/AGP/Gradle 警告）
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon --warning-mode=summary

# 安装并启动到已连接设备
android run --apks="app\build\outputs\apk\debug\app-debug.apk" --activity="dev.iamqwert.fonts.MainActivity"
```

## 6. 待完成与可选增强

1. **撰写根目录 `README.md`**：开源发布前补充项目简介、截图、构建说明与免责声明。
2. **Release 包真机端到端验收**：安装正式签名 `app-release.apk`，完整验收 `Selection Bag`、Downloads 导出、FileProvider 分享、字体场景预览、存储清理、独立开源许可页、Noto 专题页、深度链接与与 `Fonts Debug` 共存。
3. **真机精确 Baseline Profile（可选）**：在手工 `app/src/main/baseline-prof.txt` 基础上，新增 `:baselineprofile` 模块通过真机 Macrobenchmark 抓取精确热方法配置。
4. **本地静态检查（可选）**：按需引入 `detekt` 或 `ktlint` 挂入 `./gradlew check`。
