package dev.iamqwert.fonts.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

@Composable
fun rememberCurrentLocale(): Locale {
    val configuration = LocalConfiguration.current
    return remember(configuration) {
        configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
    }
}

@Composable
fun rememberIsChinese(): Boolean {
    val locale = rememberCurrentLocale()
    return remember(locale) { locale.language.equals("zh", ignoreCase = true) }
}
