package dev.iamqwert.fonts

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainFlowSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tabsLibraryAndBagNavigationSmokeTest() {
        val activity = composeRule.activity
        val fontsTab = activity.getString(R.string.tab_fonts)
        val knowledgeTab = activity.getString(R.string.tab_knowledge)
        val iconsTab = activity.getString(R.string.tab_icons)
        val guidesTab = activity.getString(R.string.knowledge_tab_guides)
        val bagDesc = activity.getString(R.string.selection_bag)
        val libraryDesc = activity.getString(R.string.library_title)
        val backDesc = activity.getString(R.string.back)

        // Default landing is Icons tab
        composeRule.onNodeWithText(iconsTab).assertIsDisplayed()

        // Switch to Fonts tab
        composeRule.onNodeWithText(fontsTab).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.search_fonts)).assertIsDisplayed()

        // Switch to Knowledge tab
        composeRule.onNodeWithText(knowledgeTab).performClick()
        composeRule.onNodeWithText(guidesTab).assertIsDisplayed()

        // Open Selection Bag and return
        composeRule.onNodeWithContentDescription(bagDesc).performClick()
        composeRule.onNodeWithText(bagDesc).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(backDesc).performClick()

        // Open Favorites & History (Library) and return
        composeRule.onNodeWithContentDescription(libraryDesc).performClick()
        composeRule.onNodeWithText(libraryDesc).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(backDesc).performClick()
    }

    @Test
    fun fontsDetailNotoAndAboutDialogSmokeTest() {
        val activity = composeRule.activity
        val fontsTab = activity.getString(R.string.tab_fonts)
        val notoTitle = activity.getString(R.string.noto_title)
        val typeTester = activity.getString(R.string.type_tester)
        val aboutDesc = activity.getString(R.string.about_and_storage)
        val storageTitle = activity.getString(R.string.storage_section_title)
        val closeLabel = activity.getString(R.string.close)
        val backDesc = activity.getString(R.string.back)

        // Open Storage & About dialog from brand mark and close it
        composeRule.onNodeWithContentDescription(aboutDesc).performClick()
        composeRule.onNodeWithText(storageTitle).assertIsDisplayed()
        composeRule.onNodeWithText(closeLabel).performClick()

        // Switch to Fonts tab and open Noto hub
        composeRule.onNodeWithText(fontsTab).performClick()
        composeRule.onNodeWithText(notoTitle).performClick()
        composeRule.onNodeWithText(activity.getString(R.string.noto_hero_title)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(backDesc).performClick()

        // Open a baseline font detail screen and verify Type Tester
        composeRule.onNodeWithText("Roboto").performClick()
        composeRule.onNodeWithText(typeTester).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(backDesc).performClick()
    }
}
