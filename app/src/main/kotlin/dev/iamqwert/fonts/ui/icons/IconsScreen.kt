package dev.iamqwert.fonts.ui.icons

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.SymbolFontStatus
import dev.iamqwert.fonts.data.model.IconSet
import dev.iamqwert.fonts.data.model.IconSortOrder
import dev.iamqwert.fonts.data.model.IconViewMode
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.SymbolGlyph
import dev.iamqwert.fonts.ui.components.TopSearchHeader
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconsScreen(
    viewModel: IconsViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenBag: () -> Unit,
    onShowMessage: (String) -> Unit,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val haptics = LocalHapticFeedback.current
    val navBarBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val bottomClearance = if (isWideScreen) navBarBottom + 24.dp else navBarBottom + 96.dp

    val minCellSize = when (state.filter.viewMode) {
        IconViewMode.COMPACT_GRID -> 64.dp
        IconViewMode.GRID -> 92.dp
        IconViewMode.LIST -> 280.dp
    }

    val selected = state.selectedIcon
    val showSideDetailPane = isWideScreen && selected != null

    Row(modifier = modifier.fillMaxSize()) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = Modifier.weight(1f).fillMaxHeight(),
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
                top = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() },
                bottom = bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top search bar
            item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                TopSearchHeader(
                    query = state.filter.query,
                    onQueryChange = viewModel::setQuery,
                    placeholder = stringResource(R.string.search_icons),
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    bagCount = state.bag.totalCount,
                    onOpenBag = onOpenBag,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            // Style switcher + axes toggle + view mode
            item(span = { GridItemSpan(maxLineSpan) }, key = "controls") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                ) {
                    // Expressive Connected Style Switcher
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SymbolStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = state.filter.style == style,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.setStyle(style)
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = SymbolStyle.entries.size,
                                ),
                                icon = {
                                    SegmentedButtonDefaults.Icon(active = state.filter.style == style)
                                },
                            ) {
                                Text(style.displayName, maxLines = 1)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Icon Set (Material Symbols / Material Icons) + Sort (Most popular / Name)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        item(key = "set_symbols") {
                            FilterChip(
                                selected = state.filter.iconSet == IconSet.MATERIAL_SYMBOLS,
                                onClick = { viewModel.setIconSet(IconSet.MATERIAL_SYMBOLS) },
                                label = { Text(stringResource(R.string.icon_set_symbols)) },
                                shape = CircleShape,
                            )
                        }
                        item(key = "set_icons") {
                            FilterChip(
                                selected = state.filter.iconSet == IconSet.MATERIAL_ICONS,
                                onClick = { viewModel.setIconSet(IconSet.MATERIAL_ICONS) },
                                label = { Text(stringResource(R.string.icon_set_icons)) },
                                shape = CircleShape,
                            )
                        }
                        item(key = "sort_toggle") {
                            val isNameSort = state.filter.sortOrder == IconSortOrder.NAME
                            FilterChip(
                                selected = isNameSort,
                                onClick = {
                                    viewModel.setSortOrder(
                                        if (isNameSort) IconSortOrder.POPULAR else IconSortOrder.NAME,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Sort,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        stringResource(
                                            if (isNameSort) R.string.icon_sort_name else R.string.icon_sort_popular,
                                        ),
                                    )
                                },
                                shape = CircleShape,
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Axes toggle chip + count + view mode segmented buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        FilterChip(
                            selected = state.showAxesPanel || !state.filter.axes.isDefault,
                            onClick = { viewModel.toggleAxesPanel() },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            label = {
                                Text(stringResource(R.string.variable_axes))
                            },
                            shape = CircleShape,
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ViewModePill(
                                current = state.filter.viewMode,
                                onSelect = viewModel::setViewMode,
                            )
                        }
                    }

                    // Expandable live variable axes panel (spacing kept inside animated container for single-step collapse)
                    AnimatedVisibility(
                        visible = state.showAxesPanel,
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

            // Variable font download banner if needed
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
                                    } else {
                                        stringResource(R.string.downloading_symbol_font)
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

            // Category chips carousel
            item(span = { GridItemSpan(maxLineSpan) }, key = "categories") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    item(key = "all") {
                        FilterChip(
                            selected = state.filter.selectedCategory == null,
                            onClick = { viewModel.setCategory(null) },
                            label = { Text(stringResource(R.string.all_categories)) },
                            shape = CircleShape,
                        )
                    }
                    items(state.categories, key = { it }) { cat ->
                        FilterChip(
                            selected = state.filter.selectedCategory == cat,
                            onClick = { viewModel.setCategory(cat) },
                            label = { Text(cat) },
                            shape = CircleShape,
                        )
                    }
                }
            }

            // Count + status row
            item(span = { GridItemSpan(maxLineSpan) }, key = "count") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.icons_count, state.icons.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.isUsingBaseline) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.refresh() }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = stringResource(R.string.refresh),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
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
                    when (state.filter.viewMode) {
                        IconViewMode.COMPACT_GRID -> CompactIconTile(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { viewModel.selectIcon(icon) },
                        )
                        IconViewMode.GRID -> GridIconCard(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { viewModel.selectIcon(icon) },
                        )
                        IconViewMode.LIST -> ListIconRow(
                            icon = icon,
                            style = state.filter.style,
                            axes = state.filter.axes,
                            inBag = inBag,
                            typefaceCache = viewModel.typefaceCache,
                            onClick = { viewModel.selectIcon(icon) },
                        )
                    }
                }
            }
        }
    }

        if (showSideDetailPane && selected != null) {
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
                    axes = state.filter.axes,
                    svg = state.selectedIconSvg,
                    isLoadingSvg = state.isLoadingSvg,
                    inBag = state.bag.containsIcon(selected.name, state.filter.style),
                    typefaceCache = viewModel.typefaceCache,
                    onAxesChange = { newAxes -> viewModel.updateAxes(newAxes) },
                    onAxesFinished = { viewModel.refreshSelectedSvg() },
                    onResetAxes = {
                        viewModel.resetAxes()
                        viewModel.refreshSelectedSvg()
                    },
                    onToggleBag = { viewModel.toggleIconInBag(selected) },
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
            axes = state.filter.axes,
            svg = state.selectedIconSvg,
            isLoadingSvg = state.isLoadingSvg,
            inBag = state.bag.containsIcon(selected.name, state.filter.style),
            typefaceCache = viewModel.typefaceCache,
            onAxesChange = { newAxes ->
                viewModel.updateAxes(newAxes)
            },
            onAxesFinished = { viewModel.refreshSelectedSvg() },
            onResetAxes = {
                viewModel.resetAxes()
                viewModel.refreshSelectedSvg()
            },
            onToggleBag = { viewModel.toggleIconInBag(selected) },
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ViewModePill(
    current: IconViewMode,
    onSelect: (IconViewMode) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        ToggleButton(
            checked = current == IconViewMode.LIST,
            onCheckedChange = { onSelect(IconViewMode.LIST) },
            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
        ) {
            Icon(Icons.Rounded.ViewAgenda, contentDescription = stringResource(R.string.view_list), modifier = Modifier.size(18.dp))
        }
        ToggleButton(
            checked = current == IconViewMode.GRID,
            onCheckedChange = { onSelect(IconViewMode.GRID) },
            shapes = ButtonGroupDefaults.connectedMiddleButtonShapes(),
        ) {
            Icon(Icons.Rounded.GridView, contentDescription = stringResource(R.string.view_grid), modifier = Modifier.size(18.dp))
        }
        ToggleButton(
            checked = current == IconViewMode.COMPACT_GRID,
            onCheckedChange = { onSelect(IconViewMode.COMPACT_GRID) },
            shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
        ) {
            Icon(Icons.Rounded.Apps, contentDescription = "Compact", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SymbolAxesPanel(
    axes: SymbolAxes,
    onChange: (SymbolAxes) -> Unit,
    onReset: () -> Unit,
    onChangeFinished: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.aspectRatio(1f),
        shape = RoundedCornerShape(18.dp),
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
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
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
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (inBag) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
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
            if (inBag) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
