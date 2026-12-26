package dev.iamqwert.fonts.ui.fonts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontTagGroup
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
internal fun FontFiltersSheet(
    state: FontsUiState,
    onToggleCategory: (String) -> Unit,
    onToggleStroke: (String) -> Unit,
    onToggleAxis: (String) -> Unit,
    onToggleTag: (String) -> Unit,
    onSelectSubset: (String?) -> Unit,
    onToggleVariable: (Boolean) -> Unit,
    onToggleColor: (Boolean) -> Unit,
    onToggleItalic: (Boolean) -> Unit,
    onToggleNoto: (Boolean) -> Unit,
    onMinStylesChange: (Int) -> Unit,
    onMinThicknessChange: (Int) -> Unit,
    onMinSlantChange: (Int) -> Unit,
    onMinWidthChange: (Int) -> Unit,
    onSelectSort: (FontSortOrder) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0.dp) },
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
            // Header with live count & reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(stringResource(R.string.filter), style = MaterialTheme.typography.headlineSmall)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${state.families.size} / ${state.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                TextButton(
                    onClick = onClearAll,
                    enabled = state.filter.activeFilterCount > 0,
                ) {
                    Text(stringResource(R.string.reset))
                }
            }

            // Sort — M3E Connected Toggle Group
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.sort), style = MaterialTheme.typography.titleSmall)
                val sortOptions = listOf(
                    FontSortOrder.TRENDING to R.string.sort_trending,
                    FontSortOrder.POPULAR to R.string.sort_popular,
                    FontSortOrder.NEWEST to R.string.sort_newest,
                    FontSortOrder.ALPHA to R.string.sort_alpha,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    sortOptions.forEachIndexed { index, (order, labelRes) ->
                        val selected = state.filter.sortOrder == order
                        ToggleButton(
                            checked = selected,
                            onCheckedChange = { if (!selected) onSelectSort(order) },
                            modifier = Modifier
                                .weight(1f)
                                .semantics { role = Role.RadioButton },
                            shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                sortOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            val isChinese = rememberIsChinese()

            // Quick boolean feature chips (compact replacement for 4 full-width switches)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                QuickToggleChip(
                    label = stringResource(R.string.variable_only),
                    selected = state.filter.variableOnly,
                    onClick = { onToggleVariable(!state.filter.variableOnly) },
                )
                QuickToggleChip(
                    label = stringResource(R.string.color_only),
                    selected = state.filter.colorOnly,
                    onClick = { onToggleColor(!state.filter.colorOnly) },
                )
                QuickToggleChip(
                    label = stringResource(R.string.italic_only),
                    selected = state.filter.hasItalicOnly,
                    onClick = { onToggleItalic(!state.filter.hasItalicOnly) },
                )
                QuickToggleChip(
                    label = stringResource(R.string.noto_only),
                    selected = state.filter.notoOnly,
                    onClick = { onToggleNoto(!state.filter.notoOnly) },
                )
            }

            // Classification (Category)
            CollapsibleFilterSection(title = stringResource(R.string.category)) {
                state.availableCategories.forEach { cat ->
                    FilterTile(
                        label = fontCategoryLabel(cat, isChinese),
                        selected = state.filter.selectedCategories.contains(cat),
                        onClick = { onToggleCategory(cat) },
                    )
                }
            }

            // Collapsible visual & style count sliders
            val activeSliderCount = (if (state.filter.minStyles > 1) 1 else 0) +
                (if (state.filter.minThickness > 0) 1 else 0) +
                (if (state.filter.minSlant > 0) 1 else 0) +
                (if (state.filter.minWidth > 0) 1 else 0)
            var slidersExpanded by remember { mutableStateOf(activeSliderCount > 0) }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { slidersExpanded = !slidersExpanded }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.font_properties),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (activeSliderCount > 0) {
                                    stringResource(R.string.filter_sliders_active, activeSliderCount)
                                } else {
                                    stringResource(R.string.min_styles_any)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (activeSliderCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Icon(
                                imageVector = if (slidersExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = stringResource(if (slidersExpanded) R.string.collapse else R.string.expand),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (slidersExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterSliderRow(
                                label = stringResource(R.string.min_styles),
                                valueLabel = if (state.filter.minStyles <= 1) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.min_styles_value, state.filter.minStyles)
                                },
                                value = state.filter.minStyles.toFloat(),
                                onValueChange = { onMinStylesChange(it.roundToInt()) },
                                valueRange = 1f..18f,
                            )
                            FilterSliderRow(
                                label = stringResource(R.string.filter_thickness),
                                valueLabel = if (state.filter.minThickness <= 0) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.property_level_value, state.filter.minThickness)
                                },
                                value = state.filter.minThickness.toFloat(),
                                onValueChange = { onMinThicknessChange(it.roundToInt()) },
                                valueRange = 0f..10f,
                                steps = 9,
                            )
                            FilterSliderRow(
                                label = stringResource(R.string.filter_slant),
                                valueLabel = if (state.filter.minSlant <= 0) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.property_level_value, state.filter.minSlant)
                                },
                                value = state.filter.minSlant.toFloat(),
                                onValueChange = { onMinSlantChange(it.roundToInt()) },
                                valueRange = 0f..10f,
                                steps = 9,
                            )
                            FilterSliderRow(
                                label = stringResource(R.string.filter_width),
                                valueLabel = if (state.filter.minWidth <= 0) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.property_level_value, state.filter.minWidth)
                                },
                                value = state.filter.minWidth.toFloat(),
                                onValueChange = { onMinWidthChange(it.roundToInt()) },
                                valueRange = 0f..10f,
                                steps = 9,
                            )
                        }
                    }
                }
            }

            // Decorative Stroke
            if (state.availableStrokes.isNotEmpty()) {
                CollapsibleFilterSection(title = stringResource(R.string.decorative_stroke)) {
                    state.availableStrokes.forEach { stroke ->
                        FilterTile(
                            label = fontStrokeLabel(stroke, isChinese),
                            selected = state.filter.selectedStrokes.contains(stroke),
                            onClick = { onToggleStroke(stroke) },
                        )
                    }
                }
            }

            // Variable Axes Filter
            if (state.availableAxes.isNotEmpty()) {
                CollapsibleFilterSection(title = stringResource(R.string.filter_axes)) {
                    state.availableAxes.forEach { axis ->
                        FilterTile(
                            label = fontAxisDisplayName(axis.tag, axis.displayName, isChinese),
                            selected = state.filter.selectedAxes.contains(axis.tag),
                            onClick = { onToggleAxis(axis.tag) },
                        )
                    }
                }
            }

            // Semantic Tag Groups (Feeling / Appearance / Calligraphy / Serif / Sans Serif / Seasonal)
            FontTagGroup.entries.forEach { group ->
                val groupTags = state.availableTagGroups[group].orEmpty()
                if (groupTags.isNotEmpty()) {
                    val titleRes = when (group) {
                        FontTagGroup.FEELING -> R.string.filter_feeling
                        FontTagGroup.APPEARANCE -> R.string.filter_appearance
                        FontTagGroup.CALLIGRAPHY -> R.string.filter_calligraphy
                        FontTagGroup.SERIF -> R.string.filter_serif_style
                        FontTagGroup.SANS -> R.string.filter_sans_style
                        FontTagGroup.SEASONAL -> R.string.filter_seasonal
                    }
                    CollapsibleFilterSection(title = stringResource(titleRes)) {
                        groupTags.forEach { tagPath ->
                            FilterTile(
                                label = fontSemanticTagLabel(tagPath, isChinese),
                                selected = state.filter.selectedTags.contains(tagPath),
                                onClick = { onToggleTag(tagPath) },
                            )
                        }
                    }
                }
            }

            // Language / Writing System
            CollapsibleFilterSection(title = stringResource(R.string.writing_system)) {
                FilterTile(
                    label = stringResource(R.string.all_categories),
                    selected = state.filter.selectedSubset == null,
                    onClick = { onSelectSubset(null) },
                )
                state.availableSubsets.forEach { sub ->
                    FilterTile(
                        label = subsetDisplayName(sub, isChinese),
                        selected = state.filter.selectedSubset == sub,
                        onClick = { onSelectSubset(sub) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CollapsibleFilterSection(
    title: String,
    collapsedMaxLines: Int = 2,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var hasOverflow by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (hasOverflow) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = stringResource(if (expanded) R.string.collapse else R.string.expand),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(Modifier.size(2.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        CollapsibleChipFlowRow(
            collapsedMaxLines = collapsedMaxLines,
            expanded = expanded,
            horizontalSpacing = 6.dp,
            verticalSpacing = 6.dp,
            onOverflowChanged = { overflow ->
                if (hasOverflow != overflow) {
                    hasOverflow = overflow
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            content = content,
        )
    }
}

@Composable
private fun CollapsibleChipFlowRow(
    collapsedMaxLines: Int,
    expanded: Boolean,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    onOverflowChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = modifier,
    ) { measurables, constraints ->
        val hSpacingPx = horizontalSpacing.roundToPx()
        val vSpacingPx = verticalSpacing.roundToPx()
        val maxWidth = constraints.maxWidth
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)

        val rows = mutableListOf<MutableList<Placeable>>()
        val rowHeights = mutableListOf<Int>()
        var currentRow = mutableListOf<Placeable>()
        var currentRowWidth = 0
        var currentRowHeight = 0

        measurables.forEach { measurable ->
            val placeable = measurable.measure(childConstraints)
            val neededWidth = if (currentRow.isEmpty()) placeable.width else currentRowWidth + hSpacingPx + placeable.width
            if (currentRow.isNotEmpty() && neededWidth > maxWidth) {
                rows.add(currentRow)
                rowHeights.add(currentRowHeight)
                currentRow = mutableListOf(placeable)
                currentRowWidth = placeable.width
                currentRowHeight = placeable.height
            } else {
                currentRow.add(placeable)
                currentRowWidth = neededWidth
                currentRowHeight = maxOf(currentRowHeight, placeable.height)
            }
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
            rowHeights.add(currentRowHeight)
        }

        val overflow = rows.size > collapsedMaxLines
        onOverflowChanged(overflow)

        val visibleRowCount = if (expanded) rows.size else minOf(rows.size, collapsedMaxLines)
        val totalHeight = if (visibleRowCount == 0) {
            0
        } else {
            rowHeights.take(visibleRowCount).sum() + vSpacingPx * (visibleRowCount - 1)
        }

        layout(width = maxWidth, height = totalHeight) {
            var y = 0
            for (rowIndex in 0 until visibleRowCount) {
                var x = 0
                rows[rowIndex].forEach { placeable ->
                    placeable.placeRelative(x = x, y = y)
                    x += placeable.width + hSpacingPx
                }
                y += rowHeights[rowIndex] + vSpacingPx
            }
        }
    }
}

@Composable
private fun QuickToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        shape = CircleShape,
    )
}

@Composable
private fun FilterTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun FilterSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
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
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        ExpressiveSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
        )
    }
}

