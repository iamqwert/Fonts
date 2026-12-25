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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

sealed interface SymbolFontStatus {
    data object Idle : SymbolFontStatus
    data object Downloading : SymbolFontStatus
    data object Ready : SymbolFontStatus
    data class Error(val message: String) : SymbolFontStatus
}

class TypefaceCache(
    context: Context,
    private val api: GoogleFontsApi,
) {
    private val fontsDir = File(context.cacheDir, "fonts").apply { mkdirs() }
    private val symbolsDir = File(context.cacheDir, "symbols").apply { mkdirs() }

    private val memoryFonts = LruCache<String, Typeface>(120)
    private val memorySymbols = LruCache<String, Typeface>(96)
    private val fontDownloadSemaphore = Semaphore(4)
    private val symbolMutexes = ConcurrentHashMap<SymbolStyle, Mutex>()
    private val fontMutexes = ConcurrentHashMap<String, Mutex>()

    private val _symbolStatus = MutableStateFlow<Map<SymbolStyle, SymbolFontStatus>>(
        SymbolStyle.entries.associateWith { style ->
            if (symbolFile(style).let { it.exists() && it.length() > MIN_ICON_FONT_BYTES }) {
                SymbolFontStatus.Ready
            } else {
                SymbolFontStatus.Idle
            }
        },
    )
    val symbolStatus: StateFlow<Map<SymbolStyle, SymbolFontStatus>> = _symbolStatus.asStateFlow()

    fun symbolFile(style: SymbolStyle): File = File(symbolsDir, style.cacheFileName)

    fun getCachedSymbolTypeface(style: SymbolStyle, axes: SymbolAxes): Typeface? {
        val key = symbolCacheKey(style, axes)
        return memorySymbols.get(key)
    }

    suspend fun ensureSymbolFontReady(style: SymbolStyle): File? = withContext(Dispatchers.IO) {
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
        val normalizedSubset = previewText
            ?.takeIf { text -> text.isNotBlank() && text.any { it.code >= 128 } }
            ?.asSequence()
            ?.filterNot { it.isWhitespace() }
            ?.distinct()
            ?.sorted()
            ?.take(64)
            ?.joinToString("")
            ?.takeIf { it.isNotEmpty() }

        val sampleKey = if (normalizedSubset == null) "menu" else sha1(normalizedSubset)
        val cacheKey = "prev:${family.lowercase()}:$weight:$sampleKey"
        memoryFonts.get(cacheKey)?.let { return it }

        val file = File(fontsDir, "prev_${sanitize(family)}_${weight}_$sampleKey.ttf")
        if (file.exists() && file.length() > 500L) {
            return buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
        }

        val mutex = fontMutexes.getOrPut(cacheKey) { Mutex() }
        val loaded = mutex.withLock {
            memoryFonts.get(cacheKey)?.let { return@withLock it }
            if (file.exists() && file.length() > 500L) {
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
                buildTypefaceFromFile(file)?.also { memoryFonts.put(cacheKey, it) }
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
        if (preferVariable && family.isVariable) {
            val varFile = File(fontsDir, "var_${sanitize(family.family)}.ttf")
            if (varFile.exists() && varFile.length() > 10_000L) return@withContext varFile
            val mutex = fontMutexes.getOrPut("var:${family.family}") { Mutex() }
            val loaded = mutex.withLock {
                if (varFile.exists() && varFile.length() > 10_000L) return@withLock varFile
                if (api.downloadVariableFontTtf(family, varFile)) varFile else null
            }
            if (loaded != null) return@withContext loaded
        }

        val staticFile = File(fontsDir, "full_${sanitize(family.family)}_$weight.ttf")
        if (staticFile.exists() && staticFile.length() > 1_000L) return@withContext staticFile

        val mutex = fontMutexes.getOrPut("full:${family.family}:$weight") { Mutex() }
        mutex.withLock {
            if (staticFile.exists() && staticFile.length() > 1_000L) return@withLock staticFile
            val url = api.resolveFontTtfUrl(family.family, weight = weight, italic = false)
                ?: return@withLock null
            if (api.downloadToFile(url, staticFile)) staticFile else null
        }
    }

    fun buildVariationTypeface(file: File, axes: Map<String, Float>): Typeface? {
        val settings = if (axes.isNotEmpty()) {
            axes.entries.joinToString(", ") { (tag, value) ->
                val v = if (value == value.toInt().toFloat()) value.toInt().toString()
                else "%.1f".format(value)
                "'$tag' $v"
            }
        } else null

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

    private fun buildTypefaceFromFile(file: File): Typeface? = runCatching {
        Typeface.createFromFile(file)
    }.getOrNull()

    private fun updateSymbolStatus(style: SymbolStyle, status: SymbolFontStatus) {
        _symbolStatus.value = _symbolStatus.value.toMutableMap().apply {
            this[style] = status
        }
    }

    private fun sanitize(name: String): String =
        name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    private fun sha1(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(text.toByteArray())
        return bytes.take(6).joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val MIN_ICON_FONT_BYTES = 50_000L
    }
}
