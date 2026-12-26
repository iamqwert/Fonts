package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.remote.GoogleFontsApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleFontsApiParsingTest {

    private val api = GoogleFontsApi()

    private fun gstaticUrl(path: String): String =
        buildString {
            append("https")
            append("://")
            append("fonts.gstatic.com")
            append(path)
        }

    @Test
    fun stripXssiPrefixRemovesGoogleGuardLine() {
        val raw = ")]}'\n{\"familyMetadataList\":[]}"
        assertEquals("{\"familyMetadataList\":[]}", api.stripXssiPrefix(raw))
        assertEquals("{\"ok\":true}", api.stripXssiPrefix("  {\"ok\":true}"))
    }

    @Test
    fun extractFontUrlHandlesStaticAndDynamicSubsetCss() {
        val staticUrl = gstaticUrl("/s/inter/v18/test.ttf")
        val staticCss = """
            @font-face {
              font-family: 'Inter';
              src: url($staticUrl) format('truetype');
            }
        """.trimIndent()
        assertEquals(staticUrl, GoogleFontsApi.extractFontUrl(staticCss))

        val dynamicUrl = gstaticUrl("/l/font?kit=abc123&skey=def456&v=v37")
        val dynamicSubsetCss = """
            @font-face {
              font-family: 'Noto Sans SC';
              src: url($dynamicUrl);
            }
        """.trimIndent()
        assertEquals(dynamicUrl, GoogleFontsApi.extractFontUrl(dynamicSubsetCss))

        assertNull(GoogleFontsApi.extractFontUrl("/* empty */"))
    }

    @Test
    fun parseFontsCatalogJsonExtractsRegistryAxesSubsetsAndVariants() {
        val raw = """
            )]}'
            {
              "axisRegistry": [
                {
                  "tag": "wght",
                  "displayName": "Weight",
                  "min": 100,
                  "max": 900,
                  "defaultValue": 400,
                  "description": "Stroke thickness"
                }
              ],
              "familyMetadataList": [
                {
                  "family": "Inter",
                  "category": "Sans Serif",
                  "classifications": ["Display", "Symbols"],
                  "stroke": "Sans Serif",
                  "colorCapabilities": ["COLRV1"],
                  "size": 123456,
                  "subsets": ["latin", "menu", "latin-ext"],
                  "fonts": {
                    "700": {},
                    "400i": {},
                    "400": { "thickness": 5, "slant": 2, "width": 6 }
                  },
                  "axes": [
                    { "tag": "wght", "min": 100, "max": 900, "defaultValue": 400 }
                  ],
                  "designers": ["Rasmus Andersson"],
                  "defaultSort": 2,
                  "popularity": 5,
                  "isNoto": false,
                  "isOpenSource": true
                }
              ]
            }
        """.trimIndent()

        val payload = api.parseFontsCatalogJson(raw, fetchedAtMillis = 1000L)
        assertEquals(1, payload.axisRegistry.size)
        assertEquals("wght", payload.axisRegistry.first().tag)
        assertEquals(1, payload.families.size)

        val inter = payload.families.first()
        assertEquals("Inter", inter.family)
        assertEquals(listOf("Display", "Symbols"), inter.classifications)
        assertEquals(listOf("COLRV1"), inter.colorCapabilities)
        assertTrue(inter.isColor)
        assertEquals(5, inter.thickness)
        assertEquals(2, inter.slant)
        assertEquals(6, inter.width)
        assertEquals(listOf("latin", "latin-ext"), inter.subsets)
        assertEquals(listOf("400", "400i", "700"), inter.variants)
        assertTrue(inter.isVariable)
        assertTrue(inter.hasItalic)
        assertEquals(2, inter.defaultSort)
    }

    @Test
    fun parseFontTagsCsvExtractsSupportedGroupsAndIgnoresInternalTags() {
        val csv = """
            Family,Group/Tag,Weight
            Roboto,/Expressive/Business,100
            Roboto,/Sans/Neo Grotesque,85.5
            Roboto,/Quality/Spacing,100
            "UoqMunThenKhung","/Seasonal/Lunar New Year",80
            ZeroWeight,/Expressive/Happy,0
        """.trimIndent()

        val parsed = api.parseFontTagsCsv(csv)
        assertEquals(
            listOf("/Expressive/Business", "/Sans/Neo Grotesque"),
            parsed["Roboto"],
        )
        assertEquals(
            listOf("/Seasonal/Lunar New Year"),
            parsed["UoqMunThenKhung"],
        )
        assertNull(parsed["ZeroWeight"])
    }

    @Test
    fun parseIconsCatalogJsonFiltersUnsupportedFamiliesAndSortsByPopularity() {
        val raw = """
            )]}'
            {
              "icons": [
                {
                  "name": "low_pop",
                  "codepoint": 59530,
                  "version": 3,
                  "popularity": 10,
                  "categories": ["Action"],
                  "tags": ["test"],
                  "unsupported_families": ["Material Icons", "Material Icons Outlined", "Material Icons Round", "Material Icons Sharp", "Material Icons Two Tone"]
                },
                {
                  "name": "high_pop",
                  "codepoint": 59531,
                  "version": 5,
                  "popularity": 999,
                  "categories": ["Navigation"],
                  "tags": ["home"],
                  "unsupported_families": []
                },
                {
                  "name": "dropped_icon",
                  "codepoint": 59532,
                  "popularity": 500,
                  "unsupported_families": [
                    "Material Symbols Outlined",
                    "Material Symbols Rounded",
                    "Material Symbols Sharp",
                    "Material Icons",
                    "Material Icons Outlined",
                    "Material Icons Round",
                    "Material Icons Sharp",
                    "Material Icons Two Tone"
                  ]
                }
              ]
            }
        """.trimIndent()

        val payload = api.parseIconsCatalogJson(raw, fetchedAtMillis = 2000L)
        assertEquals(2, payload.icons.size)
        assertEquals("high_pop", payload.icons[0].name)
        assertTrue(payload.icons[0].isMaterialSymbol)
        assertTrue(payload.icons[0].isMaterialIcon)

        assertEquals("low_pop", payload.icons[1].name)
        assertTrue(payload.icons[1].isMaterialSymbol)
        assertFalse(payload.icons[1].isMaterialIcon)
        assertEquals(listOf("Action", "Navigation"), payload.categories)
    }
}
