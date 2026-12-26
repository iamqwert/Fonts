package dev.iamqwert.fonts.export

import dev.iamqwert.fonts.data.model.BagFontItem
import dev.iamqwert.fonts.data.model.BagIconItem
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.SelectionBagState
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolIconItem
import dev.iamqwert.fonts.data.model.SymbolStyle
import java.net.URLEncoder

object CodeGenerators {

    fun fontWebLink(family: FontFamilyItem, selectedAxes: Map<String, Float> = emptyMap()): String {
        val param = buildFontQueryParam(family.family, family.isVariable, selectedAxes, 400)
        return """
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=$param&display=swap" rel="stylesheet">
        """.trimIndent()
    }

    fun fontCssRule(family: FontFamilyItem, selectedAxes: Map<String, Float> = emptyMap()): String {
        val fallback = when (family.category.lowercase()) {
            "serif" -> "serif"
            "monospace" -> "monospace"
            "handwriting" -> "cursive"
            else -> "sans-serif"
        }
        val slug = family.family.lowercase().replace(Regex("[^a-z0-9]+"), "-")
        val wght = selectedAxes["wght"]?.toInt() ?: 400
        return """
            .$slug {
              font-family: "${family.family}", $fallback;
              font-optical-sizing: auto;
              font-weight: $wght;
              font-style: normal;
            }
        """.trimIndent()
    }

    fun fontComposeSnippet(family: FontFamilyItem, selectedAxes: Map<String, Float> = emptyMap()): String {
        val valName = family.family.replace(Regex("[^A-Za-z0-9]"), "").replaceFirstChar { it.uppercase() }
        val resName = family.family.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val wght = selectedAxes["wght"]?.toInt() ?: 400
        return buildString {
            appendLine("val ${valName}FontFamily = FontFamily(")
            appendLine("    Font(")
            appendLine("        resId = R.font.$resName,")
            appendLine("        weight = FontWeight($wght),")
            if (selectedAxes.isNotEmpty()) {
                val args = selectedAxes.entries.sortedBy { it.key }.joinToString(", ") { (k, v) ->
                    "FontVariation.Setting(\"$k\", ${formatNum(v)}f)"
                }
                appendLine("        variationSettings = FontVariation.Settings($args),")
            }
            appendLine("    )")
            append(")")
        }
    }

    fun iconHtmlSnippet(icon: SymbolIconItem, style: SymbolStyle, axes: SymbolAxes): String {
        val familyEnc = URLEncoder.encode(style.cssFamily, Charsets.UTF_8.name())
        return if (style.isVariable) {
            val link = "https://fonts.googleapis.com/css2?family=$familyEnc:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200"
            """
                <link rel="stylesheet" href="$link" />
                <span class="${style.cssClass}" style="font-variation-settings: ${axes.toVariationSettings()};">
                  ${icon.name}
                </span>
            """.trimIndent()
        } else {
            val link = "https://fonts.googleapis.com/css2?family=$familyEnc"
            """
                <link rel="stylesheet" href="$link" />
                <span class="${style.cssClass}">
                  ${icon.name}
                </span>
            """.trimIndent()
        }
    }

    fun iconFlutterSnippet(icon: SymbolIconItem, style: SymbolStyle, axes: SymbolAxes): String {
        val hex = icon.codepointHex.lowercase()
        return if (style.isVariable) {
            """
                Icon(
                  IconData(0x$hex, fontFamily: '${style.cssFamily}'),
                  size: ${formatNum(axes.opticalSize)}.0,
                  fill: ${formatNum(axes.fill)}.0,
                  weight: ${formatNum(axes.weight)}.0,
                  grade: ${formatNum(axes.grade)}.0,
                  opticalSize: ${formatNum(axes.opticalSize)}.0,
                )
            """.trimIndent()
        } else {
            """
                Icon(
                  IconData(0x$hex, fontFamily: '${style.cssFamily}'),
                  size: 24.0,
                )
            """.trimIndent()
        }
    }

    fun iconIosSnippet(icon: SymbolIconItem, style: SymbolStyle, axes: SymbolAxes): String {
        val hex = icon.codepointHex.uppercase()
        return """
            Text("\u{$hex}")
                .font(.custom("${style.cssFamily}", size: ${formatNum(axes.opticalSize)}))
        """.trimIndent()
    }

