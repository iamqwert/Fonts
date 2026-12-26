package dev.iamqwert.fonts.data.repository

import dev.iamqwert.fonts.data.local.PreferencesDataSource
import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.model.normalizeBagVariant
import dev.iamqwert.fonts.data.model.sortBagVariants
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

    suspend fun toggleFontVariant(
        family: String,
        category: String,
        isVariable: Boolean,
        variant: String,
        axes: Map<String, Float> = emptyMap(),
    ) {
        val normalized = normalizeBagVariant(variant)
        val current = preferencesStore.bagState.first()
        val existing = current.findFont(family)
        val updatedFonts = if (existing == null) {
            val weight = normalized.removeSuffix("i").toIntOrNull() ?: 400
            listOf(
                BagFontItem(
                    family = family,
                    category = category,
                    selectedAxes = axes,
                    selectedWeight = weight,
                    selectedVariants = listOf(normalized),
                    isVariable = isVariable,
                ),
            ) + current.fonts
        } else {
            val currentVariants = existing.effectiveVariants()
                .map { normalizeBagVariant(it) }
                .toMutableSet()
            if (!currentVariants.add(normalized)) {
                currentVariants.remove(normalized)
            }
            if (currentVariants.isEmpty()) {
                current.fonts.filterNot { it.family.equals(family, ignoreCase = true) }
            } else {
                val sorted = sortBagVariants(currentVariants)
                val firstWeight = sorted.first().removeSuffix("i").toIntOrNull() ?: existing.selectedWeight
                current.fonts.map { item ->
                    if (item.family.equals(family, ignoreCase = true)) {
                        item.copy(
                            selectedVariants = sorted,
                            selectedWeight = firstWeight,
                            selectedAxes = if (axes.isNotEmpty()) axes else item.selectedAxes,
                        )
                    } else {
                        item
                    }
                }
            }
        }
        preferencesStore.saveBag(current.copy(fonts = updatedFonts))
    }

    suspend fun removeFontVariant(family: String, variant: String) {
        val normalized = normalizeBagVariant(variant)
        val current = preferencesStore.bagState.first()
        val existing = current.findFont(family) ?: return
        val remaining = existing.effectiveVariants()
            .map { normalizeBagVariant(it) }
            .filterNot { it == normalized }
        val updatedFonts = if (remaining.isEmpty()) {
            current.fonts.filterNot { it.family.equals(family, ignoreCase = true) }
        } else {
            val sorted = sortBagVariants(remaining)
            val firstWeight = sorted.first().removeSuffix("i").toIntOrNull() ?: existing.selectedWeight
            current.fonts.map { item ->
                if (item.family.equals(family, ignoreCase = true)) {
                    item.copy(selectedVariants = sorted, selectedWeight = firstWeight)
                } else {
                    item
                }
            }
        }
        preferencesStore.saveBag(current.copy(fonts = updatedFonts))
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
