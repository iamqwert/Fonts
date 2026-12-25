package dev.iamqwert.fonts.ui.fonts

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.PreferencesStore
import dev.iamqwert.fonts.data.model.AxisRegistryEntry
import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontFilterState
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontViewMode
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.FontsRepository
import dev.iamqwert.fonts.export.FileExporter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FontsUiState(
    val filter: FontFilterState = FontFilterState(),
    val families: List<FontFamilyItem> = emptyList(),
    val totalCount: Int = 0,
    val availableCategories: List<String> = emptyList(),
    val availableStrokes: List<String> = emptyList(),
    val availableAxes: List<AxisRegistryEntry> = emptyList(),
    val availableSubsets: List<String> = emptyList(),
    val axisRegistry: Map<String, AxisRegistryEntry> = emptyMap(),
    val isRefreshing: Boolean = false,
    val isUsingBaseline: Boolean = true,
    val showFiltersSheet: Boolean = false,
    val bag: SelectionBagState = SelectionBagState(),
)

class FontsViewModel(
    private val fontsRepository: FontsRepository,
    private val bagRepository: BagRepository,
    private val preferencesStore: PreferencesStore,
) : ViewModel() {
    val typefaceCache: TypefaceCache get() = fontsRepository.typefaceCache

    private val filter = MutableStateFlow(FontFilterState())
    private val showFiltersSheet = MutableStateFlow(false)
    private var previewTextSaveJob: Job? = null

    val uiState: StateFlow<FontsUiState> = combine(
        filter,
        fontsRepository.catalog,
        fontsRepository.isRefreshing,
        combine(fontsRepository.isUsingBaseline, showFiltersSheet, bagRepository.bagState) { base, sheet, bag ->
            Triple(base, sheet, bag)
        },
    ) { f, catalog, refreshing, (isBaseline, sheet, bag) ->
        val q = f.query.trim().lowercase()
        val filtered = catalog.families.filter { fam ->
            val qOk = q.isEmpty() ||
                fam.family.lowercase().contains(q) ||
                fam.designers.any { it.lowercase().contains(q) } ||
                fam.category.lowercase().contains(q)
            val catOk = f.selectedCategories.isEmpty() || f.selectedCategories.contains(fam.category)
            val strokeOk = f.selectedStrokes.isEmpty() || f.selectedStrokes.contains(fam.stroke)
            val axesOk = f.selectedAxes.isEmpty() || f.selectedAxes.all { tag ->
                fam.axes.any { it.tag.equals(tag, ignoreCase = true) }
            }
            val subOk = f.selectedSubset == null || fam.subsets.contains(f.selectedSubset)
            val varOk = !f.variableOnly || fam.isVariable
            val italicOk = !f.hasItalicOnly || fam.hasItalic
            val notoOk = !f.notoOnly || fam.isNoto
            val stylesOk = f.minStyles <= 1 || fam.variants.size >= f.minStyles
            qOk && catOk && strokeOk && axesOk && subOk && varOk && italicOk && notoOk && stylesOk
        }

        val sorted = when (f.sortOrder) {
            FontSortOrder.TRENDING -> filtered.sortedBy { it.defaultSort }
            FontSortOrder.POPULAR -> filtered.sortedBy { it.popularity }
            FontSortOrder.NEWEST -> filtered.sortedByDescending { it.dateAdded }
            FontSortOrder.ALPHA -> filtered.sortedBy { it.label.lowercase() }
        }

        val categories = catalog.families.map { it.category }.distinct().sorted()
        val strokes = catalog.families.map { it.stroke }.filter { it.isNotBlank() }.distinct().sorted()
            .ifEmpty { listOf("Sans Serif", "Serif", "Slab Serif") }

        val registryMap = catalog.axisRegistry.associateBy { it.tag }
        val axisFrequency = catalog.families
            .flatMap { it.axes }
            .groupingBy { it.tag }
            .eachCount()
        val topAxes = axisFrequency.entries
            .sortedByDescending { it.value }
            .take(12)
            .map { (tag, _) ->
                registryMap[tag] ?: AxisRegistryEntry(
                    tag = tag,
                    displayName = tag,
                    min = 0f,
                    max = 100f,
                    defaultValue = 0f,
                )
            }

        val subsets = listOf(
            "latin",
            "latin-ext",
            "chinese-simplified",
            "chinese-traditional",
            "japanese",
            "korean",
            "cyrillic",
            "greek",
            "arabic",
            "hebrew",
            "devanagari",
            "thai",
            "vietnamese",
            "bengali",
            "tamil",
        )

        FontsUiState(
            filter = f,
            families = sorted,
            totalCount = catalog.families.size,
            availableCategories = categories,
            availableStrokes = strokes,
            availableAxes = topAxes,
            availableSubsets = subsets,
            axisRegistry = registryMap,
            isRefreshing = refreshing,
            isUsingBaseline = isBaseline,
            showFiltersSheet = sheet,
            bag = bag,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FontsUiState())

    init {
        viewModelScope.launch {
            val savedPreview = preferencesStore.previewText.first()
            if (savedPreview.isNotEmpty()) {
                filter.update { current ->
                    if (current.previewText.isEmpty()) current.copy(previewText = savedPreview) else current
                }
            }
        }
        viewModelScope.launch {
            fontsRepository.loadInitial()
        }
    }

    fun setQuery(query: String) {
        filter.update { it.copy(query = query) }
    }

    fun setViewMode(mode: FontViewMode) {
        filter.update { it.copy(viewMode = mode) }
    }

    fun setPreviewText(text: String) {
        filter.update { it.copy(previewText = text) }
        previewTextSaveJob?.cancel()
        previewTextSaveJob = viewModelScope.launch {
            delay(250)
            preferencesStore.setPreviewText(text)
        }
    }

    fun setPreviewSize(sizeSp: Float) {
        filter.update { it.copy(previewSizeSp = sizeSp.coerceIn(14f, 64f)) }
    }

    fun toggleCategory(category: String) {
        filter.update { state ->
            val next = if (state.selectedCategories.contains(category)) {
                state.selectedCategories - category
            } else {
                state.selectedCategories + category
            }
            state.copy(selectedCategories = next)
        }
    }

    fun toggleStroke(stroke: String) {
        filter.update { state ->
            val next = if (state.selectedStrokes.contains(stroke)) {
                state.selectedStrokes - stroke
            } else {
                state.selectedStrokes + stroke
            }
            state.copy(selectedStrokes = next)
        }
    }

    fun toggleAxis(tag: String) {
        filter.update { state ->
            val next = if (state.selectedAxes.contains(tag)) {
                state.selectedAxes - tag
            } else {
                state.selectedAxes + tag
            }
            state.copy(selectedAxes = next)
        }
    }

    fun setSubset(subset: String?) {
        filter.update { it.copy(selectedSubset = if (it.selectedSubset == subset) null else subset) }
    }

    fun setVariableOnly(enabled: Boolean) {
        filter.update { it.copy(variableOnly = enabled) }
    }

    fun setHasItalicOnly(enabled: Boolean) {
        filter.update { it.copy(hasItalicOnly = enabled) }
    }

    fun setNotoOnly(enabled: Boolean) {
        filter.update { it.copy(notoOnly = enabled) }
    }

    fun setMinStyles(minStyles: Int) {
        filter.update { it.copy(minStyles = minStyles.coerceIn(1, 18)) }
    }

    fun setSortOrder(order: FontSortOrder) {
        filter.update { it.copy(sortOrder = order) }
    }

    fun setFiltersSheetVisible(visible: Boolean) {
        showFiltersSheet.value = visible
    }

    fun clearFilters() {
        filter.update {
            it.copy(
                query = "",
                selectedCategories = emptySet(),
                selectedStrokes = emptySet(),
                selectedAxes = emptySet(),
                selectedSubset = null,
                variableOnly = false,
                hasItalicOnly = false,
                notoOnly = false,
                minStyles = 1,
            )
        }
    }

    fun refresh() {
        viewModelScope.launch {
            fontsRepository.refresh(force = true)
        }
    }

    fun findFamily(name: String): FontFamilyItem? =
        fontsRepository.catalog.value.families.firstOrNull { it.family == name }

    fun toggleFontInBag(family: FontFamilyItem, axes: Map<String, Float> = emptyMap(), weight: Int = 400) {
        viewModelScope.launch {
            bagRepository.toggleFont(
                BagFontItem(
                    family = family.family,
                    category = family.category,
                    selectedAxes = axes,
                    selectedWeight = weight,
                    isVariable = family.isVariable,
                ),
            )
        }
    }

    suspend fun downloadFontTtf(context: Context, family: FontFamilyItem, weight: Int = 400): Result<String> {
        val file = typefaceCache.getFullFontFile(family, weight = weight, preferVariable = family.isVariable)
            ?: return Result.failure(IllegalStateException("Unable to fetch TTF"))
        val safeName = family.family.replace(Regex("[^A-Za-z0-9]+"), "_")
        val suffix = if (family.isVariable) "Variable" else "$weight"
        val fileName = "${safeName}_$suffix.ttf"
        return FileExporter.saveToDownloads(context, fileName, "font/ttf", file.readBytes(), "Fonts/Typefaces")
    }

    suspend fun shareFontTtf(context: Context, family: FontFamilyItem, weight: Int = 400): Result<Unit> {
        val file = typefaceCache.getFullFontFile(family, weight = weight, preferVariable = family.isVariable)
            ?: return Result.failure(IllegalStateException("Unable to fetch TTF"))
        val safeName = family.family.replace(Regex("[^A-Za-z0-9]+"), "_")
        val fileName = "$safeName.ttf"
        return FileExporter.shareBytes(context, fileName, "font/ttf", file.readBytes())
    }

    class Factory(
        private val fontsRepository: FontsRepository,
        private val bagRepository: BagRepository,
        private val preferencesStore: PreferencesStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FontsViewModel(fontsRepository, bagRepository, preferencesStore) as T
        }
    }
}
