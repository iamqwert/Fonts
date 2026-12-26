package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontSortOrder
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.repository.BagRepository
import dev.iamqwert.fonts.data.repository.LibraryRepository
import dev.iamqwert.fonts.ui.fonts.FontsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FontsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleFamilies = listOf(
        FontFamilyItem(
            family = "Inter",
            category = "Sans Serif",
            classifications = listOf("Symbols"),
            colorCapabilities = listOf("COLRV1"),
            thickness = 7,
            slant = 2,
            width = 6,
            tags = listOf("/Expressive/Business", "/Sans/Neo Grotesque"),
            designers = listOf("Rasmus Andersson"),
            variants = listOf("400", "500", "700"),
            axes = listOf(FontAxis("wght", 100f, 900f, 400f)),
            defaultSort = 1,
            popularity = 2,
            dateAdded = "2020-02-01",
        ),
        FontFamilyItem(
            family = "Playfair Display",
            category = "Serif",
            thickness = 4,
            slant = 6,
            width = 5,
            tags = listOf("/Expressive/Fancy", "/Serif/Transitional"),
            variants = listOf("400", "400i", "700", "700i"),
            axes = listOf(FontAxis("wght", 400f, 900f, 400f)),
            defaultSort = 2,
            popularity = 1,
            dateAdded = "2024-05-10",
        ),
        FontFamilyItem(
            family = "Noto Sans",
            category = "Sans Serif",
            subsets = listOf("latin", "greek"),
            variants = listOf("400"),
            defaultSort = 3,
            popularity = 3,
            dateAdded = "2019-01-01",
            isNoto = true,
        ),
        FontFamilyItem(
            family = "Roboto",
            category = "Sans Serif",
            variants = listOf("400", "700"),
            defaultSort = 4,
            popularity = 4,
            dateAdded = "2018-01-01",
        ),
        FontFamilyItem(
            family = "Lora",
            category = "Serif",
            variants = listOf("400", "700"),
            defaultSort = 5,
            popularity = 5,
            dateAdded = "2021-06-01",
        ),
    )

    private fun createViewModel(initialPreviewText: String = ""): FontsViewModel {
        val prefs = FakePreferencesDataSource(initialPreviewText = initialPreviewText)
        val catalogSource = FakeFontsCatalogSource(FontsCatalogPayload(families = sampleFamilies))
        return FontsViewModel(
            fontsRepository = catalogSource,
            bagRepository = BagRepository(prefs),
            libraryRepository = LibraryRepository(prefs),
            preferencesStore = prefs,
            computationDispatcher = mainDispatcherRule.dispatcher,
        )
    }

    @Test
    fun filteringAndSorting_applyExpectedPredicates() = runTest {
        val vm = createViewModel(initialPreviewText = "Hello Typography")
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals("Hello Typography", vm.uiState.value.filter.previewText)
        assertEquals(5, vm.uiState.value.families.size)

        vm.setVariableOnly(true)
        assertEquals(listOf("Inter", "Playfair Display"), vm.uiState.value.families.map { it.family })

        vm.setHasItalicOnly(true)
        assertEquals(listOf("Playfair Display"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setNotoOnly(true)
        assertEquals(listOf("Noto Sans"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setColorOnly(true)
        assertEquals(listOf("Inter"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.toggleCategory("Symbols")
        assertEquals(listOf("Inter"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setMinThickness(6)
        assertEquals(listOf("Inter"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setMinSlant(5)
        assertEquals(listOf("Playfair Display"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setMinWidth(6)
        assertEquals(listOf("Inter"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        // Same-group OR: Business or Fancy matches both Inter and Playfair Display
        vm.toggleTag("/Expressive/Business")
        vm.toggleTag("/Expressive/Fancy")
        assertEquals(listOf("Inter", "Playfair Display"), vm.uiState.value.families.map { it.family })
        // Cross-group AND: narrowing with Serif Transitional keeps only Playfair Display
        vm.toggleTag("/Serif/Transitional")
        assertEquals(listOf("Playfair Display"), vm.uiState.value.families.map { it.family })

        vm.clearFilters()
        vm.setSortOrder(FontSortOrder.POPULAR)
        assertEquals("Playfair Display", vm.uiState.value.families.first().family)

        vm.setSortOrder(FontSortOrder.ALPHA)
        assertEquals("Inter", vm.uiState.value.families.first().family)

        collectJob.cancel()
    }

    @Test
    fun compare_enforcesMaxLimitAndBagFavoritesUpdate() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        assertTrue(vm.toggleCompareFont("Inter"))
        assertTrue(vm.toggleCompareFont("Playfair Display"))
        assertTrue(vm.toggleCompareFont("Noto Sans"))
        assertTrue(vm.toggleCompareFont("Roboto"))
        assertFalse(vm.toggleCompareFont("Lora"))
        assertEquals(FontsViewModel.MAX_COMPARE_FONTS, vm.uiState.value.compare.familyNames.size)

        vm.setCompareFamilies(listOf("Playfair Display", "Inter", "UnknownFont"))
        assertEquals(listOf("Playfair Display", "Inter"), vm.uiState.value.compare.familyNames)

        vm.toggleFontInBag(sampleFamilies.first())
        vm.toggleFavoriteFont(sampleFamilies.first())
        advanceUntilIdle()

        assertTrue(vm.uiState.value.bag.containsFont("Inter"))
        assertTrue(vm.uiState.value.library.isFontFavorite("Inter"))

        collectJob.cancel()
    }

    @Test
    fun searchSuggestions_predictFamiliesAndCategoriesOnlyWhenQueryNonBlank() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        // Blank query produces no suggestions (not search history)
        assertTrue(vm.uiState.value.searchSuggestions.isEmpty())

        // Prefix match prioritizes matching font family
        vm.setQuery("ro")
        assertEquals(listOf("Roboto"), vm.uiState.value.searchSuggestions.map { it.query })

        // Word-start match finds "Noto Sans" and category "Sans Serif"
        vm.setQuery("san")
        val sanQueries = vm.uiState.value.searchSuggestions.map { it.query }
        assertEquals(listOf("Noto Sans", "Sans Serif"), sanQueries)

        // Exact match is excluded from suggestions
        vm.setQuery("Roboto")
        assertFalse(vm.uiState.value.searchSuggestions.any { it.query.equals("Roboto", ignoreCase = true) })

        collectJob.cancel()
    }

    @Test
    fun quickFilters_resetOtherFiltersAndPreserveDisplayPreferences() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        vm.setSortOrder(FontSortOrder.POPULAR)
        vm.setPreviewSize(40f)
        vm.setVariableOnly(true)

        vm.filterByTag("/Serif/Transitional")
        assertEquals(listOf("Playfair Display"), vm.uiState.value.families.map { it.family })
        assertEquals(FontSortOrder.POPULAR, vm.uiState.value.filter.sortOrder)
        assertEquals(40f, vm.uiState.value.filter.previewSizeSp)
        assertFalse(vm.uiState.value.filter.variableOnly)

        vm.filterByDesigner("Rasmus Andersson")
        assertEquals(listOf("Inter"), vm.uiState.value.families.map { it.family })
        assertTrue(vm.uiState.value.filter.selectedTags.isEmpty())

        vm.filterBySubset("greek")
        assertEquals(listOf("Noto Sans"), vm.uiState.value.families.map { it.family })
        assertEquals("", vm.uiState.value.filter.query)

        collectJob.cancel()
    }

    @Test
    fun previewPresetAndReset_updateStateAndPersistenceCleanly() = runTest {
        val vm = createViewModel()
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        advanceUntilIdle()

        assertEquals(dev.iamqwert.fonts.data.model.FontPreviewPreset.SENTENCE, vm.uiState.value.filter.previewPreset)

        vm.setPreviewPreset(dev.iamqwert.fonts.data.model.FontPreviewPreset.NUMERALS)
        assertEquals(dev.iamqwert.fonts.data.model.FontPreviewPreset.NUMERALS, vm.uiState.value.filter.previewPreset)

        vm.setPreviewText("Hello Fonts")
        assertEquals(dev.iamqwert.fonts.data.model.FontPreviewPreset.CUSTOM, vm.uiState.value.filter.previewPreset)
        assertEquals("Hello Fonts", vm.uiState.value.filter.previewText)

        vm.setPreviewSize(44f)
        vm.resetPreviewSettings()
        advanceUntilIdle()

        assertEquals(dev.iamqwert.fonts.data.model.FontPreviewPreset.SENTENCE, vm.uiState.value.filter.previewPreset)
        assertEquals("", vm.uiState.value.filter.previewText)
        assertEquals(28f, vm.uiState.value.filter.previewSizeSp)

        collectJob.cancel()
    }
}
