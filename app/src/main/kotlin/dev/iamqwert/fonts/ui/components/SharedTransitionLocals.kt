package dev.iamqwert.fonts.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalNavTransitionScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedFontTitle(
    family: String,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val animatedScope = LocalNavTransitionScope.current ?: return this
    return with(sharedScope) {
        this@sharedFontTitle.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "font_title_$family"),
            animatedVisibilityScope = animatedScope,
        )
    }
}
