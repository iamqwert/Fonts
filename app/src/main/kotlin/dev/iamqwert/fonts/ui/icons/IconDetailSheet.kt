package dev.iamqwert.fonts.ui.icons

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    typefaceCache: TypefaceCache,
    onAxesChange: (SymbolAxes) -> Unit,
    onAxesFinished: () -> Unit,
    onResetAxes: () -> Unit,
    onToggleBag: () -> Unit,
    onExportSvg: suspend (Context) -> Result<String>,
    onExportPng: suspend (Context, Int) -> Result<String>,
    onExportXml: suspend (Context) -> Result<String>,
    onSharePng: suspend (Context, Int) -> Result<Unit>,
    onShareSvg: suspend (Context) -> Result<Unit>,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var invertPreview by remember { mutableStateOf(false) }

    val copiedMsg = stringResource(R.string.copied)

    val previewBg = if (invertPreview) {
        Color(0xFF121316)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
    }
    val previewFg = if (invertPreview) Color(0xFFF3F4F6) else MaterialTheme.colorScheme.onSurface

    val htmlSnippet = remember(icon, style, axes) {
        CodeGenerators.iconHtmlSnippet(icon, style, axes)
    }
    val vectorXml = remember(svg) {
        svg?.let { CodeGenerators.svgToVectorDrawableXml(it) }
    }
    val composeImageVector = remember(svg, icon.name) {
        svg?.let { CodeGenerators.svgToComposeImageVector(it, icon.name) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(icon.displayTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${style.displayName} · ${icon.name} · U+${icon.codepointHex}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { invertPreview = !invertPreview }) {
                    Icon(
                        imageVector = Icons.Rounded.Contrast,
                        contentDescription = stringResource(R.string.preview_bg_toggle),
                    )
                }
            }

            // Large live variable preview card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                shape = RoundedCornerShape(28.dp),
                color = previewBg,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SymbolGlyph(
                        glyph = icon.glyph,
                        style = style,
                        axes = axes,
                        typefaceCache = typefaceCache,
                        size = 112.dp,
                        tint = previewFg,
                        fallbackLabel = icon.name,
                    )
                }
            }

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
                                onSharePng(context, 512).onFailure { err ->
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

            // File export actions (single crisp row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(
                    onClick = {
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
                        scope.launch {
                            onExportPng(context, 512).fold(
                                onSuccess = { path -> onShowMessage(context.getString(R.string.saved_file, path)) },
                                onFailure = { e -> onShowMessage(context.getString(R.string.export_failed, e.message ?: "")) },
                            )
                        }
                    },
                    label = { Text("PNG 512", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Rounded.Image, null, Modifier.size(16.dp)) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f),
                )
                AssistChip(
                    onClick = {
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

            // Live Variable Axes inside sheet
            SymbolAxesPanel(
                axes = axes,
                onChange = onAxesChange,
                onReset = onResetAxes,
                onChangeFinished = onAxesFinished,
            )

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

            // Code Snippets
            CodeSnippetCard(
                title = stringResource(R.string.code_html),
                code = htmlSnippet,
                onCopy = {
                    FileExporter.copyText(context, icon.name, it)
                    onShowMessage(copiedMsg)
                },
            )

            if (isLoadingSvg) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularWavyProgressIndicator()
                }
            } else {
                if (composeImageVector != null) {
                    CodeSnippetCard(
                        title = stringResource(R.string.code_image_vector),
                        code = composeImageVector,
                        onCopy = {
                            FileExporter.copyText(context, "${icon.name}.kt", it)
                            onShowMessage(copiedMsg)
                        },
                    )
                }
                if (vectorXml != null) {
                    CodeSnippetCard(
                        title = stringResource(R.string.code_vector_xml),
                        code = vectorXml,
                        onCopy = {
                            FileExporter.copyText(context, "${icon.name}.xml", it)
                            onShowMessage(copiedMsg)
                        },
                    )
                }
            }
        }
    }
}
