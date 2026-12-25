package dev.iamqwert.fonts.ui.fonts

import android.graphics.Typeface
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.export.CodeGenerators
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.ClearFocusOnImeDismissEffect
import dev.iamqwert.fonts.ui.components.CodeSnippetCard
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import kotlinx.coroutines.launch
import java.io.File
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
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val family = remember(familyName, state.families) {
        viewModel.findFamily(familyName)
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val copiedMsg = stringResource(R.string.copied)
    val defaultPreview = stringResource(R.string.default_font_preview)

    if (family == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                LargeTopAppBar(
                    title = { Text(familyName) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    },
                )
            },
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

    var loadedFile by remember(family.family) { mutableStateOf<File?>(null) }
    var isLoadingFont by remember(family.family) { mutableStateOf(true) }
    var activeTypeface by remember(family.family) { mutableStateOf<Typeface?>(null) }

    LaunchedEffect(family.family) {
        isLoadingFont = true
        val file = viewModel.typefaceCache.getFullFontFile(family, weight = 400, preferVariable = family.isVariable)
        loadedFile = file
        isLoadingFont = false
    }

    val currentAxesMap = axisValues.toMap()
    LaunchedEffect(loadedFile, currentAxesMap) {
        val file = loadedFile ?: return@LaunchedEffect
        activeTypeface = viewModel.typefaceCache.buildVariationTypeface(file, currentAxesMap)
    }

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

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
                LargeTopAppBar(
                    title = {
                        Text(
                            text = family.label,
                            modifier = Modifier.sharedFontTitle(family.family),
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = navBottom + 32.dp,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Subheader meta line
            Text(
                text = listOfNotNull(
                    family.category,
                    family.designers.takeIf { it.isNotEmpty() }?.joinToString(", "),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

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

            // Interactive Specimen Tester
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(R.string.type_tester), style = MaterialTheme.typography.titleSmall)
                    val composedFamily = remember(activeTypeface) {
                        activeTypeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
                    }
                    Text(
                        text = specimenText.ifBlank { defaultPreview },
                        fontFamily = composedFamily,
                        fontSize = specimenSizeSp.sp,
                        lineHeight = (specimenSizeSp * 1.38f).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var isSpecimenFocused by remember { mutableStateOf(false) }
                    ClearFocusOnImeDismissEffect(isFocused = isSpecimenFocused)
                    OutlinedTextField(
                        state = specimenTextState,
                        label = { Text(stringResource(R.string.preview_text)) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isSpecimenFocused = it.isFocused },
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${specimenSizeSp.roundToInt()}sp",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveSlider(
                            value = specimenSizeSp,
                            onValueChange = { specimenSizeSp = it },
                            valueRange = 16f..72f,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Live Variable Axes controls
            if (family.isVariable) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                            TextButton(
                                onClick = {
                                    family.axes.forEach { axisValues[it.tag] = it.defaultValue }
                                },
                            ) {
                                Text(stringResource(R.string.reset))
                            }
                        }

                        family.axes.forEach { axis ->
                            val reg = state.axisRegistry[axis.tag]
                            val valNow = axisValues[axis.tag] ?: axis.defaultValue
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${reg?.displayName ?: axis.tag} (${axis.tag})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "%.0f".format(valNow),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                ExpressiveSlider(
                                    value = valNow,
                                    onValueChange = { axisValues[axis.tag] = it },
                                    valueRange = axis.min..axis.max,
                                )
                            }
                        }
                    }
                }
            }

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
                    Text(stringResource(R.string.metadata), style = MaterialTheme.typography.titleSmall)
                    if (family.designers.isNotEmpty()) {
                        MetaRow(stringResource(R.string.designers), family.designers.joinToString(", "))
                    }
                    MetaRow(
                        stringResource(R.string.license),
                        if (family.isOpenSource) stringResource(R.string.open_source) else "Proprietary",
                    )
                    MetaRow(stringResource(R.string.weights), family.weights.joinToString(", "))
                    if (family.lastModified.isNotBlank()) {
                        MetaRow(stringResource(R.string.last_updated, family.lastModified), "")
                    }
                    if (family.subsets.isNotEmpty()) {
                        Text(
                            stringResource(R.string.subsets),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            family.subsets.forEach { sub ->
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(sub, style = MaterialTheme.typography.labelSmall) },
                                    shape = CircleShape,
                                )
                            }
                        }
                    }
                }
            }

            // Code Snippets
            CodeSnippetCard(
                title = stringResource(R.string.code_web_link),
                code = CodeGenerators.fontWebLink(family, currentAxesMap),
                onCopy = {
                    FileExporter.copyText(context, family.family, it)
                    onShowMessage(copiedMsg)
                },
            )
            CodeSnippetCard(
                title = stringResource(R.string.code_css),
                code = CodeGenerators.fontCssRule(family, currentAxesMap),
                onCopy = {
                    FileExporter.copyText(context, family.family, it)
                    onShowMessage(copiedMsg)
                },
            )
            CodeSnippetCard(
                title = stringResource(R.string.code_compose),
                code = CodeGenerators.fontComposeSnippet(family, currentAxesMap),
                onCopy = {
                    FileExporter.copyText(context, family.family, it)
                    onShowMessage(copiedMsg)
                },
            )
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (value.isNotBlank()) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
