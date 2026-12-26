package dev.iamqwert.fonts.ui.fonts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.ui.components.ExpressiveSlider
import dev.iamqwert.fonts.ui.components.rememberIsChinese
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun FontFiltersSheet(
    state: FontsUiState,
    onToggleCategory: (String) -> Unit,
    onToggleStroke: (String) -> Unit,
    onToggleAxis: (String) -> Unit,
    onSelectSubset: (String?) -> Unit,
    onToggleVariable: (Boolean) -> Unit,
    onToggleItalic: (Boolean) -> Unit,
    onToggleNoto: (Boolean) -> Unit,
    onMinStylesChange: (Int) -> Unit,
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

            // Properties & Technology card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.font_properties),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                    FilterSwitchRow(
                        label = stringResource(R.string.variable_only),
                        checked = state.filter.variableOnly,
                        onCheckedChange = onToggleVariable,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    FilterSwitchRow(
                        label = stringResource(R.string.italic_only),
                        checked = state.filter.hasItalicOnly,
                        onCheckedChange = onToggleItalic,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    FilterSwitchRow(
                        label = stringResource(R.string.noto_only),
                        checked = state.filter.notoOnly,
                        onCheckedChange = onToggleNoto,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.min_styles),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (state.filter.minStyles <= 1) {
                                    stringResource(R.string.min_styles_any)
                                } else {
                                    stringResource(R.string.min_styles_value, state.filter.minStyles)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        ExpressiveSlider(
                            value = state.filter.minStyles.toFloat(),
                            onValueChange = { onMinStylesChange(it.roundToInt()) },
                            valueRange = 1f..18f,
                        )
                    }
                }
            }

            val isChinese = rememberIsChinese()

            // Classification (Category)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.availableCategories.forEach { cat ->
                        FilterTile(
                            label = fontCategoryLabel(cat, isChinese),
                            selected = state.filter.selectedCategories.contains(cat),
                            onClick = { onToggleCategory(cat) },
                        )
                    }
                }
            }

            // Decorative Stroke
            if (state.availableStrokes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.decorative_stroke), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.availableStrokes.forEach { stroke ->
                            FilterTile(
                                label = fontStrokeLabel(stroke, isChinese),
                                selected = state.filter.selectedStrokes.contains(stroke),
                                onClick = { onToggleStroke(stroke) },
                            )
                        }
                    }
                }
            }

            // Variable Axes Filter
            if (state.availableAxes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.filter_axes), style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.availableAxes.forEach { axis ->
                            val label = if (axis.displayName.equals(axis.tag, ignoreCase = true)) {
                                axis.tag
                            } else {
                                "${axis.tag} · ${axis.displayName}"
                            }
                            FilterTile(
                                label = label,
                                selected = state.filter.selectedAxes.contains(axis.tag),
                                onClick = { onToggleAxis(axis.tag) },
                            )
                        }
                    }
                }
            }

            // Language / Writing System
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.writing_system), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
}

@Composable
private fun FilterSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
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

internal fun fontCategoryLabel(category: String, isChinese: Boolean): String {
    if (!isChinese) return category
    return when (category.trim().lowercase(Locale.US)) {
        "sans serif" -> "无衬线"
        "serif" -> "衬线"
        "display" -> "展示"
        "handwriting" -> "手写"
        "monospace" -> "等宽"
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
            "japanese" -> "日文"
            "korean" -> "韩文"
            "cyrillic" -> "西里尔文"
            "greek" -> "希腊文"
            "arabic" -> "阿拉伯文"
            "hebrew" -> "希伯来文"
            "devanagari" -> "天城文"
            "thai" -> "泰文"
            "vietnamese" -> "越南文"
            "bengali" -> "孟加拉文"
            "tamil" -> "泰米尔文"
            else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
        }
    }
    return when (subset) {
        "latin" -> "Latin"
        "latin-ext" -> "Latin Extended"
        "chinese-simplified" -> "Simplified Chinese"
        "chinese-traditional" -> "Traditional Chinese"
        "japanese" -> "Japanese"
        "korean" -> "Korean"
        "cyrillic" -> "Cyrillic"
        "greek" -> "Greek"
        "arabic" -> "Arabic"
        "hebrew" -> "Hebrew"
        "devanagari" -> "Devanagari"
        "thai" -> "Thai"
        "vietnamese" -> "Vietnamese"
        "bengali" -> "Bengali"
        "tamil" -> "Tamil"
        else -> subset.replace('-', ' ').replaceFirstChar { it.uppercase() }
    }
}
