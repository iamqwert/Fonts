package dev.iamqwert.fonts.ui.fonts

import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.export.CodeGenerators
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.CodeSnippetCard
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun FontDetailScreen(
    familyName: String,
    viewModel: FontsViewModel,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    isEmbeddedPane: Boolean = false,
    onOpenCompare: () -> Unit = {},
    onFilterByTag: (String) -> Unit = {},
    onFilterByDesigner: (String) -> Unit = {},
    onFilterBySubset: (String) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val family = remember(familyName, state.families) {
        viewModel.findFamily(familyName)
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val copiedMsg = stringResource(R.string.copied)
    val defaultPreview = stringResource(R.string.default_font_preview)

    if (family == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(familyName) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_results))
            }
        }
        return
    }

    val inBag = state.bag.containsFont(family.family)
    val isFavorite = state.library.isFontFavorite(family.family)
    val inCompare = state.compare.familyNames.contains(family.family)

    LaunchedEffect(family.family) {
        viewModel.recordFontViewed(family)
    }
    val axisValues = remember(family.family) {
        mutableStateMapOf<String, Float>().apply {
            family.axes.forEach { put(it.tag, it.defaultValue) }
        }
    }
    val specimenTextState = rememberTextFieldState(
        initialText = state.filter.previewText.ifBlank { defaultPreview },
    )
    val specimenText = specimenTextState.text.toString()
    var specimenSizeSp by remember(family.family) { mutableFloatStateOf(38f) }
    var specimenLineHeightMultiplier by remember(family.family) { mutableFloatStateOf(1.38f) }
    var specimenLetterSpacingSp by remember(family.family) { mutableFloatStateOf(0f) }
    var activeSceneTab by remember(family.family) { mutableIntStateOf(0) }
    val pairingSuggestion = remember(family.family, state.families) {
        FontPairingHelper.suggestPairing(family, state.families)
    }

    var loadedFile by remember(family.family) { mutableStateOf<File?>(null) }
    var isLoadingFont by remember(family.family) { mutableStateOf(true) }
    var activeTypeface by remember(family.family) { mutableStateOf<Typeface?>(null) }
    var selectedStaticVariant by remember(family.family) { mutableStateOf<FontStyleVariant?>(null) }

    LaunchedEffect(family.family) {
        isLoadingFont = true
        val file = viewModel.typefaceCache.getFullFontFile(family, weight = 400, preferVariable = family.isVariable)
        loadedFile = file
        isLoadingFont = false
    }

    val currentAxesMap = axisValues.toMap()
    LaunchedEffect(loadedFile, currentAxesMap, selectedStaticVariant) {
        val overrideVariant = selectedStaticVariant
        if (overrideVariant != null) {
            val staticTf = viewModel.typefaceCache.getStyleTypeface(
                family = family,
                weight = overrideVariant.weight,
                italic = overrideVariant.italic,
            )
            if (staticTf != null) {
                activeTypeface = staticTf
                return@LaunchedEffect
            }
        }
        val file = loadedFile ?: return@LaunchedEffect
        activeTypeface = viewModel.typefaceCache.buildVariationTypeface(file, currentAxesMap)
    }

    val density = LocalDensity.current
    val navBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val scrollState = rememberScrollState()
    val collapseThresholdPx = with(density) { 56.dp.toPx() }
    val showCollapsedTitle by remember(collapseThresholdPx) {
        derivedStateOf { scrollState.value > collapseThresholdPx }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .then(if (isEmbeddedPane) Modifier else Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)),
        topBar = {
            val onToggleCompareClick = {
                if (!viewModel.toggleCompareFont(family.family)) {
                    onShowMessage(
                        context.getString(R.string.compare_max_reached, FontsViewModel.MAX_COMPARE_FONTS),
                    )
                }
            }
            val onShareClick: () -> Unit = {
                scope.launch {
                    viewModel.shareFontTtf(context, family, axisValues["wght"]?.roundToInt() ?: 400).onFailure { e ->
                        onShowMessage(context.getString(R.string.export_failed, e.message ?: ""))
                    }
                }
            }
            if (isEmbeddedPane) {
                TopAppBar(
                    title = { Text(family.label) },
                    actions = {
                        IconButton(onClick = onToggleCompareClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                                tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onShareClick) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.share),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { viewModel.toggleFavoriteFont(family) }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close))
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = {
                        AnimatedVisibility(
                            visible = showCollapsedTitle,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = family.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                    actions = {
                        IconButton(onClick = onToggleCompareClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                contentDescription = stringResource(if (inCompare) R.string.compare_remove else R.string.compare_add),
                                tint = if (inCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onShareClick) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.share),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { viewModel.toggleFavoriteFont(family) }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = navBottom + 32.dp,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isEmbeddedPane) {
                    Text(
                        text = family.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.sharedFontTitle(family.family),
                    )
                }
                // Subheader meta line
                Text(
                    text = listOfNotNull(
                        family.category,
                        family.designers.takeIf { it.isNotEmpty() }?.joinToString(", "),
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (isLoadingFont) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Primary actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        viewModel.toggleFontInBag(
                            family = family,
                            axes = currentAxesMap,
                            weight = axisValues["wght"]?.roundToInt() ?: 400,
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = if (inBag) Icons.Rounded.RemoveShoppingCart else Icons.Rounded.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(if (inBag) R.string.remove_from_bag else R.string.add_to_bag))
                }
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            viewModel.downloadFontTtf(context, family, axisValues["wght"]?.roundToInt() ?: 400).fold(
                                onSuccess = { path -> onShowMessage(context.getString(R.string.saved_file, path)) },
                                onFailure = { e -> onShowMessage(context.getString(R.string.export_failed, e.message ?: "")) },
                            )
                        }
                    },
                    shape = CircleShape,
                ) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.download_ttf))
                }
            }

            if (state.compare.familyNames.size >= 2) {
                TextButton(
                    onClick = onOpenCompare,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.compare_start, state.compare.familyNames.size))
                }
            }

            val composedFamily = remember(activeTypeface) {
                activeTypeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
            }
            val isChinese = rememberIsChinese()
            val isTypographyModified = abs(specimenSizeSp - 38f) > 0.5f ||
                abs(specimenLineHeightMultiplier - 1.38f) > 0.02f ||
                abs(specimenLetterSpacingSp) > 0.05f
            val isAxesModified = family.axes.any { axis ->
                abs((axisValues[axis.tag] ?: axis.defaultValue) - axis.defaultValue) > 0.01f
            }
            val isTesterModified = isTypographyModified || isAxesModified || selectedStaticVariant != null

            // Interactive Specimen Tester (Typography + Variable Axes)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.type_tester), style = MaterialTheme.typography.titleSmall)
                        if (isTesterModified) {
                            TextButton(
                                onClick = {
                                    specimenSizeSp = 38f
                                    specimenLineHeightMultiplier = 1.38f
                                    specimenLetterSpacingSp = 0f
                                    selectedStaticVariant = null
                                    family.axes.forEach { axisValues[it.tag] = it.defaultValue }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(stringResource(R.string.reset))
                            }
                        }
                    }
                    Text(
                        text = specimenText.ifBlank { defaultPreview },
                        fontFamily = composedFamily,
                        fontSize = specimenSizeSp.sp,
                        lineHeight = (specimenSizeSp * specimenLineHeightMultiplier).sp,
                        letterSpacing = specimenLetterSpacingSp.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var isSpecimenFocused by remember { mutableStateOf(false) }
                    ClearFocusOnImeDismissEffect(isFocused = isSpecimenFocused)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (isSpecimenFocused) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.preview_text),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSpecimenFocused) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (specimenTextState.text.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.preview_text_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    )
                                }
                                BasicTextField(
                                    state = specimenTextState,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isSpecimenFocused = it.isFocused },
                                )
                            }
                        }
                    }
                    TypographySliderRow(
                        label = stringResource(R.string.font_size),
                        valueLabel = "${specimenSizeSp.roundToInt()}sp",
                        value = specimenSizeSp,
                        onValueChange = { specimenSizeSp = it },
                        valueRange = 16f..72f,
                    )
                    TypographySliderRow(
                        label = stringResource(R.string.line_height),
                        valueLabel = String.format(Locale.US, "%.2f×", specimenLineHeightMultiplier),
                        value = specimenLineHeightMultiplier,
                        onValueChange = { specimenLineHeightMultiplier = it },
                        valueRange = 1.0f..2.2f,
                    )
                    val letterSpacingLabel = if (abs(specimenLetterSpacingSp) < 0.05f) {
                        "0.0sp"
                    } else {
                        String.format(Locale.US, "%+.1fsp", specimenLetterSpacingSp)
                    }
                    TypographySliderRow(
                        label = stringResource(R.string.letter_spacing),
                        valueLabel = letterSpacingLabel,
                        value = specimenLetterSpacingSp,
                        onValueChange = { specimenLetterSpacingSp = it },
                        valueRange = -2f..6f,
                    )
                    if (family.isVariable) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        family.axes.forEach { axis ->
                            val reg = state.axisRegistry[axis.tag]
                            val valNow = axisValues[axis.tag] ?: axis.defaultValue
                            TypographySliderRow(
                                label = fontAxisDisplayName(axis.tag, reg?.displayName, isChinese),
                                valueLabel = String.format(Locale.US, "%.0f", valNow),
                                value = valNow,
                                onValueChange = {
                                    selectedStaticVariant = null
                                    axisValues[axis.tag] = it
                                },
                                valueRange = axis.min..axis.max,
                            )
                        }
                    }
                }
            }

            // Real UI Scene Previews (Article / Card / Heading+Body Pairing)
            UiScenePreviewCard(
                activeSceneTab = activeSceneTab,
                onSelectSceneTab = { activeSceneTab = it },
                currentFamilyName = family.family,
                composedFamily = composedFamily,
                lineHeightMultiplier = specimenLineHeightMultiplier,
                letterSpacingSp = specimenLetterSpacingSp,
                pairingSuggestion = pairingSuggestion,
                typefaceCache = viewModel.typefaceCache,
                onSendPairToCompare = { suggestion ->
                    viewModel.setCompareFamilies(listOf(family.family, suggestion.partnerFamily.family))
                    onOpenCompare()
                },
            )

            val activeStyleVariant = remember(selectedStaticVariant, currentAxesMap, family.axes) {
                selectedStaticVariant ?: run {
                    val wght = currentAxesMap["wght"]?.roundToInt() ?: 400
                    val italAxis = family.axes.firstOrNull { it.tag.equals("ital", ignoreCase = true) }
                    val slntAxis = family.axes.firstOrNull { it.tag.equals("slnt", ignoreCase = true) }
                    val isItalic = (italAxis != null && (currentAxesMap[italAxis.tag] ?: italAxis.defaultValue) >= 0.5f) ||
                        (slntAxis != null && abs((currentAxesMap[slntAxis.tag] ?: slntAxis.defaultValue) - slntAxis.min) < 1f && slntAxis.min < 0f)
                    FontStyleVariant(raw = if (isItalic) "${wght}i" else wght.toString(), weight = wght, italic = isItalic)
                }
            }

            val selectedBagVariants = remember(state.bag, family.family) {
                state.bag.findFont(family.family)
                    ?.effectiveVariants()
                    ?.map { dev.iamqwert.fonts.data.model.normalizeBagVariant(it) }
                    ?.toSet()
                    ?: emptySet()
            }

            // Specimen Styles Waterfall
            FontStylesWaterfallCard(
                family = family,
                sampleText = specimenText.ifBlank { defaultPreview },
                loadedFile = loadedFile,
                baseAxes = currentAxesMap,
                selectedVariant = activeStyleVariant,
                selectedBagVariants = selectedBagVariants,
                typefaceCache = viewModel.typefaceCache,
                isChinese = isChinese,
                onSelectVariant = { variant ->
                    val wghtAxis = family.weightAxis()
                    val italAxis = family.axes.firstOrNull { it.tag.equals("ital", ignoreCase = true) }
                    val slntAxis = family.axes.firstOrNull { it.tag.equals("slnt", ignoreCase = true) }
                    val canUseVariable = family.isVariable && wghtAxis != null && (!variant.italic || italAxis != null || slntAxis != null)
                    if (canUseVariable) {
                        selectedStaticVariant = null
                        axisValues[wghtAxis.tag] = variant.weight.toFloat().coerceIn(wghtAxis.min, wghtAxis.max)
                        if (variant.italic) {
                            if (italAxis != null) {
                                axisValues[italAxis.tag] = italAxis.max
                            } else if (slntAxis != null) {
                                axisValues[slntAxis.tag] = slntAxis.min
                            }
                        } else {
                            if (italAxis != null) axisValues[italAxis.tag] = italAxis.min
                            if (slntAxis != null) axisValues[slntAxis.tag] = slntAxis.defaultValue
                        }
                    } else {
                        selectedStaticVariant = variant
                    }
                },
                onToggleVariantInBag = { variant ->
                    val variantKey = if (variant.italic) "${variant.weight}i" else variant.weight.toString()
                    viewModel.toggleFontVariantInBag(family, variantKey, currentAxesMap)
                },
            )

            // Specimen Glyphs Browser
            FontGlyphsCard(
                activeTypeface = activeTypeface,
                composedFamily = composedFamily,
                onCopyGlyph = { glyph ->
                    FileExporter.copyText(context, family.family, glyph)
                    onShowMessage(copiedMsg)
                },
            )

            // Metadata card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.metadata), style = MaterialTheme.typography.titleSmall)
                        if (family.lastModified.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.last_updated, family.lastModified),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    MetaRow(
                        stringResource(R.string.license),
                        if (family.isOpenSource) {
                            stringResource(R.string.open_source)
                        } else {
                            stringResource(R.string.proprietary_license)
                        },
                    )
                    MetaRow(stringResource(R.string.weights), family.weights.joinToString(", "))
                    if (family.designers.isNotEmpty()) {
                        Text(
                            stringResource(R.string.designers),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            family.designers.forEach { designer ->
                                MetadataTagPill(
                                    label = designer,
                                    onClick = { onFilterByDesigner(designer) },
                                )
                            }
                        }
                    }
                    if (family.tags.isNotEmpty()) {
                        Text(
                            stringResource(R.string.detail_tags),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            family.tags.forEach { tagPath ->
                                MetadataTagPill(
                                    label = fontSemanticTagLabel(tagPath, isChinese),
                                    onClick = { onFilterByTag(tagPath) },
                                )
                            }
                        }
                    }
                    if (family.subsets.isNotEmpty()) {
                        Text(
                            stringResource(R.string.subsets),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            family.subsets.forEach { sub ->
                                MetadataTagPill(
                                    label = subsetDisplayName(sub, isChinese),
                                    onClick = { onFilterBySubset(sub) },
                                )
                            }
                        }
                    }
                }
            }

            // Code Snippets (unified segmented switcher card)
            var activeCodeTab by remember { mutableIntStateOf(0) }
            val codeTabs = listOf(
                stringResource(R.string.code_web_link) to CodeGenerators.fontWebLink(family, currentAxesMap),
                stringResource(R.string.code_css) to CodeGenerators.fontCssRule(family, currentAxesMap),
                stringResource(R.string.code_compose) to CodeGenerators.fontComposeSnippet(family, currentAxesMap),
            )
            val (selectedCodeTitle, selectedCodeContent) = codeTabs[activeCodeTab.coerceIn(codeTabs.indices)]
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    codeTabs.forEachIndexed { index, (label, _) ->
                        ToggleButton(
                            checked = activeCodeTab == index,
                            onCheckedChange = { activeCodeTab = index },
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                codeTabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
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
                CodeSnippetCard(
                    title = selectedCodeTitle,
                    code = selectedCodeContent,
                    onCopy = {
                        FileExporter.copyText(context, family.family, it)
                        onShowMessage(copiedMsg)
                    },
                )
            }
        }
    }
}

