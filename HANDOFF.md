# Fonts (Google Fonts Native Android) — Agent 交付文档

> 更新时间：2026-12-25  
> 原始需求：[新建项目.md](新建项目.md)

## 1. 项目概览与已锁定决策

一款弥补 Android Chrome PWA 体验不足的原生 **Google Fonts & Material Symbols** 客户端。

| 项目 | 值 |
| --- | --- |
| 应用名称 | `Fonts`（Debug 变体：`Fonts Debug`） |
| 包名 / `applicationId` | `dev.iamqwert.fonts`（Debug 变体：`dev.iamqwert.fonts.debug`，可与 Release 共存） |
| 默认启动页 | **Icons**（对应 Google Fonts Icons） |
| 核心模块 | `Icons`（Material Symbols / Material Icons）、`Fonts`（Google Fonts + 并排对比）、`Knowledge`（离线双语排版指南/术语/FAQ）、`Library`（收藏与浏览历史）、`Selection Bag`（购物袋） |
| 导航布局 | 手机竖屏：悬浮胶囊三 Tab 底栏（`Icons` / `Fonts` / `Knowledge`）+ 固定顶部搜索栏、主题切换、收藏与带角标购物袋图标；大屏/横屏（`>= 600.dp`）：`NavigationRail` + 双栏详情 |
| 视觉规范 | 严格 Edge-to-Edge、Material 3 Expressive、Dynamic Color（含深/浅色手动切换）、Android 13+ 原生 Splash Screen、Navigation 3 预测性返回、触感反馈 |
| 语言 | 中英双语跟随系统并支持 Android 13+ 系统级应用内语言切换（`generateLocaleConfig = true` + `resources.properties`），字体名与技术术语保留英文 |
| SDK / ABI | `minSdk 33` / `targetSdk 37` / `compileSdk 37.2`；仅保留 `arm64-v8a` |
| 桌面图标 | 自适应图标（Material Symbols `brand_family` 谷歌四色前景 + Material You 单色 `monochrome` 层，顶栏同步复用 `ic_brand_family.xml`） |

## 2. 技术栈与当前版本（最新稳定版）

版本集中管理于 `gradle/libs.versions.toml` 与 `gradle/wrapper/gradle-wrapper.properties`：

- **Gradle Wrapper**: `9.9.4`
- **AGP**: `9.5.3`（原生支持 `compileSdk 37.2`）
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
- **ProfileInstaller**: `1.4.1`（配合 `app/src/main/baseline-prof.txt` 自动编译进 Release `baseline.prof`）
- **Coroutines**: `1.11.0`
- **kotlinx-serialization-json**: `1.13.0`
- **OkHttp**: `5.5.1`（`response.body` 为非空 `ResponseBody`）
- **JUnit**: `4.13.2`

## 3. 代码结构

