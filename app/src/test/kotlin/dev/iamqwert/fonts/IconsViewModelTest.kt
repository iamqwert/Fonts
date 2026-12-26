package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.local.IconCategoryLocalizer
import dev.iamqwert.fonts.data.model.IconSet
import dev.iamqwert.fonts.data.model.IconSortOrder
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.LibraryRepository
import dev.iamqwert.fonts.ui.icons.IconsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IconsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleIcons = listOf(
        SymbolIconItem(
            name = "home",
            codepoint = 0xE88A,
            popularity = 100,
            categories = listOf("action"),
            tags = listOf("house", "main"),
            isMaterialSymbol = true,
            isMaterialIcon = true,
        ),
        SymbolIconItem(
            name = "search",
            codepoint = 0xE8B6,
            popularity = 90,
            categories = listOf("action"),
            tags = listOf("find", "lookup"),
            isMaterialSymbol = true,
            isMaterialIcon = true,
        ),
        SymbolIconItem(
            name = "brand_family",
            codepoint = 0xF4F1,
            popularity = 50,
            categories = listOf("design"),
            tags = listOf("typography"),
            isMaterialSymbol = true,
            isMaterialIcon = false,
        ),
    )

    private fun createViewModel(): IconsViewModel {
        val prefs = FakePreferencesDataSource()
        val catalogSource = FakeIconsCatalogSource(
            IconsCatalogPayload(icons = sampleIcons, categories = listOf("action", "design")),
        )
        return IconsViewModel(
            iconsRepository = catalogSource,
            symbolFontStatusSource = FakeSymbolFontStatusSource(),
            bagRepository = BagRepository(prefs),
            libraryRepository = LibraryRepository(prefs),
            computationDispatcher = mainDispatcherRule.dispatcher,
        )
    }

    @Test
    fun filteringSortingAndIconSetSwitch_workAsExpected() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(3, vm.uiState.value.icons.size)

        vm.setQuery("house")
        assertEquals(listOf("home"), vm.uiState.value.icons.map { it.name })

        vm.clearFilters()
        vm.setSortOrder(IconSortOrder.NAME)
        assertEquals(listOf("brand_family", "home", "search"), vm.uiState.value.icons.map { it.name })

        vm.toggleAxesPanel()
        assertTrue(vm.uiState.value.showAxesPanel)

        // Switching to classic Material Icons excludes symbol-only icons and collapses variable axes panel
        vm.setIconSet(IconSet.MATERIAL_ICONS)
        assertEquals(listOf("home", "search"), vm.uiState.value.icons.map { it.name })
        assertFalse(vm.uiState.value.showAxesPanel)
        assertEquals(SymbolStyle.ICONS_OUTLINED, vm.uiState.value.filter.style)

        collectJob.cancel()
    }

    @Test
    fun selectIcon_isolatesSheetAxesRecordsHistoryAndFetchesSvg() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        val home = sampleIcons.first()
        vm.selectIcon(home)
        advanceUntilIdle()

        assertEquals("home", vm.uiState.value.selectedIcon?.name)
        assertNotNull(vm.uiState.value.selectedIconSvg)
        assertTrue(vm.uiState.value.library.history.any { it.key == "home" })

        // Adjusting axes inside the detail sheet must NOT mutate home list filter axes
        vm.updateSelectedIconAxes(SymbolAxes(fill = 1f, weight = 700f))
        assertEquals(1f, vm.uiState.value.selectedIconAxes.fill, 0.001f)
        assertEquals(0f, vm.uiState.value.filter.axes.fill, 0.001f)

        vm.toggleIconInBag(home)
        vm.toggleFavoriteIcon(home)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.bag.containsIcon("home", SymbolStyle.OUTLINED))
        assertTrue(vm.uiState.value.library.isIconFavorite("home", SymbolStyle.OUTLINED))

        collectJob.cancel()
    }

    @Test
    fun searchSuggestions_predictIconsAndTagsOnlyWhenQueryNonBlank() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        // Blank query produces no suggestions (not search history)
        assertTrue(vm.uiState.value.searchSuggestions.isEmpty())

        // Prefix matches icon name and related tag
        vm.setQuery("ho")
        val hoQueries = vm.uiState.value.searchSuggestions.map { it.query }
        assertEquals(listOf("home", "house"), hoQueries)

        // Exact query is excluded so dropdown does not repeat typed term
        vm.setQuery("home")
        assertFalse(vm.uiState.value.searchSuggestions.any { it.query == "home" })

        // Respects active icon set (Material Icons excludes symbol-only brand_family)
        vm.setIconSet(IconSet.MATERIAL_ICONS)
        vm.setQuery("bra")
        assertTrue(vm.uiState.value.searchSuggestions.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun categories_followActiveIconSetAndClearInvalidSelectionOnSwitch() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        // Symbols includes both action and symbol-only design
        assertEquals(listOf("action", "design"), vm.uiState.value.categories)
        vm.setCategory("design")
        assertEquals(listOf("brand_family"), vm.uiState.value.icons.map { it.name })

        // Switching to Material Icons hides symbol-only categories and resets invalid selection
        vm.setIconSet(IconSet.MATERIAL_ICONS)
        assertEquals(listOf("action"), vm.uiState.value.categories)
        assertNull(vm.uiState.value.filter.selectedCategory)
        assertEquals(listOf("home", "search"), vm.uiState.value.icons.map { it.name })

        // Shared category is preserved when switching back to Symbols
        vm.setCategory("action")
        vm.setIconSet(IconSet.MATERIAL_SYMBOLS)
        assertEquals("action", vm.uiState.value.filter.selectedCategory)
        assertEquals(listOf("home", "search"), vm.uiState.value.icons.map { it.name })

        collectJob.cancel()
    }

    @Test
    fun iconCategoryLocalizer_translatesKnownCategoriesInChineseAndPreservesEnglish() {
        assertEquals("界面操作", IconCategoryLocalizer.localize("UI actions", isChinese = true))
        assertEquals("影音", IconCategoryLocalizer.localize("Audio & Video", isChinese = true))
        assertEquals("商务与支付", IconCategoryLocalizer.localize("Business & Payments", isChinese = true))
        assertEquals("通讯", IconCategoryLocalizer.localize("Communicate", isChinese = true))
        assertEquals("交通", IconCategoryLocalizer.localize("Transit", isChinese = true))
        assertEquals("Android", IconCategoryLocalizer.localize("Android", isChinese = true))
        assertEquals("UI actions", IconCategoryLocalizer.localize("UI actions", isChinese = false))
    }
}
