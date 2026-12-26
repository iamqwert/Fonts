package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontFilterState
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.export.CodeGenerators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogFilterAndBagTest {

    @Test
    fun fontFilterStateCountsActiveFiltersAccurately() {
        val defaultFilter = FontFilterState()
        assertEquals(0, defaultFilter.activeFilterCount)

        val populated = FontFilterState(
            selectedCategories = setOf("Sans Serif", "Serif"),
            selectedStrokes = setOf("Slab Serif"),
            selectedAxes = setOf("wght", "opsz"),
            selectedTags = setOf("/Expressive/Business", "/Theme/Pixel"),
            selectedSubset = "chinese-simplified",
            variableOnly = true,
            colorOnly = true,
            hasItalicOnly = true,
            notoOnly = true,
            minStyles = 4,
            minThickness = 6,
            minSlant = 3,
            minWidth = 5,
        )
        assertEquals(16, populated.activeFilterCount)
    }

    @Test
    fun fontFamilyItemComputesWeightsAndNearestWeight() {
        val family = FontFamilyItem(
            family = "Roboto",
            variants = listOf("300", "400", "400i", "700"),
            axes = listOf(FontAxis("wght", 100f, 900f, 400f)),
        )
        assertEquals(listOf(300, 400, 700), family.weights)
        assertEquals(400, family.nearestWeight(450))
        assertEquals(700, family.nearestWeight(650))
        assertTrue(family.hasItalic)
        assertTrue(family.isVariable)
    }

    @Test
    fun selectionBagTracksFontsIconsAndGeneratesCombinedSnippets() {
        val bag = SelectionBagState(
            fonts = listOf(
                BagFontItem(
                    family = "Roboto Flex",
                    selectedWeight = 500,
                    isVariable = true,
                    selectedAxes = mapOf("wght" to 500f, "opsz" to 24f),
                ),
            ),
            icons = listOf(
                BagIconItem(
                    name = "home",
                    codepoint = 0xE88A,
                    style = SymbolStyle.OUTLINED,
                    axes = SymbolAxes(fill = 1f, weight = 500f),
                ),
                BagIconItem(
                    name = "search",
                    codepoint = 0xE8B6,
                    style = SymbolStyle.ICONS_ROUNDED,
                ),
            ),
        )

        assertFalse(bag.isEmpty)
        assertEquals(3, bag.totalCount)
        assertTrue(bag.containsFont("roboto flex"))
        assertTrue(bag.containsIcon("home", SymbolStyle.OUTLINED))
        assertFalse(bag.containsIcon("home", SymbolStyle.ROUNDED))

        val webLink = CodeGenerators.bagWebLink(bag)
        assertTrue(webLink.contains("Roboto+Flex:opsz,wght@24,500"))
        assertTrue(webLink.contains("Material+Symbols+Outlined"))
        assertTrue(webLink.contains("icon_names=home"))
        assertTrue(webLink.contains("family=Material+Icons+Round"))

        val cssImport = CodeGenerators.bagCssImport(bag)
        assertTrue(cssImport.startsWith("@import url('https://fonts.googleapis.com/css2?"))

        val composeBundle = CodeGenerators.bagComposeBundle(bag)
        assertTrue(composeBundle.contains("val RobotoFlexFontFamily"))
        assertTrue(composeBundle.contains("\"home\" to 0xE88A"))
    }
}
