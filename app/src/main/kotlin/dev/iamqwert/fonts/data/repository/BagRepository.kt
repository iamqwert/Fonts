package dev.iamqwert.fonts.data.repository

import dev.iamqwert.fonts.data.local.PreferencesDataSource
import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BagRepository(
    private val preferencesStore: PreferencesDataSource,
) {
    val bagState: Flow<SelectionBagState> = preferencesStore.bagState

    suspend fun toggleFont(item: BagFontItem) {
        val current = preferencesStore.bagState.first()
        val updated = if (current.containsFont(item.family)) {
            current.copy(fonts = current.fonts.filterNot { it.family.equals(item.family, ignoreCase = true) })
        } else {
            current.copy(fonts = listOf(item) + current.fonts)
        }
        preferencesStore.saveBag(updated)
    }

    suspend fun removeFont(family: String) {
        val current = preferencesStore.bagState.first()
        preferencesStore.saveBag(
            current.copy(fonts = current.fonts.filterNot { it.family.equals(family, ignoreCase = true) }),
        )
    }

    suspend fun toggleIcon(item: BagIconItem) {
        val current = preferencesStore.bagState.first()
        val updated = if (current.containsIcon(item.name, item.style)) {
            current.copy(icons = current.icons.filterNot { it.name == item.name && it.style == item.style })
        } else {
            current.copy(icons = listOf(item) + current.icons)
        }
        preferencesStore.saveBag(updated)
    }

    suspend fun removeIcon(name: String, style: SymbolStyle) {
        val current = preferencesStore.bagState.first()
        preferencesStore.saveBag(
            current.copy(icons = current.icons.filterNot { it.name == name && it.style == style }),
        )
    }

    suspend fun clearAll() {
        preferencesStore.saveBag(SelectionBagState())
    }
}