```text
app/src/main/
├── AndroidManifest.xml                   # INTERNET, usesCleartextTraffic="false", singleTop, Deep Links, App Shortcuts, FileProvider
├── kotlin/dev/iamqwert/fonts/
│   ├── FontsApp.kt                       # Application 容器，持有 Api / Cache / Repo / PreferencesStore
│   ├── DeepLinkParser.kt                 # fonts.google.com 深度链接与桌面快捷方式解析器
│   ├── MainActivity.kt                   # 原生 SplashScreen 退出动效、enableEdgeToEdge()、onNewIntent 路由、FontsTheme
│   ├── NavigationKeys.kt                 # HomeRoute, FontDetailRoute, FontCompareRoute, LibraryRoute, BagRoute, NotoRoute
│   ├── Navigation.kt                     # Navigation 3 NavDisplay（含预测性返回）+ 自适应 Rail/FloatingNavBar + Snackbar
│   ├── data/
│   │   ├── model/
│   │   │   ├── FontModels.kt             # FontFamilyItem, FontAxis, AxisRegistryEntry, FontFilterState, CompareLayoutMode
│   │   │   ├── IconModels.kt             # SymbolStyle, SymbolAxes, SymbolIconItem, IconFilterState, IconViewMode
│   │   │   ├── BagModels.kt              # ThemeMode, BagFontItem, BagIconItem, SelectionBagState
│   │   │   └── LibraryModels.kt          # FavoriteFont/Icon, HistoryItem, LibraryState
│   │   ├── local/
│   │   │   ├── PreferencesStore.kt       # DataStore: 主题模式 / 购物袋 / 收藏历史 / 预览文本
│   │   │   ├── BaselineCatalog.kt        # 精简离线基线（防止冷启动空白）
│   │   │   ├── KnowledgeCatalog.kt       # 离线中英双语排版指南、术语表与常见问题
│   │   │   └── NotoCatalog.kt            # Noto 全球多语言专题目录与书写系统样本
│   │   ├── remote/
│   │   │   └── GoogleFontsApi.kt         # 免 Key 拉取 metadata/fonts、metadata/icons、css2 TTF、GitHub 可变 TTF、静态 SVG
│   │   ├── cache/
│   │   │   ├── MetadataCache.kt          # cacheDir/metadata JSON 磁盘缓存
│   │   │   └── TypefaceCache.kt          # 内存 LRU (120 字体 / 96 图标变体) + 磁盘 TTF 缓存、FontVariationAxis 构建
│   │   └── repository/
│   │       ├── FontsRepository.kt        # 3 天 TTL 刷新
│   │       ├── IconsRepository.kt        # 7 天 TTL 刷新
│   │       ├── BagRepository.kt          # 购物袋增删清
│   │       └── LibraryRepository.kt      # 收藏夹与浏览历史持久化
│   ├── export/
│   │   ├── CodeGenerators.kt             # Web <link>/@import/CSS、Compose FontFamily、VectorDrawable XML、Compose ImageVector
│   │   └── FileExporter.kt               # 剪贴板、MediaStore Downloads 保存 (/Download/...)、FileProvider 分享、可变 Typeface -> PNG
│   └── ui/
│       ├── theme/                        # Color.kt, Theme.kt (MaterialExpressiveTheme + MotionScheme.expressive()), Type.kt
│       ├── components/
│       │   ├── ExpressiveSlider.kt       # 基于 SliderState + rememberSliderState(trackRange=...) 的无弃用封装
│       │   ├── FloatingNavBar.kt         # 三 Tab 悬浮胶囊底栏（Icons / Fonts / Knowledge）
│       │   ├── TopSearchHeader.kt        # 固定顶部搜索栏（TextFieldState + 品牌标识 + 主题切换 + 收藏 + 角标购物袋）
│       │   ├── StatusBarProtection.kt    # 状态栏渐变保护层
│       │   ├── SymbolGlyph.kt            # nativeCanvas + Variable TTF 无闪烁实时渲染（保留上一帧 Typeface）
│       │   ├── FontPreviewText.kt        # 同步内存首帧命中 + 异步加载真实 TTF 预览文本
│       │   ├── SharedTransitionLocals.kt # Navigation 3 共享元素转场作用域与 sharedFontTitle 修饰符
│       │   └── CodeSnippetCard.kt        # Material 3 Expressive 代码卡片（统一容器描边、换行开关、折叠展开、一键复制）
│       ├── icons/                        # IconsViewModel.kt, IconsScreen.kt, IconDetailSheet.kt（顶部固定自适应预览）
│       ├── fonts/                        # FontsViewModel.kt, FontsScreen.kt, FontDetailScreen.kt, FontCompareScreen.kt, NotoScreen.kt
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
app/src/test/kotlin/dev/iamqwert/fonts/   # 9 组本地单元测试（31 个用例）
app/src/androidTest/kotlin/dev/iamqwert/fonts/
└── MainFlowSmokeTest.kt                  # Compose UI 仪器冒烟测试（v2 API，双语自适应）
```

## 4. 关键技术细节（后续 Agent 必读）

1. **数据源与导出约定（均无需 API Key）**：
   - Fonts 元数据默认排序使用 `defaultSort` 升序；Icons 元数据已通过 `stripXssiPrefix` 去除 XSSI 前缀。
   - Material Symbols 静态 SVG `wght=400`、`GRAD=0`、`FILL=0` 省略（全默认时用 `default`）；负数 `GRAD` 用 `gradN25` / `gradN50`；SVG 负 `minY` 已由 `CodeGenerators` 自动 `translateY="960"` 修正。
   - `FileExporter.saveToDownloads` 写入系统 `MediaStore.Downloads` 并返回 `/Download/<subDir>/<fileName>`。
2. **Material 3 `1.5.0` / Compose BOM `2026.12.00` 避坑与规范（0 警告）**：
   - 方向性图标统一使用 `Icons.AutoMirrored.Rounded.*`（`ArrowBack`、`CompareArrows`、`Help`、`Sort`、`OpenInNew`）。
   - `PullToRefreshBox` 使用 M3E `PullToRefreshDefaults.LoadingIndicator`。
   - `ModalBottomSheet` 含可滚动内容时，设置 `contentWindowInsets = { WindowInsets(0.dp) }` + 边界 `NestedScrollConnection` + `LocalOverscrollFactory provides null`，规避 M3 1.4/1.5 嵌套滚动锚点抖动（`b/486562294`）。
   - `IconDetailSheet` 内置独立 `SnackbarHost` 浮层，且 `selectedIconAxes` 与首页 `filter.axes` 完全隔离，弹窗内调节可变轴不影响首页列表。
   - `SymbolGlyph` 保留 `lastLoadedTypeface` 直到新轴变体 `Typeface` 构建完成，杜绝拖动滑块时的占位闪烁。
   - `NavDisplay` 已配置 `transitionSpec`、`popTransitionSpec` 与基于 `NavigationEvent.EDGE_LEFT` / `EDGE_RIGHT` 的 `predictivePopTransitionSpec`。
3. **R8 与 JDK 27 静音配置**：
   - `app/proguard-rules.pro` 保持 `kotlinx-serialization` 模型、Navigation 3 `@Serializable` 路由键及 OkHttp/Okio 规则；`gradle.properties` 与 `gradlew` 已配置 `--enable-native-access=ALL-UNNAMED`。

## 5. 构建、测试与真机调试命令

