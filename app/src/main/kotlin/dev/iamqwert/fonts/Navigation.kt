package dev.iamqwert.fonts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import dev.iamqwert.fonts.ui.bag.BagScreen
import dev.iamqwert.fonts.ui.bag.BagViewModel
import dev.iamqwert.fonts.ui.components.FloatingNavBar
import dev.iamqwert.fonts.ui.components.MainTab
import dev.iamqwert.fonts.ui.components.StatusBarProtection
import dev.iamqwert.fonts.ui.fonts.FontDetailScreen
import dev.iamqwert.fonts.ui.fonts.FontsScreen
import dev.iamqwert.fonts.ui.fonts.FontsViewModel
import dev.iamqwert.fonts.ui.icons.IconsScreen
import dev.iamqwert.fonts.ui.icons.IconsViewModel
import kotlinx.coroutines.launch

@Composable
fun MainNavigation(
    app: FontsApp,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val backStack = rememberNavBackStack(HomeRoute)
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.ICONS) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val iconsViewModel: IconsViewModel = viewModel(
        factory = IconsViewModel.Factory(app.iconsRepository, app.bagRepository),
    )
    val fontsViewModel: FontsViewModel = viewModel(
        factory = FontsViewModel.Factory(app.fontsRepository, app.bagRepository, app.preferencesStore),
    )
    val bagViewModel: BagViewModel = viewModel(
        factory = BagViewModel.Factory(app.bagRepository, app.typefaceCache),
    )

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<HomeRoute> {
                    var selectedWideFontFamily by rememberSaveable { mutableStateOf<String?>(null) }
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWideScreen = maxWidth >= 600.dp

                        val mainContent: @Composable (Modifier) -> Unit = { contentMod ->
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tabTransition",
                                modifier = contentMod,
                            ) { tab ->
                                when (tab) {
                                    MainTab.ICONS -> IconsScreen(
                                        viewModel = iconsViewModel,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = onToggleTheme,
                                        onOpenBag = { backStack.add(BagRoute) },
                                        onShowMessage = showMessage,
                                        isWideScreen = isWideScreen,
                                    )
                                    MainTab.FONTS -> if (isWideScreen) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            FontsScreen(
                                                viewModel = fontsViewModel,
                                                isDarkTheme = isDarkTheme,
                                                onToggleTheme = onToggleTheme,
                                                onOpenBag = { backStack.add(BagRoute) },
                                                onOpenFontDetail = { family -> selectedWideFontFamily = family },
                                                isWideScreen = true,
                                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                            )
                                            val activeFamily = selectedWideFontFamily
                                            if (activeFamily != null) {
                                                VerticalDivider()
                                                FontDetailScreen(
                                                    familyName = activeFamily,
                                                    viewModel = fontsViewModel,
                                                    onBack = { selectedWideFontFamily = null },
                                                    onShowMessage = showMessage,
                                                    isEmbeddedPane = true,
                                                    modifier = Modifier.width(420.dp).fillMaxHeight(),
                                                )
                                            }
                                        }
                                    } else {
                                        FontsScreen(
                                            viewModel = fontsViewModel,
                                            isDarkTheme = isDarkTheme,
                                            onToggleTheme = onToggleTheme,
                                            onOpenBag = { backStack.add(BagRoute) },
                                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                                            isWideScreen = false,
                                        )
                                    }
                                }
                            }
                        }

                        if (isWideScreen) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NavigationRail(
                                    modifier = Modifier.fillMaxHeight(),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ) {
                                    Spacer(Modifier.weight(1f))
                                    NavigationRailItem(
                                        selected = selectedTab == MainTab.ICONS,
                                        onClick = { selectedTab = MainTab.ICONS },
                                        icon = {
                                            Icon(
                                                if (selectedTab == MainTab.ICONS) Icons.Rounded.Category else Icons.Outlined.Category,
                                                contentDescription = stringResource(R.string.tab_icons),
                                            )
                                        },
                                        label = { Text(stringResource(R.string.tab_icons)) },
                                    )
                                    NavigationRailItem(
                                        selected = selectedTab == MainTab.FONTS,
                                        onClick = { selectedTab = MainTab.FONTS },
                                        icon = {
                                            Icon(
                                                if (selectedTab == MainTab.FONTS) Icons.Rounded.TextFields else Icons.Outlined.TextFields,
                                                contentDescription = stringResource(R.string.tab_fonts),
                                            )
                                        },
                                        label = { Text(stringResource(R.string.tab_fonts)) },
                                    )
                                    Spacer(Modifier.weight(1f))
                                }
                                mainContent(Modifier.weight(1f).fillMaxHeight())
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize()) {
                                mainContent(Modifier.fillMaxSize())
                                FloatingNavBar(
                                    selectedTab = selectedTab,
                                    onSelectTab = { selectedTab = it },
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }
                    }
                }

                entry<FontDetailRoute> { route ->
                    FontDetailScreen(
                        familyName = route.family,
                        viewModel = fontsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onShowMessage = showMessage,
                    )
                }

                entry<BagRoute> {
                    BagScreen(
                        viewModel = bagViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                        onShowMessage = showMessage,
                    )
                }
            },
        )

        // Subtle translucent gradient scrim so status bar icons remain crisp when scrolling beneath
        StatusBarProtection(modifier = Modifier.align(Alignment.TopCenter))

        // Snackbar positioned cleanly above floating nav pill
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBottom + 86.dp, start = 16.dp, end = 16.dp),
        )
    }
}
