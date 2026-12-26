package dev.iamqwert.fonts

import dev.iamqwert.fonts.ui.fonts.FontStyleVariant
import dev.iamqwert.fonts.ui.fonts.GlyphCategory
import dev.iamqwert.fonts.ui.fonts.fontStyleDisplayName
import dev.iamqwert.fonts.ui.fonts.formatUnicodeCodePoint
import dev.iamqwert.fonts.ui.fonts.glyphUnicodeName
import dev.iamqwert.fonts.ui.fonts.glyphsForCategory
import dev.iamqwert.fonts.ui.fonts.parseFontStyleVariants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FontSpecimenHelpersTest {

    @Test
    fun parseFontStyleVariants_sortsDeduplicatesAndHandlesRegularItalic() {
        val parsed = parseFontStyleVariants(
            listOf("700i", "regular", "400", "italic", "300", "700", "invalid"),
        )
        assertEquals(
            listOf(
                FontStyleVariant(raw = "300", weight = 300, italic = false),
                FontStyleVariant(raw = "regular", weight = 400, italic = false),
                FontStyleVariant(raw = "italic", weight = 400, italic = true),
                FontStyleVariant(raw = "700", weight = 700, italic = false),
                FontStyleVariant(raw = "700i", weight = 700, italic = true),
            ),
            parsed,
        )
    }

    @Test
    fun parseFontStyleVariants_fallsBackToRegularWhenEmpty() {
        val parsed = parseFontStyleVariants(emptyList())
        assertEquals(listOf(FontStyleVariant(raw = "400", weight = 400, italic = false)), parsed)
    }

    @Test
    fun fontStyleDisplayName_formatsLocalizedLabels() {
        val regular = FontStyleVariant("400", 400, false)
        val boldItalic = FontStyleVariant("700i", 700, true)

        assertEquals("Regular 400", fontStyleDisplayName(regular, isChinese = false))
        assertEquals("常规 400", fontStyleDisplayName(regular, isChinese = true))
        assertEquals("Bold 700 Italic", fontStyleDisplayName(boldItalic, isChinese = false))
        assertEquals("粗体 700 斜体", fontStyleDisplayName(boldItalic, isChinese = true))
    }

    @Test
    fun unicodeHelpers_formatCodePointAndReadableName() {
        assertEquals("U+0041", formatUnicodeCodePoint("A"))
        assertEquals("U+20AC", formatUnicodeCodePoint("€"))
        assertEquals("Latin Capital Letter A", glyphUnicodeName("A"))
        assertEquals("Euro Sign", glyphUnicodeName("€"))
    }

    @Test
    fun glyphsForCategory_returnsNonEmptyUniqueGlyphs() {
        GlyphCategory.entries.forEach { category ->
            val glyphs = glyphsForCategory(category)
            assertTrue("Category $category should not be empty", glyphs.isNotEmpty())
            assertEquals("Category $category should have unique glyphs", glyphs.size, glyphs.distinct().size)
        }
    }

    @Test
    fun resolveFontPreviewText_handlesAllPresetsAndBlankCustomFallback() {
        assertEquals(
            "Sample sentence",
            dev.iamqwert.fonts.ui.fonts.resolveFontPreviewText(
                preset = dev.iamqwert.fonts.data.model.FontPreviewPreset.CUSTOM,
                customText = "",
                sentenceSample = "Sample sentence",
                paragraphSample = "Sample paragraph",
            ),
        )
        assertEquals(
            "Custom copy",
            dev.iamqwert.fonts.ui.fonts.resolveFontPreviewText(
                preset = dev.iamqwert.fonts.data.model.FontPreviewPreset.CUSTOM,
                customText = "Custom copy",
                sentenceSample = "Sample sentence",
                paragraphSample = "Sample paragraph",
            ),
        )
        assertEquals(
            "Sample paragraph",
            dev.iamqwert.fonts.ui.fonts.resolveFontPreviewText(
                preset = dev.iamqwert.fonts.data.model.FontPreviewPreset.PARAGRAPH,
                customText = "Custom copy",
                sentenceSample = "Sample sentence",
                paragraphSample = "Sample paragraph",
            ),
        )
        assertTrue(
            dev.iamqwert.fonts.ui.fonts.resolveFontPreviewText(
                preset = dev.iamqwert.fonts.data.model.FontPreviewPreset.ALPHABET,
                customText = "",
                sentenceSample = "Sample sentence",
                paragraphSample = "Sample paragraph",
            ).contains("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
        )
        assertTrue(
            dev.iamqwert.fonts.ui.fonts.resolveFontPreviewText(
                preset = dev.iamqwert.fonts.data.model.FontPreviewPreset.NUMERALS,
                customText = "",
                sentenceSample = "Sample sentence",
                paragraphSample = "Sample paragraph",
            ).contains("0123456789"),
        )
    }
}