    fun svgToVectorDrawableXml(svg: String, sizeDp: Int = 24): String {
        val viewBox = VIEWBOX_REGEX.find(svg)?.groupValues?.getOrNull(1)
            ?.split(Regex("[\\s,]+"))
            ?.mapNotNull { it.toFloatOrNull() }
        val minX = viewBox?.getOrNull(0) ?: 0f
        val minY = viewBox?.getOrNull(1) ?: 0f
        val vw = viewBox?.getOrNull(2) ?: 960f
        val vh = viewBox?.getOrNull(3) ?: 960f
        val paths = extractSvgPaths(svg)
        val pathNodes = paths.joinToString("\n") { p ->
            buildString {
                appendLine("<path")
                appendLine("    android:fillColor=\"@android:color/white\"")
                p.fillAlpha?.let { appendLine("    android:fillAlpha=\"${formatNum(it)}\"") }
                append("    android:pathData=\"${p.d}\" />")
            }
        }
        val body = if (minX != 0f || minY != 0f) {
            buildString {
                appendLine("<group")
                appendLine("    android:translateX=\"${formatNum(-minX)}\"")
                appendLine("    android:translateY=\"${formatNum(-minY)}\">")
                appendLine(pathNodes.prependIndent("    "))
                append("</group>")
            }.prependIndent("    ")
        } else {
            pathNodes.prependIndent("    ")
        }
        return buildString {
            appendLine("<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"")
            appendLine("    android:width=\"${sizeDp}dp\"")
            appendLine("    android:height=\"${sizeDp}dp\"")
            appendLine("    android:viewportWidth=\"${formatNum(vw)}\"")
            appendLine("    android:viewportHeight=\"${formatNum(vh)}\"")
            appendLine("    android:tint=\"?attr/colorControlNormal\">")
            if (body.isNotBlank()) appendLine(body)
            append("</vector>")
        }
    }

    fun svgToComposeImageVector(svg: String, iconName: String, sizeDp: Int = 24): String {
        val pascal = iconName.split('_').joinToString("") { part ->
            part.replaceFirstChar { it.uppercase() }
        }
        val viewBox = VIEWBOX_REGEX.find(svg)?.groupValues?.getOrNull(1)
            ?.split(Regex("[\\s,]+"))
            ?.mapNotNull { it.toFloatOrNull() }
        val minX = viewBox?.getOrNull(0) ?: 0f
        val minY = viewBox?.getOrNull(1) ?: 0f
        val vw = viewBox?.getOrNull(2) ?: 960f
        val vh = viewBox?.getOrNull(3) ?: 960f
        val paths = extractSvgPaths(svg)
        val pathCalls = paths.joinToString("\n") { p ->
            val cmds = parseSvgPathToComposeCalls(p.d)
            val alphaArg = p.fillAlpha?.let { ", fillAlpha = ${formatNum(it)}f" }.orEmpty()
            buildString {
                appendLine("path(fill = SolidColor(Color.Black)$alphaArg) {")
                if (cmds.isNotBlank()) appendLine(cmds.prependIndent("    "))
                append("}")
            }
        }
        val body = if (minX != 0f || minY != 0f) {
            buildString {
                appendLine("group(translationX = ${formatNum(-minX)}f, translationY = ${formatNum(-minY)}f) {")
                if (pathCalls.isNotBlank()) appendLine(pathCalls.prependIndent("    "))
                append("}")
            }.prependIndent("        ")
        } else {
            pathCalls.prependIndent("        ")
        }
        return buildString {
            appendLine("val $pascal: ImageVector by lazy {")
            appendLine("    ImageVector.Builder(")
            appendLine("        name = \"$pascal\",")
            appendLine("        defaultWidth = $sizeDp.dp,")
            appendLine("        defaultHeight = $sizeDp.dp,")
            appendLine("        viewportWidth = ${formatNum(vw)}f,")
            appendLine("        viewportHeight = ${formatNum(vh)}f,")
            appendLine("    ).apply {")
            if (body.isNotBlank()) appendLine(body)
            appendLine("    }.build()")
            append("}")
        }
    }

    fun bagWebLink(bag: SelectionBagState): String {
        val params = buildBagQueryParams(bag)
        if (params.isEmpty()) return ""
        val href = "https://fonts.googleapis.com/css2?${params.joinToString("&")}&display=swap"
        return """
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="$href" rel="stylesheet">
        """.trimIndent()
    }

    fun bagCssImport(bag: SelectionBagState): String {
        val params = buildBagQueryParams(bag)
        if (params.isEmpty()) return ""
        return """@import url('https://fonts.googleapis.com/css2?${params.joinToString("&")}&display=swap');"""
    }

    fun bagComposeBundle(bag: SelectionBagState): String {
        val sections = mutableListOf<String>()
        bag.fonts.forEach { font: BagFontItem ->
            val valName = font.family.replace(Regex("[^A-Za-z0-9]"), "").replaceFirstChar { it.uppercase() }
            val resName = font.family.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            val variants = dev.iamqwert.fonts.data.model.sortBagVariants(font.effectiveVariants())
            val fontEntries = variants.joinToString(",\n") { variant ->
                val isItalic = variant.endsWith("i")
                val weight = variant.removeSuffix("i").toIntOrNull() ?: font.selectedWeight
                val resSuffix = if (variants.size > 1 || isItalic) {
                    if (isItalic) "_${weight}_italic" else "_$weight"
                } else {
                    ""
                }
                val styleArg = if (isItalic) ", style = FontStyle.Italic" else ""
                "    Font(R.font.$resName$resSuffix, FontWeight($weight)$styleArg)"
            }
            sections.add("val ${valName}FontFamily = FontFamily(\n$fontEntries\n)")
        }
        if (bag.icons.isNotEmpty()) {
            val entries = bag.icons.joinToString("\n") { icon: BagIconItem ->
                "    \"${icon.name}\" to 0x${icon.codepointHex}, // ${icon.style.displayName} (${icon.axes.toVariationSettings()})"
            }
            sections.add("val selectedSymbols = mapOf(\n$entries\n)")
        }
        return sections.joinToString("\n\n")
    }

    private fun buildBagQueryParams(bag: SelectionBagState): List<String> {
        val params = mutableListOf<String>()
        bag.fonts.forEach { font ->
            params.add(
                "family=" + buildFontQueryParam(
                    family = font.family,
                    isVariable = font.isVariable,
                    selectedAxes = font.selectedAxes,
                    weight = font.selectedWeight,
                    selectedVariants = font.selectedVariants,
                ),
            )
        }
        bag.icons.groupBy { it.style }.forEach { (style, icons) ->
            val fam = URLEncoder.encode(style.cssFamily, Charsets.UTF_8.name())
            if (style.isVariable) {
                val names = icons.map { it.name }.distinct().sorted().joinToString(",")
                params.add("family=$fam:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200&icon_names=$names")
            } else {
                params.add("family=$fam")
            }
        }
        return params
    }

    private fun buildFontQueryParam(
        family: String,
        isVariable: Boolean,
        selectedAxes: Map<String, Float>,
        weight: Int,
        selectedVariants: List<String> = emptyList(),
    ): String {
        val encoded = URLEncoder.encode(family, Charsets.UTF_8.name())
        val normalizedVariants = dev.iamqwert.fonts.data.model.sortBagVariants(selectedVariants)
        if (normalizedVariants.isNotEmpty()) {
            val parsed = normalizedVariants.map { token ->
                val isItalic = token.endsWith("i")
                val w = token.removeSuffix("i").toIntOrNull() ?: 400
                isItalic to w
            }
            val hasItalic = parsed.any { it.first }
            if (hasItalic) {
                val tuples = parsed
                    .sortedWith(compareBy<Pair<Boolean, Int>>({ it.first }, { it.second }))
                    .joinToString(";") { (ital, w) -> "${if (ital) 1 else 0},$w" }
                return "$encoded:ital,wght@$tuples"
            }
            if (parsed.size > 1 || !isVariable || selectedAxes.isEmpty()) {
                val weights = parsed.map { it.second }.distinct().sorted()
                return if (weights == listOf(400)) encoded else "$encoded:wght@${weights.joinToString(";")}"
            }
        }
        return if (isVariable && selectedAxes.isNotEmpty()) {
            val sorted = selectedAxes.entries.sortedBy { it.key }
            val tags = sorted.joinToString(",") { it.key }
            val vals = sorted.joinToString(",") { formatNum(it.value) }
            "$encoded:$tags@$vals"
        } else if (weight != 400) {
            "$encoded:wght@$weight"
        } else {
            encoded
        }
    }

    private fun formatNum(v: Float): String {
        val rounded = kotlin.math.round(v * 100f) / 100f
        return if (rounded == rounded.toInt().toFloat()) rounded.toInt().toString()
        else rounded.toString()
    }

    /**
     * Parses standard SVG path commands (M/m/L/l/H/h/V/v/C/c/S/s/Q/q/T/t/A/a/Z/z)
     * into Jetpack Compose ImageVector PathBuilder DSL lines.
     */
    internal fun parseSvgPathToComposeCalls(d: String): String {
        val tokens = PATH_TOKEN_REGEX.findAll(d).map { it.value }.toList()
        val out = mutableListOf<String>()
        var i = 0
        var cmd = ' '

        fun hasNum(): Boolean = i < tokens.size && !tokens[i][0].isLetter()
        fun nextNum(): Float = tokens[i++].toFloat()
        fun f(v: Float): String = "${formatNum(v)}f"

        while (i < tokens.size) {
            if (tokens[i][0].isLetter()) {
                cmd = tokens[i++][0]
            }
            when (cmd) {
                'M' -> {
                    out.add("moveTo(${f(nextNum())}, ${f(nextNum())})")
                    cmd = 'L'
                }
                'm' -> {
                    out.add("moveToRelative(${f(nextNum())}, ${f(nextNum())})")
                    cmd = 'l'
                }
                'L' -> out.add("lineTo(${f(nextNum())}, ${f(nextNum())})")
                'l' -> out.add("lineToRelative(${f(nextNum())}, ${f(nextNum())})")
                'H' -> out.add("horizontalLineTo(${f(nextNum())})")
                'h' -> out.add("horizontalLineToRelative(${f(nextNum())})")
                'V' -> out.add("verticalLineTo(${f(nextNum())})")
                'v' -> out.add("verticalLineToRelative(${f(nextNum())})")
                'C' -> out.add(
                    "curveTo(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'c' -> out.add(
                    "curveToRelative(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'S' -> out.add(
                    "reflectiveCurveTo(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                's' -> out.add(
                    "reflectiveCurveToRelative(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'Q' -> out.add(
                    "quadTo(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'q' -> out.add(
                    "quadToRelative(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'T' -> out.add("reflectiveQuadTo(${f(nextNum())}, ${f(nextNum())})")
                't' -> out.add("reflectiveQuadToRelative(${f(nextNum())}, ${f(nextNum())})")
                'A' -> out.add(
                    "arcTo(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${nextNum() != 0f}, ${nextNum() != 0f}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'a' -> out.add(
                    "arcToRelative(${f(nextNum())}, ${f(nextNum())}, ${f(nextNum())}, ${nextNum() != 0f}, ${nextNum() != 0f}, ${f(nextNum())}, ${f(nextNum())})",
                )
                'Z', 'z' -> {
                    out.add("close()")
                    if (!hasNum()) cmd = ' '
                }
                else -> i++
            }
        }
        return out.joinToString("\n")
    }

    private data class SvgPathEntry(val d: String, val fillAlpha: Float?)

    private fun extractSvgPaths(svg: String): List<SvgPathEntry> =
        PATH_TAG_REGEX.findAll(svg).mapNotNull { match ->
            val attrs = match.groupValues[1]
            if (FILL_NONE_REGEX.containsMatchIn(attrs)) return@mapNotNull null
            val d = ATTR_D_REGEX.find(attrs)?.groupValues?.getOrNull(1) ?: return@mapNotNull null
            val opacity = ATTR_OPACITY_REGEX.find(attrs)?.groupValues?.getOrNull(1)?.toFloatOrNull()
                ?.takeIf { it < 1f }
            SvgPathEntry(d = d, fillAlpha = opacity)
        }.toList()

    private val VIEWBOX_REGEX = Regex("""viewBox="([^"]+)"""")
    private val PATH_TAG_REGEX = Regex("""<path\b([^>]*)>""")
    private val FILL_NONE_REGEX = Regex("""\bfill="none"""")
    private val ATTR_D_REGEX = Regex("""\bd="([^"]+)"""")
    private val ATTR_OPACITY_REGEX = Regex("""\b(?:fill-)?opacity="([^"]+)"""")
    private val PATH_TOKEN_REGEX = Regex("""[a-zA-Z]|[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?""")
}
