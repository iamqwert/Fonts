package dev.iamqwert.fonts.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class IconSet {
    MATERIAL_SYMBOLS,
    MATERIAL_ICONS,
}

@Serializable
enum class SymbolStyle(
    val iconSet: IconSet,
    val displayName: String,
    val cssFamily: String,
    val cssClass: String,
    val gstaticSegment: String,
    val githubPath: String,
    val cacheFileName: String,
    val isVariable: Boolean,
) {
    // Material Symbols (3 variable fonts)
    OUTLINED(
        iconSet = IconSet.MATERIAL_SYMBOLS,
        displayName = "Outlined",
        cssFamily = "Material Symbols Outlined",
        cssClass = "material-symbols-outlined",
        gstaticSegment = "materialsymbolsoutlined",
        githubPath = "variablefont/MaterialSymbolsOutlined%5BFILL%2CGRAD%2Copsz%2Cwght%5D.ttf",
        cacheFileName = "MaterialSymbolsOutlined.ttf",
        isVariable = true,
    ),
    ROUNDED(
        iconSet = IconSet.MATERIAL_SYMBOLS,
        displayName = "Rounded",
        cssFamily = "Material Symbols Rounded",
        cssClass = "material-symbols-rounded",
        gstaticSegment = "materialsymbolsrounded",
        githubPath = "variablefont/MaterialSymbolsRounded%5BFILL%2CGRAD%2Copsz%2Cwght%5D.ttf",
        cacheFileName = "MaterialSymbolsRounded.ttf",
        isVariable = true,
    ),
    SHARP(
        iconSet = IconSet.MATERIAL_SYMBOLS,
        displayName = "Sharp",
        cssFamily = "Material Symbols Sharp",
        cssClass = "material-symbols-sharp",
        gstaticSegment = "materialsymbolssharp",
        githubPath = "variablefont/MaterialSymbolsSharp%5BFILL%2CGRAD%2Copsz%2Cwght%5D.ttf",
        cacheFileName = "MaterialSymbolsSharp.ttf",
        isVariable = true,
    ),

    // Classic Material Icons (5 static fonts)
    ICONS_OUTLINED(
        iconSet = IconSet.MATERIAL_ICONS,
        displayName = "Outlined",
        cssFamily = "Material Icons Outlined",
        cssClass = "material-icons-outlined",
        gstaticSegment = "materialiconsoutlined",
        githubPath = "font/MaterialIconsOutlined-Regular.otf",
        cacheFileName = "MaterialIconsOutlined.otf",
        isVariable = false,
    ),
    ICONS_FILLED(
        iconSet = IconSet.MATERIAL_ICONS,
        displayName = "Filled",
        cssFamily = "Material Icons",
        cssClass = "material-icons",
        gstaticSegment = "materialicons",
        githubPath = "font/MaterialIcons-Regular.ttf",
        cacheFileName = "MaterialIconsFilled.ttf",
        isVariable = false,
    ),
    ICONS_ROUNDED(
        iconSet = IconSet.MATERIAL_ICONS,
        displayName = "Rounded",
        cssFamily = "Material Icons Round",
        cssClass = "material-icons-round",
        gstaticSegment = "materialiconsround",
        githubPath = "font/MaterialIconsRound-Regular.otf",
        cacheFileName = "MaterialIconsRound.otf",
        isVariable = false,
    ),
    ICONS_SHARP(
        iconSet = IconSet.MATERIAL_ICONS,
        displayName = "Sharp",
        cssFamily = "Material Icons Sharp",
        cssClass = "material-icons-sharp",
        gstaticSegment = "materialiconssharp",
        githubPath = "font/MaterialIconsSharp-Regular.otf",
        cacheFileName = "MaterialIconsSharp.otf",
        isVariable = false,
    ),
    ICONS_TWO_TONE(
        iconSet = IconSet.MATERIAL_ICONS,
        displayName = "Two tone",
        cssFamily = "Material Icons Two Tone",
        cssClass = "material-icons-two-tone",
        gstaticSegment = "materialiconstwotone",
        githubPath = "font/MaterialIconsTwoTone-Regular.otf",
        cacheFileName = "MaterialIconsTwoTone.otf",
        isVariable = false,
    );

    fun mappedTo(targetSet: IconSet): SymbolStyle {
        if (this.iconSet == targetSet) return this
        return when (targetSet) {
            IconSet.MATERIAL_SYMBOLS -> when (this) {
                ICONS_ROUNDED -> ROUNDED
                ICONS_SHARP -> SHARP
                else -> OUTLINED
            }
            IconSet.MATERIAL_ICONS -> when (this) {
                ROUNDED -> ICONS_ROUNDED
                SHARP -> ICONS_SHARP
                else -> ICONS_OUTLINED
            }
        }
    }

    companion object {
        val symbolStyles: List<SymbolStyle> = listOf(OUTLINED, ROUNDED, SHARP)
        val iconStyles: List<SymbolStyle> = listOf(
            ICONS_OUTLINED,
            ICONS_FILLED,
            ICONS_ROUNDED,
            ICONS_SHARP,
            ICONS_TWO_TONE,
        )

        fun stylesFor(iconSet: IconSet): List<SymbolStyle> = when (iconSet) {
            IconSet.MATERIAL_SYMBOLS -> symbolStyles
            IconSet.MATERIAL_ICONS -> iconStyles
        }
    }
}

