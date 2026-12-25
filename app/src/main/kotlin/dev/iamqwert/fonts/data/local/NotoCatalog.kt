package dev.iamqwert.fonts.data.local

import dev.iamqwert.fonts.data.model.FontFamilyItem

enum class NotoStyleFilter {
    ALL,
    SANS,
    SERIF,
    OTHER,
}

data class NotoScriptInfo(
    val id: String,
    val subsetKey: String?,
    val title: String,
    val nativeName: String,
    val sampleText: String,
)

data class NotoStats(
    val totalFamilies: Int,
    val variableFamilies: Int,
    val coveredSubsets: Int,
)

object NotoCatalog {

    private const val SYMBOLS_EMOJI_ID = "symbols_emoji"

    fun isNotoFamily(item: FontFamilyItem): Boolean =
        item.isNoto || item.family.startsWith("Noto ", ignoreCase = true) || item.family.equals("Noto", ignoreCase = true)

    fun scripts(isChinese: Boolean): List<NotoScriptInfo> =
        if (isChinese) scriptsZh else scriptsEn

    fun stats(notoFamilies: List<FontFamilyItem>): NotoStats {
        val subsets = notoFamilies
            .flatMap { it.subsets }
            .filterNot { it.equals("menu", ignoreCase = true) }
            .toSet()
        return NotoStats(
            totalFamilies = notoFamilies.size,
            variableFamilies = notoFamilies.count { it.isVariable },
            coveredSubsets = subsets.size,
        )
    }

    fun matchesScript(item: FontFamilyItem, script: NotoScriptInfo): Boolean {
        if (script.id == SYMBOLS_EMOJI_ID) {
            val lower = item.family.lowercase()
            return lower.contains("emoji") ||
                lower.contains("symbol") ||
                lower.contains("music") ||
                lower.contains("math") ||
                item.subsets.any { it.equals("emoji", ignoreCase = true) || it.equals("symbols", ignoreCase = true) }
        }
        val key = script.subsetKey ?: return true
        return item.subsets.any { it.equals(key, ignoreCase = true) }
    }

    fun filterFamilies(
        notoFamilies: List<FontFamilyItem>,
        scriptId: String?,
        styleFilter: NotoStyleFilter,
        query: String,
        isChinese: Boolean = false,
    ): List<FontFamilyItem> {
        val script = scriptId?.let { id -> scripts(isChinese).firstOrNull { it.id == id } }
        val q = query.trim()
        return notoFamilies.filter { item ->
            val styleOk = when (styleFilter) {
                NotoStyleFilter.ALL -> true
                NotoStyleFilter.SANS -> item.family.contains("Noto Sans", ignoreCase = true) &&
                    !item.family.contains("Mono", ignoreCase = true) &&
                    !item.family.contains("Symbols", ignoreCase = true) &&
                    !item.family.contains("Math", ignoreCase = true)
                NotoStyleFilter.SERIF -> item.family.contains("Noto Serif", ignoreCase = true)
                NotoStyleFilter.OTHER -> {
                    val lower = item.family.lowercase()
                    lower.contains("mono") ||
                        lower.contains("emoji") ||
                        lower.contains("symbol") ||
                        lower.contains("music") ||
                        lower.contains("math") ||
                        lower.contains("kufi") ||
                        lower.contains("naskh") ||
                        lower.contains("nastaliq") ||
                        lower.contains("rashi") ||
                        lower.contains("display") ||
                        (!lower.contains("noto sans") && !lower.contains("noto serif"))
                }
            }
            val scriptOk = script == null || matchesScript(item, script)
            val queryOk = q.isEmpty() ||
                item.family.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                item.subsets.any { it.contains(q, ignoreCase = true) } ||
                item.designers.any { it.contains(q, ignoreCase = true) }
            styleOk && scriptOk && queryOk
        }
    }

    fun sampleForFamily(item: FontFamilyItem, selectedScript: NotoScriptInfo?): String {
        if (selectedScript != null) return selectedScript.sampleText
        val preferredOrder = listOf(
            "chinese-simplified",
            "chinese-traditional",
            "japanese",
            "korean",
            "arabic",
            "devanagari",
            "thai",
            "hebrew",
            "cyrillic",
            "greek",
        )
        val matchedKey = preferredOrder.firstOrNull { key ->
            item.subsets.any { it.equals(key, ignoreCase = true) }
        }
        if (matchedKey != null) {
            scriptsEn.firstOrNull { it.subsetKey == matchedKey }?.let { return it.sampleText }
        }
        val lower = item.family.lowercase()
        if (lower.contains("emoji") || lower.contains("symbol")) {
            return scriptsEn.first { it.id == SYMBOLS_EMOJI_ID }.sampleText
        }
        return "Sphinx of black quartz, judge my vow."
    }

