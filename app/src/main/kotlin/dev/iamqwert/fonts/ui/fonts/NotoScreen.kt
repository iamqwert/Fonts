package dev.iamqwert.fonts.ui.fonts

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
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
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.NotoCatalog
import dev.iamqwert.fonts.data.local.NotoScriptInfo
import dev.iamqwert.fonts.data.local.NotoStyleFilter
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NotoScreen(
    viewModel: FontsViewModel,
    onBack: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isChinese = remember { Locale.getDefault().language.equals("zh", ignoreCase = true) }
    val queryState = rememberTextFieldState()
    val query = queryState.text.toString()
    var selectedScriptId by rememberSaveable { mutableStateOf<String?>(null) }
    var styleFilter by rememberSaveable { mutableStateOf(NotoStyleFilter.ALL) }

    val notoFamilies = state.notoFamilies
    val scripts = remember(isChinese) { NotoCatalog.scripts(isChinese) }
    val stats = remember(notoFamilies) { NotoCatalog.stats(notoFamilies) }
    val selectedScript = remember(scripts, selectedScriptId) {
        scripts.firstOrNull { it.id == selectedScriptId }
    }
    val scriptCounts = remember(notoFamilies, scripts) {
        scripts.associate { script ->
            script.id to notoFamilies.count { NotoCatalog.matchesScript(it, script) }
        }
    }
    val filteredFamilies = remember(notoFamilies, selectedScriptId, styleFilter, query, isChinese) {
        NotoCatalog.filterFamilies(
            notoFamilies = notoFamilies,
            scriptId = selectedScriptId,
            styleFilter = styleFilter,
            query = query,
            isChinese = isChinese,
        )
    }

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.noto_title))
                        Text(
                            text = stringResource(R.string.noto_count_subtitle, filteredFamilies.size, notoFamilies.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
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
                top = 10.dp,
                bottom = navBottom + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // M3 Expressive Hero Card
            item(key = "noto_hero") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = stringResource(R.string.noto_hero_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = stringResource(R.string.noto_hero_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            NotoStatPill(
                                value = stats.totalFamilies.toString(),
                                label = stringResource(R.string.noto_stat_families),
                                modifier = Modifier.weight(1f),
                            )
                            NotoStatPill(
                                value = stats.variableFamilies.toString(),
                                label = stringResource(R.string.noto_stat_variable),
                                modifier = Modifier.weight(1f),
                            )
                            NotoStatPill(
                                value = stats.coveredSubsets.toString(),
                                label = stringResource(R.string.noto_stat_scripts),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Search box
            item(key = "noto_search") {
                var isSearchFocused by remember { mutableStateOf(false) }
                ClearFocusOnImeDismissEffect(isFocused = isSearchFocused)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isSearchFocused) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.noto_search_hint),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BasicTextField(
                                state = queryState,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isSearchFocused = it.isFocused },
                            )
                        }
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { queryState.clearText() }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Style Connected Toggle Group (All / Sans / Serif / Other)
            item(key = "noto_style_tabs") {
                val options = listOf(
                    NotoStyleFilter.ALL to stringResource(R.string.noto_style_all),
                    NotoStyleFilter.SANS to "Sans",
                    NotoStyleFilter.SERIF to "Serif",
                    NotoStyleFilter.OTHER to stringResource(R.string.noto_style_other),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    options.forEachIndexed { index, (option, label) ->
                        ToggleButton(
                            checked = styleFilter == option,
                            onCheckedChange = { styleFilter = option },
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Script selector strip
            item(key = "noto_scripts") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "script_all") {
                        FilterChip(
                            selected = selectedScriptId == null,
                            onClick = { selectedScriptId = null },
                            label = { Text(stringResource(R.string.noto_all_scripts)) },
                            shape = CircleShape,
                        )
                    }
                    items(scripts, key = { it.id }) { script ->
                        val count = scriptCounts[script.id] ?: 0
                        FilterChip(
                            selected = selectedScriptId == script.id,
                            onClick = {
                                selectedScriptId = if (selectedScriptId == script.id) null else script.id
                            },
                            label = {
                                Text(
                                    text = if (count > 0) "${script.title} · $count" else script.title,
                                    maxLines = 1,
                                )
                            },
                            shape = CircleShape,
                        )
                    }
                }
            }

            // Filtered Noto family cards
            if (filteredFamilies.isEmpty()) {
                item(key = "noto_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(stringResource(R.string.no_results), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(R.string.no_results_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(
                            onClick = {
                                queryState.clearText()
                                selectedScriptId = null
                                styleFilter = NotoStyleFilter.ALL
                            },
                        ) {
                            Text(stringResource(R.string.clear_filters))
                        }
                    }
                }
            } else {
                items(filteredFamilies, key = { it.family }) { item ->
                    NotoFamilyCard(
                        item = item,
                        selectedScript = selectedScript,
                        typefaceCache = viewModel.typefaceCache,
                        onClick = { onOpenFontDetail(item.family) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotoStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NotoFamilyCard(
    item: FontFamilyItem,
    selectedScript: NotoScriptInfo?,
    typefaceCache: TypefaceCache,
    onClick: () -> Unit,
) {
    val sampleText = remember(item.family, selectedScript) {
        NotoCatalog.sampleForFamily(item, selectedScript)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.sharedFontTitle(item.family),
                    )
                    val metaLabel = if (item.isVariable) {
                        stringResource(R.string.axes_count, item.axes.size)
                    } else {
                        stringResource(R.string.static_font, item.variants.size)
                    }
                    Text(
                        text = "${item.category} · $metaLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (item.isVariable) {
                    Spacer(Modifier.size(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "VF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            FontPreviewText(
                family = item.family,
                text = sampleText,
                fontSize = 22.sp,
                typefaceCache = typefaceCache,
                useMenuSubset = false,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
