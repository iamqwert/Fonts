package dev.iamqwert.fonts.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.fontsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fonts_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class PreferencesStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTION_BAG = stringPreferencesKey("selection_bag_json")
        val PREVIEW_TEXT = stringPreferencesKey("preview_text")
        val LIBRARY_STATE = stringPreferencesKey("library_state_json")
    }

    val themeMode: Flow<ThemeMode> = context.fontsDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE]
        runCatching { ThemeMode.valueOf(raw ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val bagState: Flow<SelectionBagState> = context.fontsDataStore.data.map { prefs ->
        val raw = prefs[Keys.SELECTION_BAG] ?: return@map SelectionBagState()
        runCatching { json.decodeFromString<SelectionBagState>(raw) }.getOrDefault(SelectionBagState())
    }

    val previewText: Flow<String> = context.fontsDataStore.data.map { prefs ->
        prefs[Keys.PREVIEW_TEXT].orEmpty()
    }

    val libraryState: Flow<LibraryState> = context.fontsDataStore.data.map { prefs ->
        val raw = prefs[Keys.LIBRARY_STATE] ?: return@map LibraryState()
        runCatching { json.decodeFromString<LibraryState>(raw) }.getOrDefault(LibraryState())
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.fontsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun saveBag(bag: SelectionBagState) {
        context.fontsDataStore.edit { prefs ->
            prefs[Keys.SELECTION_BAG] = json.encodeToString(bag)
        }
    }

    suspend fun setPreviewText(text: String) {
        context.fontsDataStore.edit { prefs ->
            prefs[Keys.PREVIEW_TEXT] = text
        }
    }

    suspend fun saveLibrary(state: LibraryState) {
        context.fontsDataStore.edit { prefs ->
            prefs[Keys.LIBRARY_STATE] = json.encodeToString(state)
        }
    }
}
