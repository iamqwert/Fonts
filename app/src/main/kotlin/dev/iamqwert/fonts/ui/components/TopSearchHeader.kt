package dev.iamqwert.fonts.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import dev.iamqwert.fonts.R
import dev.iamqwert.fonts.data.model.ThemeMode

@Immutable
data class SearchSuggestion(
    val query: String,
    val label: String = query,
    val subtitle: String? = null,
    @param:StringRes val subtitleRes: Int? = null,
)

@Composable
fun TopSearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit,
    bagCount: Int = 0,
    onOpenBag: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    favoritesCount: Int = 0,
    onOpenLibrary: (() -> Unit)? = null,
    onOpenAbout: (() -> Unit)? = null,
    suggestions: List<SearchSuggestion> = emptyList(),
) {
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val searchFocusRequester = remember { FocusRequester() }
    val searchFocusTrigger = LocalSearchFocusTrigger.current
    val textFieldState = rememberTextFieldState(initialText = query)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)
    var isSearchFocused by remember { mutableStateOf(false) }
    var dismissedForQuery by remember { mutableStateOf<String?>(null) }
    var searchBarWidthPx by remember { mutableIntStateOf(0) }
    var searchBarHeightPx by remember { mutableIntStateOf(0) }

    ClearFocusOnImeDismissEffect(isFocused = isSearchFocused)

    LaunchedEffect(searchFocusTrigger) {
        searchFocusTrigger?.collect {
            try {
                searchFocusRequester.requestFocus()
            } catch (_: IllegalStateException) {
                // Ignore if search field is not currently attached
            }
        }
    }

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { value ->
            if (value != dismissedForQuery) {
                dismissedForQuery = null
            }
            if (value != latestQuery) {
                latestOnQueryChange(value)
            }
        }
    }

    val currentText = textFieldState.text.toString()
    val showSuggestions = isSearchFocused &&
        currentText.isNotBlank() &&
        suggestions.isNotEmpty() &&
        dismissedForQuery != currentText

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Brand emblem inspired by Google Fonts geometry (tap for Storage & About)
        if (onOpenAbout != null) {
            IconButton(
                onClick = onOpenAbout,
                modifier = Modifier.size(36.dp),
            ) {
                FontsBrandMark(
                    contentDescription = stringResource(R.string.about_and_storage),
                    modifier = Modifier.size(28.dp),
                )
            }
        } else {
            FontsBrandMark(modifier = Modifier.size(28.dp))
        }

        // Pill Search Bar + Live Input Prediction Popup
        Box(
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned { coords ->
                    searchBarWidthPx = coords.size.width
                    searchBarHeightPx = coords.size.height
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                        onKeyboardAction = {
                            dismissedForQuery = textFieldState.text.toString()
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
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
                            dismissedForQuery = null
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

            if (showSuggestions && searchBarWidthPx > 0) {
                val popupGapPx = with(density) { 6.dp.roundToPx() }
                val popupWidthDp = with(density) { searchBarWidthPx.toDp().coerceAtLeast(220.dp) }
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, searchBarHeightPx + popupGapPx),
                    properties = PopupProperties(focusable = false),
                ) {
                    SearchSuggestionsDropdown(
                        query = currentText,
                        suggestions = suggestions,
                        onSelect = { suggestion ->
                            dismissedForQuery = suggestion.query
                            textFieldState.setTextAndPlaceCursorAtEnd(suggestion.query)
                            onQueryChange(suggestion.query)
                            focusManager.clearFocus()
                        },
                        onFill = { suggestion ->
                            dismissedForQuery = null
                            textFieldState.setTextAndPlaceCursorAtEnd(suggestion.query)
                            onQueryChange(suggestion.query)
                        },
                        modifier = Modifier.width(popupWidthDp),
                    )
                }
            }
        }

        // Trailing action icons grouped with standard compact M3 spacing
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.size(38.dp),
            ) {
                val themeDescription = when (themeMode) {
                    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                    ThemeMode.DARK -> stringResource(R.string.theme_dark)
                }
                AnimatedContent(
                    targetState = themeMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "themeModeIcon",
                ) { mode ->
                    val icon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = themeDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            if (onOpenLibrary != null) {
                IconButton(
                    onClick = onOpenLibrary,
                    modifier = Modifier.size(38.dp),
                ) {
                    BadgedBox(
                        badge = {
                            if (favoritesCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ) {
                                    Text(if (favoritesCount > 99) "99+" else favoritesCount.toString())
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = stringResource(R.string.library_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

            if (onOpenBag != null) {
                IconButton(
                    onClick = onOpenBag,
                    modifier = Modifier.size(38.dp),
                ) {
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
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionsDropdown(
    query: String,
    suggestions: List<SearchSuggestion>,
    onSelect: (SearchSuggestion) -> Unit,
    onFill: (SearchSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trimmedQuery = query.trim()
    val highlightColor = MaterialTheme.colorScheme.primary
    val insertDescription = stringResource(R.string.search_suggestion_insert)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        tonalElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            suggestions.forEachIndexed { index, suggestion ->
                val resolvedSubtitle = suggestion.subtitle
                    ?: suggestion.subtitleRes?.let { stringResource(it) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(suggestion) }
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildHighlightedLabel(
                                label = suggestion.label,
                                query = trimmedQuery,
                                highlightColor = highlightColor,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!resolvedSubtitle.isNullOrBlank()) {
                            Text(
                                text = resolvedSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onFill(suggestion) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NorthWest,
                            contentDescription = insertDescription,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                if (index < suggestions.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }
        }
    }
}

private fun buildHighlightedLabel(
    label: String,
    query: String,
    highlightColor: androidx.compose.ui.graphics.Color,
) = buildAnnotatedString {
    if (query.isBlank()) {
        append(label)
        return@buildAnnotatedString
    }
    val matchStart = label.indexOf(query, ignoreCase = true)
    if (matchStart < 0) {
        append(label)
        return@buildAnnotatedString
    }
    val matchEnd = (matchStart + query.length).coerceAtMost(label.length)
    append(label.substring(0, matchStart))
    withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.SemiBold)) {
        append(label.substring(matchStart, matchEnd))
    }
    append(label.substring(matchEnd))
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
fun FontsBrandMark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(R.drawable.ic_brand_family),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
