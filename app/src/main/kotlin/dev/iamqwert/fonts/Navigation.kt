package dev.iamqwert.fonts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.AutoStories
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import dev.iamqwert.fonts.ui.bag.BagScreen
import dev.iamqwert.fonts.ui.bag.BagViewModel
import dev.iamqwert.fonts.ui.components.FloatingNavBar
import dev.iamqwert.fonts.ui.components.LocalNavTransitionScope
import dev.iamqwert.fonts.ui.components.LocalSharedTransitionScope
import dev.iamqwert.fonts.ui.components.MainTab
import dev.iamqwert.fonts.ui.components.StatusBarProtection
import dev.iamqwert.fonts.ui.fonts.FontCompareScreen
import dev.iamqwert.fonts.ui.fonts.FontDetailScreen
import dev.iamqwert.fonts.ui.fonts.FontsScreen
import dev.iamqwert.fonts.ui.fonts.FontsViewModel
import dev.iamqwert.fonts.ui.fonts.NotoScreen
import dev.iamqwert.fonts.ui.icons.IconsScreen
import dev.iamqwert.fonts.ui.icons.IconsViewModel
import dev.iamqwert.fonts.ui.knowledge.KnowledgeScreen
import dev.iamqwert.fonts.ui.library.LibraryScreen
import dev.iamqwert.fonts.ui.library.LibraryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation(
    app: FontsApp,
    isDarkTheme: Boolean,
    pendingLaunchTarget: AppLaunchTarget? = null,
    onConsumeLaunchTarget: () -> Unit = {},
    onToggleTheme: () -> Unit,
) {
    val backStack = rememberNavBackStack(HomeRoute)
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.ICONS) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val iconsViewModel: IconsViewModel = viewModel(
        factory = IconsViewModel.Factory(app.iconsRepository, app.bagRepository, app.libraryRepository),
    )
    val fontsViewModel: FontsViewModel = viewModel(
        factory = FontsViewModel.Factory(app.fontsRepository, app.bagRepository, app.libraryRepository, app.preferencesStore),
    )
    val bagViewModel: BagViewModel = viewModel(
        factory = BagViewModel.Factory(app.bagRepository, app.typefaceCache),
    )
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.Factory(app.libraryRepository, app.typefaceCache),
    )

    LaunchedEffect(pendingLaunchTarget) {
        val target = pendingLaunchTarget ?: return@LaunchedEffect
        while (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
        when (target) {
            is AppLaunchTarget.OpenIcons -> {
                selectedTab = MainTab.ICONS
                target.query?.let(iconsViewModel::setQuery)
                target.iconName?.let { iconName ->
                    iconsViewModel.selectIconByName(iconName, iconsViewModel.uiState.value.filter.style)
                }
            }
            is AppLaunchTarget.OpenFonts -> {
                selectedTab = MainTab.FONTS
                target.query?.let(fontsViewModel::setQuery)
            }
            is AppLaunchTarget.OpenFontDetail -> {
                selectedTab = MainTab.FONTS
                backStack.add(FontDetailRoute(target.family))
            }
            AppLaunchTarget.OpenKnowledge -> {
                selectedTab = MainTab.KNOWLEDGE
            }
            AppLaunchTarget.OpenNoto -> {
                selectedTab = MainTab.FONTS
                backStack.add(NotoRoute)
            }
            AppLaunchTarget.OpenLibrary -> {
                backStack.add(LibraryRoute)
            }
            AppLaunchTarget.OpenBag -> {
                backStack.add(BagRoute)
            }
        }
        onConsumeLaunchTarget()
    }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBottom = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Box(modifier = Modifier.fillMaxSize()) {
        SharedTransitionLayout {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                NavDisplay(
                    backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = {
                (slideInHorizontally(initialOffsetX = { it / 4 }) + fadeIn()) togetherWith
                    (slideOutHorizontally(targetOffsetX = { -it / 6 }) + fadeOut())
            },
            popTransitionSpec = {
                (slideInHorizontally(initialOffsetX = { -it / 6 }) + fadeIn()) togetherWith
                    (slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut())
            },
            predictivePopTransitionSpec = { swipeEdge ->
                val origin = when (swipeEdge) {
                    NavigationEvent.EDGE_LEFT -> TransformOrigin(0.85f, 0.5f)
                    NavigationEvent.EDGE_RIGHT -> TransformOrigin(0.15f, 0.5f)
                    else -> TransformOrigin.Center
                }
                val exitShift: (Int) -> Int = { width ->
                    when (swipeEdge) {
                        NavigationEvent.EDGE_RIGHT -> -width / 6
                        else -> width / 6
                    }
                }
                (scaleIn(initialScale = 0.94f) + fadeIn()) togetherWith
                    (scaleOut(targetScale = 0.88f, transformOrigin = origin) +
                        slideOutHorizontally(targetOffsetX = exitShift) +
                        fadeOut())
            },
            entryProvider = entryProvider {
                entry<HomeRoute> {
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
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
                                        onOpenLibrary = { backStack.add(LibraryRoute) },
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
                                                onOpenLibrary = { backStack.add(LibraryRoute) },
                                                onOpenFontDetail = { family -> selectedWideFontFamily = family },
                                                onOpenCompare = { backStack.add(FontCompareRoute) },
                                                onOpenNoto = { backStack.add(NotoRoute) },
                                                onShowMessage = showMessage,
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
                                                    onOpenCompare = { backStack.add(FontCompareRoute) },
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
                                            onOpenLibrary = { backStack.add(LibraryRoute) },
                                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                                            onOpenCompare = { backStack.add(FontCompareRoute) },
                                            onOpenNoto = { backStack.add(NotoRoute) },
                                            onShowMessage = showMessage,
                                            isWideScreen = false,
                                        )
                                    }
                                    MainTab.KNOWLEDGE -> {
                                        val bagState by bagViewModel.bagState.collectAsStateWithLifecycle()
                                        val libState by libraryViewModel.state.collectAsStateWithLifecycle()
                                        KnowledgeScreen(
                                            isDarkTheme = isDarkTheme,
                                            onToggleTheme = onToggleTheme,
                                            bagCount = bagState.totalCount,
                                            favoritesCount = libState.totalFavorites,
                                            onOpenBag = { backStack.add(BagRoute) },
                                            onOpenLibrary = { backStack.add(LibraryRoute) },
                                            isWideScreen = isWideScreen,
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
                                    NavigationRailItem(
                                        selected = selectedTab == MainTab.KNOWLEDGE,
                                        onClick = { selectedTab = MainTab.KNOWLEDGE },
                                        icon = {
                                            Icon(
                                                if (selectedTab == MainTab.KNOWLEDGE) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories,
                                                contentDescription = stringResource(R.string.tab_knowledge),
                                            )
                                        },
                                        label = { Text(stringResource(R.string.tab_knowledge)) },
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
                }

                entry<FontDetailRoute> { route ->
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
                        FontDetailScreen(
                            familyName = route.family,
                            viewModel = fontsViewModel,
                            onBack = { backStack.removeLastOrNull() },
                            onShowMessage = showMessage,
                            onOpenCompare = { backStack.add(FontCompareRoute) },
                        )
                    }
                }

                entry<FontCompareRoute> {
                    FontCompareScreen(
                        viewModel = fontsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                        onShowMessage = showMessage,
                    )
                }

                entry<LibraryRoute> {
                    LibraryScreen(
                        viewModel = libraryViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                        onOpenIcon = { name, style ->
                            selectedTab = MainTab.ICONS
                            iconsViewModel.selectIconByName(name, style)
                            backStack.removeLastOrNull()
                        },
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

                entry<NotoRoute> {
                    NotoScreen(
                        viewModel = fontsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                    )
                }
            },
                )
            }
        }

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
