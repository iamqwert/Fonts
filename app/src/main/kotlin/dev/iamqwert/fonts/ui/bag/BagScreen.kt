package dev.iamqwert.fonts.ui.bag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.model.sortBagVariants
import dev.iamqwert.fonts.export.CodeGenerators
import dev.iamqwert.fonts.export.FileExporter
import dev.iamqwert.fonts.ui.components.CodeSnippetCard
import dev.iamqwert.fonts.ui.components.FontPreviewText
import dev.iamqwert.fonts.ui.components.SymbolGlyph
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import dev.iamqwert.fonts.ui.components.sharedFontTitle
import dev.iamqwert.fonts.ui.fonts.FontStyleVariant
import dev.iamqwert.fonts.ui.fonts.fontStyleDisplayName
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BagScreen(
    viewModel: BagViewModel,
    onBack: () -> Unit,
    onOpenFontDetail: (String) -> Unit,
    onOpenIcon: (name: String, style: SymbolStyle) -> Unit,
) {
    val bag by viewModel.bagState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val isChinese = rememberIsChinese()
    val copiedMsg = stringResource(R.string.copied)

    val webLink = remember(bag) { CodeGenerators.bagWebLink(bag) }
    val cssImport = remember(bag) { CodeGenerators.bagCssImport(bag) }
    val composeBundle = remember(bag) { CodeGenerators.bagComposeBundle(bag) }

    val showCopied: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMsg)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.selection_bag)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (!bag.isEmpty) {
                        IconButton(onClick = { FileExporter.shareText(context, "Google Fonts", webLink) }) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.share))
                        }
                        IconButton(onClick = viewModel::clearAll) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = stringResource(R.string.clear_bag))
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        if (bag.isEmpty) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                    Text(
                        text = stringResource(R.string.bag_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.bag_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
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
                if (bag.fonts.isNotEmpty()) {
                    item(key = "fonts_header") {
                        Text(
                            text = stringResource(R.string.bag_fonts_section, bag.fonts.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                    items(bag.fonts, key = { it.id }) { font ->
                        val variants = remember(font.selectedVariants, font.selectedWeight) {
                            sortBagVariants(font.effectiveVariants())
                        }
                        Surface(
                            onClick = { onOpenFontDetail(font.family) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    FontPreviewText(
                                        family = font.family,
                                        text = "Aa",
                                        typefaceCache = viewModel.typefaceCache,
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        useMenuSubset = true,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = font.family,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.sharedFontTitle(font.family),
                                        )
                                        Text(
                                            text = "${font.category} · ${stringResource(R.string.detail_styles_count, variants.size)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.removeFont(font.family) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.remove_from_bag))
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    variants.forEach { token ->
                                        val isItalic = token.endsWith("i")
                                        val weight = token.removeSuffix("i").toIntOrNull() ?: font.selectedWeight
                                        val variant = FontStyleVariant(raw = token, weight = weight, italic = isItalic)
                                        InputChip(
                                            selected = true,
                                            onClick = { viewModel.removeFontVariant(font.family, token) },
                                            label = {
                                                Text(
                                                    text = fontStyleDisplayName(variant, isChinese),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = stringResource(R.string.remove_from_bag),
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            },
                                            shape = CircleShape,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (bag.icons.isNotEmpty()) {
                    item(key = "icons_header") {
                        Text(
                            text = stringResource(R.string.bag_icons_section, bag.icons.size),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                    }
                    items(bag.icons, key = { it.id }) { icon ->
                        Surface(
                            onClick = { onOpenIcon(icon.name, icon.style) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                SymbolGlyph(
                                    glyph = icon.glyph,
                                    style = icon.style,
                                    axes = icon.axes,
                                    typefaceCache = viewModel.typefaceCache,
                                    size = 30.dp,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    fallbackLabel = icon.name,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(icon.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${icon.style.displayName} · U+${icon.codepointHex}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { viewModel.removeIcon(icon.name, icon.style) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.remove_from_bag))
                                }
                            }
                        }
                    }
                }

                if (webLink.isNotBlank() || composeBundle.isNotBlank()) {
                    item(key = "embed_code_header") {
                        Text(
                            text = stringResource(R.string.bag_embed_code),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        )
                    }
                    if (webLink.isNotBlank()) {
                        item(key = "embed_web_link") {
                            CodeSnippetCard(
                                title = stringResource(R.string.code_web_link),
                                code = webLink,
                                onCopy = {
                                    FileExporter.copyText(context, "Google Fonts Link", it)
                                    showCopied()
                                },
                            )
                        }
                    }
                    if (cssImport.isNotBlank()) {
                        item(key = "embed_css_import") {
                            CodeSnippetCard(
                                title = stringResource(R.string.code_css_import),
                                code = cssImport,
                                onCopy = {
                                    FileExporter.copyText(context, "Google Fonts Import", it)
                                    showCopied()
                                },
                            )
                        }
                    }
                    if (composeBundle.isNotBlank()) {
                        item(key = "embed_compose") {
                            CodeSnippetCard(
                                title = stringResource(R.string.code_compose),
                                code = composeBundle,
                                onCopy = {
                                    FileExporter.copyText(context, "Google Fonts Compose", it)
                                    showCopied()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
