package dev.iamqwert.fonts.ui.fonts

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.NotoCatalog
import dev.iamqwert.fonts.data.local.PreferencesDataSource
import dev.iamqwert.fonts.data.local.PreferencesStore
import dev.iamqwert.fonts.data.model.AxisRegistryEntry
import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.CompareLayoutMode
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontFilterState
import dev.iamqwert.fonts.data.model.FontPreviewPreset
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontTagGroup
import dev.iamqwert.fonts.data.model.FontViewMode
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.FontsCatalogSource
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.repository.FontsRepository
import dev.iamqwert.fonts.data.repository.LibraryRepository
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.SearchSuggestion
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class FontCompareState(
    val familyNames: List<String> = emptyList(),
    val weight: Int = 400,
    val layoutMode: CompareLayoutMode = CompareLayoutMode.SIDE_BY_SIDE,
)

@Immutable
data class FontsUiState(
    val filter: FontFilterState = FontFilterState(),
    val families: List<FontFamilyItem> = emptyList(),
    val totalCount: Int = 0,
    val availableCategories: List<String> = emptyList(),
    val availableStrokes: List<String> = emptyList(),
    val availableAxes: List<AxisRegistryEntry> = emptyList(),
    val availableTagGroups: Map<FontTagGroup, List<String>> = emptyMap(),
    val availableSubsets: List<String> = emptyList(),
    val axisRegistry: Map<String, AxisRegistryEntry> = emptyMap(),
    val isRefreshing: Boolean = false,
    val isUsingBaseline: Boolean = true,
    val showFiltersSheet: Boolean = false,
    val bag: SelectionBagState = SelectionBagState(),
    val library: LibraryState = LibraryState(),
    val compare: FontCompareState = FontCompareState(),
    val compareItems: List<FontFamilyItem> = emptyList(),
    val notoFamilies: List<FontFamilyItem> = emptyList(),
    val searchSuggestions: List<SearchSuggestion> = emptyList(),
)