- OS：Windows（PowerShell 5.1；命令串联使用 `;` 而非 `&&`）
- 协作约定：由开发者在本地执行 Gradle 编译、单测与真机装机，并将警告/错误反馈给 Agent 修复（项目根目录 `warning.txt` 仅用于临时传递编译警告，不提交至 Git）。

```powershell
# 构建 Debug/Release APK 并运行单元测试（零 Kotlin/AGP/Gradle 警告）
.\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --no-daemon --warning-mode=summary

# 安装并启动到已连接设备
android run --apks="app\build\outputs\apk\debug\app-debug.apk" --activity="dev.iamqwert.fonts.MainActivity"
```

## 6. 当前状态与验证结果

- **P0 / P1 / P2 已全部完成并真机验收通过**：包含 MVP、双栏宽屏、Material Icons 5 变体、完整 Filters、多字体并排对比、收藏与浏览历史、Knowledge & FAQ、原生启动遮罩、Navigation 3 预测性返回、M3E 下拉刷新与全部 UX 细节修复。
- **P3.1 Noto 全球多语言专题页已完成（`eb01674`）**：`NotoScreen` / `NotoCatalog` / `NotoRoute` 已以 Fonts 页二级入口接入，并附 `NotoCatalogTest`。
- **现代 Android 第一/二/三梯队（本地部分）与 UI/UX 优化已全部通过（31 个单测 + 仪器冒烟测试全绿，0 警告）**：
  - 架构与规范：仅保留 `arm64-v8a`；Debug 变体独立 `.debug` 包名后缀（`Fonts Debug`，可与 Release 共存）；Android 13+ 系统级应用内语言（`generateLocaleConfig = true` + `localeFilters`）；Android 12+ `data_extraction_rules.xml`；严格本地 Lint 门禁；`profileinstaller` + `baseline-prof.txt` Release 预编译加速。
  - 原生体验与动效：`fonts.google.com` 深度链接接管 + 4 项桌面快捷方式；Navigation 3 `SharedTransitionLayout` 字体标题共享元素转场；`IconDetailSheet` 顶部固定自适应图标预览；`CodeSnippetCard` 统一容器描边与 `CodeGenerators` 代码缩进修复。
  - 性能、安全与稳定性：`FontsApp` 懒加载与零主线程冷启动 I/O、高频模型全量 `@Immutable`、全仓 `collectAsStateWithLifecycle()`、`FontPreviewText` 同步内存首帧命中、120 MB LRU 磁盘缓存、`usesCleartextTraffic="false"`、30 MB 下载上限、导出路径穿越防护、`Locale.US` 可变轴格式化与 DataStore 损坏自动恢复。

## 7. 待完成与后续提升建议

### v1.0.0 正式发版收尾
1. **生成正式签名密钥**：项目根目录尚无 `release.jks`（当前 `assembleRelease` 会自动回退 `debug` 签名），按 `keystore.properties` 生成 `release.jks` 后构建正式签名 Release APK。
2. **Release 包真机端到端验收**：安装 `app-release.apk`，实测 `Selection Bag` 批量导出、Downloads 写入、FileProvider 分享、Noto 专题页、深度链接、桌面快捷方式、系统内应用语言切换，以及与 `Fonts Debug` 的双包共存。

### v1.1 现代化提升路线图（暂不涉及 GitHub CI）
1. **大屏与折叠屏真正自适应（Adaptive）**：将 `Navigation.kt` 中的 `BoxWithConstraints`（`maxWidth >= 600.dp`）升级为 `WindowSizeClass` + `NavigationSuiteScaffold` / `ListDetailPaneScaffold`（已引入 `material3-adaptive-navigation-suite`），补齐外接键盘快捷键（如 `Ctrl+K` 聚焦搜索、`Esc` 关闭弹窗）。
2. **排版产品力与开发者工作流**：
   - `FontDetailScreen` 增加行高（`lineHeight`）与字距（`letterSpacing`）滑块，以及「文章 / 卡片 / 标题+正文配对」真实 UI 场景预览，支持一键送入 `FontCompareScreen`。
   - 增加轻量「存储与关于」弹窗，展示磁盘缓存占用、一键清理缓存、版本号与开源协议说明。
3. **共享元素转场与 M3E 动效补全**：扩展 `SharedTransitionLayout` 覆盖 `NotoScreen` / `LibraryScreen` / `BagScreen` → `FontDetailScreen` 入口以及字体预览样本本身，继续精调 `MaterialTheme.motionScheme` 弹簧动效。
4. **真机精确 Baseline Profile**：在手工 `app/src/main/baseline-prof.txt` 基础上，新增 `:baselineprofile` 模块通过真机 Macrobenchmark 实测抓取覆盖 Compose / Material 3 内部热方法的精确配置文件。
5. **ViewModel 协程单测与本地静态检查**：基于 `kotlinx-coroutines-test` 补齐 `IconsViewModel` / `FontsViewModel` / `BagRepository` / `LibraryRepository` 协程单测，扩展 `MainFlowSmokeTest` 覆盖字体详情、Noto 与搜索链路；引入本地 `detekt` 或 `ktlint` 挂入 `./gradlew check`。
