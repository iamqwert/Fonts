package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.cache.CacheSizeBreakdown
import dev.iamqwert.fonts.data.cache.formatByteSize
import org.junit.Assert.assertEquals
import org.junit.Test

class CacheStatsTest {
    @Test
    fun formatByteSize_formatsUnitsDeterministically() {
        assertEquals("0 B", formatByteSize(0L))
        assertEquals("0 B", formatByteSize(-10L))
        assertEquals("512 B", formatByteSize(512L))
        assertEquals("1.0 KB", formatByteSize(1024L))
        assertEquals("1.5 MB", formatByteSize(1536L * 1024L))
        assertEquals("1.00 GB", formatByteSize(1024L * 1024L * 1024L))
    }

    @Test
    fun cacheSizeBreakdown_sumsAllCategories() {
        val breakdown = CacheSizeBreakdown(
            fontsBytes = 10_000L,
            symbolsBytes = 25_000L,
            metadataBytes = 5_000L,
        )
        assertEquals(40_000L, breakdown.totalBytes)
    }
}
