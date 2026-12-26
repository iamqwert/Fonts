package dev.iamqwert.fonts.ui.icons

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.iamqwert.fonts.data.cache.SymbolFontStatus
import dev.iamqwert.fonts.data.cache.SymbolFontStatusSource
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.IconCategoryLocalizer
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.IconFilterState
import dev.iamqwert.fonts.data.model.IconSet
import dev.iamqwert.fonts.data.model.IconSortOrder
import dev.iamqwert.fonts.data.model.IconViewMode
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.IconsCatalogSource
import dev.iamqwert.fonts.data.repository.IconsRepository
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.repository.LibraryRepository
import dev.iamqwert.fonts.export.CodeGenerators
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.SearchSuggestion
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class IconsUiState(
    val filter: IconFilterState = IconFilterState(),
    val icons: List<SymbolIconItem> = emptyList(),
    val totalCount: Int = 0,
    val categories: List<String> = emptyList(),
    val isRefreshing: Boolean = false,
    val isUsingBaseline: Boolean = true,
    val symbolStatus: SymbolFontStatus = SymbolFontStatus.Idle,
    val selectedIcon: SymbolIconItem? = null,
    val selectedIconAxes: SymbolAxes = SymbolAxes(),
    val selectedIconSvg: String? = null,
    val isLoadingSvg: Boolean = false,
    val showAxesPanel: Boolean = false,
    val bag: SelectionBagState = SelectionBagState(),
    val library: LibraryState = LibraryState(),
    val searchSuggestions: List<SearchSuggestion> = emptyList(),
)