class FontsViewModel internal constructor(
    private val fontsRepository: FontsCatalogSource,
    private val bagRepository: BagRepository,
    private val libraryRepository: LibraryRepository,
    private val preferencesStore: PreferencesDataSource,
    private val typefaceCacheProvider: (() -> TypefaceCache)? = null,
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    constructor(
        fontsRepository: FontsRepository,
        bagRepository: BagRepository,
        libraryRepository: LibraryRepository,
        preferencesStore: PreferencesStore,
    ) : this(
        fontsRepository = fontsRepository,
        bagRepository = bagRepository,
        libraryRepository = libraryRepository,
        preferencesStore = preferencesStore,
        typefaceCacheProvider = { fontsRepository.typefaceCache },
        computationDispatcher = Dispatchers.Default,
    )

    val typefaceCache: TypefaceCache get() = checkNotNull(typefaceCacheProvider).invoke()

    private val filter = MutableStateFlow(FontFilterState())
    private val showFiltersSheet = MutableStateFlow(false)
    private val compareState = MutableStateFlow(FontCompareState())
    private var previewTextSaveJob: Job? = null

    private val userStateFlow = combine(
        fontsRepository.isUsingBaseline,
        showFiltersSheet,
        bagRepository.bagState,
        libraryRepository.libraryState,
    ) { base, sheet, bag, library ->
        UserQuad(base, sheet, bag, library)
    }

    private val catalogDerivedFlow = fontsRepository.catalog.map { catalog ->
        val categories = catalog.families
            .flatMap { fam -> listOf(fam.category) + fam.classifications }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        val strokes = catalog.families.map { it.stroke }.filter { it.isNotBlank() }.distinct().sorted()
            .ifEmpty { listOf("Sans Serif", "Serif", "Slab Serif") }
        val extraSubsets = catalog.families
            .flatMap { it.subsets }
            .filter { it.isNotBlank() && it !in SUPPORTED_SUBSETS }
            .distinct()
            .sorted()
        val availableSubsets = SUPPORTED_SUBSETS + extraSubsets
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
        val tagFrequency = catalog.families
            .flatMap { it.tags }
            .groupingBy { it }
            .eachCount()
        val tagGroups = FontTagGroup.entries.associateWith { group ->
            tagFrequency.entries
                .asSequence()
                .filter { (path, _) -> path.startsWith(group.prefix) }
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .map { it.key }
                .toList()
        }.filterValues { it.isNotEmpty() }
        val familyByName = catalog.families.associateBy { it.family }
        val notoFamilies = catalog.families
            .filter(NotoCatalog::isNotoFamily)
            .sortedBy { it.defaultSort }
        CatalogDerived(
            families = catalog.families,
            categories = categories,
            strokes = strokes,
            subsets = availableSubsets,
            topAxes = topAxes,
            tagGroups = tagGroups,
            registryMap = registryMap,
            familyByName = familyByName,
            notoFamilies = notoFamilies,
        )
    }

    private val filteredFontsFlow = combine(
        filter,
        catalogDerivedFlow,
    ) { f, derived ->
        val q = f.query.trim().lowercase()
        val selectedTagsByGroup = f.selectedTags.groupBy { FontTagGroup.fromTagPath(it) }
        val filtered = derived.families.filter { fam ->
            val qOk = q.isEmpty() ||
                fam.family.lowercase().contains(q) ||
                fam.designers.any { it.lowercase().contains(q) } ||
                fam.category.lowercase().contains(q) ||
                fam.classifications.any { it.lowercase().contains(q) } ||
                fam.tags.any { it.lowercase().contains(q) }
            val catOk = f.selectedCategories.isEmpty() || f.selectedCategories.any { fam.matchesCategory(it) }
            val strokeOk = f.selectedStrokes.isEmpty() || f.selectedStrokes.contains(fam.stroke)
            val axesOk = f.selectedAxes.isEmpty() || f.selectedAxes.all { tag ->
                fam.axes.any { it.tag.equals(tag, ignoreCase = true) }
            }
            val tagsOk = selectedTagsByGroup.isEmpty() || selectedTagsByGroup.values.all { groupTags ->
                groupTags.any { fam.tags.contains(it) }
            }
            val subOk = f.selectedSubset == null || fam.subsets.contains(f.selectedSubset)
            val varOk = !f.variableOnly || fam.isVariable
            val colorOk = !f.colorOnly || fam.isColor
            val italicOk = !f.hasItalicOnly || fam.hasItalic
            val notoOk = !f.notoOnly || fam.isNoto
            val stylesOk = f.minStyles <= 1 || fam.variants.size >= f.minStyles
            val thicknessOk = f.minThickness <= 0 || (fam.thickness != null && fam.thickness >= f.minThickness)
            val slantOk = f.minSlant <= 0 || (fam.slant != null && fam.slant >= f.minSlant)
            val widthOk = f.minWidth <= 0 || (fam.width != null && fam.width >= f.minWidth)
            qOk && catOk && strokeOk && axesOk && tagsOk && subOk && varOk && colorOk && italicOk && notoOk && stylesOk && thicknessOk && slantOk && widthOk
        }

        val sorted = when (f.sortOrder) {
            FontSortOrder.TRENDING -> filtered.sortedBy { it.defaultSort }
            FontSortOrder.POPULAR -> filtered.sortedBy { it.popularity }
            FontSortOrder.NEWEST -> filtered.sortedByDescending { it.dateAdded }
            FontSortOrder.ALPHA -> filtered.sortedBy { it.label.lowercase() }
        }
        val suggestions = buildSearchSuggestions(derived.families, derived.categories, f.query)
        FilteredFonts(
            filter = f,
            families = sorted,
            suggestions = suggestions,
            derived = derived,
        )
    }.flowOn(computationDispatcher)

    val uiState: StateFlow<FontsUiState> = combine(
        filteredFontsFlow,
        fontsRepository.isRefreshing,
        userStateFlow,
        compareState,
    ) { filtered, refreshing, (isBaseline, sheet, bag, library), compare ->
        val derived = filtered.derived
        val resolvedCompare = compare.familyNames.mapNotNull { derived.familyByName[it] }
        FontsUiState(
            filter = filtered.filter,
            families = filtered.families,
            totalCount = derived.families.size,
            availableCategories = derived.categories,
            availableStrokes = derived.strokes,
            availableAxes = derived.topAxes,
            availableTagGroups = derived.tagGroups,
            availableSubsets = derived.subsets,
            axisRegistry = derived.registryMap,
            isRefreshing = refreshing,
            isUsingBaseline = isBaseline,
            showFiltersSheet = sheet,
            bag = bag,
            library = library,
            compare = compare,
            compareItems = resolvedCompare,
            notoFamilies = derived.notoFamilies,
            searchSuggestions = filtered.suggestions,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FontsUiState())

    init {
        viewModelScope.launch {
            val savedPreview = preferencesStore.previewText.first()
            if (savedPreview.isNotEmpty()) {
                filter.update { current ->
                    if (current.previewText.isEmpty()) {
                        current.copy(
                            previewText = savedPreview,
                            previewPreset = FontPreviewPreset.CUSTOM,
                        )
                    } else {
                        current
                    }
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

    fun setPreviewPreset(preset: FontPreviewPreset) {
        filter.update { it.copy(previewPreset = preset) }
    }

    fun setPreviewText(text: String) {
        filter.update { current ->
            val nextPreset = when {
                text.isNotBlank() -> FontPreviewPreset.CUSTOM
                current.previewPreset == FontPreviewPreset.CUSTOM -> FontPreviewPreset.SENTENCE
                else -> current.previewPreset
            }
            current.copy(previewText = text, previewPreset = nextPreset)
        }
        previewTextSaveJob?.cancel()
        previewTextSaveJob = viewModelScope.launch {
            delay(250)
            preferencesStore.setPreviewText(text)
        }
    }

    fun setPreviewSize(sizeSp: Float) {
        filter.update { it.copy(previewSizeSp = sizeSp.coerceIn(14f, 64f)) }
    }

    fun resetPreviewSettings() {
        filter.update {
            it.copy(
                previewText = "",
                previewPreset = FontPreviewPreset.SENTENCE,
                previewSizeSp = 28f,
            )
        }
        previewTextSaveJob?.cancel()
        previewTextSaveJob = viewModelScope.launch {
            preferencesStore.setPreviewText("")
        }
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

    fun toggleTag(tagPath: String) {
        filter.update { state ->
            val next = if (state.selectedTags.contains(tagPath)) {
                state.selectedTags - tagPath
            } else {
                state.selectedTags + tagPath
            }
            state.copy(selectedTags = next)
        }
    }

    fun setSubset(subset: String?) {
        filter.update { it.copy(selectedSubset = if (it.selectedSubset == subset) null else subset) }
    }

    fun filterByTag(tagPath: String) {
        filter.update { current ->
            FontFilterState(
                selectedTags = setOf(tagPath),
                sortOrder = current.sortOrder,
                viewMode = current.viewMode,
                previewPreset = current.previewPreset,
                previewText = current.previewText,
                previewSizeSp = current.previewSizeSp,
            )
        }
    }

    fun filterByDesigner(designer: String) {
        filter.update { current ->
            FontFilterState(
                query = designer,
                sortOrder = current.sortOrder,
                viewMode = current.viewMode,
                previewPreset = current.previewPreset,
                previewText = current.previewText,
                previewSizeSp = current.previewSizeSp,
            )
        }
    }

    fun filterBySubset(subset: String) {
        filter.update { current ->
            FontFilterState(
                selectedSubset = subset,
                sortOrder = current.sortOrder,
                viewMode = current.viewMode,
                previewPreset = current.previewPreset,
                previewText = current.previewText,
                previewSizeSp = current.previewSizeSp,
            )
        }
    }

    fun setVariableOnly(enabled: Boolean) {
        filter.update { it.copy(variableOnly = enabled) }
    }

    fun setColorOnly(enabled: Boolean) {
        filter.update { it.copy(colorOnly = enabled) }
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

    fun setMinThickness(minThickness: Int) {
        filter.update { it.copy(minThickness = minThickness.coerceIn(0, 10)) }
    }

    fun setMinSlant(minSlant: Int) {
        filter.update { it.copy(minSlant = minSlant.coerceIn(0, 10)) }
    }

    fun setMinWidth(minWidth: Int) {
        filter.update { it.copy(minWidth = minWidth.coerceIn(0, 10)) }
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
                selectedTags = emptySet(),
                selectedSubset = null,
                variableOnly = false,
                colorOnly = false,
                hasItalicOnly = false,
                notoOnly = false,
                minStyles = 1,
                minThickness = 0,
                minSlant = 0,
                minWidth = 0,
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

    fun searchAllFamilies(query: String): List<FontFamilyItem> {
        val q = query.trim().lowercase()
        val all = fontsRepository.catalog.value.families
        val matched = if (q.isEmpty()) {
            all
        } else {
            all.filter { fam ->
                fam.family.lowercase().contains(q) ||
                    fam.category.lowercase().contains(q) ||
                    fam.designers.any { it.lowercase().contains(q) }
            }
        }
        return matched.sortedBy { it.defaultSort }
    }

    /**
     * Toggles [familyName] in the comparison list.
     * Returns `true` if the list was updated, or `false` if already at [MAX_COMPARE_FONTS].
     */
    fun toggleCompareFont(familyName: String): Boolean {
        var changed = true
        compareState.update { current ->
            when {
                current.familyNames.contains(familyName) ->
                    current.copy(familyNames = current.familyNames - familyName)
                current.familyNames.size >= MAX_COMPARE_FONTS -> {
                    changed = false
                    current
                }
                else ->
                    current.copy(familyNames = current.familyNames + familyName)
            }
        }
        return changed
    }

    fun removeCompareFont(familyName: String) {
        compareState.update { it.copy(familyNames = it.familyNames - familyName) }
    }

    fun clearCompareFonts() {
        compareState.update { it.copy(familyNames = emptyList()) }
    }

    fun setCompareFamilies(familyNames: List<String>) {
        val catalogNames = fontsRepository.catalog.value.families.map { it.family }.toSet()
        val valid = familyNames.distinct().filter { it in catalogNames }.take(MAX_COMPARE_FONTS)
        if (valid.isNotEmpty()) {
            compareState.update { it.copy(familyNames = valid) }
        }
    }

    fun setCompareWeight(weight: Int) {
        compareState.update { it.copy(weight = weight.coerceIn(100, 900)) }
    }

    fun setCompareLayoutMode(mode: CompareLayoutMode) {
        compareState.update { it.copy(layoutMode = mode) }
    }

    fun toggleFontInBag(family: FontFamilyItem, axes: Map<String, Float> = emptyMap(), weight: Int = 400) {
        viewModelScope.launch {
            bagRepository.toggleFont(
                BagFontItem(
                    family = family.family,
                    category = family.category,
                    selectedAxes = axes,
                    selectedWeight = weight,
                    selectedVariants = listOf(weight.toString()),
                    isVariable = family.isVariable,
                ),
            )
        }
    }

    fun toggleFontVariantInBag(
        family: FontFamilyItem,
        variant: String,
        axes: Map<String, Float> = emptyMap(),
    ) {
        viewModelScope.launch {
            bagRepository.toggleFontVariant(
                family = family.family,
                category = family.category,
                isVariable = family.isVariable,
                variant = variant,
                axes = axes,
            )
        }
    }

    fun toggleFavoriteFont(family: FontFamilyItem) {
        viewModelScope.launch {
            libraryRepository.toggleFavoriteFont(family)
        }
    }

    fun recordFontViewed(family: FontFamilyItem) {
        viewModelScope.launch {
            libraryRepository.recordFontViewed(family)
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

    private data class UserQuad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private data class CatalogDerived(
        val families: List<FontFamilyItem>,
        val categories: List<String>,
        val strokes: List<String>,
        val subsets: List<String>,
        val topAxes: List<AxisRegistryEntry>,
        val tagGroups: Map<FontTagGroup, List<String>>,
        val registryMap: Map<String, AxisRegistryEntry>,
        val familyByName: Map<String, FontFamilyItem>,
        val notoFamilies: List<FontFamilyItem>,
    )

    private data class FilteredFonts(
        val filter: FontFilterState,
        val families: List<FontFamilyItem>,
        val suggestions: List<SearchSuggestion>,
        val derived: CatalogDerived,
    )

    class Factory(
        private val fontsRepository: FontsRepository,
        private val bagRepository: BagRepository,
        private val libraryRepository: LibraryRepository,
        private val preferencesStore: PreferencesStore,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FontsViewModel(fontsRepository, bagRepository, libraryRepository, preferencesStore) as T
        }
    }

    companion object {
        private val SUPPORTED_SUBSETS = listOf(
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
        const val MAX_COMPARE_FONTS = 4
        private const val MAX_SUGGESTIONS = 6

        internal fun buildSearchSuggestions(
            families: List<FontFamilyItem>,
            categories: List<String>,
            rawQuery: String,
        ): List<SearchSuggestion> {
            val q = rawQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()

            val byPopularity = families.sortedBy { it.popularity }
            val results = ArrayList<SearchSuggestion>(MAX_SUGGESTIONS)
            val seenQueries = HashSet<String>()

            fun tryAdd(suggestion: SearchSuggestion): Boolean {
                val key = suggestion.query.lowercase()
                if (key == q || !seenQueries.add(key)) return false
                results.add(suggestion)
                return results.size >= MAX_SUGGESTIONS
            }

            // 1. Font family prefix matches
            for (fam in byPopularity) {
                if (fam.label.lowercase().startsWith(q) || fam.family.lowercase().startsWith(q)) {
                    if (tryAdd(SearchSuggestion(query = fam.family, label = fam.label, subtitle = fam.category))) {
                        return results
                    }
                }
            }

            // 2. Font family word-start matches (e.g. "mono" -> "JetBrains Mono")
            for (fam in byPopularity) {
                val words = fam.label.lowercase().split(' ', '-', '_')
                if (words.drop(1).any { it.startsWith(q) }) {
                    if (tryAdd(SearchSuggestion(query = fam.family, label = fam.label, subtitle = fam.category))) {
                        return results
                    }
                }
            }

            // 3. Designer prefix / word matches
            val matchedDesigners = LinkedHashSet<String>()
            for (fam in byPopularity) {
                for (designer in fam.designers) {
                    val lower = designer.lowercase()
                    if (lower.startsWith(q) || lower.split(' ').any { it.startsWith(q) }) {
                        matchedDesigners.add(designer)
                    }
                }
            }
            for (designer in matchedDesigners) {
                if (tryAdd(SearchSuggestion(query = designer, label = designer, subtitleRes = R.string.designers))) {
                    return results
                }
            }

            // 4. Category prefix matches
            for (category in categories) {
                if (category.lowercase().startsWith(q)) {
                    if (tryAdd(SearchSuggestion(query = category, label = category, subtitleRes = R.string.category))) {
                        return results
                    }
                }
            }

            // 5. Font family substring fallback
            for (fam in byPopularity) {
                if (fam.label.lowercase().contains(q) || fam.family.lowercase().contains(q)) {
                    if (tryAdd(SearchSuggestion(query = fam.family, label = fam.label, subtitle = fam.category))) {
                        return results
                    }
                }
            }

            return results
        }
    }
}