    private val scriptsZh = listOf(
        NotoScriptInfo("latin", "latin", "拉丁文", "Latin", "Sphinx of black quartz, judge my vow."),
        NotoScriptInfo("chinese_sc", "chinese-simplified", "简体中文", "简体中文", "天地玄黄，宇宙洪荒。字体承载文明的温度。"),
        NotoScriptInfo("chinese_tc", "chinese-traditional", "繁体中文", "繁體中文", "山川異域，風月同天。字裡行間見匠心。"),
        NotoScriptInfo("japanese", "japanese", "日文", "日本語", "いろはにほへと ちりぬるを・美しい組版"),
        NotoScriptInfo("korean", "korean", "韩文", "한국어", "다람쥐 헌 쳇바퀴에 타고파"),
        NotoScriptInfo("arabic", "arabic", "阿拉伯文", "العربية", "أبجد هوز حطي كلمن — طباعة حديثة"),
        NotoScriptInfo("devanagari", "devanagari", "天城文", "देवनागरी", "नमस्ते विश्व — सुंदर देवनागरी लिपि"),
        NotoScriptInfo("cyrillic", "cyrillic", "西里尔文", "Кириллица", "Съешь же ещё этих мягких булок"),
        NotoScriptInfo("greek", "greek", "希腊文", "Ελληνικά", "Ταχίστη αλώπηξ βαφής ψημένη γη"),
        NotoScriptInfo("thai", "thai", "泰文", "ภาษาไทย", "เป็นมนุษย์สุดประเสริฐเลิศคุณค่า"),
        NotoScriptInfo("hebrew", "hebrew", "希伯来文", "עברית", "דג סקרן שט בים מאוכזב"),
        NotoScriptInfo(SYMBOLS_EMOJI_ID, null, "符号与表情", "Symbols & Emoji", "★ ♪ ☀ ✈ ♥ ✦ ⌘ ❖"),
    )

    private val scriptsEn = listOf(
        NotoScriptInfo("latin", "latin", "Latin", "Latin", "Sphinx of black quartz, judge my vow."),
        NotoScriptInfo("chinese_sc", "chinese-simplified", "Simplified Chinese", "简体中文", "天地玄黄，宇宙洪荒。字体承载文明的温度。"),
        NotoScriptInfo("chinese_tc", "chinese-traditional", "Traditional Chinese", "繁體中文", "山川異域，風月同天。字裡行間見匠心。"),
        NotoScriptInfo("japanese", "japanese", "Japanese", "日本語", "いろはにほへと ちりぬるを・美しい組版"),
        NotoScriptInfo("korean", "korean", "Korean", "한국어", "다람쥐 헌 쳇바퀴에 타고파"),
        NotoScriptInfo("arabic", "arabic", "Arabic", "العربية", "أبجد هوز حطي كلمن — طباعة حديثة"),
        NotoScriptInfo("devanagari", "devanagari", "Devanagari", "देवनागरी", "नमस्ते विश्व — सुंदर देवनागरी लिपि"),
        NotoScriptInfo("cyrillic", "cyrillic", "Cyrillic", "Кириллица", "Съешь же ещё этих мягких булок"),
        NotoScriptInfo("greek", "greek", "Greek", "Ελληνικά", "Ταχίστη αλώπηξ βαφής ψημένη γη"),
        NotoScriptInfo("thai", "thai", "Thai", "ภาษาไทย", "เป็นมนุษย์สุดประเสริฐเลิศคุณค่า"),
        NotoScriptInfo("hebrew", "hebrew", "Hebrew", "עברית", "דג סקרן שט בים מאוכזב"),
        NotoScriptInfo(SYMBOLS_EMOJI_ID, null, "Symbols & Emoji", "Symbols & Emoji", "★ ♪ ☀ ✈ ♥ ✦ ⌘ ❖"),
    )
}
