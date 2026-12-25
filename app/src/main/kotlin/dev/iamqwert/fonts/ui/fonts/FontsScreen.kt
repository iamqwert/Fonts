package dev.iamqwert.fonts.ui.fonts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberBottomSheetState
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontViewMode
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.TopSearchHeader
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun FontsScreen(
    viewModel: FontsViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val navBarBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomClearance = if (isWideScreen) navBarBottom + 24.dp else navBarBottom + 96.dp
    val defaultPreview = stringResource(R.string.default_font_preview)
    val sampleText = state.filter.previewText.ifBlank { defaultPreview }
    val useMenuSubset = state.filter.previewText.isBlank()

    val previewTextState = rememberTextFieldState(initialText = state.filter.previewText)
    val latestPreviewText by rememberUpdatedState(state.filter.previewText)
    LaunchedEffect(state.filter.previewText) {
        if (previewTextState.text.toString() != state.filter.previewText) {
            previewTextState.setTextAndPlaceCursorAtEnd(state.filter.previewText)
        }
    }
    LaunchedEffect(previewTextState) {
        snapshotFlow { previewTextState.text.toString() }.collect { value ->
            if (value != latestPreviewText) {
                viewModel.setPreviewText(value)
            }
        }
    }

    val activeFilterCount = state.filter.selectedCategories.size +
        (if (state.filter.selectedSubset != null) 1 else 0) +
        (if (state.filter.variableOnly) 1 else 0)

    val columns = when (state.filter.viewMode) {
        FontViewMode.LIST -> GridCells.Fixed(if (isWideScreen) 2 else 1)
        FontViewMode.GRID -> GridCells.Adaptive(minSize = 172.dp)
        FontViewMode.PREVIEW -> GridCells.Fixed(if (isWideScreen) 2 else 1)
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = columns,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() },
                bottom = bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top search bar
            item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                TopSearchHeader(
                    query = state.filter.query,
                    onQueryChange = viewModel::setQuery,
                    placeholder = stringResource(R.string.search_fonts),
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    bagCount = state.bag.totalCount,
                    onOpenBag = onOpenBag,
                    modifier = Modifier.padding(horizontal = 0.dp),
                )
            }

            // Filters button + 3-way view mode toggle (inspired by Google Fonts)
            item(span = { GridItemSpan(maxLineSpan) }, key = "controls") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { viewModel.setFiltersSheetVisible(true) },
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.filter))
                        if (activeFilterCount > 0) {
                            Spacer(Modifier.size(6.dp))
                            Badge { Text(activeFilterCount.toString()) }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                        ToggleButton(
                            checked = state.filter.viewMode == FontViewMode.LIST,
                            onCheckedChange = { viewModel.setViewMode(FontViewMode.LIST) },
                            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                        ) {
                            Icon(Icons.Rounded.ViewAgenda, contentDescription = stringResource(R.string.view_list), modifier = Modifier.size(18.dp))
                        }
                        ToggleButton(
                            checked = state.filter.viewMode == FontViewMode.GRID,
                            onCheckedChange = { viewModel.setViewMode(FontViewMode.GRID) },
                            shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
                        ) {
                            Icon(Icons.Rounded.GridView, contentDescription = stringResource(R.string.view_grid), modifier = Modifier.size(18.dp))
                        }
                        ToggleButton(
                            checked = state.filter.viewMode == FontViewMode.PREVIEW,
                            onCheckedChange = { viewModel.setViewMode(FontViewMode.PREVIEW) },
                            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = stringResource(R.string.view_preview), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Custom preview text + size slider
            item(span = { GridItemSpan(maxLineSpan) }, key = "preview_bar") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        var isPreviewFocused by remember { mutableStateOf(false) }
                        ClearFocusOnImeDismissEffect(isFocused = isPreviewFocused)
                        OutlinedTextField(
                            state = previewTextState,
                            placeholder = { Text(stringResource(R.string.preview_text_hint)) },
                            lineLimits = TextFieldLineLimits.SingleLine,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isPreviewFocused = it.isFocused },
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "${state.filter.previewSizeSp.roundToInt()}sp",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ExpressiveSlider(
                                value = state.filter.previewSizeSp,
                                onValueChange = viewModel::setPreviewSize,
                                valueRange = 16f..54f,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Count + current sort indicator
            item(span = { GridItemSpan(maxLineSpan) }, key = "count") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.fonts_count, state.families.size, state.totalCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val sortLabel = when (state.filter.sortOrder) {
                        FontSortOrder.TRENDING -> stringResource(R.string.sort_trending)
                        FontSortOrder.POPULAR -> stringResource(R.string.sort_popular)
                        FontSortOrder.NEWEST -> stringResource(R.string.sort_newest)
                        FontSortOrder.ALPHA -> stringResource(R.string.sort_alpha)
                    }
                    Text(
                        text = sortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Empty state
            if (state.families.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(stringResource(R.string.no_results), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.no_results_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = viewModel::clearFilters) {
                            Text(stringResource(R.string.clear_filters))
                        }
                    }
                }
            } else {
                items(state.families, key = { it.family }) { family ->
                    val inBag = state.bag.containsFont(family.family)
                    when (state.filter.viewMode) {
                        FontViewMode.LIST -> FontListRow(
                            family = family,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                            onToggleBag = { viewModel.toggleFontInBag(family) },
                        )
                        FontViewMode.GRID -> FontGridCard(
                            family = family,
                            sampleText = sampleText,
                            useMenuSubset = useMenuSubset,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                        )
                        FontViewMode.PREVIEW -> FontPreviewCard(
                            family = family,
                            sampleText = sampleText,
                            previewSizeSp = state.filter.previewSizeSp,
                            useMenuSubset = useMenuSubset,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                            onToggleBag = { viewModel.toggleFontInBag(family) },
                        )
                    }
                }
            }
        }
    }

    if (state.showFiltersSheet) {
        FontFiltersSheet(
            state = state,
            onToggleCategory = viewModel::toggleCategory,
            onSelectSubset = viewModel::setSubset,
            onToggleVariable = viewModel::setVariableOnly,
            onSelectSort = viewModel::setSortOrder,
            onClearAll = viewModel::clearFilters,
            onDismiss = { viewModel.setFiltersSheetVisible(false) },
        )
    }
}

