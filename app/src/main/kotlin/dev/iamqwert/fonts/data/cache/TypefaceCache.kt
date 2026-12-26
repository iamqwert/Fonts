package dev.iamqwert.fonts.data.cache

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.remote.GoogleFontsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

sealed interface SymbolFontStatus {
    data object Idle : SymbolFontStatus
    data object Downloading : SymbolFontStatus
    data object Ready : SymbolFontStatus
    data class Error(val message: String) : SymbolFontStatus
}

interface SymbolFontStatusSource {
    val symbolStatus: StateFlow<Map<SymbolStyle, SymbolFontStatus>>
    suspend fun ensureSymbolFontReady(style: SymbolStyle): File?
}

class TypefaceCache(
    context: Context,
    private val api: GoogleFontsApi,
) : SymbolFontStatusSource {
    private val fontsDir = File(context.cacheDir, "fonts")
    private val symbolsDir = File(context.cacheDir, "symbols")

    private val memoryFonts = LruCache<String, Typeface>(120)
    private val memorySymbols = LruCache<String, Typeface>(96)
    private val fontDownloadSemaphore = Semaphore(4)
    private val symbolMutexes = ConcurrentHashMap<SymbolStyle, Mutex>()
    private val fontMutexStripes = Array(FONT_MUTEX_STRIPES) { Mutex() }
    private val diskTrimMutex = Mutex()

    private val _symbolStatus = MutableStateFlow<Map<SymbolStyle, SymbolFontStatus>>(
        SymbolStyle.entries.associateWith { SymbolFontStatus.Idle },
    )
    override val symbolStatus: StateFlow<Map<SymbolStyle, SymbolFontStatus>> = _symbolStatus.asStateFlow()

    fun symbolFile(style: SymbolStyle): File = File(symbolsDir, style.cacheFileName)

    fun getCachedSymbolTypeface(style: SymbolStyle, axes: SymbolAxes): Typeface? {
        val key = symbolCacheKey(style, axes)
        return memorySymbols.get(key)
    }

    fun getCachedPreviewTypeface(
        family: String,
        weight: Int = 400,
        previewText: String? = null,
    ): Typeface? {
        val normalizedSubset = normalizePreviewSubset(previewText)
        val cacheKey = previewCacheKey(family, weight, normalizedSubset)
        return memoryFonts.get(cacheKey)
    }

    override suspend fun ensureSymbolFontReady(style: SymbolStyle): File? = withContext(Dispatchers.IO) {
        symbolsDir.mkdirs()
        val file = symbolFile(style)
        if (file.exists() && file.length() > MIN_ICON_FONT_BYTES) {
            updateSymbolStatus(style, SymbolFontStatus.Ready)
            return@withContext file
        }
        val mutex = symbolMutexes.getOrPut(style) { Mutex() }
        mutex.withLock {
            if (file.exists() && file.length() > MIN_ICON_FONT_BYTES) {
                updateSymbolStatus(style, SymbolFontStatus.Ready)
                return@withContext file
            }
            updateSymbolStatus(style, SymbolFontStatus.Downloading)
            val ok = api.downloadSymbolVariableFont(style, file)
            if (ok && file.exists() && file.length() > MIN_ICON_FONT_BYTES) {
                updateSymbolStatus(style, SymbolFontStatus.Ready)
                file
            } else {
                updateSymbolStatus(style, SymbolFontStatus.Error("Download failed"))
                null
            }
        }
    }

    suspend fun getSymbolTypeface(style: SymbolStyle, axes: SymbolAxes): Typeface? {
        val key = symbolCacheKey(style, axes)
        memorySymbols.get(key)?.let { return it }

        val file = ensureSymbolFontReady(style) ?: return null
        return withContext(Dispatchers.IO) {
            runCatching {
                if (style.isVariable) {
                    Typeface.Builder(file)
                        .setFontVariationSettings(axes.toVariationSettings())
                        .build()
                } else {
                    Typeface.createFromFile(file)
                }
            }.getOrNull()?.also { tf ->
                memorySymbols.put(key, tf)
            }
        }
    }

    private fun symbolCacheKey(style: SymbolStyle, axes: SymbolAxes): String =
        if (style.isVariable) "${style.name}:${axes.toQuantizedKey()}" else "${style.name}:static"

    suspend fun getSymbolRawFile(style: SymbolStyle): File? = ensureSymbolFontReady(style)

    /**
     * Loads a lightweight preview Typeface (optionally subsetted to sample text) for list/grid cards.
     * Pure ASCII text reuses the default full static TTF directly so typing updates instantly without refetching.
     */
    suspend fun getPreviewTypeface(
        family: String,
        weight: Int = 400,
        previewText: String? = null,
    ): Typeface? {
        val normalizedSubset = normalizePreviewSubset(previewText)
        val sampleKey = if (normalizedSubset == null) "menu" else sha1(normalizedSubset)
        val cacheKey = previewCacheKey(family, weight, normalizedSubset)
        memoryFonts.get(cacheKey)?.let { return it }

        val loaded = withContext(Dispatchers.IO) {
            fontsDir.mkdirs()
            val file = File(fontsDir, "prev_${sanitize(family)}_${weight}_$sampleKey.ttf")
            if (file.exists() && file.length() > 500L) {
                file.setLastModified(System.currentTimeMillis())
                return@withContext buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
            }

            fontMutexFor(cacheKey).withLock {
                memoryFonts.get(cacheKey)?.let { return@withLock it }
                if (file.exists() && file.length() > 500L) {
                    file.setLastModified(System.currentTimeMillis())
                    return@withLock buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
                }
                fontDownloadSemaphore.withPermit {
                    val url = api.resolveFontTtfUrl(
                        family = family,
                        weight = weight,
                        italic = false,
                        previewText = normalizedSubset,
                    ) ?: return@withPermit null
                    val ok = api.downloadToFile(url, file)
                    if (!ok) return@withPermit null
                    trimFontDiskCacheIfNeeded()
                    buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
                }
            }
        }
        return loaded ?: if (normalizedSubset != null) {
            getPreviewTypeface(family = family, weight = weight, previewText = null)
        } else {
            null
        }
    }

    /**
     * Ensures a full TTF file is downloaded for detail specimen / variable axis preview / export.
     * Prefers the variable TTF from google/fonts when the font has variable axes.
     */
    suspend fun getFullFontFile(
        family: FontFamilyItem,
        weight: Int = 400,
        preferVariable: Boolean = true,
    ): File? = withContext(Dispatchers.IO) {
        fontsDir.mkdirs()
        if (preferVariable && family.isVariable) {
            val varFile = File(fontsDir, "var_${sanitize(family.family)}.ttf")
            if (varFile.exists() && varFile.length() > 10_000L) {
                varFile.setLastModified(System.currentTimeMillis())
                return@withContext varFile
            }
            val loaded = fontMutexFor("var:${family.family}").withLock {
                if (varFile.exists() && varFile.length() > 10_000L) {
                    varFile.setLastModified(System.currentTimeMillis())
                    return@withLock varFile
                }
                if (api.downloadVariableFontTtf(family, varFile)) {
                    trimFontDiskCacheIfNeeded()
                    varFile
                } else {
                    null
                }
            }
            if (loaded != null) return@withContext loaded
        }

        val staticFile = File(fontsDir, "full_${sanitize(family.family)}_$weight.ttf")
        if (staticFile.exists() && staticFile.length() > 1_000L) {
            staticFile.setLastModified(System.currentTimeMillis())
            return@withContext staticFile
        }

        fontMutexFor("full:${family.family}:$weight").withLock {
            if (staticFile.exists() && staticFile.length() > 1_000L) {
                staticFile.setLastModified(System.currentTimeMillis())
                return@withLock staticFile
            }
            val url = api.resolveFontTtfUrl(family.family, weight = weight, italic = false)
                ?: return@withLock null
            if (api.downloadToFile(url, staticFile)) {
                trimFontDiskCacheIfNeeded()
                staticFile
            } else {
                null
            }
        }
    }

    suspend fun getStyleTypeface(
        family: FontFamilyItem,
        weight: Int = 400,
        italic: Boolean = false,
    ): Typeface? {
        val styleSuffix = if (italic) "i" else "n"
        val cacheKey = "style:${family.family}:$weight:$styleSuffix"
        memoryFonts.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            fontsDir.mkdirs()
            val file = File(fontsDir, "style_${sanitize(family.family)}_${weight}_$styleSuffix.ttf")
            if (file.exists() && file.length() > 1_000L) {
                file.setLastModified(System.currentTimeMillis())
                return@withContext buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
            }

            fontMutexFor(cacheKey).withLock {
                memoryFonts.get(cacheKey)?.let { return@withLock it }
                if (file.exists() && file.length() > 1_000L) {
                    file.setLastModified(System.currentTimeMillis())
                    return@withLock buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
                }
                fontDownloadSemaphore.withPermit {
                    val url = api.resolveFontTtfUrl(
                        family = family.family,
                        weight = weight,
                        italic = italic,
                    ) ?: return@withPermit null
                    if (!api.downloadToFile(url, file)) return@withPermit null
                    trimFontDiskCacheIfNeeded()
                    buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
                }
            }
        }
    }

    fun buildVariationTypeface(file: File, axes: Map<String, Float>): Typeface? {
        val settings = formatVariationSettings(axes)

        val key = "vf:${file.name}:${settings.orEmpty()}"
        memoryFonts.get(key)?.let { return it }
        return runCatching {
            val builder = Typeface.Builder(file)
            if (!settings.isNullOrBlank()) {
                builder.setFontVariationSettings(settings)
            }
            builder.build()
        }.getOrNull()?.also { memoryFonts.put(key, it) }
    }

    private suspend fun trimFontDiskCacheIfNeeded() {
        if (!diskTrimMutex.tryLock()) return
        try {
            val files = fontsDir.listFiles()?.filter { it.isFile && !it.name.endsWith(".part") } ?: return
            var totalBytes = files.sumOf { it.length() }
            if (totalBytes <= MAX_FONT_CACHE_BYTES) return
            val ordered = files.sortedBy { it.lastModified() }
            for (file in ordered) {
                if (totalBytes <= TARGET_FONT_CACHE_BYTES) break
                val size = file.length()
                if (file.delete()) {
                    totalBytes -= size
                }
            }
        } finally {
            diskTrimMutex.unlock()
        }
    }

    suspend fun fontsCacheBytes(): Long = withContext(Dispatchers.IO) {
        directorySizeBytes(fontsDir)
    }

    suspend fun symbolsCacheBytes(): Long = withContext(Dispatchers.IO) {
        directorySizeBytes(symbolsDir)
    }

    suspend fun clearDiskCache() = withContext(Dispatchers.IO) {
        diskTrimMutex.withLock {
            memoryFonts.evictAll()
            memorySymbols.evictAll()
            clearDirectoryFiles(fontsDir)
            clearDirectoryFiles(symbolsDir)
            _symbolStatus.value = SymbolStyle.entries.associateWith { SymbolFontStatus.Idle }
        }
    }

    private fun fontMutexFor(key: String): Mutex {
        val idx = (key.hashCode() and Int.MAX_VALUE) % fontMutexStripes.size
        return fontMutexStripes[idx]
    }

    private fun normalizePreviewSubset(previewText: String?): String? = previewText
        ?.takeIf { text -> text.isNotBlank() && text.any { it.code >= 128 } }
        ?.asSequence()
        ?.filterNot { it.isWhitespace() }
        ?.distinct()
        ?.sorted()
        ?.take(64)
        ?.joinToString("")
        ?.takeIf { it.isNotEmpty() }

    private fun previewCacheKey(family: String, weight: Int, normalizedSubset: String?): String {
        val sampleKey = if (normalizedSubset == null) "menu" else sha1(normalizedSubset)
        return "prev:${family.lowercase(Locale.US)}:$weight:$sampleKey"
    }

    private fun buildTypefaceFromFile(file: File): Typeface? = runCatching {
        Typeface.createFromFile(file)
    }.getOrNull()

    private fun updateSymbolStatus(style: SymbolStyle, status: SymbolFontStatus) {
        _symbolStatus.update { current -> current + (style to status) }
    }

    private fun sanitize(name: String): String =
        name.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "font" }

    private fun sha1(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(text.toByteArray())
        return bytes.take(6).joinToString("") { "%02x".format(Locale.US, it) }
    }

    internal companion object {
        const val MIN_ICON_FONT_BYTES = 50_000L
        const val FONT_MUTEX_STRIPES = 32
        const val MAX_FONT_CACHE_BYTES = 120L * 1024L * 1024L
        const val TARGET_FONT_CACHE_BYTES = 90L * 1024L * 1024L

        internal fun formatVariationSettings(axes: Map<String, Float>): String? {
            if (axes.isEmpty()) return null
            return axes.entries
                .sortedBy { it.key }
                .joinToString(", ") { (tag, value) ->
                    val v = if (value == value.toInt().toFloat()) {
                        value.toInt().toString()
                    } else {
                        String.format(Locale.US, "%.1f", value)
                    }
                    "'$tag' $v"
                }
        }
    }
}
