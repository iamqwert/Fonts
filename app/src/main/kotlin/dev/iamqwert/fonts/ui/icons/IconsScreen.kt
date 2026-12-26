package dev.iamqwert.fonts.ui.icons

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.SymbolFontStatus
import dev.iamqwert.fonts.data.local.IconCategoryLocalizer
import java.util.Locale
import dev.iamqwert.fonts.data.model.IconSet
import dev.iamqwert.fonts.data.model.IconSortOrder
import dev.iamqwert.fonts.data.model.IconViewMode
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.SymbolGlyph
import dev.iamqwert.fonts.ui.components.TopSearchHeader
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconsScreen(
    viewModel: IconsViewModel,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    onOpenBag: () -> Unit,
    onOpenLibrary: () -> Unit,
    onShowMessage: (String) -> Unit,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
    onOpenAbout: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val isChinese = remember { Locale.getDefault().language.equals("zh", ignoreCase = true) }
    val navBarBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomClearance = if (isWideScreen) navBarBottom + 24.dp else navBarBottom + 96.dp
    var isBatchSelectMode by remember { mutableStateOf(false) }

    BackHandler(enabled = isBatchSelectMode) {
        isBatchSelectMode = false
    }

    val minCellSize = when (state.filter.viewMode) {
        IconViewMode.COMPACT_GRID -> 64.dp
        IconViewMode.GRID -> 92.dp
        IconViewMode.LIST -> 280.dp
    }

    val selected = state.selectedIcon

    Row(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
        // Pinned top search bar
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TopSearchHeader(
                query = state.filter.query,
                onQueryChange = viewModel::setQuery,
                placeholder = stringResource(R.string.search_icons),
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
                columns = if (state.filter.viewMode == IconViewMode.LIST) {
                    GridCells.Fixed(if (isWideScreen) 2 else 1)
                } else {
                    GridCells.Adaptive(minSize = minCellSize)
                },
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = bottomClearance,
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {

            // Icon font download banner if needed
            if (state.symbolStatus is SymbolFontStatus.Downloading || state.symbolStatus is SymbolFontStatus.Error) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "symbol_status") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.symbolStatus is SymbolFontStatus.Error) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (state.symbolStatus is SymbolFontStatus.Error) {
                                        stringResource(R.string.error_load_metadata)
                                    } else if (state.filter.style.isVariable) {
                                        stringResource(R.string.downloading_symbol_font)
                                    } else {
                                        stringResource(R.string.downloading_icon_font)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                if (state.symbolStatus is SymbolFontStatus.Error) {
                                    TextButton(onClick = { viewModel.ensureSymbolFont() }) {
                                        Text(stringResource(R.string.symbol_font_retry))
                                    }
                                }
                            }
                            if (state.symbolStatus is SymbolFontStatus.Downloading) {
                                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }

            // Borderless soft-square category strip
            item(span = { GridItemSpan(maxLineSpan) }, key = "categories") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    item(key = "all") {
                        CategoryTile(
                            label = stringResource(R.string.all_categories),
                            selected = state.filter.selectedCategory == null,
                            onClick = { viewModel.setCategory(null) },
                        )
                    }
                    items(state.categories, key = { it }) { cat ->
                        CategoryTile(
                            label = IconCategoryLocalizer.localize(cat, isChinese),
                            selected = state.filter.selectedCategory == cat,
                            onClick = { viewModel.setCategory(cat) },
                        )
                    }
                }
            }

            // Unified compact utility & count bar + expandable variable axes panel
            item(span = { GridItemSpan(maxLineSpan) }, key = "utility_bar") {
                var showIconSetMenu by remember { mutableStateOf(false) }
                var showSortMenu by remember { mutableStateOf(false) }
                val axesActive = state.showAxesPanel || !state.filter.axes.isDefault
                val isNameSort = state.filter.sortOrder == IconSortOrder.NAME

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Left: Grouped Icon Set + Style selector + live count
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val setShortName = if (state.filter.iconSet == IconSet.MATERIAL_SYMBOLS) {
                                "Symbols"
                            } else {
                                "Icons"
                            }
                            val availableStyles = SymbolStyle.stylesFor(state.filter.iconSet)
                            val chevronRotation by animateFloatAsState(
                                targetValue = if (showIconSetMenu) 180f else 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "icon_menu_chevron",
                            )
                            Box {
                                Surface(
                                    onClick = { showIconSetMenu = !showIconSetMenu },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (showIconSetMenu) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = "$setShortName · ${state.filter.style.displayName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (showIconSetMenu) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = if (showIconSetMenu) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier
                                                .size(18.dp)
                                                .rotate(chevronRotation),
                                        )
                                    }
                                }
                                if (showIconSetMenu) {
                                    val menuOffsetPx = with(LocalDensity.current) { 42.dp.roundToPx() }
                                    Popup(
                                        alignment = Alignment.TopStart,
                                        offset = IntOffset(0, menuOffsetPx),
                                        onDismissRequest = { showIconSetMenu = false },
                                        properties = PopupProperties(focusable = true),
                                    ) {
                                        Column(
                                            modifier = Modifier.width(216.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            ExpressiveMenuCard(
                                                shape = RoundedCornerShape(
                                                    topStart = 20.dp,
                                                    topEnd = 20.dp,
                                                    bottomStart = 8.dp,
                                                    bottomEnd = 8.dp,
                                                ),
                                            ) {
                                                ExpressiveMenuSectionHeader(stringResource(R.string.icon_menu_set))
                                                IconSet.entries.forEach { set ->
                                                    val active = state.filter.iconSet == set
                                                    ExpressiveMenuItem(
                                                        label = stringResource(
                                                            if (set == IconSet.MATERIAL_SYMBOLS) {
                                                                R.string.icon_set_symbols
                                                            } else {
                                                                R.string.icon_set_icons
                                                            },
                                                        ),
                                                        selected = active,
                                                        onClick = {
                                                            if (!active) {
                                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                viewModel.setIconSet(set)
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                            ExpressiveMenuCard(
                                                shape = RoundedCornerShape(
                                                    topStart = 8.dp,
                                                    topEnd = 8.dp,
                                                    bottomStart = 20.dp,
                                                    bottomEnd = 20.dp,
                                                ),
                                            ) {
                                                ExpressiveMenuSectionHeader(stringResource(R.string.icon_menu_style))
                                                availableStyles.forEach { style ->
                                                    val active = state.filter.style == style
                                                    ExpressiveMenuItem(
                                                        label = style.displayName,
                                                        selected = active,
                                                        onClick = {
                                                            if (!active) {
                                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                viewModel.setStyle(style)
                                                            }
                                                            showIconSetMenu = false
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = state.icons.size.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (state.isUsingBaseline) {
                                UtilityIconTile(
                                    icon = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.refresh),
                                    active = false,
                                    onClick = { viewModel.refresh() },
                                )
                            }
                        }

                        // Right: Sort, Variable Axes, and Grid Density toggles
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box {
                                UtilityIconTile(
                                    icon = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = stringResource(R.string.sort),
                                    active = isNameSort || showSortMenu,
                                    onClick = { showSortMenu = !showSortMenu },
                                )
                                if (showSortMenu) {
                                    val sortMenuOffsetPx = with(LocalDensity.current) { 42.dp.roundToPx() }
                                    Popup(
                                        alignment = Alignment.TopEnd,
                                        offset = IntOffset(0, sortMenuOffsetPx),
                                        onDismissRequest = { showSortMenu = false },
                                        properties = PopupProperties(focusable = true),
                                    ) {
                                        ExpressiveMenuCard(
                                            shape = RoundedCornerShape(20.dp),
                                            modifier = Modifier.width(168.dp),
                                        ) {
                                            IconSortOrder.entries.forEach { order ->
                                                val active = state.filter.sortOrder == order
                                                ExpressiveMenuItem(
                                                    label = stringResource(
                                                        if (order == IconSortOrder.POPULAR) {
                                                            R.string.icon_sort_popular
                                                        } else {
                                                            R.string.icon_sort_name
                                                        },
                                                    ),
                                                    selected = active,
                                                    onClick = {
                                                        if (!active) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            viewModel.setSortOrder(order)
                                                        }
                                                        showSortMenu = false
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.filter.style.isVariable) {
                                UtilityIconTile(
                                    icon = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.variable_axes),
                                    active = axesActive,
                                    onClick = { viewModel.toggleAxesPanel() },
                                )
                            }

                            val (densityIcon, nextViewMode, densityLabel) = when (state.filter.viewMode) {
                                IconViewMode.LIST -> Triple(
                                    Icons.Rounded.ViewAgenda,
                                    IconViewMode.GRID,
                                    stringResource(R.string.view_list),
                                )
                                IconViewMode.GRID -> Triple(
                                    Icons.Rounded.GridView,
                                    IconViewMode.COMPACT_GRID,
                                    stringResource(R.string.view_grid),
                                )
                                IconViewMode.COMPACT_GRID -> Triple(
                                    Icons.Rounded.Apps,
                                    IconViewMode.LIST,
                                    stringResource(R.string.view_grid),
                                )
                            }
                            UtilityIconTile(
                                icon = densityIcon,
                                contentDescription = densityLabel,
                                active = false,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.setViewMode(nextViewMode)
                                },
                            )

                            UtilityIconTile(
                                icon = Icons.Rounded.Checklist,
                                contentDescription = stringResource(R.string.batch_select),
                                active = isBatchSelectMode,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isBatchSelectMode = !isBatchSelectMode
                                },
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = isBatchSelectMode,
                        enter = expandVertically(
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            expandFrom = Alignment.Top,
                        ) + fadeIn(animationSpec = tween(durationMillis = 160)),
                        exit = shrinkVertically(
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            shrinkTowards = Alignment.Top,
                        ) + fadeOut(animationSpec = tween(durationMillis = 140)),
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Checklist,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.batch_select_hint),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { isBatchSelectMode = false }) {
                                    Text(stringResource(R.string.done))
                                }
                            }
                        }
                    }

                    // Expandable live variable axes panel (Material Symbols only; spacing inside container for single-step collapse)
                    AnimatedVisibility(
                        visible = state.showAxesPanel && state.filter.style.isVariable,
                        enter = expandVertically(
                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                            expandFrom = Alignment.Top,
                        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
                        exit = shrinkVertically(
                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                            shrinkTowards = Alignment.Top,
                        ) + fadeOut(animationSpec = tween(durationMillis = 160)),
                    ) {
                        SymbolAxesPanel(
                            axes = state.filter.axes,
                            onChange = viewModel::updateAxes,
                            onReset = viewModel::resetAxes,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                }
            }

            // Empty state
            if (state.icons.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.no_results),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.no_results_hint),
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
                items(state.icons, key = { it.name }) { icon ->
                    val inBag = state.bag.containsIcon(icon.name, state.filter.style)
                    val handleClick = {
                        if (isBatchSelectMode) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleIconInBag(icon)
                        } else {
                            viewModel.selectIcon(icon)
                        }
                    }
                    val handleLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleIconInBag(icon)
                        isBatchSelectMode = true
                    }
                    when (state.filter.viewMode) {
                        IconViewMode.COMPACT_GRID -> CompactIconTile(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = handleClick,
                            onLongClick = handleLongClick,
                        )
                        IconViewMode.GRID -> GridIconCard(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = handleClick,
                            onLongClick = handleLongClick,
                        )
                        IconViewMode.LIST -> ListIconRow(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = handleClick,
                            onLongClick = handleLongClick,
                            onToggleBag = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleIconInBag(icon)
                            },
                        )
                    }
                }
                }
            }
        }
    }

        if (isWideScreen && selected != null) {
            VerticalDivider()
            Surface(
                modifier = Modifier
                    .width(380.dp)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                IconDetailContent(
                    icon = selected,
                    style = state.filter.style,
                    axes = state.selectedIconAxes,
                    svg = state.selectedIconSvg,
                    isLoadingSvg = state.isLoadingSvg,
                    inBag = state.bag.containsIcon(selected.name, state.filter.style),
                    isFavorite = state.library.isIconFavorite(selected.name, state.filter.style),
                    typefaceCache = viewModel.typefaceCache,
                    onAxesChange = viewModel::updateSelectedIconAxes,
                    onAxesFinished = { viewModel.refreshSelectedSvg() },
                    onResetAxes = {
                        viewModel.resetSelectedIconAxes()
                        viewModel.refreshSelectedSvg()
                    },
                    onToggleBag = { viewModel.toggleIconInBag(selected) },
                    onToggleFavorite = { viewModel.toggleFavoriteIcon(selected) },
                    onExportSvg = { ctx -> viewModel.exportSvg(ctx, selected) },
                    onExportPng = { ctx, sizePx, tintColor -> viewModel.exportPng(ctx, selected, sizePx, tintColor) },
                    onExportXml = { ctx -> viewModel.exportVectorXml(ctx, selected) },
                    onSharePng = { ctx, sizePx, tintColor -> viewModel.sharePng(ctx, selected, sizePx, tintColor) },
                    onShareSvg = { ctx -> viewModel.shareSvg(ctx, selected) },
                    onShowMessage = onShowMessage,
                    showCloseButton = true,
                    onClose = { viewModel.selectIcon(null) },
                )
            }
        }
    }

    // Detail modal sheet on compact screens
    if (!isWideScreen && selected != null) {
        IconDetailSheet(
            icon = selected,
            style = state.filter.style,
            axes = state.selectedIconAxes,
            svg = state.selectedIconSvg,
            isLoadingSvg = state.isLoadingSvg,
            inBag = state.bag.containsIcon(selected.name, state.filter.style),
            isFavorite = state.library.isIconFavorite(selected.name, state.filter.style),
            typefaceCache = viewModel.typefaceCache,
            onAxesChange = viewModel::updateSelectedIconAxes,
            onAxesFinished = { viewModel.refreshSelectedSvg() },
            onResetAxes = {
                viewModel.resetSelectedIconAxes()
                viewModel.refreshSelectedSvg()
            },
            onToggleBag = { viewModel.toggleIconInBag(selected) },
            onToggleFavorite = { viewModel.toggleFavoriteIcon(selected) },
            onExportSvg = { ctx -> viewModel.exportSvg(ctx, selected) },
            onExportPng = { ctx, sizePx, tintColor -> viewModel.exportPng(ctx, selected, sizePx, tintColor) },
            onExportXml = { ctx -> viewModel.exportVectorXml(ctx, selected) },
            onSharePng = { ctx, sizePx, tintColor -> viewModel.sharePng(ctx, selected, sizePx, tintColor) },
            onShareSvg = { ctx -> viewModel.shareSvg(ctx, selected) },
            onShowMessage = onShowMessage,
            onDismiss = { viewModel.selectIcon(null) },
        )
    }
}

