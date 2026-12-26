package dev.iamqwert.fonts.ui.fonts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontPreviewPreset
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontViewMode
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.TopSearchHeader
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import kotlin.math.abs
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
    val isChinese = rememberIsChinese()
    val defaultPreview = stringResource(R.string.default_font_preview)
    val paragraphPreview = stringResource(R.string.preview_paragraph_sample)
    val sampleText = resolveFontPreviewText(
        preset = state.filter.previewPreset,
        customText = state.filter.previewText,
        sentenceSample = defaultPreview,
        paragraphSample = paragraphPreview,
    )
    val useMenuSubset = state.filter.previewPreset == FontPreviewPreset.SENTENCE && state.filter.previewText.isBlank()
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

            // Borderless tonal Filters + Compare + Noto pills + compact view mode cycle button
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
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ControlActionPill(
                            icon = Icons.Rounded.FilterList,
                            label = stringResource(R.string.filter),
                            badgeCount = activeFilterCount,
                            active = activeFilterCount > 0,
                            onClick = { viewModel.setFiltersSheetVisible(true) },
                        )
                        ControlActionPill(
                            icon = Icons.AutoMirrored.Rounded.CompareArrows,
                            label = stringResource(R.string.compare_fonts),
                            badgeCount = state.compare.familyNames.size,
                            active = state.compare.familyNames.isNotEmpty(),
                            onClick = onOpenCompare,
                        )
                        ControlActionPill(
                            icon = Icons.Rounded.Translate,
                            label = "Noto",
                            onClick = onOpenNoto,
                        )
                    }
                    Spacer(Modifier.size(6.dp))

                    val (viewIcon, viewDesc, nextMode) = when (state.filter.viewMode) {
                        FontViewMode.PREVIEW -> Triple(Icons.Rounded.Image, R.string.view_preview, FontViewMode.GRID)
                        FontViewMode.GRID -> Triple(Icons.Rounded.GridView, R.string.view_grid, FontViewMode.LIST)
                        FontViewMode.LIST -> Triple(Icons.Rounded.ViewAgenda, R.string.view_list, FontViewMode.PREVIEW)
                    }
                    FilledTonalIconButton(
                        onClick = { viewModel.setViewMode(nextMode) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = viewIcon,
                            contentDescription = stringResource(viewDesc),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Active filter chips bar for quick one-tap removal
            if (activeFilterCount > 0) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "active_filters") {
                    ActiveFilterChipsBar(
                        state = state,
                        isChinese = isChinese,
                        onRemoveCategory = viewModel::toggleCategory,
                        onRemoveStroke = viewModel::toggleStroke,
                        onRemoveTag = viewModel::toggleTag,
                        onRemoveAxis = viewModel::toggleAxis,
                        onClearSubset = { viewModel.setSubset(null) },
                        onClearVariable = { viewModel.setVariableOnly(false) },
                        onClearColor = { viewModel.setColorOnly(false) },
                        onClearItalic = { viewModel.setHasItalicOnly(false) },
                        onClearNoto = { viewModel.setNotoOnly(false) },
                        onClearMinStyles = { viewModel.setMinStyles(1) },
                        onClearMinThickness = { viewModel.setMinThickness(0) },
                        onClearMinSlant = { viewModel.setMinSlant(0) },
                        onClearMinWidth = { viewModel.setMinWidth(0) },
                        onClearAll = viewModel::clearFilters,
                    )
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

            // Compact collapsible preview bar (single-row text input + expandable presets & size slider)
            item(span = { GridItemSpan(maxLineSpan) }, key = "preview_bar") {
                var isPreviewExpanded by rememberSaveable { mutableStateOf(false) }
                var isPreviewFocused by remember { mutableStateOf(false) }
                ClearFocusOnImeDismissEffect(isFocused = isPreviewFocused)
                val isPreviewModified = state.filter.previewPreset != FontPreviewPreset.SENTENCE ||
                    state.filter.previewText.isNotBlank() ||
                    abs(state.filter.previewSizeSp - 28f) > 0.5f
                val toggleContainerColor by animateColorAsState(
                    targetValue = if (isPreviewExpanded || isPreviewModified) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "previewToggleBg",
                )
                val toggleContentColor by animateColorAsState(
                    targetValue = if (isPreviewExpanded || isPreviewModified) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "previewToggleFg",
                )
                val chevronRotation by animateFloatAsState(
                    targetValue = if (isPreviewExpanded) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "previewChevronRotation",
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (isPreviewFocused) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    },
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 6.dp),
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
                            if (previewTextState.text.isNotEmpty()) {
                                IconButton(
                                    onClick = { previewTextState.clearText() },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.close),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Surface(
                                onClick = { isPreviewExpanded = !isPreviewExpanded },
                                shape = CircleShape,
                                color = toggleContainerColor,
                                contentColor = toggleContentColor,
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${state.filter.previewSizeSp.roundToInt()}sp",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = stringResource(R.string.preview_text),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .rotate(chevronRotation),
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(
                            visible = isPreviewExpanded,
                            enter = expandVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                expandFrom = Alignment.Top,
                            ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                            exit = shrinkVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                shrinkTowards = Alignment.Top,
                            ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    FontPreviewPreset.entries.forEach { preset ->
                                        FilterChip(
                                            selected = state.filter.previewPreset == preset,
                                            onClick = { viewModel.setPreviewPreset(preset) },
                                            label = { Text(previewPresetLabel(preset), style = MaterialTheme.typography.labelMedium) },
                                            shape = CircleShape,
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TextFields,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    ExpressiveSlider(
                                        value = state.filter.previewSizeSp,
                                        onValueChange = viewModel::setPreviewSize,
                                        valueRange = 16f..54f,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isPreviewModified) {
                                        TextButton(
                                            onClick = viewModel::resetPreviewSettings,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        ) {
                                            Text(stringResource(R.string.reset))
                                        }
                                    }
                                }
                            }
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
                            maxLines = if (state.filter.previewPreset == FontPreviewPreset.PARAGRAPH) 5 else 3,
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
            onToggleTag = viewModel::toggleTag,
            onSelectSubset = viewModel::setSubset,
            onToggleVariable = viewModel::setVariableOnly,
            onToggleColor = viewModel::setColorOnly,
            onToggleItalic = viewModel::setHasItalicOnly,
            onToggleNoto = viewModel::setNotoOnly,
            onMinStylesChange = viewModel::setMinStyles,
            onMinThicknessChange = viewModel::setMinThickness,
            onMinSlantChange = viewModel::setMinSlant,
            onMinWidthChange = viewModel::setMinWidth,
            onSelectSort = viewModel::setSortOrder,
            onClearAll = viewModel::clearFilters,
            onDismiss = { viewModel.setFiltersSheetVisible(false) },
        )
    }
}

@Composable
private fun ControlActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    badgeCount: Int = 0,
    active: Boolean = false,
) {
    val containerColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "controlPillBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "controlPillFg",
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
            if (badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FontPreviewCard(
    family: FontFamilyItem,
    sampleText: String,
    previewSizeSp: Float,
    maxLines: Int,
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
                    IconButton(onClick = onToggleCompare, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                            contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                            tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onToggleBag, modifier = Modifier.size(40.dp)) {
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
                    } else if (family.variants.size == 1) {
                        "1 style"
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
                maxLines = maxLines,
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
                IconButton(onClick = onToggleCompare, modifier = Modifier.size(36.dp)) {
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
            IconButton(onClick = onToggleCompare, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                    contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                    tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onToggleBag, modifier = Modifier.size(40.dp)) {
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

internal fun resolveFontPreviewText(
    preset: FontPreviewPreset,
    customText: String,
    sentenceSample: String,
    paragraphSample: String,
): String = when (preset) {
    FontPreviewPreset.CUSTOM -> customText.ifBlank { sentenceSample }
    FontPreviewPreset.SENTENCE -> sentenceSample
    FontPreviewPreset.PARAGRAPH -> paragraphSample
    FontPreviewPreset.ALPHABET -> "ABCDEFGHIJKLMNOPQRSTUVWXYZ abcdefghijklmnopqrstuvwxyz"
    FontPreviewPreset.NUMERALS -> "0123456789 12,345.67 € £ ¥ $ % ± × ÷"
}

@Composable
private fun previewPresetLabel(preset: FontPreviewPreset): String = when (preset) {
    FontPreviewPreset.CUSTOM -> stringResource(R.string.preview_preset_custom)
    FontPreviewPreset.SENTENCE -> stringResource(R.string.preview_preset_sentence)
    FontPreviewPreset.PARAGRAPH -> stringResource(R.string.preview_preset_paragraph)
    FontPreviewPreset.ALPHABET -> stringResource(R.string.preview_preset_alphabet)
    FontPreviewPreset.NUMERALS -> stringResource(R.string.preview_preset_numerals)
}

@Composable
private fun ActiveFilterChipsBar(
    state: FontsUiState,
    isChinese: Boolean,
    onRemoveCategory: (String) -> Unit,
    onRemoveStroke: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onRemoveAxis: (String) -> Unit,
    onClearSubset: () -> Unit,
    onClearVariable: () -> Unit,
    onClearColor: () -> Unit,
    onClearItalic: () -> Unit,
    onClearNoto: () -> Unit,
    onClearMinStyles: () -> Unit,
    onClearMinThickness: () -> Unit,
    onClearMinSlant: () -> Unit,
    onClearMinWidth: () -> Unit,
    onClearAll: () -> Unit,
) {
    val filter = state.filter
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        filter.selectedCategories.forEach { category ->
            ActiveFilterChip(
                label = fontCategoryLabel(category, isChinese),
                onRemove = { onRemoveCategory(category) },
            )
        }
        filter.selectedStrokes.forEach { stroke ->
            ActiveFilterChip(
                label = fontStrokeLabel(stroke, isChinese),
                onRemove = { onRemoveStroke(stroke) },
            )
        }
        filter.selectedTags.forEach { tagPath ->
            ActiveFilterChip(
                label = fontSemanticTagLabel(tagPath, isChinese),
                onRemove = { onRemoveTag(tagPath) },
            )
        }
        filter.selectedAxes.forEach { axisTag ->
            ActiveFilterChip(
                label = fontAxisDisplayName(axisTag, state.axisRegistry[axisTag]?.displayName, isChinese),
                onRemove = { onRemoveAxis(axisTag) },
            )
        }
        filter.selectedSubset?.let { subset ->
            ActiveFilterChip(
                label = subsetDisplayName(subset, isChinese),
                onRemove = onClearSubset,
            )
        }
        if (filter.variableOnly) {
            ActiveFilterChip(
                label = stringResource(R.string.variable_only),
                onRemove = onClearVariable,
            )
        }
        if (filter.colorOnly) {
            ActiveFilterChip(
                label = stringResource(R.string.color_only),
                onRemove = onClearColor,
            )
        }
        if (filter.hasItalicOnly) {
            ActiveFilterChip(
                label = stringResource(R.string.italic_only),
                onRemove = onClearItalic,
            )
        }
        if (filter.notoOnly) {
            ActiveFilterChip(
                label = "Noto",
                onRemove = onClearNoto,
            )
        }
        if (filter.minStyles > 1) {
            ActiveFilterChip(
                label = stringResource(R.string.min_styles_value, filter.minStyles),
                onRemove = onClearMinStyles,
            )
        }
        if (filter.minThickness > 0) {
            ActiveFilterChip(
                label = "${stringResource(R.string.filter_thickness)} ≥ ${filter.minThickness}",
                onRemove = onClearMinThickness,
            )
        }
        if (filter.minSlant > 0) {
            ActiveFilterChip(
                label = "${stringResource(R.string.filter_slant)} ≥ ${filter.minSlant}",
                onRemove = onClearMinSlant,
            )
        }
        if (filter.minWidth > 0) {
            ActiveFilterChip(
                label = "${stringResource(R.string.filter_width)} ≥ ${filter.minWidth}",
                onRemove = onClearMinWidth,
            )
        }
        if (filter.activeFilterCount >= 2) {
            TextButton(
                onClick = onClearAll,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(stringResource(R.string.clear_filters))
            }
        }
    }
}

@Composable
private fun ActiveFilterChip(
    label: String,
    onRemove: () -> Unit,
) {
    InputChip(
        selected = true,
        onClick = onRemove,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close),
                modifier = Modifier.size(16.dp),
            )
        },
        shape = CircleShape,
    )
}
