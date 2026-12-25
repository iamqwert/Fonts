package dev.iamqwert.fonts.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.ui.theme.BrandBlue
import dev.iamqwert.fonts.ui.theme.BrandGreen
import dev.iamqwert.fonts.ui.theme.BrandRed
import dev.iamqwert.fonts.ui.theme.BrandYellow

@Composable
fun TopSearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    bagCount: Int,
    onOpenBag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val textFieldState = rememberTextFieldState(initialText = query)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    var isSearchFocused by remember { mutableStateOf(false) }

    ClearFocusOnImeDismissEffect(isFocused = isSearchFocused)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { value ->
            if (value != latestQuery) {
                latestOnQueryChange(value)
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Brand emblem inspired by Google Fonts geometry
        FontsBrandMark(modifier = Modifier.size(30.dp))

        // Pill Search Bar
        Row(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (textFieldState.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    state = textFieldState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { focusManager.clearFocus() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isSearchFocused = it.isFocused },
                )
            }
            AnimatedVisibility(
                visible = textFieldState.text.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                IconButton(
                    onClick = {
                        textFieldState.clearText()
                        onQueryChange("")
                    },
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Theme cycle icon button
        IconButton(onClick = onToggleTheme) {
            val icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.theme_toggle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Selection Bag button with animated count badge
        IconButton(onClick = onOpenBag) {
            BadgedBox(
                badge = {
                    if (bagCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(if (bagCount > 99) "99+" else bagCount.toString())
                        }
                    }
                },
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = stringResource(R.string.selection_bag),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ClearFocusOnImeDismissEffect(isFocused: Boolean) {
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val isImeVisible by remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }
    var imeWasVisibleWhileFocused by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused, isImeVisible) {
        if (!isFocused) {
            imeWasVisibleWhileFocused = false
        } else if (isImeVisible) {
            imeWasVisibleWhileFocused = true
        } else if (imeWasVisibleWhileFocused) {
            imeWasVisibleWhileFocused = false
            focusManager.clearFocus()
        }
    }
}

@Composable
fun FontsBrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Coral dot
        drawCircle(
            color = BrandRed,
            radius = w * 0.12f,
            center = Offset(w * 0.22f, h * 0.30f),
        )
        // Yellow slant stroke
        val yellowPath = Path().apply {
            moveTo(w * 0.15f, h * 0.88f)
            lineTo(w * 0.45f, h * 0.14f)
            lineTo(w * 0.62f, h * 0.14f)
            lineTo(w * 0.32f, h * 0.88f)
            close()
        }
        drawPath(yellowPath, color = BrandYellow)
        // Blue stem
        drawRoundRect(
            color = BrandBlue,
            topLeft = Offset(w * 0.52f, h * 0.14f),
            size = Size(w * 0.16f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
        // Green top semicircle
        val greenPath = Path().apply {
            moveTo(w * 0.68f, h * 0.14f)
            cubicTo(w * 0.90f, h * 0.14f, w * 0.92f, h * 0.51f, w * 0.68f, h * 0.51f)
            close()
        }
        drawPath(greenPath, color = BrandGreen)
        // Deeper blue lower semicircle
        val blueBowl = Path().apply {
            moveTo(w * 0.68f, h * 0.51f)
            cubicTo(w * 0.94f, h * 0.51f, w * 0.96f, h * 0.88f, w * 0.68f, h * 0.88f)
            close()
        }
        drawPath(blueBowl, color = BrandBlue)
    }
}