@Composable
private fun CategoryTile(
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
            MaterialTheme.colorScheme.surfaceContainerLow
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

@Composable
private fun UtilityIconTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (active) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        modifier = Modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SymbolAxesPanel(
    axes: SymbolAxes,
    onChange: (SymbolAxes) -> Unit,
    onReset: () -> Unit,
    onChangeFinished: () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.variable_axes),
                    style = MaterialTheme.typography.titleSmall,
                )
                TextButton(onClick = onReset, enabled = !axes.isDefault) {
                    Text(stringResource(R.string.reset))
                }
            }

            // Fill toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.axis_fill),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Switch(
                    checked = axes.fill >= 0.5f,
                    onCheckedChange = { checked ->
                        onChange(axes.copy(fill = if (checked) 1f else 0f))
                        onChangeFinished()
                    },
                )
            }

            // Weight slider
            AxisSliderRow(
                label = stringResource(R.string.axis_wght),
                valueText = axes.weight.roundToInt().toString(),
                value = axes.weight,
                range = 100f..700f,
                steps = 5,
                onValueChange = { onChange(axes.copy(weight = it)) },
                onValueChangeFinished = onChangeFinished,
            )

            // Grade slider
            AxisSliderRow(
                label = stringResource(R.string.axis_grad),
                valueText = axes.grade.roundToInt().toString(),
                value = axes.grade,
                range = -50f..200f,
                onValueChange = { onChange(axes.copy(grade = it)) },
                onValueChangeFinished = onChangeFinished,
            )

            // Optical Size slider
            AxisSliderRow(
                label = stringResource(R.string.axis_opsz),
                valueText = "${axes.opticalSize.roundToInt()}dp",
                value = axes.opticalSize,
                range = 20f..48f,
                onValueChange = { onChange(axes.copy(opticalSize = it)) },
                onValueChangeFinished = onChangeFinished,
            )
        }
    }
}

