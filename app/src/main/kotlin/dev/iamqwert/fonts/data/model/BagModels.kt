package dev.iamqwert.fonts.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Immutable
@Serializable
data class BagFontItem(
    val family: String,
    val category: String = "Sans Serif",
    val selectedAxes: Map<String, Float> = emptyMap(),
    val selectedWeight: Int = 400,
    val selectedVariants: List<String> = emptyList(),
    val isVariable: Boolean = false,
    val addedAtMillis: Long = System.currentTimeMillis(),
) {
    val id: String get() = "font:${family.lowercase()}"

    fun effectiveVariants(): List<String> =
        selectedVariants.ifEmpty { listOf(selectedWeight.toString()) }
}

@Immutable
@Serializable
data class BagIconItem(
    val name: String,
    val codepoint: Int,
    val style: SymbolStyle = SymbolStyle.OUTLINED,
    val axes: SymbolAxes = SymbolAxes(),
    val addedAtMillis: Long = System.currentTimeMillis(),
) {
    val id: String get() = "icon:${style.name.lowercase()}:$name:${axes.toQuantizedKey()}"
    val glyph: String get() = String(Character.toChars(codepoint))
    val codepointHex: String get() = codepoint.toString(16).uppercase().padStart(4, '0')
}

@Immutable
@Serializable
data class SelectionBagState(
    val fonts: List<BagFontItem> = emptyList(),
    val icons: List<BagIconItem> = emptyList(),
) {
    val totalCount: Int get() = fonts.size + icons.size
    val isEmpty: Boolean get() = fonts.isEmpty() && icons.isEmpty()

    fun findFont(family: String): BagFontItem? =
        fonts.firstOrNull { it.family.equals(family, ignoreCase = true) }

    fun containsFont(family: String): Boolean =
        findFont(family) != null

    fun containsFontVariant(family: String, variant: String): Boolean {
        val item = findFont(family) ?: return false
        val normalized = normalizeBagVariant(variant)
        return item.effectiveVariants().any { normalizeBagVariant(it) == normalized }
    }

    fun containsIcon(name: String, style: SymbolStyle): Boolean =
        icons.any { it.name == name && it.style == style }
}

internal fun normalizeBagVariant(raw: String): String {
    val token = raw.trim().lowercase()
    return when (token) {
        "regular", "" -> "400"
        "italic" -> "400i"
        else -> {
            val isItalic = token.endsWith("italic") || token.endsWith("i")
            val weight = token.removeSuffix("italic").removeSuffix("i").toIntOrNull() ?: 400
            if (isItalic) "${weight}i" else weight.toString()
        }
    }
}

internal fun sortBagVariants(variants: Collection<String>): List<String> =
    variants
        .map(::normalizeBagVariant)
        .distinct()
        .sortedWith(
            compareBy<String>(
                { it.removeSuffix("i").toIntOrNull() ?: 400 },
                { it.endsWith("i") },
            ),
        )
