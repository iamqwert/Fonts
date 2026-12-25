package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FontCompareTest {

    @Test
    fun nearestWeight_returnsExactMatchWhenAvailable() {
        val font = FontFamilyItem(
            family = "Merriweather",
            variants = listOf("300", "400", "400i", "700", "900"),
        )
        assertEquals(700, font.nearestWeight(700))
        assertEquals(400, font.nearestWeight(400))
    }

    @Test
    fun nearestWeight_snapsToClosestStaticWeight() {
        val font = FontFamilyItem(
            family = "Merriweather",
            variants = listOf("300", "400", "700", "900"),
        )
        assertEquals(300, font.nearestWeight(100))
        assertEquals(400, font.nearestWeight(500))
        assertEquals(700, font.nearestWeight(600))
        assertEquals(700, font.nearestWeight(800))
    }

    @Test
    fun nearestWeight_fallsBackTo400WhenVariantsEmpty() {
        val font = FontFamilyItem(
            family = "Fallback Font",
            variants = emptyList(),
        )
        assertEquals(400, font.nearestWeight(700))
    }

    @Test
    fun weightAxis_findsCaseInsensitiveWghtAxis() {
        val variableFont = FontFamilyItem(
            family = "Inter",
            axes = listOf(
                FontAxis(tag = "opsz", min = 14f, max = 32f, defaultValue = 14f),
                FontAxis(tag = "wght", min = 100f, max = 900f, defaultValue = 400f),
            ),
        )
        val axis = variableFont.weightAxis()
        assertNotNull(axis)
        assertEquals(100f, axis!!.min)
        assertEquals(900f, axis.max)

        val staticFont = FontFamilyItem(family = "Lobster")
        assertNull(staticFont.weightAxis())
    }
}
