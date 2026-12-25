package dev.iamqwert.fonts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.theme.FontsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        // Prevent system from painting an opaque/translucent scrim behind our immersive gesture bar
        window.isNavigationBarContrastEnforced = false

        val app = application as FontsApp

        setContent {
            val themeMode by app.preferencesStore.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val scope = rememberCoroutineScope()

            val isDark = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            FontsTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    MainNavigation(
                        app = app,
                        isDarkTheme = isDark,
                        onToggleTheme = {
                            val next = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            scope.launch { app.preferencesStore.setThemeMode(next) }
                        },
                    )
                }
            }
        }
    }
}