internal fun fontCategoryLabel(category: String, isChinese: Boolean): String {
    if (!isChinese) return category
    return when (category.trim().lowercase(Locale.US)) {
        "sans serif" -> "无衬线"
        "serif" -> "衬线"
        "display" -> "展示"
        "handwriting" -> "手写"
        "monospace" -> "等宽"
        "symbols" -> "符号"
        else -> category
    }
}

internal fun fontStrokeLabel(stroke: String, isChinese: Boolean): String {
    if (!isChinese) return stroke
    return when (stroke.trim().lowercase(Locale.US)) {
        "sans serif" -> "无衬线笔画"
        "serif" -> "衬线笔画"
        "slab serif" -> "粗衬线"
        else -> stroke
    }
}

internal fun subsetDisplayName(subset: String, isChinese: Boolean): String {
    if (isChinese) {
        return when (subset) {
            "latin" -> "拉丁文"
            "latin-ext" -> "拉丁文扩展"
            "chinese-simplified" -> "简体中文"
            "chinese-traditional" -> "繁体中文"
            "chinese-hongkong" -> "香港繁体"
            "japanese" -> "日文"
            "korean" -> "韩文"
            "cyrillic" -> "西里尔文"
            "cyrillic-ext" -> "西里尔文扩展"
            "greek" -> "希腊文"
            "greek-ext" -> "希腊文扩展"
            "arabic" -> "阿拉伯文"
            "hebrew" -> "希伯来文"
            "devanagari" -> "天城文"
            "thai" -> "泰文"
            "vietnamese" -> "越南文"
            "bengali" -> "孟加拉文"
            "tamil" -> "泰米尔文"
            "telugu" -> "泰卢固文"
            "malayalam" -> "马拉雅拉姆文"
            "kannada" -> "卡纳达文"
            "gujarati" -> "古吉拉特文"
            "gurmukhi" -> "古尔穆基文"
            "oriya" -> "奥里亚文"
            "sinhala" -> "僧伽罗文"
            "khmer" -> "高棉文"
            "myanmar" -> "缅甸文"
            "lao" -> "老挝文"
            "tibetan" -> "藏文"
            "georgian" -> "格鲁吉亚文"
            "armenian" -> "亚美尼亚文"
            "ethiopic" -> "埃塞俄比亚文"
            "cherokee" -> "切罗基文"
            "math" -> "数学符号"
            "music" -> "音乐符号"
            "symbols" -> "符号"
            "emoji" -> "表情符号"
            else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
        }
    }
    return when (subset) {
        "latin" -> "Latin"
        "latin-ext" -> "Latin Extended"
        "chinese-simplified" -> "Simplified Chinese"
        "chinese-traditional" -> "Traditional Chinese"
        "chinese-hongkong" -> "Traditional Chinese (HK)"
        "japanese" -> "Japanese"
        "korean" -> "Korean"
        "cyrillic" -> "Cyrillic"
        "cyrillic-ext" -> "Cyrillic Extended"
        "greek" -> "Greek"
        "greek-ext" -> "Greek Extended"
        "arabic" -> "Arabic"
        "hebrew" -> "Hebrew"
        "devanagari" -> "Devanagari"
        "thai" -> "Thai"
        "vietnamese" -> "Vietnamese"
        "bengali" -> "Bengali"
        "tamil" -> "Tamil"
        "telugu" -> "Telugu"
        "malayalam" -> "Malayalam"
        "kannada" -> "Kannada"
        "gujarati" -> "Gujarati"
        "gurmukhi" -> "Gurmukhi"
        "oriya" -> "Oriya"
        "sinhala" -> "Sinhala"
        "khmer" -> "Khmer"
        "myanmar" -> "Myanmar"
        "lao" -> "Lao"
        "tibetan" -> "Tibetan"
        "georgian" -> "Georgian"
        "armenian" -> "Armenian"
        "ethiopic" -> "Ethiopic"
        "cherokee" -> "Cherokee"
        "math" -> "Math"
        "music" -> "Music"
        "symbols" -> "Symbols"
        "emoji" -> "Emoji"
        else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }
}

