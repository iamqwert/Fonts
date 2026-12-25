package dev.iamqwert.fonts.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

/**
 * Reusable wrapper around the Material 3 SliderState API that keeps external state
 * (e.g., reset buttons) synchronized while avoiding deprecated Slider overloads.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val sliderState = rememberSliderState(
        value = clamped,
        steps = steps,
        trackRange = valueRange,
    )
    LaunchedEffect(clamped) {
        if (sliderState.value != clamped) {
            sliderState.value = clamped
        }
    }
    Slider(
        state = sliderState,
        onValueChange = { next ->
            sliderState.value = next
            onValueChange(next)
        },
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier,
    )
}
