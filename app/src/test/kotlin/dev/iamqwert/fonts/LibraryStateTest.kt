package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.BrowsingHistoryEntry
import dev.iamqwert.fonts.data.model.FavoriteFontEntry
import dev.iamqwert.fonts.data.model.FavoriteIconEntry
import dev.iamqwert.fonts.data.model.HistoryItemType
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SymbolStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryStateTest {

    @Test
    fun toggleFavoriteFont_addsAndRemovesCaseInsensitively() {
        val initial = LibraryState()
        val added = initial.withToggledFont(FavoriteFontEntry(family = "Roboto", isVariable = true))
        assertTrue(added.isFontFavorite("Roboto"))
        assertTrue(added.isFontFavorite("roboto"))
        assertEquals(1, added.totalFavorites)

        val removed = added.withToggledFont(FavoriteFontEntry(family = "roboto"))
        assertFalse(removed.isFontFavorite("Roboto"))
        assertEquals(0, removed.totalFavorites)
    }

    @Test
    fun toggleFavoriteIcon_tracksByNameAndStyle() {
        val outlined = FavoriteIconEntry(name = "home", codepoint = 0xE88A, style = SymbolStyle.OUTLINED)
        val rounded = FavoriteIconEntry(name = "home", codepoint = 0xE88A, style = SymbolStyle.ROUNDED)

        val s1 = LibraryState().withToggledIcon(outlined).withToggledIcon(rounded)
        assertTrue(s1.isIconFavorite("home", SymbolStyle.OUTLINED))
        assertTrue(s1.isIconFavorite("home", SymbolStyle.ROUNDED))
        assertEquals(2, s1.totalFavorites)

        val s2 = s1.withToggledIcon(outlined)
        assertFalse(s2.isIconFavorite("home", SymbolStyle.OUTLINED))
        assertTrue(s2.isIconFavorite("home", SymbolStyle.ROUNDED))
        assertEquals(1, s2.totalFavorites)
    }

    @Test
    fun recordHistory_deduplicatesMovesToTopAndRespectsCap() {
        var state = LibraryState()
        for (i in 1..60) {
            state = state.withRecordedHistory(
                BrowsingHistoryEntry(
                    type = HistoryItemType.FONT,
                    key = "Font $i",
                    label = "Font $i",
                    viewedAtMillis = i.toLong(),
                ),
            )
        }
        assertEquals(LibraryState.MAX_HISTORY_ENTRIES, state.history.size)
        assertEquals("Font 60", state.history.first().key)

        // Re-viewing an existing entry moves it to index 0 without increasing count
        val revisited = state.withRecordedHistory(
            BrowsingHistoryEntry(
                type = HistoryItemType.FONT,
                key = "Font 25",
                label = "Font 25",
                viewedAtMillis = 999L,
            ),
        )
        assertEquals(LibraryState.MAX_HISTORY_ENTRIES, revisited.history.size)
        assertEquals("Font 25", revisited.history.first().key)
    }
}
