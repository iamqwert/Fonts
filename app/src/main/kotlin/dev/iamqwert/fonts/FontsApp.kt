package dev.iamqwert.fonts

import android.app.Application
import dev.iamqwert.fonts.data.cache.MetadataCache
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.PreferencesStore
import dev.iamqwert.fonts.data.remote.GoogleFontsApi
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.FontsRepository
import dev.iamqwert.fonts.data.repository.IconsRepository
import dev.iamqwert.fonts.data.repository.LibraryRepository

class FontsApp : Application() {
    val preferencesStore: PreferencesStore by lazy { PreferencesStore(this) }
    val api: GoogleFontsApi by lazy { GoogleFontsApi() }
    val metadataCache: MetadataCache by lazy { MetadataCache(this) }
    val typefaceCache: TypefaceCache by lazy { TypefaceCache(this, api) }
    val fontsRepository: FontsRepository by lazy { FontsRepository(api, metadataCache, typefaceCache) }
    val iconsRepository: IconsRepository by lazy { IconsRepository(api, metadataCache, typefaceCache) }
    val bagRepository: BagRepository by lazy { BagRepository(preferencesStore) }
    val libraryRepository: LibraryRepository by lazy { LibraryRepository(preferencesStore) }
}
