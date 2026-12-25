package dev.iamqwert.fonts.data.cache

import androidx.compose.runtime.Immutable
import java.io.File
import java.util.Locale

@Immutable
data class CacheSizeBreakdown(
    val fontsBytes: Long = 0L,
    val symbolsBytes: Long = 0L,
    val metadataBytes: Long = 0L,
) {
    val totalBytes: Long
        get() = fontsBytes + symbolsBytes + metadataBytes
}

internal fun directorySizeBytes(dir: File): Long {
    if (!dir.exists() || !dir.isDirectory) return 0L
    return dir.listFiles()?.sumOf { file ->
        if (file.isFile) file.length() else 0L
    } ?: 0L
}

internal fun clearDirectoryFiles(dir: File) {
    if (!dir.exists() || !dir.isDirectory) return
    dir.listFiles()?.forEach { file ->
        if (file.isFile) {
            file.delete()
        }
    }
}

fun formatByteSize(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    if (safe < 1024L) return "$safe B"
    val kb = safe / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.US, "%.2f GB", gb)
}
