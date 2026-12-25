package dev.iamqwert.fonts

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.theme.FontsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var pendingLaunchTarget by mutableStateOf<AppLaunchTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            pendingLaunchTarget = DeepLinkParser.parseIntent(intent)
        }

        splashScreen.setOnExitAnimationListener { splashView ->
            val fadeOut = ObjectAnimator.ofFloat(splashView, View.ALPHA, 1f, 0f)
            val scaleX = ObjectAnimator.ofFloat(splashView, View.SCALE_X, 1f, 1.05f)
            val scaleY = ObjectAnimator.ofFloat(splashView, View.SCALE_Y, 1f, 1.05f)
            listOf(fadeOut, scaleX, scaleY).forEach { anim ->
                anim.duration = 220L
                anim.interpolator = DecelerateInterpolator()
            }
            fadeOut.addListener(
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        splashView.remove()
                    }
                },
            )
            fadeOut.start()
            scaleX.start()
            scaleY.start()
        }

        enableEdgeToEdge()
        // Prevent system from painting an opaque/translucent scrim behind our immersive gesture bar
        window.isNavigationBarContrastEnforced = false

        val app = application as FontsApp

        setContent {
            val themeMode by app.preferencesStore.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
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
                        pendingLaunchTarget = pendingLaunchTarget,
                        onConsumeLaunchTarget = { pendingLaunchTarget = null },
                        onToggleTheme = {
                            val next = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            scope.launch { app.preferencesStore.setThemeMode(next) }
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeepLinkParser.parseIntent(intent)?.let { target ->
            pendingLaunchTarget = target
        }
    }
}
