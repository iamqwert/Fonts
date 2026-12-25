package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.local.NotoCatalog
import dev.iamqwert.fonts.data.local.NotoStyleFilter
import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotoCatalogTest {

    private val sampleFamilies = listOf(
        FontFamilyItem(
            family = "Noto Sans SC",
            category = "Sans Serif",
            subsets = listOf("latin", "chinese-simplified"),
            axes = listOf(FontAxis("wght", 100f, 900f, 400f)),
            isNoto = true,
        ),
        FontFamilyItem(
            family = "Noto Serif JP",
            category = "Serif",
            subsets = listOf("latin", "japanese"),
            isNoto = true,
        ),
        FontFamilyItem(
            family = "Noto Color Emoji",
            category = "Display",
            subsets = listOf("emoji"),
            isNoto = true,
        ),
        FontFamilyItem(
            family = "Roboto",
            category = "Sans Serif",
            subsets = listOf("latin"),
            isNoto = false,
        ),
    )

    @Test
    fun identifiesNotoFamiliesAndComputesStats() {
        val notoOnly = sampleFamilies.filter(NotoCatalog::isNotoFamily)
        assertEquals(3, notoOnly.size)

        val stats = NotoCatalog.stats(notoOnly)
        assertEquals(3, stats.totalFamilies)
        assertEquals(1, stats.variableFamilies)
        assertTrue(stats.coveredSubsets >= 4)
    }

    @Test
    fun filtersByStyleScriptAndQuery() {
        val notoOnly = sampleFamilies.filter(NotoCatalog::isNotoFamily)

        val sansOnly = NotoCatalog.filterFamilies(notoOnly, scriptId = null, styleFilter = NotoStyleFilter.SANS, query = "")
        assertEquals(listOf("Noto Sans SC"), sansOnly.map { it.family })

        val serifJp = NotoCatalog.filterFamilies(notoOnly, scriptId = "japanese", styleFilter = NotoStyleFilter.SERIF, query = "")
        assertEquals(listOf("Noto Serif JP"), serifJp.map { it.family })

        val emojiOther = NotoCatalog.filterFamilies(notoOnly, scriptId = "symbols_emoji", styleFilter = NotoStyleFilter.OTHER, query = "emoji")
        assertEquals(listOf("Noto Color Emoji"), emojiOther.map { it.family })
    }
}
