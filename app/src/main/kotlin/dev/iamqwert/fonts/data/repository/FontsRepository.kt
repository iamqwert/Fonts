package dev.iamqwert.fonts.data.repository

import dev.iamqwert.fonts.data.cache.MetadataCache
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.local.BaselineCatalog
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.remote.GoogleFontsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface FontsCatalogSource {
    val catalog: StateFlow<FontsCatalogPayload>
    val isRefreshing: StateFlow<Boolean>
    val isUsingBaseline: StateFlow<Boolean>

    suspend fun loadInitial()
    suspend fun refresh(force: Boolean = true)
}

class FontsRepository(
    private val api: GoogleFontsApi,
    private val metadataCache: MetadataCache,
    val typefaceCache: TypefaceCache,
) : FontsCatalogSource {
    private val mutex = Mutex()

    private val _catalog = MutableStateFlow(BaselineCatalog.defaultFontsPayload)
    override val catalog: StateFlow<FontsCatalogPayload> = _catalog.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    override val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isUsingBaseline = MutableStateFlow(true)
    override val isUsingBaseline: StateFlow<Boolean> = _isUsingBaseline.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    override suspend fun loadInitial() {
        val cached = metadataCache.loadFonts()
        if (cached != null && cached.families.isNotEmpty()) {
            _catalog.value = cached
            _isUsingBaseline.value = false
        }
        val ageMillis = System.currentTimeMillis() - (cached?.fetchedAtMillis ?: 0L)
        val missingSemanticTags = cached != null && cached.families.none { it.tags.isNotEmpty() }
        if (cached == null || ageMillis > CACHE_TTL_MILLIS || missingSemanticTags) {
            refresh(force = cached == null)
        }
    }

    override suspend fun refresh(force: Boolean) = mutex.withLock {
        if (_isRefreshing.value && !force) return@withLock
        _isRefreshing.value = true
        _lastError.value = null
        try {
            val remote = api.fetchFontsCatalog()
            if (remote.families.isNotEmpty()) {
                _catalog.value = remote
                _isUsingBaseline.value = false
                metadataCache.saveFonts(remote)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _lastError.value = e.message ?: "Network error"
        } finally {
            _isRefreshing.value = false
        }
    }

    companion object {
        private const val CACHE_TTL_MILLIS = 1000L * 60 * 60 * 24 * 3 // 3 days
    }
}
