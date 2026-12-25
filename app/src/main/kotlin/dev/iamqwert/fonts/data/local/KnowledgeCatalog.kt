package dev.iamqwert.fonts.data.local

data class KnowledgeSection(
    val heading: String,
    val body: String,
)

data class KnowledgeArticle(
    val id: String,
    val topic: String,
    val title: String,
    val summary: String,
    val readMinutes: Int,
    val sections: List<KnowledgeSection>,
    val takeaways: List<String>,
)

data class GlossaryEntry(
    val term: String,
    val localizedName: String,
    val category: String,
    val definition: String,
)

data class FaqEntry(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
)

object KnowledgeCatalog {

    fun articles(isChinese: Boolean): List<KnowledgeArticle> =
        if (isChinese) articlesZh else articlesEn

    fun glossary(isChinese: Boolean): List<GlossaryEntry> =
        if (isChinese) glossaryZh else glossaryEn

    fun faqs(isChinese: Boolean): List<FaqEntry> =
        if (isChinese) faqsZh else faqsEn

    fun filterArticles(items: List<KnowledgeArticle>, query: String): List<KnowledgeArticle> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter { article ->
            article.title.contains(q, ignoreCase = true) ||
                article.summary.contains(q, ignoreCase = true) ||
                article.topic.contains(q, ignoreCase = true) ||
                article.sections.any {
                    it.heading.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true)
                } ||
                article.takeaways.any { it.contains(q, ignoreCase = true) }
        }
    }

    fun filterGlossary(items: List<GlossaryEntry>, query: String): List<GlossaryEntry> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter { entry ->
            entry.term.contains(q, ignoreCase = true) ||
                entry.localizedName.contains(q, ignoreCase = true) ||
                entry.category.contains(q, ignoreCase = true) ||
                entry.definition.contains(q, ignoreCase = true)
        }
    }

    fun filterFaqs(items: List<FaqEntry>, query: String): List<FaqEntry> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter { faq ->
            faq.question.contains(q, ignoreCase = true) ||
                faq.answer.contains(q, ignoreCase = true) ||
                faq.category.contains(q, ignoreCase = true)
        }
    }

    private val articlesZh = listOf(
        KnowledgeArticle(
            id = "variable_fonts",
            topic = "可变字体",
            title = "可变字体与设计轴入门",
            summary = "了解单个字体文件如何通过 wght、wdth、opsz 等可变轴连续调节字重、字宽与视觉尺寸。",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "什么是可变字体？",
                    body = "传统静态字体需要为 Regular、Medium、Bold、Italic 等每种字形提供独立文件；可变字体（Variable Fonts）将整个变化空间打包进单个文件，通过一条或多条连续的设计轴即时插值。",
                ),
                KnowledgeSection(
                    heading = "常见注册轴（Registered Axes）",
                    body = "字重轴 wght（100–900）控制笔画粗细；字宽轴 wdth 控制字符紧凑与舒展程度；视觉尺寸轴 opsz 会针对小字号自动增粗细节、大标题自动收细对比；斜度轴 slnt 与真斜体轴 ital 分别控制机械倾斜与手写斜体切换。",
                ),
                KnowledgeSection(
                    heading = "性能与排版优势",
                    body = "在移动端和网页上，只需加载一个可变字体文件即可替代多达十几个静态字重文件，减少网络请求数，并能根据深色模式微调 GRAD（粗细微调）避免浅色字在暗底上产生光晕发虚。",
                ),
            ),
            takeaways = listOf(
                "单个可变字体文件即可覆盖多档字重与字宽，减少包体积与请求次数。",
                "深色模式下微调 GRAD 轴，可在不改变字符宽度的前提下改善对比度。",
                "小字号正文开启 opsz 自动视觉尺寸适配，能显著提升清晰度。",
            ),
        ),
        KnowledgeArticle(
            id = "choosing_pairing",
            topic = "字体搭配",
            title = "正文与标题字体的选择与搭配原则",
            summary = "掌握衬线、无衬线与等宽字体的性格差异，建立清晰而克制的层级关系。",
            readMinutes = 5,
            sections = listOf(
                KnowledgeSection(
                    heading = "先定正文，再选标题",
                    body = "正文承担 80% 以上的阅读时长，应优先保证中低字号下的识别度：适中的 x-height、开放的字怀（Counter）以及清晰区分的易混字符（如 I、l、1）。确定正文后，再为标题挑选更有表现力的展示字体。",
                ),
                KnowledgeSection(
                    heading = "对比而非冲突",
                    body = "经典的搭配方式是「衬线标题 + 无衬线正文」或反向组合；如果同属无衬线家族，则应让字宽、比例或字重拉开足够差距，避免两款过于接近的字体产生视觉犹豫。",
                ),
                KnowledgeSection(
                    heading = "控制字体族数量",
                    body = "多数应用与网页只需 1–2 个字体族即可完成全部层级：利用字号、字重与字距（Tracking）变化往往比堆叠三四种字体更耐看、加载也更快。",
                ),
            ),
            takeaways = listOf(
                "优先验证 14sp–16sp 正文的可读性，再决定标题展示字体。",
                "利用本应用的「并排对比」功能，将 2–4 款候选字体放在相同字号下直观评估。",
                "尽量将界面中的字体族控制在 2 个以内，靠字重与字号建立层级。",
            ),
        ),
        KnowledgeArticle(
            id = "material_symbols",
            topic = "Material Symbols",
            title = "Material Symbols 四大可变轴实战指南",
            summary = "全面掌握 FILL、wght、GRAD 与 opsz 四个图标轴，在不同状态与密度下保持像素级锐利。",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "FILL：从线框到实心的状态过渡",
                    body = "FILL 取值 0 为线框态，1 为实心填充态。Material 3 推荐导航栏或筛选按钮在「未选中」时用 FILL=0、「选中」时切换为 FILL=1，用平滑过渡强化反馈。",
                ),
                KnowledgeSection(
                    heading = "wght 与 GRAD：粗细与视觉补偿",
                    body = "wght（100–700）对应图标笔画的基础粗细，常与配套文字的字重呼应；GRAD（-50 到 200）用于微调视觉重量而不改变图标外框，特别适合深色主题降噪（如 -25）或强调态微增粗。",
                ),
                KnowledgeSection(
                    heading = "opsz：按显示尺寸匹配笔画比例",
                    body = "图标从 20dp 放大到 48dp 时，若只做等比缩放会让线条显得臃肿。将 opsz 与实际显示尺寸对齐（20、24、40、48），可确保小尺寸清晰、大尺寸精致。",
                ),
            ),
            takeaways = listOf(
                "选中态优先切换 FILL=1，与未选中态 FILL=0 形成自然对比。",
                "深色背景可将 GRAD 设为 -25，缓解白色线条的视觉膨胀。",
                "导出 PNG 或 Android XML 前，先将 opsz 调整至接近目标使用尺寸。",
            ),
        ),
        KnowledgeArticle(
            id = "multilingual_cjk",
            topic = "多语言排版",
            title = "多语种与中日韩（CJK）字体选型要点",
            summary = "理解 Noto 家族、字形覆盖率与回退链，让中英混排在不同设备上保持一致气质。",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "拉丁与 CJK 的结构差异",
                    body = "拉丁字母以基线（Baseline）与 x-height 为视觉锚点，而汉字、假名与谚文落在近似正方形的全角字身框内。混排时若基线或重心未对齐，容易显得高低错落。",
                ),
                KnowledgeSection(
                    heading = "善用 Noto 与配套字体",
                    body = "Noto Sans SC 与 Noto Serif SC 等字体在设计之初就与拉丁字符共享笔画比例与重心，能最大限度避免「豆腐块（Tofu）」缺字问题。",
                ),
                KnowledgeSection(
                    heading = "字重匹配与行高",
                    body = "由于汉字笔画密度高于拉丁字母，中文正文通常建议行高设为字号的 150% 至 170%，并尽量避免过细（100–200）或过重（800–900）的字重用于长段落。",
                ),
            ),
            takeaways = listOf(
                "使用「筛选 → 文字系统」快速定位支持简体中文、日文或韩文的字体。",
                "长段中文正文行高建议 150% 至 170%，字重优先 400（Regular）与 500（Medium）。",
                "跨语种产品可优先以 Noto Sans 或 Noto Serif 作为兜底回退字体。",
            ),
        ),
        KnowledgeArticle(
            id = "open_source_licensing",
            topic = "开源协议",
            title = "Google Fonts 开源字体协议（OFL 与 Apache）解读",
            summary = "快速理清 SIL Open Font License 与 Apache 2 在商业项目、App 内嵌与二次修改中的边界。",
            readMinutes = 3,
            sections = listOf(
                KnowledgeSection(
                    heading = "SIL Open Font License（OFL）",
                    body = "Google Fonts 中绝大多数采用 OFL 协议：允许免费用于个人与商业项目、印刷品、网站及移动端应用打包分发，无需支付版税，也无需公开你的应用源码。",
                ),
                KnowledgeSection(
                    heading = "核心限制条款",
                    body = "OFL 禁止将字体文件本身单独售卖；如果你修改了字体并重新分发，须保留版权声明与协议文本，且不得沿用原作者声明的保留字体名称（Reserved Font Name）。",
                ),
                KnowledgeSection(
                    heading = "Apache License",
                    body = "部分早期字体及 Material Symbols 图标使用 Apache 协议，同样允许商用、内嵌与修改，只需在分发包中附带协议副本与声明。",
                ),
            ),
            takeaways = listOf(
                "Google Fonts 目录中的字体均可免费用于商业应用、网站与印刷物。",
                "内嵌 TTF 或 OTF 到安装包时，建议在开源许可页保留对应 OFL 或 Apache 声明。",
                "禁止将开源字体文件本身单独打包出售。",
            ),
        ),
    )

    private val articlesEn = listOf(
        KnowledgeArticle(
            id = "variable_fonts",
            topic = "Variable Fonts",
            title = "Getting Started with Variable Fonts & Axes",
            summary = "Learn how a single variable font file smoothly interpolates weight, width, and optical size across continuous axes.",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "What is a Variable Font?",
                    body = "Static fonts ship separate files for Regular, Medium, Bold, and Italic. Variable fonts pack the entire design space into one file, letting you dial exact values along one or more axes.",
                ),
                KnowledgeSection(
                    heading = "Registered Axes to Know",
                    body = "Weight (wght, 100–900) controls stroke thickness; Width (wdth) adjusts horizontal proportion; Optical Size (opsz) adapts stroke contrast for small body text versus large headlines; Slant (slnt) and Italic (ital) handle oblique and cursive forms.",
                ),
                KnowledgeSection(
                    heading = "Performance & Dark Mode Polish",
                    body = "One variable file replaces a dozen static weights, cutting network requests and bundle bloat. Tuning Grade (GRAD) in dark mode compensates for halation without shifting layout widths.",
                ),
            ),
            takeaways = listOf(
                "Replace multiple static weight files with a single variable font to shrink app and web payloads.",
                "Use GRAD in dark themes to adjust perceived weight without triggering text reflow.",
                "Match opsz to display size so small body copy stays crisp and large headlines stay refined.",
            ),
        ),
        KnowledgeArticle(
            id = "choosing_pairing",
            topic = "Pairing",
            title = "Choosing & Pairing Typefaces with Confidence",
            summary = "Balance contrast and harmony across serif, sans-serif, and monospace families to build clear visual hierarchy.",
            readMinutes = 5,
            sections = listOf(
                KnowledgeSection(
                    heading = "Start with Body Copy",
                    body = "Body text carries most of the reading load. Prioritize legibility at 14sp–16sp: generous x-height, open counters, and unmistakable lookalike characters (I, l, 1) before choosing a display face.",
                ),
                KnowledgeSection(
                    heading = "Contrast Without Clashing",
                    body = "Pairing a serif headline with a neutral sans-serif body remains timeless. When combining two sans-serifs, ensure clear contrast in proportion, weight, or structure so they feel intentional rather than accidental.",
                ),
                KnowledgeSection(
                    heading = "Keep Your Palette Tight",
                    body = "Most interfaces thrive with 1–2 families. Strong hierarchy comes from scale, weight, and spacing rather than mixing three or four competing typefaces.",
                ),
            ),
            takeaways = listOf(
                "Validate body readability first, then select a complementary display font.",
                "Use this app's side-by-side Compare view to inspect 2–4 candidates at identical sizes.",
                "Stick to at most two font families per UI and lean on weight and scale for hierarchy.",
            ),
        ),
        KnowledgeArticle(
            id = "material_symbols",
            topic = "Material Symbols",
            title = "Mastering the Four Material Symbols Axes",
            summary = "Use FILL, wght, GRAD, and opsz together so icons stay sharp across active states, densities, and dark themes.",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "FILL for Active States",
                    body = "FILL=0 renders outlined icons while FILL=1 renders solid fills. Material 3 uses this transition in navigation bars and chips to clearly communicate selection.",
                ),
                KnowledgeSection(
                    heading = "wght & GRAD for Optical Balance",
                    body = "Set wght (100–700) to harmonize with neighboring typography. Use GRAD (-50 to 200) for subtle emphasis or dark-mode compensation (-25) without altering icon bounds.",
                ),
                KnowledgeSection(
                    heading = "opsz for Pixel-Sharp Scaling",
                    body = "Simply scaling a 24dp vector up to 48dp makes strokes look heavy. Aligning opsz (20, 24, 40, 48) to the rendered size preserves crisp proportions.",
                ),
            ),
            takeaways = listOf(
                "Switch from FILL=0 to FILL=1 to signify selected navigation and toggle states.",
                "Dial GRAD to -25 on dark surfaces to reduce white-on-dark stroke bloom.",
                "Match opsz to your target size before exporting PNG or Android VectorDrawable XML.",
            ),
        ),
        KnowledgeArticle(
            id = "multilingual_cjk",
            topic = "Multilingual",
            title = "Designing for Multilingual & CJK Typography",
            summary = "Understand Noto coverage, baseline harmony, and line-height tuning for mixed-script interfaces.",
            readMinutes = 4,
            sections = listOf(
                KnowledgeSection(
                    heading = "Script Structure Differences",
                    body = "Latin glyphs anchor to a baseline and x-height, while Chinese, Japanese, and Korean characters occupy a uniform em-box. Harmonizing visual centers keeps mixed-script lines steady.",
                ),
                KnowledgeSection(
                    heading = "Eliminating Tofu with Noto",
                    body = "Noto families are engineered for broad Unicode coverage and consistent stroke proportions across scripts, preventing missing-glyph boxes.",
                ),
                KnowledgeSection(
                    heading = "Line Height & Weight Discipline",
                    body = "Dense CJK strokes benefit from 150% to 170% line height and balanced body weights (400–500) rather than hairline or ultra-black styles.",
                ),
            ),
            takeaways = listOf(
                "Filter by Writing System to find families with native Chinese, Japanese, Korean, or Arabic support.",
                "Use 150% to 170% line height for long-form CJK body text.",
                "Pair Latin primary fonts with Noto Sans or Noto Serif as dependable fallbacks.",
            ),
        ),
        KnowledgeArticle(
            id = "open_source_licensing",
            topic = "Licensing",
            title = "Understanding OFL & Apache Font Licenses",
            summary = "Know your rights and obligations when embedding open-source Google Fonts in commercial apps, sites, and print.",
            readMinutes = 3,
            sections = listOf(
                KnowledgeSection(
                    heading = "SIL Open Font License (OFL)",
                    body = "Most Google Fonts use OFL. You may freely use, embed, and distribute them in commercial apps, websites, games, and print without royalties or open-sourcing your product.",
                ),
                KnowledgeSection(
                    heading = "Key Conditions",
                    body = "Font files may not be sold on their own. Modified versions must preserve the copyright notice and license, and cannot reuse any Reserved Font Name.",
                ),
                KnowledgeSection(
                    heading = "Apache License",
                    body = "Material Symbols and select families use the Apache License, also permitting commercial use and bundling as long as the license notice is included.",
                ),
            ),
            takeaways = listOf(
                "All fonts in the catalog are free for both personal and commercial projects.",
                "Include the accompanying OFL or Apache license notice when bundling TTF or OTF files.",
                "Never resell standalone open-source font files by themselves.",
            ),
        ),
    )

    private val glossaryZh = listOf(
        GlossaryEntry("Serif", "衬线体", "分类", "笔画末端带有装饰性衬脚（衬线）的字体，常用于长篇阅读与经典气质标题。"),
        GlossaryEntry("Sans-serif", "无衬线体", "分类", "笔画末端无衬线装饰、线条简洁现代的字体，是移动端与屏幕界面的主流选择。"),
        GlossaryEntry("Monospace", "等宽字体", "分类", "每个字符占据完全相同水平宽度的字体，广泛用于代码编辑器、终端与数字表格对齐。"),
        GlossaryEntry("Variable Font", "可变字体", "技术", "在单个字体文件中通过一条或多条连续轴动态生成无限种字重、字宽与风格组合的 OpenType 字体。"),
        GlossaryEntry("wght (Weight)", "字重轴", "可变轴", "控制笔画粗细的标准注册轴，常见范围 100（Thin）至 900（Black），400 为常规正文。"),
        GlossaryEntry("opsz (Optical Size)", "视觉尺寸轴", "可变轴", "根据字号自动优化笔画对比与细节开度的轴：小字号更厚实易读，大字号更优雅锐利。"),
        GlossaryEntry("GRAD (Grade)", "粗细微调轴", "可变轴", "在不改变字符总宽度的前提下微调笔画视觉重量，避免换行抖动，常用于深色模式补偿。"),
        GlossaryEntry("FILL", "填充轴", "图标轴", "Material Symbols 专属轴（0–1），用于在线框图标与实心图标之间无缝过渡。"),
        GlossaryEntry("x-height", "x 高度", "字形解剖", "小写字母 x 的高度。较高的 x-height 通常能显著提升小字号在手机屏幕上的清晰度。"),
        GlossaryEntry("Baseline", "基线", "字形解剖", "绝大多数拉丁字母底部所依托的隐形水平参考线，降部字母（如 g、p、y）会延伸到基线下方。"),
        GlossaryEntry("Kerning", "字偶距", "排版", "针对特定相邻字符对（如 AV、To）的局部间距微调，使整行文字视觉密度均匀。"),
        GlossaryEntry("Tracking", "字间距", "排版", "对一整段文字统一增减字符间距的操作；全大写短标题通常适合略微增加字间距。"),
    )

    private val glossaryEn = listOf(
        GlossaryEntry("Serif", "Serif", "Classification", "A typeface with small decorative strokes (serifs) at the ends of stems, prized for editorial readability and classic tone."),
        GlossaryEntry("Sans-serif", "Sans-serif", "Classification", "A clean typeface without terminal serifs, widely favored for digital interfaces and mobile screens."),
        GlossaryEntry("Monospace", "Monospace", "Classification", "A typeface where every glyph occupies the exact same horizontal advance, ideal for code, terminals, and tabular figures."),
        GlossaryEntry("Variable Font", "Variable Font", "Technology", "An OpenType font storing a continuous design space in one file, enabling smooth interpolation across axes."),
        GlossaryEntry("wght (Weight)", "Weight Axis", "Variable Axis", "Registered axis controlling stroke thickness, typically spanning 100 (Thin) to 900 (Black), with 400 as Regular."),
        GlossaryEntry("opsz (Optical Size)", "Optical Size Axis", "Variable Axis", "Registered axis adapting stroke contrast and spacing to point size—sturdier at small sizes, refined at display sizes."),
        GlossaryEntry("GRAD (Grade)", "Grade Axis", "Variable Axis", "Adjusts perceived stroke weight without changing glyph advance widths, preventing reflow in hover or dark-mode states."),
        GlossaryEntry("FILL", "Fill Axis", "Icon Axis", "Material Symbols axis (0 to 1) transitioning icons smoothly from outlined to solid filled forms."),
        GlossaryEntry("x-height", "x-height", "Anatomy", "The height of lowercase x. Larger x-heights generally improve legibility at small UI sizes."),
        GlossaryEntry("Baseline", "Baseline", "Anatomy", "The invisible horizontal line on which most Latin characters sit, while descenders (g, p, y) drop below it."),
        GlossaryEntry("Kerning", "Kerning", "Typography", "Pair-specific spacing adjustments (such as AV or To) that keep visual rhythm even across words."),
        GlossaryEntry("Tracking", "Tracking", "Typography", "Uniform letter-spacing adjustment applied across a range of text; uppercase labels often benefit from positive tracking."),
    )

    private val faqsZh = listOf(
        FaqEntry(
            id = "commercial_use",
            category = "授权与合规",
            question = "这些字体和图标可以免费用于商业项目吗？",
            answer = "可以，Google Fonts 收录的字体均采用 SIL Open Font License (OFL) 或 Apache 等开源协议，Material Symbols 采用 Apache 协议。你可以免费用于商业应用、网站、平面设计、视频与印刷品，无需支付授权费，但不能将字体文件本身单独打包售卖。",
        ),
        FaqEntry(
            id = "export_location",
            category = "导出与文件",
            question = "导出的 TTF、SVG、PNG 和 Android XML 保存到了哪里？",
            answer = "所有导出文件都通过系统 MediaStore 写入手机公共下载目录：字体文件保存在 Downloads 的 Fonts 子目录，图标的 SVG、PNG 与 VectorDrawable XML 保存在 Downloads 的 Fonts Icons 子目录，可在系统「文件管理」中直接访问或分享。",
        ),
        FaqEntry(
            id = "android_xml_usage",
            category = "Android 开发",
            question = "导出的图标 XML 可以直接放进 Android 项目吗？",
            answer = "可以。本应用在将 Material Symbols SVG 转换为 Android VectorDrawable XML 时，已自动修正 Google 官方负值 viewBox 偏移（translateY=960）并设置 tint 兼容属性，直接放入 drawable 资源目录即可在 Compose 或 XML 布局中引用。",
        ),
        FaqEntry(
            id = "variable_font_android",
            category = "Android 开发",
            question = "如何在 Jetpack Compose 中使用下载的可变字体？",
            answer = "将下载的 TTF 文件放入项目的 font 资源目录，使用 Compose 的 FontVariation 设置即可在 Android API 26 及以上版本实时调节字重与可变轴，无需为每个字重单独准备静态文件。",
        ),
        FaqEntry(
            id = "bag_vs_favorites",
            category = "应用功能",
            question = "「购物袋」和「收藏夹」有什么区别？",
            answer = "购物袋（Bag）面向单次交付任务，用于批量收集本次要导出的字体或图标并生成打包或引用代码；收藏夹（Favorites）与浏览历史会自动持久化保存在本地，方便你长期积累常用字体与图标灵感。",
        ),
        FaqEntry(
            id = "offline_behavior",
            category = "网络与缓存",
            question = "离线状态下可以使用哪些功能？",
            answer = "已加载过的字体目录、图标元数据、本地预览缓存、收藏夹、浏览历史以及本页全部「知识与 FAQ」内容均可离线浏览；仅在首次拉取目录、下载未缓存的 TTF 字体或导出新的图标 SVG 时需要联网。",
        ),
    )

    private val faqsEn = listOf(
        FaqEntry(
            id = "commercial_use",
            category = "Licensing",
            question = "Can I use these fonts and icons freely in commercial projects?",
            answer = "Yes. Fonts in Google Fonts are released under open-source licenses (mostly SIL OFL or Apache), and Material Symbols uses the Apache License. You can embed and use them in commercial apps, websites, videos, and print at no cost, as long as you do not resell the standalone font files.",
        ),
        FaqEntry(
            id = "export_location",
            category = "Exports",
            question = "Where are exported TTF, SVG, PNG, and XML files saved?",
            answer = "Exports are written via Android MediaStore to your device's public Downloads folder: font files go into the Fonts subfolder and exported icons (SVG, PNG, VectorDrawable XML) go into the Fonts Icons subfolder.",
        ),
        FaqEntry(
            id = "android_xml_usage",
            category = "Android Dev",
            question = "Can I drop exported icon XML files straight into Android Studio?",
            answer = "Yes. The built-in SVG-to-VectorDrawable converter automatically normalizes Google's negative viewBox offset (translateY=960), so you can drop the generated XML straight into your drawable resource folder for Compose or View layouts.",
        ),
        FaqEntry(
            id = "variable_font_android",
            category = "Android Dev",
            question = "How do I use a downloaded variable font in Jetpack Compose?",
            answer = "Place the TTF file in your project's font resource folder and pass Compose FontVariation settings to customize or animate axes on Android API 26 and above from a single file.",
        ),
        FaqEntry(
            id = "bag_vs_favorites",
            category = "App Features",
            question = "What is the difference between the Bag and Favorites?",
            answer = "The Bag is a working tray for batch exporting assets or copying embed snippets for a specific project, whereas Favorites and Browsing History persist locally as your long-term reference library.",
        ),
        FaqEntry(
            id = "offline_behavior",
            category = "Offline & Cache",
            question = "What works offline in this app?",
            answer = "Cached catalogs, previously previewed fonts, Favorites, Browsing History, and all Knowledge guides, glossary entries, and FAQs work completely offline. Network access is only needed to refresh catalogs or download uncached assets.",
        ),
    )
}
