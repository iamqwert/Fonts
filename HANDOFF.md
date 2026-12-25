# Fonts (Google Fonts Native Android) — Agent 交付文档

> 更新时间：2026-12-25  
> 原始需求：[新建项目.md](新建项目.md)

## 1. 项目概览与已锁定决策

一款弥补 Android Chrome PWA 体验不足的原生 **Google Fonts & Material Symbols** 客户端。

| 项目 | 值 |
| --- | --- |
| 应用名称 | `Fonts` |
| 包名 / `applicationId` | `dev.iamqwert.fonts` |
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
│       │   ├── FontPreviewText.kt        # 异步加载真实 TTF 预览文本
│       │   └── CodeSnippetCard.kt        # Material 3 Expressive 代码卡片（换行开关、8 行折叠展开、一键复制、自由选中）
│       ├── icons/                        # IconsViewModel.kt, IconsScreen.kt, IconDetailSheet.kt
│       ├── fonts/                        # FontsViewModel.kt, FontsScreen.kt, FontDetailScreen.kt, FontCompareScreen.kt, NotoScreen.kt
│       ├── knowledge/                    # KnowledgeScreen.kt (Guides / Glossary / FAQ + Article Sheet)
│       ├── library/                      # LibraryViewModel.kt, LibraryScreen.kt
│       └── bag/                          # BagViewModel.kt, BagScreen.kt
└── res/
    ├── values/ & values-zh-rCN/          # strings.xml 中英双语
    ├── values/ & values-night/           # themes.xml, colors.xml (深/浅色原生 SplashScreen)
    ├── resources.properties              # AGP 自动生成 localeConfig 基准语言声明 (en-US)
    ├── drawable/ic_brand_family.xml, ic_launcher_*.xml & ic_shortcut_*.xml
    ├── mipmap-anydpi-v26/ic_launcher{,_round}.xml
    └── xml/{file_paths,shortcuts,data_extraction_rules}.xml
app/src/test/kotlin/dev/iamqwert/fonts/
├── CodeGeneratorsTest.kt                 # SymbolAxes URL 段、负 viewBox 偏移、ImageVector DSL、Web link 单测
├── FontCompareTest.kt                    # 多字体并排对比状态单测
├── LibraryStateTest.kt                   # 收藏与浏览历史状态单测
├── KnowledgeCatalogTest.kt               # 双语 Knowledge 目录与搜索过滤单测
├── NotoCatalogTest.kt                    # Noto 书写系统目录与筛选匹配单测
├── DeepLinkParserTest.kt                 # fonts.google.com 深度链接、快捷方式与路径穿越拦截单测
├── GoogleFontsApiParsingTest.kt          # XSSI 剥离、TTF URL 提取与目录 JSON 解析单测
├── CatalogFilterAndBagTest.kt            # 字体筛选计数、字重匹配与购物袋组合导出单测
└── SecurityAndStabilityTest.kt           # 文件名清洗与非英语 Locale 可变轴格式单测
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
- **Release 发版加固、原生体验与现代 Android 第一梯队已全部通过（30 个单元测试全绿，0 警告）**：
  - `fonts.google.com` 深度链接接管 + 4 项桌面长按快捷方式（Icons / Fonts / Favorites / Bag）。
  - 仅保留 `arm64-v8a` ABI；启用 Android 13+ 系统级应用内语言（`generateLocaleConfig = true` + `localeFilters`）与 Android 12+ `data_extraction_rules.xml`。
  - 性能与冷启动：`FontsApp` 全量懒加载与 `TypefaceCache`/`MetadataCache` 构造函数零主线程 I/O、`FontPreviewText` 同步内存首帧命中、32 分片固定锁池、120 MB LRU 磁盘缓存上限；全仓状态收集统一升级为 `collectAsStateWithLifecycle()`。
  - 安全性与稳定性：`usesCleartextTraffic="false"`、30 MB 下载上限、导出文件名清洗与 `canonicalPath` 校验、`Locale.US` 可变轴格式化、DataStore 损坏自动恢复、Repository `CancellationException` 放行与无障碍描述补齐。

## 7. 待完成（v1.0.0 正式发版）

1. **生成正式签名密钥**：项目根目录尚无 `release.jks`（当前 `assembleRelease` 会自动回退 `debug` 签名），按 `keystore.properties` 生成 `release.jks` 后构建正式签名 Release APK。
2. **Release 包真机端到端验收**：安装 `app-release.apk`，实测 `Selection Bag` 批量导出、Downloads 写入、FileProvider 分享、Noto 专题页及混淆后的路由/序列化稳定性。
