package dev.iamqwert.fonts.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.BrowsingHistoryEntry
import dev.iamqwert.fonts.data.model.FavoriteFontEntry
import dev.iamqwert.fonts.data.model.FavoriteIconEntry
import dev.iamqwert.fonts.data.model.HistoryItemType
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.SymbolGlyph
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import java.text.SimpleDateFormat
import java.util.Date
import dev.iamqwert.fonts.ui.components.rememberCurrentLocale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onBack: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    onOpenIcon: (name: String, style: SymbolStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Favorites, 1 = History
    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val currentLocale = rememberCurrentLocale()
    val timeFormatter = remember(currentLocale) { SimpleDateFormat("MM-dd HH:mm", currentLocale) }

    val canClear = if (activeTab == 0) state.totalFavorites > 0 else state.history.isNotEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.library_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (canClear) {
                        IconButton(
                            onClick = {
                                if (activeTab == 0) viewModel.clearFavorites() else viewModel.clearHistory()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(
                                    if (activeTab == 0) R.string.clear_favorites else R.string.clear_history,
                                ),
                            )
                        }
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = navBottom + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // M3E Connected Toggle Group: Favorites / Recent History
            item(key = "library_tabs") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    ToggleButton(
                        checked = activeTab == 0,
                        onCheckedChange = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { role = Role.RadioButton },
                        shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "${stringResource(R.string.tab_favorites)} (${state.totalFavorites})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    ToggleButton(
                        checked = activeTab == 1,
                        onCheckedChange = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { role = Role.RadioButton },
                        shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "${stringResource(R.string.tab_history)} (${state.history.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (activeTab == 0) {
                if (state.totalFavorites == 0) {
                    item(key = "fav_empty") {
                        LibraryEmptyState(
                            icon = Icons.Rounded.Favorite,
                            title = stringResource(R.string.favorites_empty_title),
                            subtitle = stringResource(R.string.favorites_empty_subtitle),
                        )
                    }
                } else {
                    if (state.favoriteFonts.isNotEmpty()) {
                        item(key = "fav_fonts_header") {
                            Text(
                                text = stringResource(R.string.favorites_fonts_section, state.favoriteFonts.size),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                            )
                        }
                        items(state.favoriteFonts, key = { "fav_font:${it.family}" }) { entry ->
                            FavoriteFontRow(
                                entry = entry,
                                typefaceCache = viewModel.typefaceCache,
                                onClick = { onOpenFontDetail(entry.family) },
                                onRemove = { viewModel.removeFavoriteFont(entry.family) },
                            )
                        }
                    }

                    if (state.favoriteIcons.isNotEmpty()) {
                        item(key = "fav_icons_header") {
                            Text(
                                text = stringResource(R.string.favorites_icons_section, state.favoriteIcons.size),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                            )
                        }
                        items(state.favoriteIcons, key = { "fav_icon:${it.key}" }) { entry ->
                            FavoriteIconRow(
                                entry = entry,
                                typefaceCache = viewModel.typefaceCache,
                                onClick = { onOpenIcon(entry.name, entry.style) },
                                onRemove = { viewModel.removeFavoriteIcon(entry.name, entry.style) },
                            )
                        }
                    }
                }
            } else {
                if (state.history.isEmpty()) {
                    item(key = "hist_empty") {
                        LibraryEmptyState(
                            icon = Icons.Rounded.History,
                            title = stringResource(R.string.history_empty_title),
                            subtitle = stringResource(R.string.history_empty_subtitle),
                        )
                    }
                } else {
                    items(state.history, key = { "hist:${it.uniqueId}" }) { entry ->
                        HistoryRow(
                            entry = entry,
                            formattedTime = timeFormatter.format(Date(entry.viewedAtMillis)),
                            typefaceCache = viewModel.typefaceCache,
                            onClick = {
                                when (entry.type) {
                                    HistoryItemType.FONT -> onOpenFontDetail(entry.key)
                                    HistoryItemType.ICON -> onOpenIcon(entry.key, entry.iconStyle)
                                }
                            },
                            onRemove = { viewModel.removeHistoryEntry(entry.uniqueId) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(54.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FavoriteFontRow(
    entry: FavoriteFontEntry,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onRemove: () -> Unit,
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
                family = entry.family,
                text = "Aa",
                typefaceCache = typefaceCache,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                useMenuSubset = true,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.family,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedFontTitle(entry.family),
                )
                Text(
                    text = if (entry.isVariable) "${entry.category} · VF" else entry.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.remove_favorite),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun FavoriteIconRow(
    entry: FavoriteIconEntry,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SymbolGlyph(
                        glyph = entry.glyph,
                        style = entry.style,
                        axes = SymbolAxes(),
                        typefaceCache = typefaceCache,
                        tint = MaterialTheme.colorScheme.onSurface,
                        size = 26.dp,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.name} · ${entry.style.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.remove_favorite),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(
    entry: BrowsingHistoryEntry,
    formattedTime: String,
    typefaceCache: dev.iamqwert.fonts.data.cache.TypefaceCache,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when (entry.type) {
                        HistoryItemType.FONT -> FontPreviewText(
                            family = entry.key,
                            text = "Aa",
                            typefaceCache = typefaceCache,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            useMenuSubset = true,
                        )
                        HistoryItemType.ICON -> SymbolGlyph(
                            glyph = entry.glyph,
                            style = entry.iconStyle,
                            axes = SymbolAxes(),
                            typefaceCache = typefaceCache,
                            tint = MaterialTheme.colorScheme.onSurface,
                            size = 24.dp,
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedFontTitle(
                        family = entry.key,
                        enabled = entry.type == HistoryItemType.FONT,
                    ),
                )
                val typeLabel = stringResource(
                    if (entry.type == HistoryItemType.FONT) R.string.history_type_font else R.string.history_type_icon,
                )
                val meta = listOfNotNull(
                    typeLabel,
                    entry.subtitle.takeIf { it.isNotBlank() },
                    formattedTime,
                ).joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