@Composable
private fun MetadataTagPill(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun TypographySliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        ExpressiveSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UiScenePreviewCard(
    activeSceneTab: Int,
    onSelectSceneTab: (Int) -> Unit,
    currentFamilyName: String,
    composedFamily: FontFamily,
    lineHeightMultiplier: Float,
    letterSpacingSp: Float,
    pairingSuggestion: FontPairingSuggestion?,
    typefaceCache: TypefaceCache,
    onSendPairToCompare: (FontPairingSuggestion) -> Unit,
) {
    val tabs = listOf(
        stringResource(R.string.scene_article),
        stringResource(R.string.scene_card),
        stringResource(R.string.scene_pairing),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.ui_scene_preview),
                style = MaterialTheme.typography.titleSmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                tabs.forEachIndexed { index, label ->
                    ToggleButton(
                        checked = activeSceneTab == index,
                        onCheckedChange = { onSelectSceneTab(index) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { role = Role.RadioButton },
                        shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            tabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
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

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                when (activeSceneTab) {
                    0 -> Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.scene_article_meta),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.scene_article_headline),
                            fontFamily = composedFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = (22f * lineHeightMultiplier.coerceIn(1.1f, 1.8f)).sp,
                            letterSpacing = letterSpacingSp.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.scene_article_body),
                            fontFamily = composedFamily,
                            fontSize = 15.sp,
                            lineHeight = (15f * lineHeightMultiplier).sp,
                            letterSpacing = letterSpacingSp.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    1 -> Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.scene_card_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.scene_card_title),
                            fontFamily = composedFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = (20f * lineHeightMultiplier.coerceIn(1.1f, 1.8f)).sp,
                            letterSpacing = letterSpacingSp.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.scene_card_body),
                            fontFamily = composedFamily,
                            fontSize = 14.sp,
                            lineHeight = (14f * lineHeightMultiplier).sp,
                            letterSpacing = letterSpacingSp.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = stringResource(R.string.scene_card_action),
                                    fontFamily = composedFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    else -> Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (pairingSuggestion != null) {
                            val currentIsHeading = pairingSuggestion.headingFamily.family == currentFamilyName
                            Text(
                                text = "${stringResource(R.string.scene_pairing_heading, pairingSuggestion.headingFamily.label)} · ${stringResource(R.string.scene_pairing_body, pairingSuggestion.bodyFamily.label)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (currentIsHeading) {
                                Text(
                                    text = stringResource(R.string.scene_article_headline),
                                    fontFamily = composedFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = (22f * lineHeightMultiplier.coerceIn(1.1f, 1.8f)).sp,
                                    letterSpacing = letterSpacingSp.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FontPreviewText(
                                    family = pairingSuggestion.bodyFamily.family,
                                    text = stringResource(R.string.scene_article_body),
                                    fontSize = 15.sp,
                                    typefaceCache = typefaceCache,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    useMenuSubset = false,
                                )
                            } else {
                                FontPreviewText(
                                    family = pairingSuggestion.headingFamily.family,
                                    text = stringResource(R.string.scene_article_headline),
                                    fontSize = 22.sp,
                                    typefaceCache = typefaceCache,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    useMenuSubset = false,
                                )
                                Text(
                                    text = stringResource(R.string.scene_article_body),
                                    fontFamily = composedFamily,
                                    fontSize = 15.sp,
                                    lineHeight = (15f * lineHeightMultiplier).sp,
                                    letterSpacing = letterSpacingSp.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FilledTonalButton(
                                onClick = { onSendPairToCompare(pairingSuggestion) },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(stringResource(R.string.scene_pairing_compare))
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.scene_article_headline),
                                fontFamily = composedFamily,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (value.isNotBlank()) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
