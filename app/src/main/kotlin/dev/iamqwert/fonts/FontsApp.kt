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
    lateinit var preferencesStore: PreferencesStore
        private set
    lateinit var api: GoogleFontsApi
        private set
    lateinit var metadataCache: MetadataCache
        private set
    lateinit var typefaceCache: TypefaceCache
        private set
    lateinit var fontsRepository: FontsRepository
        private set
    lateinit var iconsRepository: IconsRepository
        private set
    lateinit var bagRepository: BagRepository
        private set
    lateinit var libraryRepository: LibraryRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesStore = PreferencesStore(this)
        api = GoogleFontsApi()
        metadataCache = MetadataCache(this)
        typefaceCache = TypefaceCache(this, api)
        fontsRepository = FontsRepository(api, metadataCache, typefaceCache)
        iconsRepository = IconsRepository(api, metadataCache, typefaceCache)
        bagRepository = BagRepository(preferencesStore)
        libraryRepository = LibraryRepository(preferencesStore)
    }
}