@Immutable
@Serializable
data class SymbolAxes(
    val fill: Float = 0f,
    val weight: Float = 400f,
    val grade: Float = 0f,
    val opticalSize: Float = 24f,
) {
    fun toVariationSettings(): String {
        val fillStr = formatFloat(fill.coerceIn(0f, 1f))
        val wghtStr = formatFloat(weight.coerceIn(100f, 700f))
        val gradStr = formatFloat(grade.coerceIn(-50f, 200f))
        val opszStr = formatFloat(opticalSize.coerceIn(20f, 48f))
        return "'FILL' $fillStr, 'wght' $wghtStr, 'GRAD' $gradStr, 'opsz' $opszStr"
    }

    /**
     * Quantized cache key for fast Typeface LRU reuse during slider scrubbing.
     */
    fun toQuantizedKey(): String {
        val f = (fill * 10f).toInt()
        val w = (weight / 10f).toInt() * 10
        val g = (grade / 5f).toInt() * 5
        val o = opticalSize.toInt()
        return "F${f}_W${w}_G${g}_O$o"
    }

    /**
     * Nearest official static SVG axis directory segment used by fonts.gstatic.com.
     */
    fun toStaticSvgAxisSegment(): String {
        val validWeights = listOf(100, 200, 300, 400, 500, 600, 700)
        val w = validWeights.minBy { kotlin.math.abs(it - weight) }
        val validGrades = listOf(-25, 0, 200)
        val g = validGrades.minBy { kotlin.math.abs(it - grade) }
        val f = if (fill >= 0.5f) 1 else 0

        val sb = StringBuilder()
        if (w != 400) sb.append("wght").append(w)
        if (g != 0) {
            sb.append("grad")
            if (g < 0) sb.append('N').append(-g) else sb.append(g)
        }
        if (f == 1) sb.append("fill1")
        return if (sb.isEmpty()) "default" else sb.toString()
    }

    fun nearestStaticOpsz(): Int {
        val validOpsz = listOf(20, 24, 40, 48)
        return validOpsz.minBy { kotlin.math.abs(it - opticalSize) }
    }

    val isDefault: Boolean
        get() = fill == 0f && weight == 400f && grade == 0f && opticalSize == 24f

    private fun formatFloat(v: Float): String {
        val rounded = kotlin.math.round(v * 100f) / 100f
        return if (rounded == rounded.toInt().toFloat()) rounded.toInt().toString()
        else rounded.toString()
    }
}

@Immutable
@Serializable
data class SymbolIconItem(
    val name: String,
    val codepoint: Int,
    val version: Int = 1,
    val popularity: Int = 0,
    val categories: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val isMaterialSymbol: Boolean = true,
    val isMaterialIcon: Boolean = true,
) {
    val glyph: String get() = String(Character.toChars(codepoint))
    val codepointHex: String get() = codepoint.toString(16).uppercase().padStart(4, '0')
    val displayTitle: String
        get() = name.split('_').joinToString(" ") { part ->
            part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
}

@Immutable
@Serializable
data class IconsCatalogPayload(
    val icons: List<SymbolIconItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val fetchedAtMillis: Long = 0L,
)

enum class IconSortOrder {
    POPULAR,
    NAME,
}

enum class IconViewMode {
    COMPACT_GRID,
    GRID,
    LIST,
}

@Immutable
data class IconFilterState(
    val query: String = "",
    val iconSet: IconSet = IconSet.MATERIAL_SYMBOLS,
    val style: SymbolStyle = SymbolStyle.OUTLINED,
    val sortOrder: IconSortOrder = IconSortOrder.POPULAR,
    val selectedCategory: String? = null,
    val axes: SymbolAxes = SymbolAxes(),
    val viewMode: IconViewMode = IconViewMode.GRID,
)
