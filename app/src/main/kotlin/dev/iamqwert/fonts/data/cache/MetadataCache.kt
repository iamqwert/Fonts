package dev.iamqwert.fonts.data.cache

import android.content.Context
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class MetadataCache(context: Context) {
    private val cacheDir = File(context.cacheDir, "metadata").apply { mkdirs() }
    private val fontsFile = File(cacheDir, "fonts_catalog.json")
    private val iconsFile = File(cacheDir, "icons_catalog.json")
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadFonts(): FontsCatalogPayload? = withContext(Dispatchers.IO) {
        if (!fontsFile.exists()) return@withContext null
        runCatching { json.decodeFromString<FontsCatalogPayload>(fontsFile.readText()) }.getOrNull()
    }

    suspend fun saveFonts(payload: FontsCatalogPayload) = withContext(Dispatchers.IO) {
        runCatching {
            val tmp = File(cacheDir, "fonts_catalog.json.part")
            tmp.writeText(json.encodeToString(payload))
            if (fontsFile.exists()) fontsFile.delete()
            tmp.renameTo(fontsFile)
        }
    }

    suspend fun loadIcons(): IconsCatalogPayload? = withContext(Dispatchers.IO) {
        if (!iconsFile.exists()) return@withContext null
        runCatching { json.decodeFromString<IconsCatalogPayload>(iconsFile.readText()) }.getOrNull()
    }

    suspend fun saveIcons(payload: IconsCatalogPayload) = withContext(Dispatchers.IO) {
        runCatching {
            val tmp = File(cacheDir, "icons_catalog.json.part")
            tmp.writeText(json.encodeToString(payload))
            if (iconsFile.exists()) iconsFile.delete()
            tmp.renameTo(iconsFile)
        }
    }
}
