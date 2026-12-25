package dev.iamqwert.fonts.ui.components

import android.graphics.Typeface
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.iamqwert.fonts.data.cache.TypefaceCache
import kotlinx.coroutines.delay

@Composable
fun FontPreviewText(
    family: String,
    text: String,
    typefaceCache: TypefaceCache,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    lineHeight: TextUnit = fontSize * 1.25f,
    color: Color = Color.Unspecified,
    maxLines: Int = 3,
    weight: Int = 400,
    style: TextStyle = LocalTextStyle.current,
    useMenuSubset: Boolean = true,
) {
    val subsetHint = if (useMenuSubset || text.all { it.code < 128 }) null else text
    val cachedTypeface = remember(family, weight, subsetHint) {
        typefaceCache.getCachedPreviewTypeface(
            family = family,
            weight = weight,
            previewText = subsetHint,
        )
    }
    var typeface by remember(family, weight) {
        mutableStateOf<Typeface?>(cachedTypeface)
    }

    LaunchedEffect(family, weight, subsetHint) {
        if (cachedTypeface != null) {
            typeface = cachedTypeface
            return@LaunchedEffect
        }
        if (subsetHint != null) {
            delay(250)
        }
        val loaded = typefaceCache.getPreviewTypeface(
            family = family,
            weight = weight,
            previewText = subsetHint,
        )
        if (loaded != null) {
            typeface = loaded
        }
    }

    val composedFamily = remember(typeface) {
        typeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
    }

    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = style.copy(
            fontFamily = composedFamily,
            fontSize = fontSize,
            lineHeight = lineHeight,
        ),
    )
}
