package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.export.FileExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class SecurityAndStabilityTest {

    @Test
    fun sanitizeFileNameBlocksTraversalAndInvalidChars() {
        val cleaned = FileExporter.sanitizeFileName("../../evil:name*?.ttf")
        assertFalse(cleaned.contains(".."))
        assertFalse(cleaned.contains("/"))
        assertFalse(cleaned.contains("\\"))
        assertFalse(cleaned.contains(":"))
        assertEquals("export", FileExporter.sanitizeFileName("..."))
        assertEquals("Roboto_Flex.ttf", FileExporter.sanitizeFileName("Roboto_Flex.ttf"))
    }

    @Test
    fun sanitizeSubDirStripsTraversalSegments() {
        assertEquals("Fonts/Icons", FileExporter.sanitizeSubDir("Fonts/../Icons"))
        assertEquals("Fonts", FileExporter.sanitizeSubDir("../../.."))
    }

    @Test
    fun formatVariationSettingsUsesUsDecimalSeparatorAcrossLocales() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertNull(TypefaceCache.formatVariationSettings(emptyMap()))
            val settings = TypefaceCache.formatVariationSettings(
                mapOf("wght" to 450.5f, "opsz" to 24f),
            )
            assertEquals("'opsz' 24, 'wght' 450.5", settings)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