class IconsViewModel internal constructor(
    private val iconsRepository: IconsCatalogSource,
    private val symbolFontStatusSource: SymbolFontStatusSource,
    private val bagRepository: BagRepository,
    private val libraryRepository: LibraryRepository,
    private val typefaceCacheProvider: (() -> TypefaceCache)? = null,
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    constructor(
        iconsRepository: IconsRepository,
        bagRepository: BagRepository,
        libraryRepository: LibraryRepository,
    ) : this(
        iconsRepository = iconsRepository,
        symbolFontStatusSource = iconsRepository.typefaceCache,
        bagRepository = bagRepository,
        libraryRepository = libraryRepository,
        typefaceCacheProvider = { iconsRepository.typefaceCache },
        computationDispatcher = Dispatchers.Default,
    )

    val typefaceCache: TypefaceCache get() = checkNotNull(typefaceCacheProvider).invoke()

    private val filter = MutableStateFlow(IconFilterState())
    private val selectedIcon = MutableStateFlow<SymbolIconItem?>(null)
    private val selectedIconAxes = MutableStateFlow(SymbolAxes())
    private val selectedIconSvg = MutableStateFlow<String?>(null)
    private val isLoadingSvg = MutableStateFlow(false)
    private val showAxesPanel = MutableStateFlow(false)

    private val statusFlow = combine(
        iconsRepository.isRefreshing,
        iconsRepository.isUsingBaseline,
        symbolFontStatusSource.symbolStatus,
    ) { refreshing, baseline, statuses ->
        Triple(refreshing, baseline, statuses)
    }

    private val selectionFlow = combine(
        selectedIcon,
        selectedIconAxes,
        selectedIconSvg,
    ) { icon, axes, svg ->
        Triple(icon, axes, svg)
    }

    private val uiFlagsFlow = combine(
        isLoadingSvg,
        showAxesPanel,
        bagRepository.bagState,
        libraryRepository.libraryState,
    ) { loading, axesOpen, bag, library ->
        Quad(loading, axesOpen, bag, library)
    }

    private val filteredIconsFlow = combine(
        filter,
        iconsRepository.catalog,
    ) { f, catalog ->
        val q = f.query.trim().lowercase()
        val setIcons = catalog.icons.filter { icon ->
            when (f.iconSet) {
                IconSet.MATERIAL_SYMBOLS -> icon.isMaterialSymbol
                IconSet.MATERIAL_ICONS -> icon.isMaterialIcon
            }
        }
        val activeCategorySet = buildSet {
            setIcons.forEach { icon -> addAll(icon.categories) }
        }
        val availableCategories = catalog.categories.filter { it in activeCategorySet }
        val effectiveCategory = f.selectedCategory?.takeIf { it in activeCategorySet }
        val effectiveFilter = if (effectiveCategory == f.selectedCategory) {
            f
        } else {
            f.copy(selectedCategory = null)
        }
        val filtered = setIcons.filter { icon ->
            val catOk = effectiveCategory == null || icon.categories.contains(effectiveCategory)
            val queryOk = q.isEmpty() ||
                icon.name.contains(q) ||
                icon.displayTitle.lowercase().contains(q) ||
                icon.tags.any { it.lowercase().contains(q) } ||
                icon.codepointHex.lowercase().contains(q)
            catOk && queryOk
        }
        val sorted = when (f.sortOrder) {
            IconSortOrder.POPULAR -> filtered.sortedByDescending { it.popularity }
            IconSortOrder.NAME -> filtered.sortedBy { it.name }
        }
        val suggestions = buildSearchSuggestions(catalog.icons, f.iconSet, f.query)
        FilteredIcons(
            filter = effectiveFilter,
            icons = sorted,
            totalCount = setIcons.size,
            categories = availableCategories,
            suggestions = suggestions,
        )
    }.flowOn(computationDispatcher)

    val uiState: StateFlow<IconsUiState> = combine(
        filteredIconsFlow,
        statusFlow,
        selectionFlow,
        uiFlagsFlow,
    ) { filtered, (refreshing, baseline, statuses), (selIcon, selAxes, selSvg), (loadingSvg, axesOpen, bag, library) ->
        IconsUiState(
            filter = filtered.filter,
            icons = filtered.icons,
            totalCount = filtered.totalCount,
            categories = filtered.categories,
            isRefreshing = refreshing,
            isUsingBaseline = baseline,
            symbolStatus = statuses[filtered.filter.style] ?: SymbolFontStatus.Idle,
            selectedIcon = selIcon,
            selectedIconAxes = selAxes,
            selectedIconSvg = selSvg,
            isLoadingSvg = loadingSvg,
            showAxesPanel = axesOpen,
            bag = bag,
            library = library,
            searchSuggestions = filtered.suggestions,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IconsUiState())

    init {
        viewModelScope.launch {
            iconsRepository.loadInitial()
        }
        ensureSymbolFont(SymbolStyle.OUTLINED)
    }

    fun setQuery(query: String) {
        filter.update { it.copy(query = query) }
    }

    fun setIconSet(iconSet: IconSet) {
        val newStyle = filter.value.style.mappedTo(iconSet)
        filter.update {
            it.copy(
                iconSet = iconSet,
                style = newStyle,
                selectedCategory = clearCategoryIfUnavailable(it.selectedCategory, iconSet),
            )
        }
        if (!newStyle.isVariable) {
            showAxesPanel.value = false
        }
        ensureSymbolFont(newStyle)
        selectedIcon.value?.let { fetchSvgFor(it, newStyle, selectedIconAxes.value) }
    }

    fun setSortOrder(order: IconSortOrder) {
        filter.update { it.copy(sortOrder = order) }
    }

    fun setStyle(style: SymbolStyle) {
        filter.update {
            it.copy(
                iconSet = style.iconSet,
                style = style,
                selectedCategory = clearCategoryIfUnavailable(it.selectedCategory, style.iconSet),
            )
        }
        if (!style.isVariable) {
            showAxesPanel.value = false
        }
        ensureSymbolFont(style)
        selectedIcon.value?.let { fetchSvgFor(it, style, selectedIconAxes.value) }
    }

    private fun clearCategoryIfUnavailable(selectedCategory: String?, iconSet: IconSet): String? {
        if (selectedCategory == null) return null
        val existsInSet = iconsRepository.catalog.value.icons.any { icon ->
            val inSet = when (iconSet) {
                IconSet.MATERIAL_SYMBOLS -> icon.isMaterialSymbol
                IconSet.MATERIAL_ICONS -> icon.isMaterialIcon
            }
            inSet && icon.categories.contains(selectedCategory)
        }
        return if (existsInSet) selectedCategory else null
    }

    fun setCategory(category: String?) {
        filter.update { it.copy(selectedCategory = if (it.selectedCategory == category) null else category) }
    }

    fun setViewMode(mode: IconViewMode) {
        filter.update { it.copy(viewMode = mode) }
    }

    fun toggleAxesPanel() {
        showAxesPanel.update { !it }
    }

    fun updateAxes(axes: SymbolAxes) {
        filter.update { it.copy(axes = axes) }
    }

    fun resetAxes() {
        filter.update { it.copy(axes = SymbolAxes()) }
    }

    fun updateSelectedIconAxes(axes: SymbolAxes) {
        selectedIconAxes.value = axes
    }

    fun resetSelectedIconAxes() {
        selectedIconAxes.value = SymbolAxes()
    }

    fun clearFilters() {
        filter.update { it.copy(query = "", selectedCategory = null) }
    }

    fun refresh() {
        viewModelScope.launch {
            iconsRepository.refresh(force = true)
            ensureSymbolFont(filter.value.style)
        }
    }

    fun ensureSymbolFont(style: SymbolStyle = filter.value.style) {
        viewModelScope.launch {
            symbolFontStatusSource.ensureSymbolFontReady(style)
        }
    }

    fun selectIcon(icon: SymbolIconItem?) {
        selectedIcon.value = icon
        selectedIconSvg.value = null
        if (icon != null) {
            val currentStyle = filter.value.style
            val initialAxes = filter.value.axes
            selectedIconAxes.value = initialAxes
            fetchSvgFor(icon, currentStyle, initialAxes)
            viewModelScope.launch {
                libraryRepository.recordIconViewed(icon, currentStyle)
            }
        }
    }

    fun selectIconByName(name: String, style: SymbolStyle) {
        setStyle(style)
        val found = iconsRepository.catalog.value.icons.firstOrNull { it.name == name }
        if (found != null) {
            selectIcon(found)
        }
    }

    fun refreshSelectedSvg() {
        val icon = selectedIcon.value ?: return
        fetchSvgFor(icon, filter.value.style, selectedIconAxes.value)
    }

    private fun fetchSvgFor(icon: SymbolIconItem, style: SymbolStyle, axes: SymbolAxes) {
        viewModelScope.launch {
            isLoadingSvg.value = true
            val svg = runCatching { iconsRepository.fetchSvg(icon.name, style, axes, icon.version) }.getOrNull()
            if (selectedIcon.value?.name == icon.name) {
                selectedIconSvg.value = svg
            }
            isLoadingSvg.value = false
        }
    }

    fun toggleIconInBag(icon: SymbolIconItem) {
        val f = filter.value
        val axes = selectedIconAxes.value
        viewModelScope.launch {
            bagRepository.toggleIcon(
                BagIconItem(
                    name = icon.name,
                    codepoint = icon.codepoint,
                    style = f.style,
                    axes = axes,
                ),
            )
        }
    }

    fun toggleFavoriteIcon(icon: SymbolIconItem) {
        val currentStyle = filter.value.style
        viewModelScope.launch {
            libraryRepository.toggleFavoriteIcon(icon, currentStyle)
        }
    }

    suspend fun exportSvg(context: Context, icon: SymbolIconItem): Result<String> {
        val f = filter.value
        val axes = selectedIconAxes.value
        val svg = selectedIconSvg.value ?: iconsRepository.fetchSvg(icon.name, f.style, axes, icon.version)
        val suffix = if (f.style.isVariable) "_${axes.toStaticSvgAxisSegment()}" else ""
        val fileName = "${icon.name}_${f.style.name.lowercase()}$suffix.svg"
        return FileExporter.saveToDownloads(context, fileName, "image/svg+xml", svg.toByteArray(), "Fonts/Icons")
    }

    suspend fun exportVectorXml(context: Context, icon: SymbolIconItem): Result<String> {
        val f = filter.value
        val axes = selectedIconAxes.value
        val svg = selectedIconSvg.value ?: iconsRepository.fetchSvg(icon.name, f.style, axes, icon.version)
        val xml = CodeGenerators.svgToVectorDrawableXml(svg)
        val fileName = "ic_${icon.name}_${f.style.name.lowercase()}.xml"
        return FileExporter.saveToDownloads(context, fileName, "application/xml", xml.toByteArray(), "Fonts/Icons")
    }

    suspend fun exportPng(
        context: Context,
        icon: SymbolIconItem,
        sizePx: Int = 512,
        tintColor: Int = Color.BLACK,
    ): Result<String> {
        val f = filter.value
        val tf = typefaceCache.getSymbolTypeface(f.style, selectedIconAxes.value)
            ?: return Result.failure(IllegalStateException("Symbol font not loaded yet"))
        val bytes = FileExporter.renderSymbolPng(icon.glyph, tf, sizePx = sizePx, tintColor = tintColor)
        val fileName = "${icon.name}_${f.style.name.lowercase()}_${sizePx}px.png"
        return FileExporter.saveToDownloads(context, fileName, "image/png", bytes, "Fonts/Icons")
    }

    suspend fun sharePng(
        context: Context,
        icon: SymbolIconItem,
        sizePx: Int = 512,
        tintColor: Int = Color.BLACK,
    ): Result<Unit> {
        val f = filter.value
        val tf = typefaceCache.getSymbolTypeface(f.style, selectedIconAxes.value)
            ?: return Result.failure(IllegalStateException("Symbol font not loaded yet"))
        val bytes = FileExporter.renderSymbolPng(icon.glyph, tf, sizePx = sizePx, tintColor = tintColor)
        val fileName = "${icon.name}_${f.style.name.lowercase()}_${sizePx}px.png"
        return FileExporter.shareBytes(context, fileName, "image/png", bytes)
    }

    suspend fun shareSvg(context: Context, icon: SymbolIconItem): Result<Unit> {
        val f = filter.value
        val svg = selectedIconSvg.value ?: iconsRepository.fetchSvg(icon.name, f.style, selectedIconAxes.value, icon.version)
        val fileName = "${icon.name}_${f.style.name.lowercase()}.svg"
        return FileExporter.shareBytes(context, fileName, "image/svg+xml", svg.toByteArray())
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private data class FilteredIcons(
        val filter: IconFilterState,
        val icons: List<SymbolIconItem>,
        val totalCount: Int,
        val categories: List<String>,
        val suggestions: List<SearchSuggestion>,
    )

    class Factory(
        private val iconsRepository: IconsRepository,
        private val bagRepository: BagRepository,
        private val libraryRepository: LibraryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IconsViewModel(iconsRepository, bagRepository, libraryRepository) as T
        }
    }

    internal companion object {
        private const val MAX_SUGGESTIONS = 6

        internal fun buildSearchSuggestions(
            icons: List<SymbolIconItem>,
            iconSet: IconSet,
            rawQuery: String,
        ): List<SearchSuggestion> {
            val q = rawQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()

            val setIcons = icons.filter { icon ->
                when (iconSet) {
                    IconSet.MATERIAL_SYMBOLS -> icon.isMaterialSymbol
                    IconSet.MATERIAL_ICONS -> icon.isMaterialIcon
                }
            }

            val results = ArrayList<SearchSuggestion>(MAX_SUGGESTIONS)
            val seenQueries = HashSet<String>()

            fun tryAdd(suggestion: SearchSuggestion): Boolean {
                val key = suggestion.query.lowercase()
                if (key == q || !seenQueries.add(key)) return false
                results.add(suggestion)
                return results.size >= MAX_SUGGESTIONS
            }

            // 1. Icon name / title prefix matches (most popular first)
            for (icon in setIcons) {
                if (icon.name.startsWith(q) || icon.displayTitle.lowercase().startsWith(q)) {
                    val localizedCategory = icon.categories.firstOrNull()?.let { IconCategoryLocalizer.localize(it) }
                    if (tryAdd(SearchSuggestion(query = icon.name, label = icon.displayTitle, subtitle = localizedCategory))) {
                        return results
                    }
                }
            }

            // 2. Tag prefix matches ranked by icon popularity
            val tagScores = LinkedHashMap<String, Int>()
            for (icon in setIcons) {
                val weight = icon.popularity.coerceAtLeast(1)
                for (tag in icon.tags) {
                    val lower = tag.lowercase()
                    if (lower.startsWith(q) && lower != q) {
                        tagScores[lower] = (tagScores[lower] ?: 0) + weight
                    }
                }
            }
            for ((tag, _) in tagScores.entries.sortedByDescending { it.value }) {
                if (tryAdd(SearchSuggestion(query = tag, label = tag, subtitleRes = R.string.tags))) {
                    return results
                }
            }

            // 3. Icon word-boundary / substring matches
            for (icon in setIcons) {
                if (icon.name.contains(q) || icon.displayTitle.lowercase().contains(q)) {
                    val localizedCategory = icon.categories.firstOrNull()?.let { IconCategoryLocalizer.localize(it) }
                    if (tryAdd(SearchSuggestion(query = icon.name, label = icon.displayTitle, subtitle = localizedCategory))) {
                        return results
                    }
                }
            }

            // 4. Tag substring matches
            val subTagScores = LinkedHashMap<String, Int>()
            for (icon in setIcons) {
                val weight = icon.popularity.coerceAtLeast(1)
                for (tag in icon.tags) {
                    val lower = tag.lowercase()
                    if (lower.contains(q) && !lower.startsWith(q)) {
                        subTagScores[lower] = (subTagScores[lower] ?: 0) + weight
                    }
                }
            }
            for ((tag, _) in subTagScores.entries.sortedByDescending { it.value }) {
                if (tryAdd(SearchSuggestion(query = tag, label = tag, subtitleRes = R.string.tags))) {
                    return results
                }
            }

            return results
        }
    }
}
