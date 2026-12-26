package dev.iamqwert.fonts.ui.fonts

import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.CompareLayoutMode
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.FontPreviewText
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

private val QUICK_COMPARE_PRESETS = listOf(
    "Roboto · Inter · Open Sans" to listOf("Roboto", "Inter", "Open Sans"),
    "Playfair Display · Merriweather" to listOf("Playfair Display", "Merriweather"),
    "JetBrains Mono · Fira Code" to listOf("JetBrains Mono", "Fira Code"),
)

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun FontCompareScreen(
    viewModel: FontsViewModel,
    onBack: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val defaultPreview = stringResource(R.string.default_font_preview)
    val sampleText = state.filter.previewText.ifBlank { defaultPreview }
    val compareItems = state.compareItems
    var showPickerSheet by remember { mutableStateOf(false) }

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

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(stringResource(R.string.compare_title))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "${compareItems.size}/${FontsViewModel.MAX_COMPARE_FONTS}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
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
                actions = {
                    if (compareItems.size < FontsViewModel.MAX_COMPARE_FONTS) {
                        IconButton(onClick = { showPickerSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.compare_add_font),
                            )
                        }
                    }
                    if (compareItems.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearCompareFonts) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.clear_bag),
                            )
                        }
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = navBottom + 32.dp,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Shared controls card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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

                    // Font size slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${stringResource(R.string.font_size)} ${state.filter.previewSizeSp.roundToInt()}sp",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveSlider(
                            value = state.filter.previewSizeSp,
                            onValueChange = viewModel::setPreviewSize,
                            valueRange = 16f..64f,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Shared weight slider (100..900 step 100)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${stringResource(R.string.compare_weight)} ${state.compare.weight}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveSlider(
                            value = state.compare.weight.toFloat(),
                            onValueChange = { raw ->
                                val snapped = ((raw / 100f).roundToInt() * 100).coerceIn(100, 900)
                                viewModel.setCompareWeight(snapped)
                            },
                            valueRange = 100f..900f,
                            steps = 7,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Layout toggle (Side-by-side vs Stacked) + Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                            ToggleButton(
                                checked = state.compare.layoutMode == CompareLayoutMode.SIDE_BY_SIDE,
                                onCheckedChange = { viewModel.setCompareLayoutMode(CompareLayoutMode.SIDE_BY_SIDE) },
                                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                                modifier = Modifier.semantics { role = Role.RadioButton },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.ViewColumn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.compare_layout_side_by_side),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            ToggleButton(
                                checked = state.compare.layoutMode == CompareLayoutMode.STACKED,
                                onCheckedChange = { viewModel.setCompareLayoutMode(CompareLayoutMode.STACKED) },
                                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                modifier = Modifier.semantics { role = Role.RadioButton },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.compare_layout_stacked),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }

                        val canReset = state.compare.weight != 400 || state.filter.previewSizeSp.roundToInt() != 28
                        if (canReset) {
                            TextButton(
                                onClick = {
                                    viewModel.setCompareWeight(400)
                                    viewModel.setPreviewSize(28f)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(stringResource(R.string.reset), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (compareItems.isEmpty()) {
                CompareEmptyState(
                    onAddFont = { showPickerSheet = true },
                    onSelectPreset = { families -> viewModel.setCompareFamilies(families) },
                )
            } else {
                // Comparison specimens (Side-by-side or Stacked)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 600.dp
                    val useSideBySide = state.compare.layoutMode == CompareLayoutMode.SIDE_BY_SIDE

                    if (useSideBySide) {
                        val columnsPerRow = if (isWide) compareItems.size.coerceAtMost(4) else 2
                        val rows = compareItems.chunked(columnsPerRow)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    rowItems.forEach { family ->
                                        CompareFontCard(
                                            family = family,
                                            sampleText = sampleText,
                                            previewSizeSp = state.filter.previewSizeSp,
                                            requestedWeight = state.compare.weight,
                                            inBag = state.bag.containsFont(family.family),
                                            compactHeader = !isWide && columnsPerRow >= 2,
                                            typefaceCache = viewModel.typefaceCache,
                                            onRemove = { viewModel.removeCompareFont(family.family) },
                                            onOpenDetail = { onOpenFontDetail(family.family) },
                                            onToggleBag = {
                                                viewModel.toggleFontInBag(
                                                    family = family,
                                                    weight = state.compare.weight,
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    // If only 1 font is selected in 2-column mode, show an inviting "+ Add" slot next to it
                                    if (rowItems.size == 1 && compareItems.size == 1) {
                                        AddCompareSlotCard(
                                            onClick = { showPickerSheet = true },
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else if (rowItems.size < columnsPerRow) {
                                        repeat(columnsPerRow - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            compareItems.forEach { family ->
                                CompareFontCard(
                                    family = family,
                                    sampleText = sampleText,
                                    previewSizeSp = state.filter.previewSizeSp,
                                    requestedWeight = state.compare.weight,
                                    inBag = state.bag.containsFont(family.family),
                                    compactHeader = false,
                                    typefaceCache = viewModel.typefaceCache,
                                    onRemove = { viewModel.removeCompareFont(family.family) },
                                    onOpenDetail = { onOpenFontDetail(family.family) },
                                    onToggleBag = {
                                        viewModel.toggleFontInBag(
                                            family = family,
                                            weight = state.compare.weight,
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (compareItems.size == 1) {
                                AddCompareSlotCard(
                                    onClick = { showPickerSheet = true },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                // Specs comparison card when 2+ fonts are selected
                if (compareItems.size >= 2) {
                    CompareSpecsCard(items = compareItems)
                }
            }
        }
    }

    if (showPickerSheet) {
        CompareFontPickerSheet(
            selectedNames = state.compare.familyNames.toSet(),
            searchFamilies = viewModel::searchAllFamilies,
            typefaceCache = viewModel.typefaceCache,
            onToggleFont = { familyName ->
                val ok = viewModel.toggleCompareFont(familyName)
                if (!ok) {
                    onShowMessage(
                        context.getString(R.string.compare_max_reached, FontsViewModel.MAX_COMPARE_FONTS),
                    )
                }
            },
            onDismiss = { showPickerSheet = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompareEmptyState(
    onAddFont: () -> Unit,
    onSelectPreset: (List<String>) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = stringResource(R.string.compare_empty_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.compare_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onAddFont,
                shape = CircleShape,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.compare_add_font))
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.compare_quick_presets),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                QUICK_COMPARE_PRESETS.forEach { (label, families) ->
                    AssistChip(
                        onClick = { onSelectPreset(families) },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCompareSlotCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 180.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = stringResource(R.string.compare_add_second_prompt),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CompareFontCard(
    family: FontFamilyItem,
    sampleText: String,
    previewSizeSp: Float,
    requestedWeight: Int,
    inBag: Boolean,
    compactHeader: Boolean,
    typefaceCache: TypefaceCache,
    onRemove: () -> Unit,
    onOpenDetail: () -> Unit,
    onToggleBag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val weightAxis = remember(family) { family.weightAxis() }
    val effectiveWeight = remember(family, requestedWeight) {
        if (weightAxis != null) {
            requestedWeight.toFloat().coerceIn(weightAxis.min, weightAxis.max).roundToInt()
        } else {
            family.nearestWeight(requestedWeight)
        }
    }
    val isWeightSnapped = effectiveWeight != requestedWeight
    val hasNonAscii = sampleText.any { it.code >= 128 }

    var variableFile by remember(family.family) { mutableStateOf<File?>(null) }
    var activeTypeface by remember(family.family) { mutableStateOf<Typeface?>(null) }
    var isLoading by remember(family.family) { mutableStateOf(true) }

    // For variable fonts with a wght axis and ASCII text, download variable TTF once for instant weight scrubbing
    LaunchedEffect(family.family, weightAxis != null) {
        if (weightAxis != null) {
            variableFile = typefaceCache.getFullFontFile(family, weight = 400, preferVariable = true)
        }
    }

    LaunchedEffect(family.family, variableFile, effectiveWeight, hasNonAscii, if (hasNonAscii) sampleText else "") {
        isLoading = true
        val localVarFile = variableFile
        val loaded = if (weightAxis != null && !hasNonAscii && localVarFile != null) {
            typefaceCache.buildVariationTypeface(localVarFile, mapOf("wght" to effectiveWeight.toFloat()))
        } else {
            if (hasNonAscii) {
                delay(200)
            }
            typefaceCache.getPreviewTypeface(
                family = family.family,
                weight = family.nearestWeight(effectiveWeight),
                previewText = if (hasNonAscii) sampleText else null,
            )
        }
        if (loaded != null) {
            activeTypeface = loaded
        }
        isLoading = false
    }

    val composedFamily = remember(activeTypeface) {
        activeTypeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compactHeader) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Card header: family name + remove button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = family.label,
                    style = if (compactHeader) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.compare_remove),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Metadata pills: category + format + weight
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (family.isVariable) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                ) {
                    Text(
                        text = if (family.isVariable) "VF" else "${family.variants.size}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (family.isVariable) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = if (isWeightSnapped) {
                        stringResource(R.string.compare_closest_weight, effectiveWeight)
                    } else {
                        "w$effectiveWeight"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isWeightSnapped) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (isLoading && activeTypeface == null) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Live specimen text
            Text(
                text = sampleText,
                fontFamily = composedFamily,
                fontSize = previewSizeSp.sp,
                lineHeight = (previewSizeSp * 1.38f).sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            )

            // Compact alphabet & numeral strip for glyph comparison
            Text(
                text = "Aa Bb Cc 0123456789",
                fontFamily = composedFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Footer quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onOpenDetail,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = stringResource(R.string.compare_details),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(Modifier.size(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                }
                IconButton(
                    onClick = onToggleBag,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (inBag) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                        contentDescription = stringResource(R.string.add_to_bag),
                        tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareSpecsCard(items: List<FontFamilyItem>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.compare_specs_title),
                style = MaterialTheme.typography.titleSmall,
            )

            // Column headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Spacer(Modifier.weight(0.9f))
                items.forEach { fam ->
                    Text(
                        text = fam.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            SpecComparisonRow(
                label = stringResource(R.string.compare_spec_category),
                values = items.map { it.category },
            )
            SpecComparisonRow(
                label = stringResource(R.string.compare_spec_type),
                values = items.map { fam ->
                    if (fam.isVariable) "VF (${fam.axes.size})" else "${fam.variants.size} styles"
                },
            )
            SpecComparisonRow(
                label = stringResource(R.string.compare_spec_weights),
                values = items.map { fam ->
                    val wght = fam.weightAxis()
                    if (wght != null) {
                        "${wght.min.roundToInt()}–${wght.max.roundToInt()}"
                    } else {
                        val minW = fam.weights.first()
                        val maxW = fam.weights.last()
                        if (minW == maxW) "$minW" else "$minW–$maxW"
                    }
                },
            )
            val yesLabel = stringResource(R.string.compare_yes)
            val noLabel = stringResource(R.string.compare_no)
            SpecComparisonRow(
                label = stringResource(R.string.compare_spec_italic),
                values = items.map { if (it.hasItalic) yesLabel else noLabel },
            )
            SpecComparisonRow(
                label = stringResource(R.string.compare_spec_subsets),
                values = items.map { it.subsets.size.toString() },
            )
        }
    }
}

@Composable
private fun SpecComparisonRow(
    label: String,
    values: List<String>,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.9f),
        )
        values.forEach { value ->
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareFontPickerSheet(
    selectedNames: Set<String>,
    searchFamilies: (String) -> List<FontFamilyItem>,
    typefaceCache: TypefaceCache,
    onToggleFont: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString()
    val results = remember(query) { searchFamilies(query).take(80) }

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0.dp) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        R.string.compare_picker_title,
                        selectedNames.size,
                        FontsViewModel.MAX_COMPARE_FONTS,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                )
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }

            var isSearchFocused by remember { mutableStateOf(false) }
            ClearFocusOnImeDismissEffect(isFocused = isSearchFocused)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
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
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchState.text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_fonts),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            state = searchState,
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
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                contentPadding = PaddingValues(bottom = navBottom + 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(results, key = { it.family }) { fam ->
                    val isSelected = selectedNames.contains(fam.family)
                    Surface(
                        onClick = { onToggleFont(fam.family) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FontPreviewText(
                                family = fam.family,
                                text = "Aa",
                                typefaceCache = typefaceCache,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                useMenuSubset = true,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fam.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (fam.isVariable) "${fam.category} · VF" else fam.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
