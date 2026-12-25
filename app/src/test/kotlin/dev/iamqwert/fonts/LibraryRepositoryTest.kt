package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.HistoryItemType
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.LibraryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryRepositoryTest {
    private val inter = FontFamilyItem(family = "Inter", category = "Sans Serif")
    private val homeIcon = SymbolIconItem(name = "home", codepoint = 0xE88A)

    @Test
    fun favorites_toggleAndClearFontsAndIcons() = runTest {
        val repo = LibraryRepository(FakePreferencesDataSource())

        repo.toggleFavoriteFont(inter)
        repo.toggleFavoriteIcon(homeIcon, SymbolStyle.ROUNDED)
        val state = repo.libraryState.first()
        assertTrue(state.isFontFavorite("Inter"))
        assertTrue(state.isIconFavorite("home", SymbolStyle.ROUNDED))
        assertEquals(2, state.totalFavorites)

        repo.removeFavoriteFont("inter")
        assertFalse(repo.libraryState.first().isFontFavorite("Inter"))

        repo.clearFavorites()
        assertEquals(0, repo.libraryState.first().totalFavorites)
    }

    @Test
    fun history_recordsDeduplicatesAndClears() = runTest {
        val repo = LibraryRepository(FakePreferencesDataSource())

        repo.recordFontViewed(inter)
        repo.recordIconViewed(homeIcon, SymbolStyle.OUTLINED)
        repo.recordFontViewed(inter)

        val history = repo.libraryState.first().history
        assertEquals(2, history.size)
        assertEquals(HistoryItemType.FONT, history.first().type)
        assertEquals("Inter", history.first().key)

        repo.removeHistoryEntry(history.first().uniqueId)
        assertEquals(1, repo.libraryState.first().history.size)

        repo.clearHistory()
        assertTrue(repo.libraryState.first().history.isEmpty())
    }
}
