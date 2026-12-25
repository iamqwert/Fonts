package dev.iamqwert.fonts.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.data.cache.TypefaceCache
import dev.iamqwert.fonts.data.model.SymbolAxes
import dev.iamqwert.fonts.data.model.SymbolStyle

/**
 * Renders a Material Symbols glyph natively via Canvas using the variable TTF Typeface.
 * Responds instantaneously to FILL / wght / GRAD / opsz axis scrubbing.
 */
@Composable
fun SymbolGlyph(
    glyph: String,
    style: SymbolStyle,
    axes: SymbolAxes,
    typefaceCache: TypefaceCache,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color = LocalContentColor.current,
    fallbackLabel: String = "",
) {
    val cacheKey = if (style.isVariable) axes.toQuantizedKey() else "static"
    val cachedTypeface = typefaceCache.getCachedSymbolTypeface(style, axes)
    var lastLoadedTypeface by remember { mutableStateOf(cachedTypeface) }

    LaunchedEffect(style, cacheKey) {
        val resolved = cachedTypeface ?: typefaceCache.getSymbolTypeface(style, axes)
        if (resolved != null) {
            lastLoadedTypeface = resolved
        }
    }

    val currentTypeface = cachedTypeface ?: lastLoadedTypeface

    val density = LocalDensity.current
    val glyphPx = with(density) { size.toPx() }
    val tintArgb = tint.toArgb()

    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
    }

    if (currentTypeface != null) {
        Canvas(modifier = modifier.size(size)) {
            paint.typeface = currentTypeface
            paint.color = tintArgb
            paint.textSize = glyphPx
            val metrics = paint.fontMetrics
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f - (metrics.ascent + metrics.descent) / 2f
            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawText(glyph, cx, cy, paint)
            }
        }
    } else {
        // Subtle placeholder before variable font finishes downloading
        Box(
            modifier = modifier
                .size(size)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(size * 0.28f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (fallbackLabel.isNotEmpty()) {
                Text(
                    text = fallbackLabel.take(1).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
        }
    }
}
