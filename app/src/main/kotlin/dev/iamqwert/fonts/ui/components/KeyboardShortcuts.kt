package dev.iamqwert.fonts.ui.components

import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.SharedFlow

/**
 * Emits a signal when the user invokes the global search keyboard shortcut (Ctrl+K / Cmd+K).
 */
val LocalSearchFocusTrigger = compositionLocalOf<SharedFlow<Unit>?> { null }
