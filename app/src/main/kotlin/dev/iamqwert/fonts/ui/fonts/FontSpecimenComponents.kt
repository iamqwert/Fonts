package dev.iamqwert.fonts.ui.fonts

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RemoveShoppingCart
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.FontFamilyItem
import java.io.File
import java.util.Locale

private const val INITIAL_VISIBLE_STYLES = 6
private const val GLYPH_GRID_COLUMNS = 6

@Immutable
internal data class FontStyleVariant(
    val raw: String,
    val weight: Int,
    val italic: Boolean,
)

internal enum class GlyphCategory {
    UPPERCASE,
    LOWERCASE,
    NUMERALS,
    PUNCTUATION,
    CURRENCY,
    ACCENTED,
}

internal fun parseFontStyleVariants(variants: List<String>): List<FontStyleVariant> {
    val parsed = variants.mapNotNull { raw ->
        val token = raw.trim().lowercase(Locale.ROOT)
        if (token.isEmpty()) return@mapNotNull null
        when (token) {
            "regular" -> FontStyleVariant(raw = raw, weight = 400, italic = false)
            "italic" -> FontStyleVariant(raw = raw, weight = 400, italic = true)
            else -> {
                val isItalic = token.endsWith("italic") || token.endsWith("i")
                val weightDigits = token.removeSuffix("italic").removeSuffix("i")
                val weight = weightDigits.toIntOrNull() ?: return@mapNotNull null
                FontStyleVariant(raw = raw, weight = weight, italic = isItalic)
            }
        }
    }
    val deduped = parsed.distinctBy { it.weight to it.italic }
    if (deduped.isEmpty()) {
        return listOf(FontStyleVariant(raw = "400", weight = 400, italic = false))
    }
    return deduped.sortedWith(compareBy<FontStyleVariant>({ it.weight }, { it.italic }))
}

internal fun fontStyleDisplayName(variant: FontStyleVariant, isChinese: Boolean): String {
    val weightName = if (isChinese) {
        when (variant.weight) {
            100 -> "极细 100"
            200 -> "特细 200"
            300 -> "细体 300"
            400 -> "常规 400"
            500 -> "中等 500"
            600 -> "半粗 600"
            700 -> "粗体 700"
            800 -> "特粗 800"
            900 -> "黑体 900"
            else -> "字重 ${variant.weight}"
        }
    } else {
        when (variant.weight) {
            100 -> "Thin 100"
            200 -> "ExtraLight 200"
            300 -> "Light 300"
            400 -> "Regular 400"
            500 -> "Medium 500"
            600 -> "SemiBold 600"
            700 -> "Bold 700"
            800 -> "ExtraBold 800"
            900 -> "Black 900"
            else -> "Weight ${variant.weight}"
        }
    }
    return if (variant.italic) {
        if (isChinese) "$weightName 斜体" else "$weightName Italic"
    } else {
        weightName
    }
}

internal fun glyphsForCategory(category: GlyphCategory): List<String> = when (category) {
    GlyphCategory.UPPERCASE -> ('A'..'Z').map { it.toString() }
    GlyphCategory.LOWERCASE -> ('a'..'z').map { it.toString() }
    GlyphCategory.NUMERALS -> ('0'..'9').map { it.toString() } + listOf("¼", "½", "¾", "‰")
    GlyphCategory.PUNCTUATION -> listOf(
        ".", ",", ";", ":", "!", "?", "'", "\"", "(", ")", "-", "–", "—",
        "/", "\\", "&", "@", "#", "%", "*", "+", "×", "÷", "=", "±", "<", ">",
        "[", "]", "{", "}", "~", "^", "_",
    )
    GlyphCategory.CURRENCY -> listOf("$", "€", "£", "¥", "¢", "₹", "₩", "₽", "฿", "₫")
    GlyphCategory.ACCENTED -> listOf(
        "À", "Á", "Â", "Ã", "Ä", "Å", "Æ", "Ç", "È", "É", "Ê", "Ë",
        "Ì", "Í", "Î", "Ï", "Ñ", "Ò", "Ó", "Ô", "Õ", "Ö", "Ø", "Ù",
        "Ú", "Û", "Ü", "Ý", "ß", "à", "á", "â", "ã", "ä", "å", "æ",
        "ç", "è", "é", "ê", "ë", "ì", "í", "î", "ï", "ñ", "ò", "ó",
        "ô", "õ", "ö", "ø", "ù", "ú", "û", "ü", "ý", "ÿ",
    )
}

