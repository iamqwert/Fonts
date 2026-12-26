package dev.iamqwert.fonts.ui.icons

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.export.CodeGenerators
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.CodeSnippetCard
import dev.iamqwert.fonts.ui.components.SymbolGlyph
import dev.iamqwert.fonts.ui.theme.BrandBlue
import dev.iamqwert.fonts.ui.theme.BrandGreen
import dev.iamqwert.fonts.ui.theme.BrandRed
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun IconDetailSheet(
    icon: SymbolIconItem,
    style: SymbolStyle,
    axes: SymbolAxes,
    svg: String?,
    isLoadingSvg: Boolean,
    inBag: Boolean,
    isFavorite: Boolean,
    typefaceCache: TypefaceCache,
    onAxesChange: (SymbolAxes) -> Unit,
    onAxesFinished: () -> Unit,
    onResetAxes: () -> Unit,
    onToggleBag: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExportSvg: suspend (Context) -> Result<String>,
    onExportPng: suspend (Context, Int, Int) -> Result<String>,
    onExportXml: suspend (Context) -> Result<String>,
    onSharePng: suspend (Context, Int, Int) -> Result<Unit>,
    onShareSvg: suspend (Context) -> Result<Unit>,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val sheetSnackbarHostState = remember { SnackbarHostState() }
    val sheetScope = rememberCoroutineScope()
    val showSheetMessage: (String) -> Unit = { msg ->
        sheetScope.launch {
            sheetSnackbarHostState.currentSnackbarData?.dismiss()
            sheetSnackbarHostState.showSnackbar(msg)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0.dp) },
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconDetailContent(
                icon = icon,
                style = style,
                axes = axes,
                svg = svg,
                isLoadingSvg = isLoadingSvg,
                inBag = inBag,
                isFavorite = isFavorite,
                typefaceCache = typefaceCache,
                onAxesChange = onAxesChange,
                onAxesFinished = onAxesFinished,
                onResetAxes = onResetAxes,
                onToggleBag = onToggleBag,
                onToggleFavorite = onToggleFavorite,
                onExportSvg = onExportSvg,
                onExportPng = onExportPng,
                onExportXml = onExportXml,
                onSharePng = onSharePng,
                onShareSvg = onShareSvg,
                onShowMessage = showSheetMessage,
                showCloseButton = false,
                onClose = onDismiss,
            )
            SnackbarHost(
                hostState = sheetSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun IconDetailContent(
    icon: SymbolIconItem,
    style: SymbolStyle,
    axes: SymbolAxes,
    svg: String?,
    isLoadingSvg: Boolean,
    inBag: Boolean,
    isFavorite: Boolean,
    typefaceCache: TypefaceCache,
    onAxesChange: (SymbolAxes) -> Unit,
    onAxesFinished: () -> Unit,
    onResetAxes: () -> Unit,
    onToggleBag: () -> Unit,
    onToggleFavorite: () -> Unit,
    onExportSvg: suspend (Context) -> Result<String>,
    onExportPng: suspend (Context, Int, Int) -> Result<String>,
    onExportXml: suspend (Context) -> Result<String>,
    onSharePng: suspend (Context, Int, Int) -> Result<Unit>,
    onShareSvg: suspend (Context) -> Result<Unit>,
    onShowMessage: (String) -> Unit,
    showCloseButton: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var invertPreview by remember { mutableStateOf(false) }
    var pngSizePx by remember { mutableIntStateOf(512) }
    var selectedSwatchIndex by remember { mutableIntStateOf(0) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    // Index 0 = Auto (adaptive preview, black/white export); 1..5 = explicit export colors
    val colorSwatches = remember(primaryColor) {
        listOf(
            Color(0xFF000000),
            Color(0xFFFFFFFF),
            primaryColor,
            BrandBlue,
            BrandRed,
            BrandGreen,
        )
    }

    val copiedMsg = stringResource(R.string.copied)

    val selectedSwatch = colorSwatches[selectedSwatchIndex]
    val previewBg = when {
        selectedSwatchIndex == 1 && !invertPreview -> Color(0xFF1A1C20)
        invertPreview -> Color(0xFF121316)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
    }
    val previewFg = when {
        selectedSwatchIndex == 0 -> if (invertPreview) Color(0xFFF3F4F6) else onSurfaceColor
        else -> selectedSwatch
    }
    val exportTintArgb = when {
        selectedSwatchIndex == 0 && invertPreview -> android.graphics.Color.WHITE
        selectedSwatchIndex == 0 -> android.graphics.Color.BLACK
        else -> selectedSwatch.toArgb()
    }

    val htmlSnippet = remember(icon, style, axes) {
        CodeGenerators.iconHtmlSnippet(icon, style, axes)
    }
    val flutterSnippet = remember(icon, style, axes) {
        CodeGenerators.iconFlutterSnippet(icon, style, axes)
    }
    val iosSnippet = remember(icon, style, axes) {
        CodeGenerators.iconIosSnippet(icon, style, axes)
    }
    val vectorXml = remember(svg) {
        svg?.let { CodeGenerators.svgToVectorDrawableXml(it) }
    }
    val composeImageVector = remember(svg, icon.name) {
        svg?.let { CodeGenerators.svgToComposeImageVector(it, icon.name) }
    }
    var selectedCodeTab by remember(icon.name, style) { mutableIntStateOf(0) }

    val scrollState = rememberScrollState()
    val isCompactPreview = scrollState.value > 24
    val previewHeight by animateDpAsState(
        targetValue = if (isCompactPreview) 88.dp else 148.dp,
        label = "iconPreviewHeight",
    )
    val glyphSize by animateDpAsState(
        targetValue = if (isCompactPreview) 56.dp else 96.dp,
        label = "iconGlyphSize",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showCloseButton) Modifier.statusBarsPadding().padding(top = 12.dp) else Modifier),
    ) {
        // Pinned header + live variable preview so scrubbing lower sliders stays visible
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(icon.displayTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${style.cssFamily} · U+${icon.codepointHex}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite),
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { invertPreview = !invertPreview }) {
                        Icon(
                            imageVector = Icons.Rounded.Contrast,
                            contentDescription = stringResource(R.string.preview_bg_toggle),
                        )
                    }
                    if (showCloseButton) {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewHeight),
                shape = RoundedCornerShape(if (isCompactPreview) 22.dp else 28.dp),
                color = previewBg,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SymbolGlyph(
                        glyph = icon.glyph,
                        style = style,
                        axes = axes,
                        typefaceCache = typefaceCache,
                        size = glyphSize,
                        tint = previewFg,
                        fallbackLabel = icon.name,
                    )
                }
            }
        }

        if (scrollState.value > 0) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
        // Primary action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onToggleBag()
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
                        val res = onShareSvg(context)
                        if (res.isFailure) {
                            onSharePng(context, pngSizePx, exportTintArgb).onFailure { err ->
                                onShowMessage(context.getString(R.string.export_failed, err.message ?: ""))
                            }
                        }
                    }
                },
                shape = CircleShape,
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.share))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
        // File export actions (single crisp row)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    scope.launch {
                        onExportSvg(context).fold(
                            onSuccess = { path -> onShowMessage(context.getString(R.string.saved_file, path)) },
                            onFailure = { e -> onShowMessage(context.getString(R.string.export_failed, e.message ?: "")) },
                        )
                    }
                },
                label = { Text("SVG", maxLines = 1) },
                leadingIcon = { Icon(Icons.Rounded.Download, null, Modifier.size(16.dp)) },
                shape = CircleShape,
                modifier = Modifier.weight(1f),
            )
            AssistChip(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    scope.launch {
                        onExportPng(context, pngSizePx, exportTintArgb).fold(
                            onSuccess = { path -> onShowMessage(context.getString(R.string.saved_file, path)) },
                            onFailure = { e -> onShowMessage(context.getString(R.string.export_failed, e.message ?: "")) },
                        )
                    }
                },
                label = { Text("PNG $pngSizePx", maxLines = 1) },
                leadingIcon = { Icon(Icons.Rounded.Image, null, Modifier.size(16.dp)) },
                shape = CircleShape,
                modifier = Modifier.weight(1f),
            )
            AssistChip(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    scope.launch {
                        onExportXml(context).fold(
                            onSuccess = { path -> onShowMessage(context.getString(R.string.saved_file, path)) },
                            onFailure = { e -> onShowMessage(context.getString(R.string.export_failed, e.message ?: "")) },
                        )
                    }
                },
                label = { Text("XML", maxLines = 1) },
                leadingIcon = { Icon(Icons.Rounded.Code, null, Modifier.size(16.dp)) },
                shape = CircleShape,
                modifier = Modifier.weight(1f),
            )
        }

        // PNG export options: size + tint color swatches
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.png_size),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(256, 512, 1024).forEach { size ->
                            FilterChip(
                                selected = pngSizePx == size,
                                onClick = { pngSizePx = size },
                                label = { Text("${size}px", style = MaterialTheme.typography.labelSmall) },
                                shape = CircleShape,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.png_color),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colorSwatches.forEachIndexed { index, swatchColor ->
                            val isSelected = selectedSwatchIndex == index
                            val checkTint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape,
                                    )
                                    .clickable { selectedSwatchIndex = index },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Variable Axes inside sheet (Material Symbols only)
        if (style.isVariable) {
            SymbolAxesPanel(
                axes = axes,
                onChange = onAxesChange,
                onReset = onResetAxes,
                onChangeFinished = onAxesFinished,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                showHeader = false,
            )
        }
        }

        // Tags
        if (icon.tags.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.tags), style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    icon.tags.take(12).forEach { tag ->
                        SuggestionChip(
                            onClick = {
                                FileExporter.copyText(context, "tag", tag)
                                onShowMessage(copiedMsg)
                            },
                            label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                            shape = CircleShape,
                        )
                    }
                }
            }
        }

        // Quick copy chips: icon name, codepoint, CSS variable axes
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AssistChip(
                onClick = {
                    FileExporter.copyText(context, icon.name, icon.name)
                    onShowMessage(copiedMsg)
                },
                label = { Text(icon.name, style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, Modifier.size(14.dp)) },
                shape = CircleShape,
            )
            AssistChip(
                onClick = {
                    FileExporter.copyText(context, "codepoint", icon.codepointHex.lowercase())
                    onShowMessage(copiedMsg)
                },
                label = { Text("${stringResource(R.string.icon_copy_codepoint)} ${icon.codepointHex.lowercase()}", style = MaterialTheme.typography.labelSmall) },
                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, Modifier.size(14.dp)) },
                shape = CircleShape,
            )
            if (style.isVariable) {
                AssistChip(
                    onClick = {
                        val cssAxes = "font-variation-settings: ${axes.toVariationSettings()};"
                        FileExporter.copyText(context, "axes", cssAxes)
                        onShowMessage(copiedMsg)
                    },
                    label = { Text(stringResource(R.string.icon_copy_axes), style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, Modifier.size(14.dp)) },
                    shape = CircleShape,
                )
            }
        }

        // Platform code switcher (Web / Android XML / Compose / Flutter / iOS)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val platformTabs = listOf(
                "Web",
                "Android",
                "Compose",
                stringResource(R.string.code_flutter),
                "iOS",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                platformTabs.forEachIndexed { index, label ->
                    FilterChip(
                        selected = selectedCodeTab == index,
                        onClick = { selectedCodeTab = index },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        shape = CircleShape,
                    )
                }
            }

            when (selectedCodeTab) {
                0 -> CodeSnippetCard(
                    title = stringResource(R.string.code_html),
                    code = htmlSnippet,
                    onCopy = {
                        FileExporter.copyText(context, icon.name, it)
                        onShowMessage(copiedMsg)
                    },
                )
                1 -> if (isLoadingSvg) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularWavyProgressIndicator()
                    }
                } else if (vectorXml != null) {
                    CodeSnippetCard(
                        title = stringResource(R.string.code_vector_xml),
                        code = vectorXml,
                        onCopy = {
                            FileExporter.copyText(context, "${icon.name}.xml", it)
                            onShowMessage(copiedMsg)
                        },
                    )
                }
                2 -> if (isLoadingSvg) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularWavyProgressIndicator()
                    }
                } else if (composeImageVector != null) {
                    CodeSnippetCard(
                        title = stringResource(R.string.code_image_vector),
                        code = composeImageVector,
                        onCopy = {
                            FileExporter.copyText(context, "${icon.name}.kt", it)
                            onShowMessage(copiedMsg)
                        },
                    )
                }
                3 -> CodeSnippetCard(
                    title = stringResource(R.string.code_flutter),
                    code = flutterSnippet,
                    onCopy = {
                        FileExporter.copyText(context, "${icon.name}.dart", it)
                        onShowMessage(copiedMsg)
                    },
                )
                else -> CodeSnippetCard(
                    title = stringResource(R.string.code_ios),
                    code = iosSnippet,
                    onCopy = {
                        FileExporter.copyText(context, "${icon.name}.swift", it)
                        onShowMessage(copiedMsg)
                    },
                )
            }
        }
        }
    }
}
