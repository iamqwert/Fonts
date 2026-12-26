package dev.iamqwert.fonts

import dev.iamqwert.fonts.ui.fonts.fontAxisDisplayName
import dev.iamqwert.fonts.ui.fonts.fontCategoryLabel
import dev.iamqwert.fonts.ui.fonts.fontSemanticTagLabel
import dev.iamqwert.fonts.ui.fonts.fontStrokeLabel
import dev.iamqwert.fonts.ui.fonts.subsetDisplayName
import org.junit.Assert.assertEquals
import org.junit.Test

class FontFilterLocalizerTest {
    @Test
    fun subsetDisplayName_localizesAllFifteenWritingSystemsInChineseAndEnglish() {
        val expected = listOf(
            Triple("latin", "拉丁文", "Latin"),
            Triple("latin-ext", "拉丁文扩展", "Latin Extended"),
            Triple("chinese-simplified", "简体中文", "Simplified Chinese"),
            Triple("chinese-traditional", "繁体中文", "Traditional Chinese"),
            Triple("japanese", "日文", "Japanese"),
            Triple("korean", "韩文", "Korean"),
            Triple("cyrillic", "西里尔文", "Cyrillic"),
            Triple("greek", "希腊文", "Greek"),
            Triple("arabic", "阿拉伯文", "Arabic"),
            Triple("hebrew", "希伯来文", "Hebrew"),
            Triple("devanagari", "天城文", "Devanagari"),
            Triple("thai", "泰文", "Thai"),
            Triple("vietnamese", "越南文", "Vietnamese"),
            Triple("bengali", "孟加拉文", "Bengali"),
            Triple("tamil", "泰米尔文", "Tamil"),
        )

        expected.forEach { (key, zh, en) ->
            assertEquals("zh mismatch for $key", zh, subsetDisplayName(key, isChinese = true))
            assertEquals("en mismatch for $key", en, subsetDisplayName(key, isChinese = false))
        }

        // Unknown subset falls back cleanly to title-cased spacing
        assertEquals("Custom script", subsetDisplayName("custom-script", isChinese = true))
        assertEquals("Custom script", subsetDisplayName("custom-script", isChinese = false))
    }

    @Test
    fun fontCategoryAndStrokeLabels_localizeInChineseAndPreserveEnglish() {
        assertEquals("无衬线", fontCategoryLabel("Sans Serif", isChinese = true))
        assertEquals("衬线", fontCategoryLabel("Serif", isChinese = true))
        assertEquals("展示", fontCategoryLabel("Display", isChinese = true))
        assertEquals("手写", fontCategoryLabel("Handwriting", isChinese = true))
        assertEquals("等宽", fontCategoryLabel("Monospace", isChinese = true))
        assertEquals("符号", fontCategoryLabel("Symbols", isChinese = true))
        assertEquals("Sans Serif", fontCategoryLabel("Sans Serif", isChinese = false))
        assertEquals("Symbols", fontCategoryLabel("Symbols", isChinese = false))

        assertEquals("西里尔文扩展", subsetDisplayName("cyrillic-ext", isChinese = true))
        assertEquals("高棉文", subsetDisplayName("khmer", isChinese = true))
        assertEquals("藏文", subsetDisplayName("tibetan", isChinese = true))
        assertEquals("Cyrillic Extended", subsetDisplayName("cyrillic-ext", isChinese = false))

        assertEquals("无衬线笔画", fontStrokeLabel("Sans Serif", isChinese = true))
        assertEquals("衬线笔画", fontStrokeLabel("Serif", isChinese = true))
        assertEquals("粗衬线", fontStrokeLabel("Slab Serif", isChinese = true))
        assertEquals("Slab Serif", fontStrokeLabel("Slab Serif", isChinese = false))
    }

    @Test
    fun fontAxisDisplayName_localizesKnownAxesWithoutParentheses() {
        assertEquals("字重", fontAxisDisplayName("wght", "Weight", isChinese = true))
        assertEquals("字宽", fontAxisDisplayName("wdth", "Width", isChinese = true))
        assertEquals("倾斜", fontAxisDisplayName("slnt", "Slant", isChinese = true))
        assertEquals("光学尺寸", fontAxisDisplayName("opsz", "Optical Size", isChinese = true))
        assertEquals("粗细微调", fontAxisDisplayName("GRAD", "Grade", isChinese = true))
        assertEquals("圆角", fontAxisDisplayName("ROND", "Roundness", isChinese = true))

        assertEquals("Weight", fontAxisDisplayName("wght", "Weight", isChinese = false))
        assertEquals("Optical Size", fontAxisDisplayName("opsz", "Optical Size", isChinese = false))
        assertEquals("Custom Axis", fontAxisDisplayName("CUST", "Custom Axis", isChinese = true))
        assertEquals("CUST", fontAxisDisplayName("CUST", null, isChinese = true))
    }

    @Test
    fun fontSemanticTagLabel_localizesOfficialTagPaths() {
        assertEquals("商务", fontSemanticTagLabel("/Expressive/Business", isChinese = true))
        assertEquals("像素", fontSemanticTagLabel("/Theme/Pixel", isChinese = true))
        assertEquals("几何无衬线", fontSemanticTagLabel("/Sans/Geometric", isChinese = true))
        assertEquals("农历新年", fontSemanticTagLabel("/Seasonal/Lunar New Year", isChinese = true))

        assertEquals("Business", fontSemanticTagLabel("/Expressive/Business", isChinese = false))
        assertEquals("Lunar New Year", fontSemanticTagLabel("/Seasonal/Lunar New Year", isChinese = false))
        assertEquals("UnknownTag", fontSemanticTagLabel("/Theme/UnknownTag", isChinese = true))
    }
}
