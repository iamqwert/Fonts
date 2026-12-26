package dev.iamqwert.fonts

import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle
import dev.iamqwert.fonts.export.CodeGenerators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeGeneratorsTest {

    @Test
    fun symbolAxesStaticSegment_matchesGoogleFontsConvention() {
        assertEquals("default", SymbolAxes().toStaticSvgAxisSegment())
        assertEquals("fill1", SymbolAxes(fill = 1f).toStaticSvgAxisSegment())
        assertEquals("wght300grad200fill1", SymbolAxes(fill = 1f, weight = 300f, grade = 200f).toStaticSvgAxisSegment())
        assertEquals("wght700gradN25fill1", SymbolAxes(fill = 1f, weight = 700f, grade = -25f).toStaticSvgAxisSegment())
        assertEquals("grad200", SymbolAxes(weight = 400f, grade = 200f, fill = 0f).toStaticSvgAxisSegment())
    }

    @Test
    fun svgToVectorDrawable_extractsViewBoxAndPaths() {
        val svg = """<svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px"><path d="M160-120v-480l320-240 320 240v480H160Z"/></svg>"""
        val xml = CodeGenerators.svgToVectorDrawableXml(svg, 24)
        assertTrue(xml.contains("""android:viewportWidth="960""""))
        assertTrue(xml.contains("""android:viewportHeight="960""""))
        assertTrue(xml.contains("""android:translateY="960""""))
        assertTrue(xml.contains("""android:pathData="M160-120v-480l320-240 320 240v480H160Z""""))
    }

    @Test
    fun svgToImageVector_generatesComposeDsl() {
        val svg = """<svg viewBox="0 -960 960 960"><path d="M100,200 L300,400 h50 v-60 Z"/></svg>"""
        val kt = CodeGenerators.svgToComposeImageVector(svg, "home_pin")
        assertTrue(kt.contains("val HomePin: ImageVector"))
        assertTrue(kt.contains("moveTo(100f, 200f)"))
        assertTrue(kt.contains("lineTo(300f, 400f)"))
        assertTrue(kt.contains("horizontalLineToRelative(50f)"))
        assertTrue(kt.contains("verticalLineToRelative(-60f)"))
        assertTrue(kt.contains("close()"))
    }

    @Test
    fun fontWebLink_encodesVariableAxes() {
        val fam = FontFamilyItem(
            family = "Open Sans",
            category = "Sans Serif",
            axes = listOf(FontAxis("wght", 300f, 800f, 400f)),
        )
        val link = CodeGenerators.fontWebLink(fam, mapOf("wght" to 600f))
        assertTrue(link.contains("family=Open+Sans:wght@600"))
    }

    @Test
    fun svgToVectorDrawable_skipsFillNoneAndPreservesTwoToneAlpha() {
        val svg = """<svg viewBox="0 0 24 24"><path d="M0 0h24v24H0V0z" fill="none"/><path d="M5 5h14v14H5z" opacity=".3"/><path d="M3 3h18v18H3z"/></svg>"""
        val xml = CodeGenerators.svgToVectorDrawableXml(svg, 24)
        assertTrue(!xml.contains("M0 0h24v24H0V0z"))
        assertTrue(xml.contains("""android:fillAlpha="0.3""""))
        assertTrue(xml.contains("""android:pathData="M3 3h18v18H3z""""))
        assertEquals(SymbolStyle.ICONS_OUTLINED, SymbolStyle.OUTLINED.mappedTo(dev.iamqwert.fonts.data.model.IconSet.MATERIAL_ICONS))
    }

    @Test
    fun generatedCodeSnippetsHaveCleanZeroLeadingIndent() {
        val fam = FontFamilyItem(
            family = "Roboto",
            category = "Sans Serif",
            axes = listOf(FontAxis("wght", 100f, 900f, 400f), FontAxis("wdth", 75f, 100f, 100f)),
        )
        val compose = CodeGenerators.fontComposeSnippet(fam, mapOf("wght" to 400f, "wdth" to 100f))
        assertTrue(compose.startsWith("val RobotoFontFamily = FontFamily("))
        assertTrue(compose.contains("\n        variationSettings = FontVariation.Settings("))

        val svg = """<svg viewBox="0 -960 960 960"><path d="M100,200 L300,400 Z"/></svg>"""
        assertTrue(CodeGenerators.svgToVectorDrawableXml(svg).startsWith("<vector xmlns:android="))
        assertTrue(CodeGenerators.svgToComposeImageVector(svg, "settings").startsWith("val Settings: ImageVector by lazy {"))
    }

    @Test
    fun bagEmbedGenerators_emitCss2ItalicAndMultiWeightAndComposeVariants() {
        val bag = dev.iamqwert.fonts.data.model.SelectionBagState(
            fonts = listOf(
                dev.iamqwert.fonts.data.model.BagFontItem(
                    family = "Playfair Display",
                    category = "Serif",
                    selectedWeight = 400,
                    selectedVariants = listOf("700i", "400", "700"),
                ),
            ),
        )
        val link = CodeGenerators.bagWebLink(bag)
        val cssImport = CodeGenerators.bagCssImport(bag)
        val compose = CodeGenerators.bagComposeBundle(bag)

        assertTrue(link.contains("family=Playfair+Display:ital,wght@0,400;0,700;1,700"))
        assertTrue(cssImport.contains("family=Playfair+Display:ital,wght@0,400;0,700;1,700"))
        assertTrue(compose.contains("Font(R.font.playfair_display_400, FontWeight(400))"))
        assertTrue(compose.contains("Font(R.font.playfair_display_700, FontWeight(700))"))
        assertTrue(compose.contains("Font(R.font.playfair_display_700_italic, FontWeight(700), style = FontStyle.Italic)"))
    }

    @Test
    fun iconPlatformSnippets_generateFlutterAndIosCode() {
        val icon = dev.iamqwert.fonts.data.model.SymbolIconItem(
            name = "home",
            codepoint = 0xE88A,
        )
        val axes = SymbolAxes(fill = 1f, weight = 500f, grade = 0f, opticalSize = 24f)

        val flutter = CodeGenerators.iconFlutterSnippet(icon, SymbolStyle.OUTLINED, axes)
        val ios = CodeGenerators.iconIosSnippet(icon, SymbolStyle.OUTLINED, axes)

        assertTrue(flutter.contains("IconData(0xe88a, fontFamily: 'Material Symbols Outlined')"))
        assertTrue(flutter.contains("weight: 500.0"))
        assertTrue(ios.contains("""Text("\u{E88A}")"""))
        assertTrue(ios.contains("Material Symbols Outlined"))
    }
}
