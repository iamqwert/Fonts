package dev.iamqwert.fonts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkParserTest {

    private fun googleFontsUrl(pathAndQuery: String): String =
        buildString {
            append("https")
            append("://")
            append("fonts.google.com")
            append(pathAndQuery)
        }

    @Test
    fun parsesSpecimenDeepLinks() {
        assertEquals(
            AppLaunchTarget.OpenFontDetail("Roboto Flex"),
            DeepLinkParser.parseUrl(googleFontsUrl("/specimen/Roboto+Flex")),
        )
        assertEquals(
            AppLaunchTarget.OpenFontDetail("Noto Sans SC"),
            DeepLinkParser.parseUrl(googleFontsUrl("/specimen/Noto%20Sans%20SC?query=noto")),
        )
    }

    @Test
    fun parsesIconsDeepLinksWithQueryAndSelection() {
        assertEquals(
            AppLaunchTarget.OpenIcons(query = "search", iconName = null),
            DeepLinkParser.parseUrl(googleFontsUrl("/icons?icon.query=search")),
        )
        assertEquals(
            AppLaunchTarget.OpenIcons(query = null, iconName = "home"),
            DeepLinkParser.parseUrl(googleFontsUrl("/icons?selected=Material+Symbols+Outlined:home:FILL@0")),
        )
    }

    @Test
    fun parsesNotoKnowledgeAndHomeUrls() {
        assertEquals(
            AppLaunchTarget.OpenNoto,
            DeepLinkParser.parseUrl(googleFontsUrl("/noto")),
        )
        assertEquals(
            AppLaunchTarget.OpenFontDetail("Noto Serif"),
            DeepLinkParser.parseUrl(googleFontsUrl("/noto/specimen/Noto+Serif")),
        )
        assertEquals(
            AppLaunchTarget.OpenKnowledge,
            DeepLinkParser.parseUrl(googleFontsUrl("/knowledge/using_type")),
        )
        assertEquals(
            AppLaunchTarget.OpenFonts(query = "Inter"),
            DeepLinkParser.parseUrl(googleFontsUrl("/?query=Inter")),
        )
    }

    @Test
    fun parsesShortcutsAndRejectsUnknownHosts() {
        assertEquals(AppLaunchTarget.OpenIcons(), DeepLinkParser.parseShortcutTarget("icons"))
        assertEquals(AppLaunchTarget.OpenFonts(), DeepLinkParser.parseShortcutTarget("FONTS"))
        assertEquals(AppLaunchTarget.OpenLibrary, DeepLinkParser.parseShortcutTarget("library"))
        assertEquals(AppLaunchTarget.OpenBag, DeepLinkParser.parseShortcutTarget("bag"))
        assertNull(DeepLinkParser.parseShortcutTarget("unknown"))
        assertNull(DeepLinkParser.parseUrl("https" + "://other.invalid/specimen/Roboto"))
        assertNull(DeepLinkParser.parseUrl("not a valid url"))
        assertEquals(
            AppLaunchTarget.OpenFonts(),
            DeepLinkParser.parseUrl(googleFontsUrl("/specimen/..%2F..%2Fevil")),
        )
    }
}
