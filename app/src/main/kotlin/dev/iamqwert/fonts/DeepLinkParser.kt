package dev.iamqwert.fonts

import android.content.Intent
import java.net.URI
import java.net.URLDecoder

sealed interface AppLaunchTarget {
    data class OpenIcons(
        val query: String? = null,
        val iconName: String? = null,
    ) : AppLaunchTarget

    data class OpenFonts(
        val query: String? = null,
    ) : AppLaunchTarget

    data class OpenFontDetail(
        val family: String,
    ) : AppLaunchTarget

    data object OpenKnowledge : AppLaunchTarget
    data object OpenNoto : AppLaunchTarget
    data object OpenLibrary : AppLaunchTarget
    data object OpenBag : AppLaunchTarget
}

object DeepLinkParser {
    const val EXTRA_SHORTCUT_TARGET = "dev.iamqwert.fonts.extra.SHORTCUT_TARGET"

    fun parseIntent(intent: Intent?): AppLaunchTarget? {
        if (intent == null) return null
        parseShortcutTarget(intent.getStringExtra(EXTRA_SHORTCUT_TARGET))?.let { return it }
        if (intent.action == Intent.ACTION_VIEW) {
            return parseUrl(intent.dataString)
        }
        return null
    }

    internal fun parseShortcutTarget(target: String?): AppLaunchTarget? = when (target?.trim()?.lowercase()) {
        "icons" -> AppLaunchTarget.OpenIcons()
        "fonts" -> AppLaunchTarget.OpenFonts()
        "knowledge" -> AppLaunchTarget.OpenKnowledge
        "noto" -> AppLaunchTarget.OpenNoto
        "library" -> AppLaunchTarget.OpenLibrary
        "bag" -> AppLaunchTarget.OpenBag
        else -> null
    }

    internal fun parseUrl(rawUrl: String?): AppLaunchTarget? {
        if (rawUrl.isNullOrBlank()) return null
        val uri = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        if (host != "fonts.google.com" && host != "www.fonts.google.com") return null

        val segments = uri.rawPath
            .orEmpty()
            .split('/')
            .filter { it.isNotBlank() }
        val params = parseQueryParams(uri.rawQuery)

        if (segments.isEmpty()) {
            return AppLaunchTarget.OpenFonts(query = sanitizeQuery(params["query"]))
        }

        return when (segments[0].lowercase()) {
            "icons" -> {
                val iconName = sanitizeIdentifier(parseSelectedIconName(params["selected"]))
                val query = sanitizeQuery(params["icon.query"])
                    ?: sanitizeQuery(params["query"])
                AppLaunchTarget.OpenIcons(query = query, iconName = iconName)
            }
            "specimen" -> {
                val family = sanitizeIdentifier(segments.getOrNull(1)?.let(::decodeComponent))
                if (family != null) {
                    AppLaunchTarget.OpenFontDetail(family)
                } else {
                    AppLaunchTarget.OpenFonts()
                }
            }
            "noto" -> {
                if (segments.size >= 3 && segments[1].equals("specimen", ignoreCase = true)) {
                    val family = sanitizeIdentifier(decodeComponent(segments[2]))
                    if (family != null) {
                        return AppLaunchTarget.OpenFontDetail(family)
                    }
                }
                AppLaunchTarget.OpenNoto
            }
            "knowledge" -> AppLaunchTarget.OpenKnowledge
            else -> AppLaunchTarget.OpenFonts(query = sanitizeQuery(params["query"]))
        }
    }

    private fun sanitizeIdentifier(raw: String?): String? {
        val cleaned = raw
            ?.filter { it.code >= 32 }
            ?.trim()
            ?.take(MAX_PARAM_LENGTH)
            ?: return null
        if (cleaned.isBlank() || cleaned.contains("..") || cleaned.contains('/') || cleaned.contains('\\')) {
            return null
        }
        return cleaned
    }

    private fun sanitizeQuery(raw: String?): String? =
        raw?.filter { it.code >= 32 }?.trim()?.take(MAX_PARAM_LENGTH)?.takeIf { it.isNotBlank() }

    private fun parseSelectedIconName(selected: String?): String? {
        if (selected.isNullOrBlank()) return null
        val parts = selected.split(':')
        val candidate = if (parts.size >= 2) parts[1] else parts[0]
        return candidate.trim().takeIf { it.isNotBlank() }
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        val result = linkedMapOf<String, String>()
        rawQuery.split('&').forEach { pair ->
            if (pair.isBlank()) return@forEach
            val idx = pair.indexOf('=')
            if (idx <= 0) return@forEach
            val key = decodeComponent(pair.substring(0, idx))
            val value = decodeComponent(pair.substring(idx + 1))
            result[key] = value
        }
        return result
    }

    private fun decodeComponent(value: String): String =
        runCatching { URLDecoder.decode(value, Charsets.UTF_8.name()) }.getOrDefault(value)

    private const val MAX_PARAM_LENGTH = 96
}
