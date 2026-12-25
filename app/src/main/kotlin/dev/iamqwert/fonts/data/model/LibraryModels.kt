package dev.iamqwert.fonts.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class FavoriteFontEntry(
    val family: String,
    val category: String = "Sans Serif",
    val isVariable: Boolean = false,
    val savedAtMillis: Long = System.currentTimeMillis(),
)

@Immutable
@Serializable
data class FavoriteIconEntry(
    val name: String,
    val codepoint: Int,
    val style: SymbolStyle = SymbolStyle.OUTLINED,
    val savedAtMillis: Long = System.currentTimeMillis(),
) {
    val key: String get() = "${style.name.lowercase()}:$name"
    val glyph: String get() = String(Character.toChars(codepoint))
}

@Serializable
enum class HistoryItemType {
    FONT,
    ICON,
}

@Immutable
@Serializable
data class BrowsingHistoryEntry(
    val type: HistoryItemType,
    val key: String,
    val label: String,
    val subtitle: String = "",
    val codepoint: Int = 0,
    val iconStyle: SymbolStyle = SymbolStyle.OUTLINED,
    val viewedAtMillis: Long = System.currentTimeMillis(),
) {
    val uniqueId: String get() = "${type.name}:${key.lowercase()}"
    val glyph: String get() = if (codepoint > 0) String(Character.toChars(codepoint)) else ""
}

@Immutable
@Serializable
data class LibraryState(
    val favoriteFonts: List<FavoriteFontEntry> = emptyList(),
    val favoriteIcons: List<FavoriteIconEntry> = emptyList(),
    val history: List<BrowsingHistoryEntry> = emptyList(),
) {
    val totalFavorites: Int get() = favoriteFonts.size + favoriteIcons.size

    fun isFontFavorite(family: String): Boolean =
        favoriteFonts.any { it.family.equals(family, ignoreCase = true) }

    fun isIconFavorite(name: String, style: SymbolStyle): Boolean =
        favoriteIcons.any { it.name == name && it.style == style }

    fun withToggledFont(entry: FavoriteFontEntry): LibraryState {
        val exists = isFontFavorite(entry.family)
        val updated = if (exists) {
            favoriteFonts.filterNot { it.family.equals(entry.family, ignoreCase = true) }
        } else {
            listOf(entry) + favoriteFonts
        }
        return copy(favoriteFonts = updated)
    }

    fun withToggledIcon(entry: FavoriteIconEntry): LibraryState {
        val exists = isIconFavorite(entry.name, entry.style)
        val updated = if (exists) {
            favoriteIcons.filterNot { it.name == entry.name && it.style == entry.style }
        } else {
            listOf(entry) + favoriteIcons
        }
        return copy(favoriteIcons = updated)
    }

    fun withRecordedHistory(entry: BrowsingHistoryEntry, maxEntries: Int = MAX_HISTORY_ENTRIES): LibraryState {
        val deduplicated = history.filterNot { it.uniqueId == entry.uniqueId }
        return copy(history = (listOf(entry) + deduplicated).take(maxEntries))
    }

    companion object {
        const val MAX_HISTORY_ENTRIES = 50
    }
}
