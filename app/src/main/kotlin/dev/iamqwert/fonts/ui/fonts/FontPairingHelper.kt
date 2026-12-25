package dev.iamqwert.fonts.ui.fonts

import androidx.compose.runtime.Immutable
import dev.iamqwert.fonts.data.model.FontFamilyItem

@Immutable
data class FontPairingSuggestion(
    val headingFamily: FontFamilyItem,
    val bodyFamily: FontFamilyItem,
    val partnerFamily: FontFamilyItem,
)

object FontPairingHelper {
    private val preferredBodySans = listOf(
        "Inter",
        "Roboto",
        "Plus Jakarta Sans",
        "DM Sans",
        "Open Sans",
        "Noto Sans",
        "Lato",
    )

    private val preferredDisplayHeadings = listOf(
        "Playfair Display",
        "Merriweather",
        "Lora",
        "Newsreader",
        "Fraunces",
        "Space Grotesk",
        "Noto Serif",
    )

    fun suggestPairing(
        current: FontFamilyItem,
        catalog: List<FontFamilyItem>,
    ): FontPairingSuggestion? {
        val candidates = catalog.filter { it.family != current.family }
        if (candidates.isEmpty()) return null

        val isExpressiveOrSerif = current.category.equals("Serif", ignoreCase = true) ||
            current.category.equals("Display", ignoreCase = true) ||
            current.category.equals("Handwriting", ignoreCase = true)

        return if (isExpressiveOrSerif) {
            val partner = preferredBodySans.firstNotNullOfOrNull { name ->
                candidates.firstOrNull { it.family.equals(name, ignoreCase = true) }
            } ?: candidates.firstOrNull { it.category.equals("Sans Serif", ignoreCase = true) }
                ?: candidates.first()
            FontPairingSuggestion(
                headingFamily = current,
                bodyFamily = partner,
                partnerFamily = partner,
            )
        } else {
            val partner = preferredDisplayHeadings.firstNotNullOfOrNull { name ->
                candidates.firstOrNull { it.family.equals(name, ignoreCase = true) }
            } ?: candidates.firstOrNull {
                it.category.equals("Serif", ignoreCase = true) || it.category.equals("Display", ignoreCase = true)
            } ?: candidates.first()
            FontPairingSuggestion(
                headingFamily = partner,
                bodyFamily = current,
                partnerFamily = partner,
            )
        }
    }
}
