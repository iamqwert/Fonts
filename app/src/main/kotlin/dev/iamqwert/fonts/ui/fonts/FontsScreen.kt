package dev.iamqwert.fonts.ui.fonts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontViewMode
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.TopSearchHeader
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun FontsScreen(
    viewModel: FontsViewModel,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    onOpenCompare: () -> Unit,
    onOpenNoto: () -> Unit,
    onShowMessage: (String) -> Unit,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
    onOpenAbout: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navBarBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomClearance = if (isWideScreen) navBarBottom + 24.dp else navBarBottom + 96.dp
    val defaultPreview = stringResource(R.string.default_font_preview)
    val sampleText = state.filter.previewText.ifBlank { defaultPreview }
    val useMenuSubset = state.filter.previewText.isBlank()
    val compareSet = remember(state.compare.familyNames) { state.compare.familyNames.toSet() }

    val onToggleCompare: (String) -> Unit = { familyName ->
        if (!viewModel.toggleCompareFont(familyName)) {
            onShowMessage(context.getString(R.string.compare_max_reached, FontsViewModel.MAX_COMPARE_FONTS))
        }
    }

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

    val activeFilterCount = state.filter.activeFilterCount

    val columns = when (state.filter.viewMode) {
        FontViewMode.LIST -> GridCells.Fixed(if (isWideScreen) 2 else 1)
        FontViewMode.GRID -> GridCells.Adaptive(minSize = 172.dp)
        FontViewMode.PREVIEW -> GridCells.Fixed(if (isWideScreen) 2 else 1)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Pinned top search bar
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TopSearchHeader(
                query = state.filter.query,
                onQueryChange = viewModel::setQuery,
                placeholder = stringResource(R.string.search_fonts),
                themeMode = themeMode,
                onToggleTheme = onToggleTheme,
                bagCount = state.bag.totalCount,
                onOpenBag = if (isWideScreen) onOpenBag else null,
                favoritesCount = state.library.totalFavorites,
                onOpenLibrary = onOpenLibrary,
                onOpenAbout = onOpenAbout,
                suggestions = state.searchSuggestions,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp),
            )
        }

        val pullRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refresh() },
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = state.isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            LazyVerticalGrid(
                columns = columns,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = bottomClearance,
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {

            // Filters + Compare buttons + compact view mode cycle button
            item(span = { GridItemSpan(maxLineSpan) }, key = "controls") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.setFiltersSheetVisible(true) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.filter), maxLines = 1)
                            if (activeFilterCount > 0) {
                                Spacer(Modifier.size(6.dp))
                                Badge { Text(activeFilterCount.toString()) }
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenCompare,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.compare_fonts), maxLines = 1)
                            if (state.compare.familyNames.isNotEmpty()) {
                                Spacer(Modifier.size(6.dp))
                                Badge { Text(state.compare.familyNames.size.toString()) }
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenNoto,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Noto", maxLines = 1)
                        }
                    }
                    Spacer(Modifier.size(8.dp))

                    val (viewIcon, viewDesc, nextMode) = when (state.filter.viewMode) {
                        FontViewMode.PREVIEW -> Triple(Icons.Rounded.Image, R.string.view_preview, FontViewMode.GRID)
                        FontViewMode.GRID -> Triple(Icons.Rounded.GridView, R.string.view_grid, FontViewMode.LIST)
                        FontViewMode.LIST -> Triple(Icons.Rounded.ViewAgenda, R.string.view_list, FontViewMode.PREVIEW)
                    }
                    FilledTonalIconButton(
                        onClick = { viewModel.setViewMode(nextMode) },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = viewIcon,
                            contentDescription = stringResource(viewDesc),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Active compare selection tray
            if (state.compare.familyNames.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "compare_tray") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                state.compare.familyNames.forEach { name ->
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.removeCompareFont(name) },
                                        label = {
                                            Text(
                                                text = name,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.compare_remove),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = viewModel::clearCompareFonts,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(stringResource(R.string.clear_bag))
                                }
                                Button(
                                    onClick = onOpenCompare,
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(stringResource(R.string.compare_start, state.compare.familyNames.size))
                                }
                            }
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
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = if (isPreviewFocused) {
                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (previewTextState.text.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.preview_text_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    state = previewTextState,
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isPreviewFocused = it.isFocused },
                                )
                            }
                        }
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
                    val inCompare = compareSet.contains(family.family)
                    when (state.filter.viewMode) {
                        FontViewMode.LIST -> FontListRow(
                            family = family,
                            inBag = inBag,
                            inCompare = inCompare,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                            onToggleBag = { viewModel.toggleFontInBag(family) },
                            onToggleCompare = { onToggleCompare(family.family) },
                        )
                        FontViewMode.GRID -> FontGridCard(
                            family = family,
                            sampleText = sampleText,
                            useMenuSubset = useMenuSubset,
                            inBag = inBag,
                            inCompare = inCompare,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                            onToggleCompare = { onToggleCompare(family.family) },
                        )
                        FontViewMode.PREVIEW -> FontPreviewCard(
                            family = family,
                            sampleText = sampleText,
                            previewSizeSp = state.filter.previewSizeSp,
                            useMenuSubset = useMenuSubset,
                            inBag = inBag,
                            inCompare = inCompare,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { onOpenFontDetail(family.family) },
                            onToggleBag = { viewModel.toggleFontInBag(family) },
                            onToggleCompare = { onToggleCompare(family.family) },
                        )
                        }
                    }
                }
            }
        }
    }

    if (state.showFiltersSheet) {
        FontFiltersSheet(
            state = state,
            onToggleCategory = viewModel::toggleCategory,
            onToggleStroke = viewModel::toggleStroke,
            onToggleAxis = viewModel::toggleAxis,
            onSelectSubset = viewModel::setSubset,
            onToggleVariable = viewModel::setVariableOnly,
            onToggleItalic = viewModel::setHasItalicOnly,
            onToggleNoto = viewModel::setNotoOnly,
            onMinStylesChange = viewModel::setMinStyles,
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
    inCompare: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onToggleBag: () -> Unit,
    onToggleCompare: () -> Unit,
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = family.label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .sharedFontTitle(family.family),
                    )
                    IconButton(onClick = onToggleCompare, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                            contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                            tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    if (family.designers.isNotEmpty()) {
                        Text(
                            text = family.designers.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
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
    inCompare: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onToggleCompare: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = when {
            inCompare -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            inBag -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
                contentAlignment = Alignment.CenterStart,
            ) {
                FontPreviewText(
                    family = family.family,
                    text = if (useMenuSubset) "Aa Bb Cc" else sampleText.take(18),
                    typefaceCache = typefaceCache,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    useMenuSubset = useMenuSubset,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                IconButton(onClick = onToggleCompare, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                        contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                        tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FontListRow(
    family: FontFamilyItem,
    inBag: Boolean,
    inCompare: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onToggleBag: () -> Unit,
    onToggleCompare: () -> Unit,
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
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
            IconButton(onClick = onToggleCompare, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                    contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                    tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onToggleBag, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (inBag) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                    contentDescription = stringResource(R.string.add_to_bag),
                    tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun FontFiltersSheet(
    state: FontsUiState,
    onToggleCategory: (String) -> Unit,
    onToggleStroke: (String) -> Unit,
    onToggleAxis: (String) -> Unit,
    onSelectSubset: (String?) -> Unit,
    onToggleVariable: (Boolean) -> Unit,
    onToggleItalic: (Boolean) -> Unit,
    onToggleNoto: (Boolean) -> Unit,
    onMinStylesChange: (Int) -> Unit,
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
        contentWindowInsets = { WindowInsets(0.dp) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header with live count & reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(stringResource(R.string.filter), style = MaterialTheme.typography.headlineSmall)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${state.families.size} / ${state.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                TextButton(
                    onClick = onClearAll,
                    enabled = state.filter.activeFilterCount > 0,
                ) {
                    Text(stringResource(R.string.reset))
                }
            }

            // Sort — M3E Connected Toggle Group
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.sort), style = MaterialTheme.typography.titleSmall)
                val sortOptions = listOf(
                    FontSortOrder.TRENDING to R.string.sort_trending,
                    FontSortOrder.POPULAR to R.string.sort_popular,
                    FontSortOrder.NEWEST to R.string.sort_newest,
                    FontSortOrder.ALPHA to R.string.sort_alpha,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    sortOptions.forEachIndexed { index, (order, labelRes) ->
                        val selected = state.filter.sortOrder == order
                        ToggleButton(
                            checked = selected,
                            onCheckedChange = { if (!selected) onSelectSort(order) },
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                sortOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Properties & Technology card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.font_properties),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                    FilterSwitchRow(
                        label = stringResource(R.string.variable_only),
                        checked = state.filter.variableOnly,
                        onCheckedChange = onToggleVariable,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    FilterSwitchRow(
                        label = stringResource(R.string.italic_only),
                        checked = state.filter.hasItalicOnly,
                        onCheckedChange = onToggleItalic,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    FilterSwitchRow(
                        label = stringResource(R.string.noto_only),
                        checked = state.filter.notoOnly,
                        onCheckedChange = onToggleNoto,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.min_styles),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (state.filter.minStyles <= 1) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.min_styles_value, state.filter.minStyles)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        ExpressiveSlider(
                            value = state.filter.minStyles.toFloat(),
                            onValueChange = { onMinStylesChange(it.roundToInt()) },
                            valueRange = 1f..18f,
                        )
                    }
                }
            }

            val isChinese = rememberIsChinese()

            // Classification (Category)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.availableCategories.forEach { cat ->
                        FilterTile(
                            label = fontCategoryLabel(cat, isChinese),
                            selected = state.filter.selectedCategories.contains(cat),
                            onClick = { onToggleCategory(cat) },
                        )
                    }
                }
            }

            // Decorative Stroke
            if (state.availableStrokes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.decorative_stroke), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.availableStrokes.forEach { stroke ->
                            FilterTile(
                                label = fontStrokeLabel(stroke, isChinese),
                                selected = state.filter.selectedStrokes.contains(stroke),
                                onClick = { onToggleStroke(stroke) },
                            )
                        }
                    }
                }
            }

            // Variable Axes Filter
            if (state.availableAxes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.filter_axes), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.availableAxes.forEach { axis ->
                            val label = if (axis.displayName.equals(axis.tag, ignoreCase = true)) {
                                axis.tag
                            } else {
                                "${axis.tag} · ${axis.displayName}"
                            }
                            FilterTile(
                                label = label,
                                selected = state.filter.selectedAxes.contains(axis.tag),
                                onClick = { onToggleAxis(axis.tag) },
                            )
                        }
                    }
                }
            }

            // Language / Writing System
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.writing_system), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterTile(
                        label = stringResource(R.string.all_categories),
                        selected = state.filter.selectedSubset == null,
                        onClick = { onSelectSubset(null) },
                    )
                    state.availableSubsets.forEach { sub ->
                        FilterTile(
                            label = subsetDisplayName(sub, isChinese),
                            selected = state.filter.selectedSubset == sub,
                            onClick = { onSelectSubset(sub) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun FilterTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

internal fun fontCategoryLabel(category: String, isChinese: Boolean): String {
    if (!isChinese) return category
    return when (category.trim().lowercase(Locale.US)) {
        "sans serif" -> "无衬线"
        "serif" -> "衬线"
        "display" -> "展示"
        "handwriting" -> "手写"
        "monospace" -> "等宽"
        else -> category
    }
}

internal fun fontStrokeLabel(stroke: String, isChinese: Boolean): String {
    if (!isChinese) return stroke
    return when (stroke.trim().lowercase(Locale.US)) {
        "sans serif" -> "无衬线笔画"
        "serif" -> "衬线笔画"
        "slab serif" -> "粗衬线"
        else -> stroke
    }
}

internal fun subsetDisplayName(subset: String, isChinese: Boolean): String {
    if (isChinese) {
        return when (subset) {
            "latin" -> "拉丁文"
            "latin-ext" -> "拉丁文扩展"
            "chinese-simplified" -> "简体中文"
            "chinese-traditional" -> "繁体中文"
            "japanese" -> "日文"
            "korean" -> "韩文"
            "cyrillic" -> "西里尔文"
            "greek" -> "希腊文"
            "arabic" -> "阿拉伯文"
            "hebrew" -> "希伯来文"
            "devanagari" -> "天城文"
            "thai" -> "泰文"
            "vietnamese" -> "越南文"
            "bengali" -> "孟加拉文"
            "tamil" -> "泰米尔文"
            else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
        }
    }
    return when (subset) {
        "latin" -> "Latin"
        "latin-ext" -> "Latin Extended"
        "chinese-simplified" -> "Simplified Chinese"
        "chinese-traditional" -> "Traditional Chinese"
        "japanese" -> "Japanese"
        "korean" -> "Korean"
        "cyrillic" -> "Cyrillic"
        "greek" -> "Greek"
        "arabic" -> "Arabic"
        "hebrew" -> "Hebrew"
        "devanagari" -> "Devanagari"
        "thai" -> "Thai"
        "vietnamese" -> "Vietnamese"
        "bengali" -> "Bengali"
        "tamil" -> "Tamil"
        else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }
}
