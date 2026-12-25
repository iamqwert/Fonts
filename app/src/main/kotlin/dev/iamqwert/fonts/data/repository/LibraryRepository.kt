package dev.iamqwert.fonts.data.repository

import dev.iamqwert.fonts.data.local.PreferencesDataSource
import dev.iamqwert.fonts.data.model.BrowsingHistoryEntry
import dev.iamqwert.fonts.data.model.FavoriteFontEntry
import dev.iamqwert.fonts.data.model.FavoriteIconEntry
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.HistoryItemType
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LibraryRepository(
    private val preferencesStore: PreferencesDataSource,
) {
    val libraryState: Flow<LibraryState> = preferencesStore.libraryState

    suspend fun toggleFavoriteFont(family: FontFamilyItem) {
        val current = libraryState.first()
        val entry = FavoriteFontEntry(
            family = family.family,
            category = family.category,
            isVariable = family.isVariable,
        )
        preferencesStore.saveLibrary(current.withToggledFont(entry))
    }

    suspend fun removeFavoriteFont(familyName: String) {
        val current = libraryState.first()
        val updated = current.copy(
            favoriteFonts = current.favoriteFonts.filterNot { it.family.equals(familyName, ignoreCase = true) },
        )
        preferencesStore.saveLibrary(updated)
    }

    suspend fun toggleFavoriteIcon(icon: SymbolIconItem, style: SymbolStyle) {
        val current = libraryState.first()
        val entry = FavoriteIconEntry(
            name = icon.name,
            codepoint = icon.codepoint,
            style = style,
        )
        preferencesStore.saveLibrary(current.withToggledIcon(entry))
    }

    suspend fun removeFavoriteIcon(name: String, style: SymbolStyle) {
        val current = libraryState.first()
        val updated = current.copy(
            favoriteIcons = current.favoriteIcons.filterNot { it.name == name && it.style == style },
        )
        preferencesStore.saveLibrary(updated)
    }

    suspend fun recordFontViewed(family: FontFamilyItem) {
        val current = libraryState.first()
        val entry = BrowsingHistoryEntry(
            type = HistoryItemType.FONT,
            key = family.family,
            label = family.label,
            subtitle = family.category,
        )
        preferencesStore.saveLibrary(current.withRecordedHistory(entry))
    }

    suspend fun recordIconViewed(icon: SymbolIconItem, style: SymbolStyle) {
        val current = libraryState.first()
        val entry = BrowsingHistoryEntry(
            type = HistoryItemType.ICON,
            key = icon.name,
            label = icon.displayTitle,
            subtitle = style.displayName,
            codepoint = icon.codepoint,
            iconStyle = style,
        )
        preferencesStore.saveLibrary(current.withRecordedHistory(entry))
    }

    suspend fun removeHistoryEntry(uniqueId: String) {
        val current = libraryState.first()
        val updated = current.copy(history = current.history.filterNot { it.uniqueId == uniqueId })
        preferencesStore.saveLibrary(updated)
    }

    suspend fun clearHistory() {
        val current = libraryState.first()
        preferencesStore.saveLibrary(current.copy(history = emptyList()))
    }

    suspend fun clearFavorites() {
        val current = libraryState.first()
        preferencesStore.saveLibrary(current.copy(favoriteFonts = emptyList(), favoriteIcons = emptyList()))
    }
}