@Composable
private fun FontPreviewCard(
    family: FontFamilyItem,
    sampleText: String,
    previewSizeSp: Float,
    useMenuSubset: Boolean,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onToggleBag: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = family.label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (family.designers.isNotEmpty()) {
                        Text(
                            text = family.designers.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val metaBadge = if (family.isVariable) {
                        "VF · ${family.axes.size}"
                    } else {
                        "${family.variants.size} styles"
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (family.isVariable) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    ) {
                        Text(
                            text = metaBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (family.isVariable) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(onClick = onToggleBag, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (inBag) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                            contentDescription = stringResource(R.string.add_to_bag),
                            tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            FontPreviewText(
                family = family.family,
                text = sampleText,
                typefaceCache = typefaceCache,
                fontSize = previewSizeSp.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                useMenuSubset = useMenuSubset,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun FontGridCard(
    family: FontFamilyItem,
    sampleText: String,
    useMenuSubset: Boolean,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (inBag) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            FontPreviewText(
                family = family.family,
                text = if (useMenuSubset) "Aa Bb Cc" else sampleText.take(18),
                typefaceCache = typefaceCache,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                useMenuSubset = useMenuSubset,
            )
            Column {
                Text(
                    text = family.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (family.isVariable) "${family.category} · VF" else family.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FontListRow(
    family: FontFamilyItem,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onToggleBag: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FontPreviewText(
                family = family.family,
                text = "Aa",
                typefaceCache = typefaceCache,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                useMenuSubset = true,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(family.label, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${family.category} · " + if (family.isVariable) {
                        stringResource(R.string.axes_count, family.axes.size)
                    } else {
                        stringResource(R.string.static_font, family.variants.size)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onToggleBag) {
                Icon(
                    imageVector = if (inBag) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                    contentDescription = stringResource(R.string.add_to_bag),
                    tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FontFiltersSheet(
    state: FontsUiState,
    onToggleCategory: (String) -> Unit,
    onSelectSubset: (String?) -> Unit,
    onToggleVariable: (Boolean) -> Unit,
    onSelectSort: (FontSortOrder) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.filter), style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onClearAll) { Text(stringResource(R.string.reset)) }
            }

            // Sort
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.sort), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        FontSortOrder.TRENDING to R.string.sort_trending,
                        FontSortOrder.POPULAR to R.string.sort_popular,
                        FontSortOrder.NEWEST to R.string.sort_newest,
                        FontSortOrder.ALPHA to R.string.sort_alpha,
                    ).forEach { (order, labelRes) ->
                        FilterChip(
                            selected = state.filter.sortOrder == order,
                            onClick = { onSelectSort(order) },
                            label = { Text(stringResource(labelRes)) },
                            shape = CircleShape,
                        )
                    }
                }
            }

            // Variable only switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.variable_only), style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = state.filter.variableOnly,
                    onCheckedChange = onToggleVariable,
                )
            }

            // Categories
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.availableCategories.forEach { cat ->
                        FilterChip(
                            selected = state.filter.selectedCategories.contains(cat),
                            onClick = { onToggleCategory(cat) },
                            label = { Text(cat) },
                            shape = CircleShape,
                        )
                    }
                }
            }

            // Writing system / subset
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.writing_system), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = state.filter.selectedSubset == null,
                        onClick = { onSelectSubset(null) },
                        label = { Text(stringResource(R.string.all_categories)) },
                        shape = CircleShape,
                    )
                    state.availableSubsets.forEach { sub ->
                        FilterChip(
                            selected = state.filter.selectedSubset == sub,
                            onClick = { onSelectSubset(sub) },
                            label = { Text(sub) },
                            shape = CircleShape,
                        )
                    }
                }
            }
        }
    }
}