internal fun fontAxisDisplayName(
    tag: String,
    fallbackDisplayName: String?,
    isChinese: Boolean,
): String {
    if (isChinese) {
        when (tag.trim()) {
            "wght" -> return "字重"
            "wdth" -> return "字宽"
            "slnt" -> return "倾斜"
            "ital" -> return "斜体"
            "opsz" -> return "光学尺寸"
            "GRAD" -> return "粗细微调"
            "FILL" -> return "填充"
            "ROND" -> return "圆角"
            "CASL" -> return "随性度"
            "CRSV" -> return "手写连笔"
            "MONO" -> return "等宽"
            "SOFT" -> return "柔和度"
            "WONK" -> return "趣味变形"
            "XTRA" -> return "字腔宽度"
            "XOPQ" -> return "竖画粗细"
            "YOPQ" -> return "横画粗细"
            "YTAS" -> return "升部高度"
            "YTDE" -> return "降部深度"
            "YTFI" -> return "数字高度"
            "YTLC" -> return "小写字高"
            "YTUC" -> return "大写字高"
            "SHRP" -> return "锐度"
            "FLAR" -> return "喇叭口"
            "VOLM" -> return "体积"
            "ELSH" -> return "笔画形态"
            "ELGR" -> return "笔画粗细"
            "SHLN" -> return "阴影线"
            "BNCE" -> return "弹跳感"
            "INFM" -> return "非正式度"
            "SPAC" -> return "间距"
            "HEXP" -> return "超宽展开"
            "MORF" -> return "形态变换"
            "BLED" -> return "墨晕"
            "SCAN" -> return "扫描线"
            "YEAR" -> return "年代"
            "EDPT" -> return "景深"
            "EHLT" -> return "高光"
        }
    }
    return fallbackDisplayName?.takeIf { it.isNotBlank() } ?: tag
}

