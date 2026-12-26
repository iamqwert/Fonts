package dev.iamqwert.fonts.data.remote

import dev.iamqwert.fonts.data.model.AxisRegistryEntry
import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontTagGroup
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class GoogleFontsApi(
    private val client: OkHttpClient = defaultClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchFontsCatalog(): FontsCatalogPayload = withContext(Dispatchers.IO) {
        coroutineScope {
            val metadataDeferred = async { getString(FONTS_METADATA_URL) }
            val tagsDeferred = async {
                runCatchingCancellable { getString(FONT_TAGS_CSV_URL) }
                    .map(::parseFontTagsCsv)
                    .getOrDefault(emptyMap())
            }
            val payload = parseFontsCatalogJson(
                raw = metadataDeferred.await(),
                fetchedAtMillis = System.currentTimeMillis(),
            )
            val tagsByFamily = tagsDeferred.await()
            if (tagsByFamily.isEmpty()) {
                payload
            } else {
                payload.copy(
                    families = payload.families.map { fam ->
                        val matchedTags = tagsByFamily[fam.family]
                        if (matchedTags.isNullOrEmpty()) fam else fam.copy(tags = matchedTags)
                    },
                )
            }
        }
    }

    internal fun parseFontTagsCsv(csv: String): Map<String, List<String>> {
        val grouped = LinkedHashMap<String, LinkedHashSet<String>>()
        csv.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("Family,", ignoreCase = true)) return@forEach
            val parts = splitCsvLine(line)
            if (parts.size < 2) return@forEach
            val family = parts[0].trim()
            val tagPath = parts[1].trim()
            if (family.isEmpty() || FontTagGroup.fromTagPath(tagPath) == null) return@forEach
            val weight = parts.getOrNull(2)?.trim()?.toFloatOrNull()
            if (weight != null && weight <= 0f) return@forEach
            grouped.getOrPut(family) { LinkedHashSet() }.add(tagPath)
        }
        return grouped.mapValues { (_, tags) -> tags.sorted() }
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = ArrayList<String>(3)
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.setLength(0)
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    suspend fun fetchIconsCatalog(): IconsCatalogPayload = withContext(Dispatchers.IO) {
        val raw = getString(ICONS_METADATA_URL)
        parseIconsCatalogJson(raw, fetchedAtMillis = System.currentTimeMillis())
    }

    internal fun parseFontsCatalogJson(
        raw: String,
        fetchedAtMillis: Long = System.currentTimeMillis(),
    ): FontsCatalogPayload {
        val clean = stripXssiPrefix(raw)
        val root = json.parseToJsonElement(clean).jsonObject

        val axisRegistry = root["axisRegistry"]?.jsonArray?.mapNotNull { elem ->
            val obj = elem.jsonObject
            val tag = obj["tag"]?.jsonPrimitive?.content ?: return@mapNotNull null
            AxisRegistryEntry(
                tag = tag,
                displayName = obj["displayName"]?.jsonPrimitive?.content ?: tag,
                min = obj["min"]?.jsonPrimitive?.floatOrNull ?: 0f,
                max = obj["max"]?.jsonPrimitive?.floatOrNull ?: 100f,
                defaultValue = obj["defaultValue"]?.jsonPrimitive?.floatOrNull ?: 0f,
                description = obj["description"]?.jsonPrimitive?.content.orEmpty(),
            )
        }.orEmpty()

        val families = root["familyMetadataList"]?.jsonArray?.mapNotNull { elem ->
            val obj = elem.jsonObject
            val family = obj["family"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val fontsObj = obj["fonts"]?.jsonObject
            val variants = fontsObj?.keys?.toList()?.sortedWith(
                compareBy(
                    { it.removeSuffix("i").toIntOrNull() ?: 400 },
                    { if (it.endsWith("i")) 1 else 0 },
                ),
            ).orEmpty()
            val defaultFontObj = (fontsObj?.get("400") ?: fontsObj?.values?.firstOrNull())?.jsonObject

            val axes = obj["axes"]?.jsonArray?.mapNotNull { axisEl ->
                val a = axisEl.jsonObject
                val tag = a["tag"]?.jsonPrimitive?.content ?: return@mapNotNull null
                FontAxis(
                    tag = tag,
                    min = a["min"]?.jsonPrimitive?.floatOrNull ?: 0f,
                    max = a["max"]?.jsonPrimitive?.floatOrNull ?: 100f,
                    defaultValue = a["defaultValue"]?.jsonPrimitive?.floatOrNull ?: 0f,
                )
            }.orEmpty()

            val subsets = obj["subsets"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content }
                ?.filterNot { it == "menu" }
                .orEmpty()

            val classifications = obj["classifications"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content.takeIf(String::isNotBlank) }
                .orEmpty()

            val colorCapabilities = obj["colorCapabilities"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content.takeIf(String::isNotBlank) }
                .orEmpty()

            val designers = obj["designers"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content }
                .orEmpty()

            FontFamilyItem(
                family = family,
                displayName = obj["displayName"]?.takeUnless { it.jsonPrimitive.content == "null" }?.jsonPrimitive?.content,
                category = obj["category"]?.jsonPrimitive?.content ?: "Sans Serif",
                classifications = classifications,
                stroke = obj["stroke"]?.takeUnless { it.jsonPrimitive.content == "null" }?.jsonPrimitive?.content.orEmpty(),
                colorCapabilities = colorCapabilities,
                thickness = defaultFontObj?.get("thickness")?.jsonPrimitive?.intOrNull,
                slant = defaultFontObj?.get("slant")?.jsonPrimitive?.intOrNull,
                width = defaultFontObj?.get("width")?.jsonPrimitive?.intOrNull,
                sizeBytes = obj["size"]?.jsonPrimitive?.longOrNull ?: 0L,
                subsets = subsets,
                variants = variants.ifEmpty { listOf("400") },
                axes = axes,
                designers = designers,
                lastModified = obj["lastModified"]?.jsonPrimitive?.content.orEmpty(),
                dateAdded = obj["dateAdded"]?.jsonPrimitive?.content.orEmpty(),
                popularity = obj["popularity"]?.jsonPrimitive?.intOrNull ?: Int.MAX_VALUE,
                trending = obj["trending"]?.jsonPrimitive?.intOrNull ?: Int.MAX_VALUE,
                defaultSort = obj["defaultSort"]?.jsonPrimitive?.intOrNull ?: Int.MAX_VALUE,
                isNoto = obj["isNoto"]?.jsonPrimitive?.booleanOrNull ?: false,
                isOpenSource = obj["isOpenSource"]?.jsonPrimitive?.booleanOrNull ?: true,
            )
        }.orEmpty()

        return FontsCatalogPayload(
            axisRegistry = axisRegistry,
            families = families,
            fetchedAtMillis = fetchedAtMillis,
        )
    }

    internal fun parseIconsCatalogJson(
        raw: String,
        fetchedAtMillis: Long = System.currentTimeMillis(),
    ): IconsCatalogPayload {
        val clean = stripXssiPrefix(raw)
        val root = json.parseToJsonElement(clean).jsonObject
        val iconsArray = root["icons"]?.jsonArray ?: JsonArray(emptyList())

        val categorySet = linkedSetOf<String>()
        val items = iconsArray.mapNotNull { elem ->
            val obj = elem.jsonObject
            val name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val codepoint = obj["codepoint"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
            val unsupported = obj["unsupported_families"]?.jsonArray
                ?.map { it.jsonPrimitive.content }
                ?.toSet()
                .orEmpty()
            val supportsMaterialSymbols = !unsupported.contains("Material Symbols Outlined") ||
                !unsupported.contains("Material Symbols Rounded") ||
                !unsupported.contains("Material Symbols Sharp")
            val supportsMaterialIcons = !unsupported.contains("Material Icons") ||
                !unsupported.contains("Material Icons Outlined") ||
                !unsupported.contains("Material Icons Round") ||
                !unsupported.contains("Material Icons Sharp") ||
                !unsupported.contains("Material Icons Two Tone")

            if (!supportsMaterialSymbols && !supportsMaterialIcons) {
                return@mapNotNull null
            }

            val categories = obj["categories"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content }
                .orEmpty()
            categorySet.addAll(categories)

            val tags = obj["tags"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.content }
                .orEmpty()

            SymbolIconItem(
                name = name,
                codepoint = codepoint,
                version = obj["version"]?.jsonPrimitive?.intOrNull ?: 1,
                popularity = obj["popularity"]?.jsonPrimitive?.intOrNull ?: 0,
                categories = categories,
                tags = tags,
                isMaterialSymbol = supportsMaterialSymbols,
                isMaterialIcon = supportsMaterialIcons,
            )
        }.sortedByDescending { it.popularity }

        return IconsCatalogPayload(
            icons = items,
            categories = categorySet.sorted(),
            fetchedAtMillis = fetchedAtMillis,
        )
    }

    /**
     * Resolves a direct TTF URL for a Google Font family & weight using the css2 endpoint.
     * Passing a non-WOFF2 User-Agent instructs Google Fonts to serve native TrueType (.ttf).
     */
    suspend fun resolveFontTtfUrl(
        family: String,
        weight: Int = 400,
        italic: Boolean = false,
        previewText: String? = null,
    ): String? = withContext(Dispatchers.IO) {
        val encodedFamily = URLEncoder.encode(family, Charsets.UTF_8.name())
        val encodedText = previewText?.takeIf { it.isNotBlank() }?.let {
            URLEncoder.encode(it.take(120), Charsets.UTF_8.name())
        }
        val textParam = if (encodedText != null) "&text=$encodedText" else ""
        val primaryQuery = buildString {
            append(CSS2_BASE_URL)
            append(encodedFamily)
            if (italic) {
                append(":ital,wght@1,").append(weight.coerceIn(100, 900))
            } else {
                append(":wght@").append(weight.coerceIn(100, 900))
            }
            append(textParam)
        }
        val css = runCatching { getString(primaryQuery, userAgent = TTF_USER_AGENT) }.getOrNull()
            ?: runCatching {
                getString("$CSS2_BASE_URL$encodedFamily$textParam", userAgent = TTF_USER_AGENT)
            }.getOrNull()
            ?: if (encodedText != null) {
                runCatching {
                    getString("$CSS2_BASE_URL$encodedFamily", userAgent = TTF_USER_AGENT)
                }.getOrNull()
            } else null

        if (css == null) return@withContext null
        extractFontUrl(css)
    }

    /**
     * Attempts to resolve the full variable TTF directly from google/fonts GitHub repo for live axis scrubbing.
     */
    suspend fun downloadVariableFontTtf(
        family: FontFamilyItem,
        destFile: File,
    ): Boolean = withContext(Dispatchers.IO) {
        if (!family.isVariable) return@withContext false
        val slug = family.family.lowercase().replace(Regex("[^a-z0-9]"), "")
        val pascal = family.family.split(' ').joinToString("") {
            it.replaceFirstChar { c -> c.uppercase() }
        }
        val axisList = family.axes.map { it.tag }.sorted().joinToString(",")
        val encodedAxes = URLEncoder.encode("[$axisList]", Charsets.UTF_8.name())
            .replace("+", "%20")
        val licenseDirs = listOf("ofl", "apache", "ufl")

        for (dir in licenseDirs) {
            val url = "https://raw.githubusercontent.com/google/fonts/main/$dir/$slug/$pascal$encodedAxes.ttf"
            if (downloadToFile(url, destFile)) return@withContext true
        }
        false
    }

    suspend fun downloadSymbolVariableFont(style: SymbolStyle, destFile: File): Boolean =
        withContext(Dispatchers.IO) {
            val url = "https://raw.githubusercontent.com/google/material-design-icons/master/${style.githubPath}"
            downloadToFile(url, destFile)
        }

    suspend fun fetchSymbolSvg(
        iconName: String,
        style: SymbolStyle,
        axes: SymbolAxes,
        version: Int = 1,
    ): String = withContext(Dispatchers.IO) {
        if (style.isVariable) {
            val axisSeg = axes.toStaticSvgAxisSegment()
            val sizePx = axes.nearestStaticOpsz()
            val url = "https://fonts.gstatic.com/s/i/short-term/release/${style.gstaticSegment}/$iconName/$axisSeg/${sizePx}px.svg"
            runCatchingCancellable { getString(url) }.getOrElse {
                // Fallback to default 24px if a rare axis combination isn't pre-rendered
                val fallbackUrl = "https://fonts.gstatic.com/s/i/short-term/release/${style.gstaticSegment}/$iconName/default/24px.svg"
                getString(fallbackUrl)
            }
        } else {
            val primaryUrl = "https://fonts.gstatic.com/s/i/${style.gstaticSegment}/$iconName/v${version.coerceAtLeast(1)}/24px.svg"
            runCatchingCancellable { getString(primaryUrl) }.getOrElse {
                val shortTermUrl = "https://fonts.gstatic.com/s/i/short-term/release/${style.gstaticSegment}/$iconName/default/24px.svg"
                runCatchingCancellable { getString(shortTermUrl) }.getOrElse {
                    getString("https://fonts.gstatic.com/s/i/${style.gstaticSegment}/$iconName/v1/24px.svg")
                }
            }
        }
    }

    suspend fun downloadToFile(url: String, destFile: File): Boolean = withContext(Dispatchers.IO) {
        val tmp = File(destFile.parentFile, "${destFile.name}.part")
        try {
            destFile.parentFile?.mkdirs()
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body
                val declaredLength = body.contentLength()
                if (declaredLength > MAX_DOWNLOAD_BYTES) return@withContext false
                tmp.outputStream().use { out ->
                    val input = body.byteStream()
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var totalBytes = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        totalBytes += read
                        if (totalBytes > MAX_DOWNLOAD_BYTES) {
                            throw IllegalStateException("Download exceeded $MAX_DOWNLOAD_BYTES bytes")
                        }
                        out.write(buffer, 0, read)
                    }
                }
            }
            if (tmp.length() > 100L) {
                if (destFile.exists()) destFile.delete()
                tmp.renameTo(destFile)
            } else {
                tmp.delete()
                false
            }
        } catch (e: CancellationException) {
            tmp.delete()
            throw e
        } catch (_: Exception) {
            tmp.delete()
            false
        }
    }

    private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.failure(t)
    }

    private fun getString(url: String, userAgent: String? = null): String {
        val builder = Request.Builder().url(url)
        if (userAgent != null) builder.header("User-Agent", userAgent)
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code} for $url")
            }
            return response.body.string()
        }
    }

    internal fun stripXssiPrefix(raw: String): String {
        val trimmed = raw.trimStart()
        return if (trimmed.startsWith(")]}'")) {
            trimmed.substringAfter('\n')
        } else {
            trimmed
        }
    }

    companion object {
        const val FONTS_METADATA_URL = "https://fonts.google.com/metadata/fonts"
        const val FONT_TAGS_CSV_URL = "https://raw.githubusercontent.com/google/fonts/main/tags/all/families.csv"
        const val ICONS_METADATA_URL = "https://fonts.google.com/metadata/icons?key=material_symbols&incomplete=true"
        private const val CSS2_BASE_URL = "https://fonts.googleapis.com/css2?family="
        private const val TTF_USER_AGENT = "curl/7.68.0"
        private const val MAX_DOWNLOAD_BYTES = 30L * 1024L * 1024L
        // Matches both static .ttf URLs and dynamic &text= subset URLs without a .ttf suffix
        private val TRUETYPE_URL_REGEX = Regex("""url\((https://fonts\.gstatic\.com/[^)]+)\)\s*format\('truetype'\)""")
        private val ANY_GSTATIC_URL_REGEX = Regex("""url\((https://fonts\.gstatic\.com/[^)]+)\)""")

        internal fun extractFontUrl(css: String): String? =
            TRUETYPE_URL_REGEX.find(css)?.groupValues?.getOrNull(1)
                ?: ANY_GSTATIC_URL_REGEX.find(css)?.groupValues?.getOrNull(1)

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
}
