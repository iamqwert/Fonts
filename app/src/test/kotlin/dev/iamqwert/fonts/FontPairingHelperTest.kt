package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.ui.fonts.FontPairingHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FontPairingHelperTest {
    private val catalog = listOf(
        FontFamilyItem(family = "Inter", category = "Sans Serif"),
        FontFamilyItem(family = "Roboto", category = "Sans Serif"),
        FontFamilyItem(family = "Playfair Display", category = "Serif"),
        FontFamilyItem(family = "JetBrains Mono", category = "Monospace"),
    )

    @Test
    fun suggestPairing_serifPairsWithPreferredSansBody() {
        val serif = catalog[2]
        val pairing = FontPairingHelper.suggestPairing(serif, catalog)
        assertNotNull(pairing)
        assertEquals("Playfair Display", pairing!!.headingFamily.family)
        assertEquals("Inter", pairing.bodyFamily.family)
        assertEquals("Inter", pairing.partnerFamily.family)
    }

    @Test
    fun suggestPairing_sansPairsWithPreferredSerifHeading() {
        val sans = catalog[0]
        val pairing = FontPairingHelper.suggestPairing(sans, catalog)
        assertNotNull(pairing)
        assertEquals("Playfair Display", pairing!!.headingFamily.family)
        assertEquals("Inter", pairing.bodyFamily.family)
        assertEquals("Playfair Display", pairing.partnerFamily.family)
    }

    @Test
    fun suggestPairing_returnsNullWhenNoOtherFamiliesExist() {
        val solo = catalog[0]
        assertNull(FontPairingHelper.suggestPairing(solo, listOf(solo)))
    }
}