internal fun formatUnicodeCodePoint(glyph: String): String {
    if (glyph.isEmpty()) return ""
    val codePoint = glyph.codePointAt(0)
    return String.format(Locale.US, "U+%04X", codePoint)
}

internal fun glyphUnicodeName(glyph: String): String {
    if (glyph.isEmpty()) return ""
    val codePoint = glyph.codePointAt(0)
    val rawName = Character.getName(codePoint) ?: return formatUnicodeCodePoint(glyph)
    return rawName
        .lowercase(Locale.US)
        .split(' ')
        .joinToString(" ") { part ->
            part.replaceFirstChar { ch -> ch.titlecase(Locale.US) }
        }
}

@Composable
internal fun FontStylesWaterfallCard(
    family: FontFamilyItem,
    sampleText: String,
    loadedFile: File?,
    baseAxes: Map<String, Float>,
    selectedVariant: FontStyleVariant?,
    selectedBagVariants: Set<String>,
    typefaceCache: TypefaceCache,
    isChinese: Boolean,
    onSelectVariant: (FontStyleVariant) -> Unit,
    onToggleVariantInBag: (FontStyleVariant) -> Unit,
) {
    val variants = remember(family.family, family.variants) {
        parseFontStyleVariants(family.variants)
    }
    var expanded by remember(family.family) { mutableStateOf(false) }
    val visibleVariants = if (expanded || variants.size <= INITIAL_VISIBLE_STYLES) {
        variants
    } else {
        variants.take(INITIAL_VISIBLE_STYLES)
    }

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
                Text(
                    text = stringResource(R.string.detail_styles),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.detail_styles_count, variants.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            visibleVariants.forEach { variant ->
                val normalizedKey = if (variant.italic) "${variant.weight}i" else variant.weight.toString()
                StyleWaterfallRow(
                    family = family,
                    variant = variant,
                    sampleText = sampleText,
                    loadedFile = loadedFile,
                    baseAxes = baseAxes,
                    isSelected = selectedVariant == variant,
                    inBag = selectedBagVariants.contains(normalizedKey),
                    typefaceCache = typefaceCache,
                    isChinese = isChinese,
                    onClick = { onSelectVariant(variant) },
                    onToggleBag = { onToggleVariantInBag(variant) },
                )
            }

            if (variants.size > INITIAL_VISIBLE_STYLES) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = if (expanded) {
                                stringResource(R.string.collapse)
                            } else {
                                stringResource(R.string.expand_all_count, variants.size)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleWaterfallRow(
    family: FontFamilyItem,
    variant: FontStyleVariant,
    sampleText: String,
    loadedFile: File?,
    baseAxes: Map<String, Float>,
    isSelected: Boolean,
    inBag: Boolean,
    typefaceCache: TypefaceCache,
    isChinese: Boolean,
    onClick: () -> Unit,
    onToggleBag: () -> Unit,
) {
    var rowTypeface by remember(family.family, variant.weight, variant.italic) {
        mutableStateOf<Typeface?>(null)
    }

    val italAxis = remember(family.axes) {
        family.axes.firstOrNull { it.tag.equals("ital", ignoreCase = true) }
    }
    val slntAxis = remember(family.axes) {
        family.axes.firstOrNull { it.tag.equals("slnt", ignoreCase = true) }
    }
    val wghtAxis = remember(family.axes) { family.weightAxis() }
    val canSynthesizeFromVariable = loadedFile != null &&
        family.isVariable &&
        wghtAxis != null &&
        (!variant.italic || italAxis != null || slntAxis != null)

    LaunchedEffect(family.family, variant.weight, variant.italic, loadedFile, baseAxes, canSynthesizeFromVariable) {
        rowTypeface = if (canSynthesizeFromVariable) {
            val axes = buildMap {
                putAll(baseAxes)
                put(wghtAxis.tag, variant.weight.toFloat().coerceIn(wghtAxis.min, wghtAxis.max))
                if (variant.italic) {
                    if (italAxis != null) {
                        put(italAxis.tag, italAxis.max)
                    } else if (slntAxis != null) {
                        put(slntAxis.tag, slntAxis.min)
                    }
                } else {
                    if (italAxis != null) put(italAxis.tag, italAxis.min)
                    if (slntAxis != null) put(slntAxis.tag, slntAxis.defaultValue)
                }
            }
            typefaceCache.buildVariationTypeface(loadedFile, axes)
        } else {
            typefaceCache.getStyleTypeface(
                family = family,
                weight = variant.weight,
                italic = variant.italic,
            )
        }
    }

    val composedRowFamily = remember(rowTypeface) {
        rowTypeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = fontStyleDisplayName(variant, isChinese),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    if (isSelected) {
                        Text(
                            text = stringResource(R.string.detail_style_active),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBag,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (inBag) Icons.Rounded.RemoveShoppingCart else Icons.Rounded.AddShoppingCart,
                        contentDescription = stringResource(if (inBag) R.string.remove_from_bag else R.string.add_to_bag),
                        tint = if (inBag) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = sampleText,
                fontFamily = composedRowFamily,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun FontGlyphsCard(
    activeTypeface: Typeface?,
    composedFamily: FontFamily,
    onCopyGlyph: (String) -> Unit,
) {
    val categoryGlyphs = remember(activeTypeface) {
        val paint = activeTypeface?.let { tf -> Paint().apply { typeface = tf } }
        GlyphCategory.entries.associateWith { category ->
            val all = glyphsForCategory(category)
            if (paint == null) all else all.filter { paint.hasGlyph(it) }
        }.filterValues { it.isNotEmpty() }
    }

    if (categoryGlyphs.isEmpty()) return

    val availableCategories = remember(categoryGlyphs) { categoryGlyphs.keys.toList() }
    var selectedCategory by remember(availableCategories) {
        mutableStateOf(availableCategories.first())
    }
    val currentGlyphs = categoryGlyphs[selectedCategory].orEmpty()
    var selectedGlyph by remember(selectedCategory, currentGlyphs) {
        mutableStateOf(currentGlyphs.firstOrNull().orEmpty())
    }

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
                text = stringResource(R.string.detail_glyphs),
                style = MaterialTheme.typography.titleSmall,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                availableCategories.forEach { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                        label = { Text(glyphCategoryLabel(category)) },
                        shape = CircleShape,
                    )
                }
            }

            if (selectedGlyph.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = selectedGlyph,
                                    fontFamily = composedFamily,
                                    fontSize = 36.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = formatUnicodeCodePoint(selectedGlyph),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = glyphUnicodeName(selectedGlyph),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        FilledTonalIconButton(onClick = { onCopyGlyph(selectedGlyph) }) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.detail_copy_glyph),
                            )
                        }
                    }
                }
            }

            val rows = remember(currentGlyphs) { currentGlyphs.chunked(GLYPH_GRID_COLUMNS) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { rowGlyphs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowGlyphs.forEach { glyph ->
                            val isSelected = glyph == selectedGlyph
                            Surface(
                                onClick = {
                                    if (isSelected) {
                                        onCopyGlyph(glyph)
                                    } else {
                                        selectedGlyph = glyph
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = glyph,
                                        fontFamily = composedFamily,
                                        fontSize = 20.sp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                            }
                        }
                        repeat(GLYPH_GRID_COLUMNS - rowGlyphs.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun glyphCategoryLabel(category: GlyphCategory): String = when (category) {
    GlyphCategory.UPPERCASE -> stringResource(R.string.glyph_cat_uppercase)
    GlyphCategory.LOWERCASE -> stringResource(R.string.glyph_cat_lowercase)
    GlyphCategory.NUMERALS -> stringResource(R.string.glyph_cat_numerals)
    GlyphCategory.PUNCTUATION -> stringResource(R.string.glyph_cat_punctuation)
    GlyphCategory.CURRENCY -> stringResource(R.string.glyph_cat_currency)
    GlyphCategory.ACCENTED -> stringResource(R.string.glyph_cat_accented)
}
