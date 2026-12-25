package dev.iamqwert.fonts.data.cache

import android.content.Context
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class MetadataCache(context: Context) {
    private val cacheDir = File(context.cacheDir, "metadata")
    private val fontsFile = File(cacheDir, "fonts_catalog.json")
    private val iconsFile = File(cacheDir, "icons_catalog.json")
    private val json = Json { ignoreUnknownKeys = true }
    private val fontsMutex = Mutex()
    private val iconsMutex = Mutex()

    suspend fun loadFonts(): FontsCatalogPayload? = withContext(Dispatchers.IO) {
        fontsMutex.withLock {
            if (!fontsFile.exists()) return@withLock null
            runCatching { json.decodeFromString<FontsCatalogPayload>(fontsFile.readText()) }.getOrNull()
        }
    }

    suspend fun saveFonts(payload: FontsCatalogPayload) = withContext(Dispatchers.IO) {
        fontsMutex.withLock {
            writeAtomically(fontsFile, json.encodeToString(payload))
        }
    }

    suspend fun loadIcons(): IconsCatalogPayload? = withContext(Dispatchers.IO) {
        iconsMutex.withLock {
            if (!iconsFile.exists()) return@withLock null
            runCatching { json.decodeFromString<IconsCatalogPayload>(iconsFile.readText()) }.getOrNull()
        }
    }

    suspend fun saveIcons(payload: IconsCatalogPayload) = withContext(Dispatchers.IO) {
        iconsMutex.withLock {
            writeAtomically(iconsFile, json.encodeToString(payload))
        }
    }

    suspend fun cacheSizeBytes(): Long = withContext(Dispatchers.IO) {
        directorySizeBytes(cacheDir)
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        fontsMutex.withLock {
            iconsMutex.withLock {
                clearDirectoryFiles(cacheDir)
            }
        }
    }

    private fun writeAtomically(target: File, content: String) {
        cacheDir.mkdirs()
        val tmp = File(cacheDir, "${target.name}.part")
        runCatching {
            tmp.writeText(content)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.delete()
            }
        }.onFailure {
            tmp.delete()
        }
    }
}