internal fun fontSemanticTagLabel(tagPath: String, isChinese: Boolean): String {
    val rawName = tagPath.substringAfterLast('/').trim().ifBlank { tagPath }
    if (!isChinese) return rawName
    return when (rawName.lowercase(Locale.US)) {
        // Feeling (/Expressive/)
        "active" -> "活力"
        "artistic" -> "艺术"
        "awkward" -> "怪趣"
        "business" -> "商务"
        "calm" -> "沉静"
        "childlike" -> "童趣"
        "cute" -> "可爱"
        "exciting" -> "动感"
        "fancy" -> "华丽"
        "formal" -> "正式"
        "friendly" -> "亲切"
        "futuristic" -> "未来感"
        "happy" -> "欢快"
        "innovative" -> "创新"
        "loud" -> "张扬"
        "playful" -> "俏皮"
        "rugged" -> "粗犷"
        "serious" -> "严肃"
        "sophisticated" -> "精致"
        "stiff" -> "硬朗"
        "vintage" -> "复古"
        // Appearance (/Theme/)
        "3d" -> "立体"
        "art deco" -> "装饰艺术"
        "art nouveau" -> "新艺术"
        "blobby" -> "圆润气泡"
        "comic" -> "漫画"
        "distressed" -> "做旧"
        "dotted" -> "点阵"
        "engraved" -> "雕刻"
        "gothic" -> "哥特"
        "inline" -> "内嵌线"
        "outlined" -> "描边"
        "pixel" -> "像素"
        "retro" -> "怀旧"
        "rounded" -> "圆体"
        "shadow" -> "阴影"
        "stencil" -> "镂空模版"
        "techno" -> "科技感"
        "wacky" -> "搞怪"
        "western" -> "西部风"
        "woodtype" -> "木刻活字"
        // Calligraphy (/Script/)
        "blackletter" -> "哥特黑体"
        "brush" -> "毛笔刷"
        "calligraphic" -> "书法体"
        "cursive" -> "连笔草书"
        "formal script" -> "正式花体"
        "graffiti" -> "涂鸦"
        "handwritten" -> "手写体"
        "informal" -> "随性手写"
        "upright script" -> "直立手写"
        // Serif (/Serif/)
        "didone" -> "现代高对比"
        "fat face" -> "粗展示衬线"
        "humanist" -> "人文主义"
        "modern" -> "现代衬线"
        "old style" -> "旧式衬线"
        "old style garalde" -> "加拉德旧式"
        "old style venetian" -> "威尼斯旧式"
        "scotch" -> "苏格兰衬线"
        "slab" -> "粗衬线"
        "transitional" -> "过渡衬线"
        // Sans Serif (/Sans/)
        "geometric" -> "几何无衬线"
        "glyphic" -> "铭文无衬线"
        "grotesque" -> "古典无衬线"
        "neo grotesque" -> "新古典无衬线"
        "superellipse" -> "超椭圆"
        // Seasonal (/Seasonal/)
        "autumn" -> "秋季"
        "christmas" -> "圣诞"
        "diwali" -> "排灯节"
        "halloween" -> "万圣节"
        "holi" -> "洒红节"
        "lunar new year" -> "农历新年"
        "spring" -> "春季"
        "summer" -> "夏季"
        "valentine" -> "情人节"
        "winter" -> "冬季"
        else -> rawName
    }
}
