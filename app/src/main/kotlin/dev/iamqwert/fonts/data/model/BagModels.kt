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
    val isVariable: Boolean = false,
    val addedAtMillis: Long = System.currentTimeMillis(),
) {
    val id: String get() = "font:${family.lowercase()}"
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

    fun containsFont(family: String): Boolean =
        fonts.any { it.family.equals(family, ignoreCase = true) }

    fun containsIcon(name: String, style: SymbolStyle): Boolean =
        icons.any { it.name == name && it.style == style }
}
