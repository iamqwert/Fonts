package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.cache.SymbolFontStatus
import dev.iamqwert.fonts.data.cache.SymbolFontStatusSource
import dev.iamqwert.fonts.data.local.PreferencesDataSource
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import dev.iamqwert.fonts.data.model.LibraryState
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.data.repository.FontsCatalogSource
import dev.iamqwert.fonts.data.repository.IconsCatalogSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakePreferencesDataSource(
    initialTheme: ThemeMode = ThemeMode.SYSTEM,
    initialBag: SelectionBagState = SelectionBagState(),
    initialPreviewText: String = "",
    initialLibrary: LibraryState = LibraryState(),
) : PreferencesDataSource {
    private val _themeMode = MutableStateFlow(initialTheme)
    private val _bagState = MutableStateFlow(initialBag)
    private val _previewText = MutableStateFlow(initialPreviewText)
    private val _libraryState = MutableStateFlow(initialLibrary)

    override val themeMode: Flow<ThemeMode> = _themeMode
    override val bagState: Flow<SelectionBagState> = _bagState
    override val previewText: Flow<String> = _previewText
    override val libraryState: Flow<LibraryState> = _libraryState

    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    override suspend fun saveBag(bag: SelectionBagState) {
        _bagState.value = bag
    }

    override suspend fun setPreviewText(text: String) {
        _previewText.value = text
    }

    override suspend fun saveLibrary(state: LibraryState) {
        _libraryState.value = state
    }
}

class FakeFontsCatalogSource(
    initialPayload: FontsCatalogPayload,
) : FontsCatalogSource {
    private val _catalog = MutableStateFlow(initialPayload)
    private val _isRefreshing = MutableStateFlow(false)
    private val _isUsingBaseline = MutableStateFlow(false)

    var loadInitialCalls: Int = 0
        private set
    var refreshCalls: Int = 0
        private set

    override val catalog: StateFlow<FontsCatalogPayload> = _catalog.asStateFlow()
    override val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    override val isUsingBaseline: StateFlow<Boolean> = _isUsingBaseline.asStateFlow()

    override suspend fun loadInitial() {
        loadInitialCalls++
    }

    override suspend fun refresh(force: Boolean) {
        refreshCalls++
    }
}

class FakeIconsCatalogSource(
    initialPayload: IconsCatalogPayload,
    private val svgProvider: (String, SymbolStyle, SymbolAxes) -> String = { name, style, _ ->
        "<svg data-name=\"$name\" data-style=\"${style.name}\"/>"
    },
) : IconsCatalogSource {
    private val _catalog = MutableStateFlow(initialPayload)
    private val _isRefreshing = MutableStateFlow(false)
    private val _isUsingBaseline = MutableStateFlow(false)

    var loadInitialCalls: Int = 0
        private set
    var refreshCalls: Int = 0
        private set

    override val catalog: StateFlow<IconsCatalogPayload> = _catalog.asStateFlow()
    override val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    override val isUsingBaseline: StateFlow<Boolean> = _isUsingBaseline.asStateFlow()

    override suspend fun loadInitial() {
        loadInitialCalls++
    }

    override suspend fun refresh(force: Boolean) {
        refreshCalls++
    }

    override suspend fun fetchSvg(
        iconName: String,
        style: SymbolStyle,
        axes: SymbolAxes,
        version: Int,
    ): String = svgProvider(iconName, style, axes)
}

class FakeSymbolFontStatusSource : SymbolFontStatusSource {
    private val _symbolStatus = MutableStateFlow(
        SymbolStyle.entries.associateWith<SymbolStyle, SymbolFontStatus> { SymbolFontStatus.Ready },
    )
    override val symbolStatus: StateFlow<Map<SymbolStyle, SymbolFontStatus>> = _symbolStatus.asStateFlow()

    val requestedStyles = mutableListOf<SymbolStyle>()

    override suspend fun ensureSymbolFontReady(style: SymbolStyle): File? {
        requestedStyles += style
        return null
    }
}
