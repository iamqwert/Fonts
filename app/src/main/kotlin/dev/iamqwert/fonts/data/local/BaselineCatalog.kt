package dev.iamqwert.fonts.data.local

import dev.iamqwert.fonts.data.model.AxisRegistryEntry
import dev.iamqwert.fonts.data.model.FontAxis
import dev.iamqwert.fonts.data.model.FontFamilyItem
import dev.iamqwert.fonts.data.model.FontsCatalogPayload
import dev.iamqwert.fonts.data.model.IconsCatalogPayload
import dev.iamqwert.fonts.data.model.SymbolIconItem

/**
 * Curated offline baseline shown instantaneously on first launch before live metadata arrives.
 */
object BaselineCatalog {

    val defaultFontsPayload: FontsCatalogPayload by lazy {
        FontsCatalogPayload(
            axisRegistry = listOf(
                AxisRegistryEntry("wght", "Weight", 100f, 1000f, 400f, "Controls stroke thickness from thin to black."),
                AxisRegistryEntry("wdth", "Width", 25f, 151f, 100f, "Adjusts character width from condensed to expanded."),
                AxisRegistryEntry("slnt", "Slant", -15f, 0f, 0f, "Adjusts the angle of glyphs for oblique styling."),
                AxisRegistryEntry("opsz", "Optical Size", 6f, 144f, 14f, "Adapts stroke contrast and proportions to display size."),
                AxisRegistryEntry("GRAD", "Grade", -200f, 150f, 0f, "Subtly alters weight without changing glyph width."),
                AxisRegistryEntry("ROND", "Roundness", 0f, 100f, 0f, "Controls corner rounding across strokes."),
            ),
            families = listOf(
                FontFamilyItem(
                    family = "Roboto",
                    category = "Sans Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "greek", "vietnamese"),
                    variants = listOf("100", "300", "400", "500", "700", "900", "400i", "700i"),
                    axes = listOf(FontAxis("wdth", 75f, 100f, 100f), FontAxis("wght", 100f, 900f, 400f)),
                    designers = listOf("Christian Robertson", "ParaType", "Font Bureau"),
                    popularity = 1,
                    trending = 1,
                ),
                FontFamilyItem(
                    family = "Inter",
                    category = "Sans Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "greek", "vietnamese"),
                    variants = listOf("100", "200", "300", "400", "500", "600", "700", "800", "900"),
                    axes = listOf(FontAxis("opsz", 14f, 32f, 14f), FontAxis("wght", 100f, 900f, 400f)),
                    designers = listOf("Rasmus Andersson"),
                    popularity = 2,
                    trending = 2,
                ),
                FontFamilyItem(
                    family = "Open Sans",
                    category = "Sans Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "greek", "hebrew", "vietnamese"),
                    variants = listOf("300", "400", "500", "600", "700", "800", "400i"),
                    axes = listOf(FontAxis("wdth", 75f, 100f, 100f), FontAxis("wght", 300f, 800f, 400f)),
                    designers = listOf("Steve Matteson"),
                    popularity = 3,
                    trending = 3,
                ),
                FontFamilyItem(
                    family = "Noto Sans SC",
                    category = "Sans Serif",
                    subsets = listOf("latin", "chinese-simplified"),
                    variants = listOf("100", "300", "400", "500", "700", "900"),
                    axes = listOf(FontAxis("wght", 100f, 900f, 400f)),
                    designers = listOf("Google"),
                    popularity = 4,
                    trending = 4,
                    isNoto = true,
                ),
                FontFamilyItem(
                    family = "Montserrat",
                    category = "Sans Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "vietnamese"),
                    variants = listOf("100", "200", "300", "400", "500", "600", "700", "800", "900", "400i"),
                    axes = listOf(FontAxis("wght", 100f, 900f, 400f)),
                    designers = listOf("Julieta Ulanovsky", "Sol Matas"),
                    popularity = 5,
                    trending = 5,
                ),
                FontFamilyItem(
                    family = "Playfair Display",
                    category = "Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "vietnamese"),
                    variants = listOf("400", "500", "600", "700", "800", "900", "400i"),
                    axes = listOf(FontAxis("wght", 400f, 900f, 400f)),
                    designers = listOf("Claus Eggers Sørensen"),
                    popularity = 6,
                    trending = 6,
                ),
                FontFamilyItem(
                    family = "JetBrains Mono",
                    category = "Monospace",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "greek", "vietnamese"),
                    variants = listOf("100", "200", "300", "400", "500", "600", "700", "800", "400i"),
                    axes = listOf(FontAxis("wght", 100f, 800f, 400f)),
                    designers = listOf("JetBrains", "Philipp Nurullin"),
                    popularity = 7,
                    trending = 7,
                ),
                FontFamilyItem(
                    family = "Google Sans Flex",
                    category = "Sans Serif",
                    subsets = listOf("latin", "latin-ext"),
                    variants = listOf("400", "500", "700"),
                    axes = listOf(
                        FontAxis("GRAD", 0f, 100f, 0f),
                        FontAxis("ROND", 0f, 100f, 0f),
                        FontAxis("opsz", 6f, 144f, 14f),
                        FontAxis("slnt", -10f, 0f, 0f),
                        FontAxis("wdth", 25f, 151f, 100f),
                        FontAxis("wght", 1f, 1000f, 400f),
                    ),
                    designers = listOf("Google"),
                    popularity = 8,
                    trending = 8,
                ),
                FontFamilyItem(
                    family = "Lora",
                    category = "Serif",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "vietnamese"),
                    variants = listOf("400", "500", "600", "700", "400i"),
                    axes = listOf(FontAxis("wght", 400f, 700f, 400f)),
                    designers = listOf("Cyreal"),
                    popularity = 9,
                    trending = 9,
                ),
                FontFamilyItem(
                    family = "Fira Code",
                    category = "Monospace",
                    subsets = listOf("latin", "latin-ext", "cyrillic", "greek"),
                    variants = listOf("300", "400", "500", "600", "700"),
                    axes = listOf(FontAxis("wght", 300f, 700f, 400f)),
                    designers = listOf("Nikita Prokopov"),
                    popularity = 10,
                    trending = 10,
                ),
                FontFamilyItem(
                    family = "Bebas Neue",
                    category = "Display",
                    subsets = listOf("latin", "latin-ext"),
                    variants = listOf("400"),
                    designers = listOf("Ryoichi Tsunekawa"),
                    popularity = 11,
                    trending = 11,
                ),
                FontFamilyItem(
                    family = "Caveat",
                    category = "Handwriting",
                    subsets = listOf("latin", "latin-ext", "cyrillic"),
                    variants = listOf("400", "500", "600", "700"),
                    axes = listOf(FontAxis("wght", 400f, 700f, 400f)),
                    designers = listOf("Impallari Type"),
                    popularity = 12,
                    trending = 12,
                ),
            ),
            fetchedAtMillis = 0L,
        )
    }

    val defaultIconsPayload: IconsCatalogPayload by lazy {
        val items = listOf(
            SymbolIconItem("search", 0xe8b6, 1, 1000, listOf("Action"), listOf("find", "lookup", "magnify")),
            SymbolIconItem("home", 0xe88a, 1, 990, listOf("Action"), listOf("house", "main", "start")),
            SymbolIconItem("menu", 0xe5d2, 1, 980, listOf("Navigation"), listOf("hamburger", "list", "nav")),
            SymbolIconItem("close", 0xe5cd, 1, 970, listOf("Navigation"), listOf("cancel", "dismiss", "x")),
            SymbolIconItem("settings", 0xe8b8, 1, 960, listOf("Action"), listOf("gear", "preferences", "config")),
            SymbolIconItem("favorite", 0xe87d, 1, 950, listOf("Action"), listOf("heart", "like", "love")),
            SymbolIconItem("star", 0xe838, 1, 940, listOf("Toggle"), listOf("bookmark", "rating", "highlight")),
            SymbolIconItem("add", 0xe145, 1, 930, listOf("Content"), listOf("plus", "create", "new")),
            SymbolIconItem("delete", 0xe872, 1, 920, listOf("Action"), listOf("trash", "remove", "bin")),
            SymbolIconItem("edit", 0xe3c9, 1, 910, listOf("Image"), listOf("pencil", "write", "modify")),
            SymbolIconItem("download", 0xf090, 1, 900, listOf("File"), listOf("save", "arrow", "export")),
            SymbolIconItem("share", 0xe80d, 1, 890, listOf("Social"), listOf("send", "export", "connect")),
            SymbolIconItem("check", 0xe5ca, 1, 880, listOf("Navigation"), listOf("done", "tick", "confirm")),
            SymbolIconItem("arrow_back", 0xe5c4, 1, 870, listOf("Navigation"), listOf("left", "previous", "return")),
            SymbolIconItem("arrow_forward", 0xe5c8, 1, 860, listOf("Navigation"), listOf("right", "next")),
            SymbolIconItem("person", 0xe7fd, 1, 850, listOf("Social"), listOf("user", "profile", "account")),
            SymbolIconItem("notifications", 0xe7f4, 1, 840, listOf("Social"), listOf("bell", "alert", "reminder")),
            SymbolIconItem("shopping_bag", 0xf1cc, 1, 830, listOf("Action"), listOf("store", "cart", "bag")),
            SymbolIconItem("palette", 0xe40a, 1, 820, listOf("Image"), listOf("color", "theme", "art")),
            SymbolIconItem("dark_mode", 0xe51c, 1, 810, listOf("Device"), listOf("moon", "night", "theme")),
            SymbolIconItem("light_mode", 0xe518, 1, 800, listOf("Device"), listOf("sun", "day", "brightness")),
            SymbolIconItem("content_copy", 0xe14d, 1, 790, listOf("Content"), listOf("duplicate", "clipboard")),
            SymbolIconItem("code", 0xe86f, 1, 780, listOf("Action"), listOf("developer", "html", "xml")),
            SymbolIconItem("tune", 0xe429, 1, 770, listOf("Image"), listOf("filter", "sliders", "adjust")),
            SymbolIconItem("visibility", 0xe8f4, 1, 760, listOf("Action"), listOf("eye", "preview", "show")),
            SymbolIconItem("bolt", 0xea0b, 1, 750, listOf("Content"), listOf("flash", "lightning", "fast")),
            SymbolIconItem("spark", 0xef6e, 1, 740, listOf("Action"), listOf("auto_awesome", "magic", "ai")),
            SymbolIconItem("refresh", 0xe5d5, 1, 730, listOf("Navigation"), listOf("reload", "sync", "update")),
            SymbolIconItem("folder", 0xe2c7, 1, 720, listOf("File"), listOf("directory", "storage")),
            SymbolIconItem("font_download", 0xe167, 1, 710, listOf("Content"), listOf("type", "typography", "text")),
        )
        IconsCatalogPayload(
            icons = items,
            categories = items.flatMap { it.categories }.distinct().sorted(),
            fetchedAtMillis = 0L,
        )
    }
}
