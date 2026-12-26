package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.BagRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BagRepositoryTest {
    @Test
    fun toggleFont_addsAndRemovesCaseInsensitively() = runTest {
        val prefs = FakePreferencesDataSource()
        val repo = BagRepository(prefs)

        val inter = BagFontItem(family = "Inter", category = "Sans Serif", selectedWeight = 500)
        repo.toggleFont(inter)
        assertTrue(repo.bagState.first().containsFont("inter"))
        assertEquals(1, repo.bagState.first().fonts.size)

        repo.toggleFont(inter.copy(family = "INTER"))
        assertFalse(repo.bagState.first().containsFont("Inter"))
        assertTrue(repo.bagState.first().fonts.isEmpty())
    }

    @Test
    fun toggleIcon_keepsDistinctStylesAndClearAllEmptiesBag() = runTest {
        val prefs = FakePreferencesDataSource()
        val repo = BagRepository(prefs)

        val outlined = BagIconItem(name = "home", codepoint = 0xE88A, style = SymbolStyle.OUTLINED)
        val rounded = BagIconItem(name = "home", codepoint = 0xE88A, style = SymbolStyle.ROUNDED)

        repo.toggleIcon(outlined)
        repo.toggleIcon(rounded)
        assertEquals(2, repo.bagState.first().icons.size)
        assertTrue(repo.bagState.first().containsIcon("home", SymbolStyle.OUTLINED))
        assertTrue(repo.bagState.first().containsIcon("home", SymbolStyle.ROUNDED))

        repo.removeIcon("home", SymbolStyle.OUTLINED)
        assertEquals(1, repo.bagState.first().icons.size)
        assertFalse(repo.bagState.first().containsIcon("home", SymbolStyle.OUTLINED))

        repo.toggleFont(BagFontItem(family = "Roboto", category = "Sans Serif"))
        assertEquals(2, repo.bagState.first().totalCount)

        repo.clearAll()
        assertEquals(0, repo.bagState.first().totalCount)
    }

    @Test
    fun toggleAndRemoveFontVariant_managesPerStyleSelections() = runTest {
        val prefs = FakePreferencesDataSource()
        val repo = BagRepository(prefs)

        repo.toggleFontVariant("Roboto", "Sans Serif", isVariable = false, variant = "700")
        repo.toggleFontVariant("Roboto", "Sans Serif", isVariable = false, variant = "400i")
        repo.toggleFontVariant("Roboto", "Sans Serif", isVariable = false, variant = "400")

        val state1 = repo.bagState.first()
        assertTrue(state1.containsFontVariant("Roboto", "400"))
        assertTrue(state1.containsFontVariant("Roboto", "400i"))
        assertTrue(state1.containsFontVariant("Roboto", "700"))
        assertEquals(listOf("400", "400i", "700"), state1.findFont("Roboto")?.selectedVariants)

        // Toggling existing variant removes only that variant
        repo.toggleFontVariant("Roboto", "Sans Serif", isVariable = false, variant = "400i")
        assertEquals(listOf("400", "700"), repo.bagState.first().findFont("Roboto")?.selectedVariants)

        // Removing all remaining variants removes the font from the bag
        repo.removeFontVariant("Roboto", "400")
        repo.removeFontVariant("Roboto", "700")
        assertFalse(repo.bagState.first().containsFont("Roboto"))
    }
}
