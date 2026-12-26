package dev.iamqwert.fonts.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class FontAxis(
    val tag: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float,
)

@Immutable
@Serializable
data class AxisRegistryEntry(
    val tag: String,
    val displayName: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float,
    val description: String = "",
)

enum class FontTagGroup(val prefix: String) {
    FEELING("/Expressive/"),
    APPEARANCE("/Theme/"),
    CALLIGRAPHY("/Script/"),
    SERIF("/Serif/"),
    SANS("/Sans/"),
    SEASONAL("/Seasonal/"),
    ;

    companion object {
        fun fromTagPath(tagPath: String): FontTagGroup? =
            entries.firstOrNull { tagPath.startsWith(it.prefix) }
    }
}

@Immutable
@Serializable
data class FontFamilyItem(
    val family: String,
    val displayName: String? = null,
    val category: String = "Sans Serif",
    val classifications: List<String> = emptyList(),
    val stroke: String = "",
    val colorCapabilities: List<String> = emptyList(),
    val thickness: Int? = null,
    val slant: Int? = null,
    val width: Int? = null,
    val tags: List<String> = emptyList(),
    val sizeBytes: Long = 0L,
    val subsets: List<String> = emptyList(),
    val variants: List<String> = listOf("400"),
    val axes: List<FontAxis> = emptyList(),
    val designers: List<String> = emptyList(),
    val lastModified: String = "",
    val dateAdded: String = "",
    val popularity: Int = Int.MAX_VALUE,
    val trending: Int = Int.MAX_VALUE,
    val defaultSort: Int = Int.MAX_VALUE,
    val isNoto: Boolean = false,
    val isOpenSource: Boolean = true,
) {
    val label: String get() = displayName?.takeIf { it.isNotBlank() } ?: family
    val isVariable: Boolean get() = axes.isNotEmpty()
    val isColor: Boolean get() = colorCapabilities.isNotEmpty()
    val hasItalic: Boolean get() = variants.any { it.endsWith("i") }

    fun matchesCategory(target: String): Boolean =
        category.equals(target, ignoreCase = true) ||
            classifications.any { it.equals(target, ignoreCase = true) }
    val weights: List<Int>
        get() = variants
            .mapNotNull { it.removeSuffix("i").toIntOrNull() }
            .distinct()
            .sorted()
            .ifEmpty { listOf(400) }

    fun weightAxis(): FontAxis? = axes.firstOrNull { it.tag.equals("wght", ignoreCase = true) }

    fun nearestWeight(target: Int): Int =
        weights.minByOrNull { kotlin.math.abs(it - target) } ?: 400
}

enum class CompareLayoutMode {
    SIDE_BY_SIDE,
    STACKED,
}

@Immutable
@Serializable
data class FontsCatalogPayload(
    val axisRegistry: List<AxisRegistryEntry> = emptyList(),
    val families: List<FontFamilyItem> = emptyList(),
    val fetchedAtMillis: Long = 0L,
)

enum class FontSortOrder {
    TRENDING,
    POPULAR,
    NEWEST,
    ALPHA,
}

enum class FontViewMode {
    LIST,
    GRID,
    PREVIEW,
}

enum class FontPreviewPreset {
    CUSTOM,
    SENTENCE,
    PARAGRAPH,
    ALPHABET,
    NUMERALS,
}

@Immutable
data class FontFilterState(
    val query: String = "",
    val selectedCategories: Set<String> = emptySet(),
    val selectedStrokes: Set<String> = emptySet(),
    val selectedAxes: Set<String> = emptySet(),
    val selectedTags: Set<String> = emptySet(),
    val selectedSubset: String? = null,
    val variableOnly: Boolean = false,
    val colorOnly: Boolean = false,
    val hasItalicOnly: Boolean = false,
    val notoOnly: Boolean = false,
    val minStyles: Int = 1,
    val minThickness: Int = 0,
    val minSlant: Int = 0,
    val minWidth: Int = 0,
    val sortOrder: FontSortOrder = FontSortOrder.TRENDING,
    val viewMode: FontViewMode = FontViewMode.PREVIEW,
    val previewPreset: FontPreviewPreset = FontPreviewPreset.SENTENCE,
    val previewText: String = "",
    val previewSizeSp: Float = 28f,
) {
    val activeFilterCount: Int
        get() = selectedCategories.size +
            selectedStrokes.size +
            selectedAxes.size +
            selectedTags.size +
            (if (selectedSubset != null) 1 else 0) +
            (if (variableOnly) 1 else 0) +
            (if (colorOnly) 1 else 0) +
            (if (hasItalicOnly) 1 else 0) +
            (if (notoOnly) 1 else 0) +
            (if (minStyles > 1) 1 else 0) +
            (if (minThickness > 0) 1 else 0) +
            (if (minSlant > 0) 1 else 0) +
            (if (minWidth > 0) 1 else 0)
}