@Composable
private fun AxisSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        ExpressiveSlider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            steps = steps,
        )
    }
}

@Composable
private fun CompactIconTile(
    icon: SymbolIconItem,
    style: SymbolStyle,
    axes: SymbolAxes,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = if (inBag) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            SymbolGlyph(
                glyph = icon.glyph,
                style = style,
                axes = axes,
                typefaceCache = typefaceCache,
                size = 30.dp,
                tint = if (inBag) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                fallbackLabel = icon.name,
            )
            if (inBag) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun GridIconCard(
    icon: SymbolIconItem,
    style: SymbolStyle,
    axes: SymbolAxes,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = if (inBag) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (inBag) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(16.dp),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SymbolGlyph(
                    glyph = icon.glyph,
                    style = style,
                    axes = axes,
                    typefaceCache = typefaceCache,
                    size = 32.dp,
                    tint = if (inBag) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    fallbackLabel = icon.name,
                )
                Text(
                    text = icon.displayTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ListIconRow(
    icon: SymbolIconItem,
    style: SymbolStyle,
    axes: SymbolAxes,
    inBag: Boolean,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleBag: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        shape = shape,
        color = if (inBag) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                SymbolGlyph(
                    glyph = icon.glyph,
                    style = style,
                    axes = axes,
                    typefaceCache = typefaceCache,
                    size = 28.dp,
                    tint = MaterialTheme.colorScheme.onSurface,
                    fallbackLabel = icon.name,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = icon.displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${icon.name} · U+${icon.codepointHex}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggleBag, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (inBag) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                    contentDescription = stringResource(if (inBag) R.string.remove_from_bag else R.string.add_to_bag),
                    tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ExpressiveMenuCard(
    shape: Shape,
    modifier: Modifier = Modifier.fillMaxWidth(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content,
        )
    }
}

@Composable
private fun ExpressiveMenuSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun ExpressiveMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
