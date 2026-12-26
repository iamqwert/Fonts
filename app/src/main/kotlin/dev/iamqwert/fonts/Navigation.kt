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
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import androidx.window.core.layout.WindowSizeClass
import dev.iamqwert.fonts.data.model.ThemeMode
import dev.iamqwert.fonts.ui.about.LicensesScreen
import dev.iamqwert.fonts.ui.bag.BagScreen
import dev.iamqwert.fonts.ui.bag.BagViewModel
import dev.iamqwert.fonts.ui.components.FloatingNavBar
import dev.iamqwert.fonts.ui.components.LocalNavTransitionScope
import dev.iamqwert.fonts.ui.components.LocalSearchFocusTrigger
import dev.iamqwert.fonts.ui.components.LocalSharedTransitionScope
import dev.iamqwert.fonts.ui.components.MainTab
import dev.iamqwert.fonts.ui.components.StatusBarProtection
import dev.iamqwert.fonts.ui.components.StorageAboutDialog
import dev.iamqwert.fonts.ui.fonts.FontCompareScreen
import dev.iamqwert.fonts.ui.fonts.FontDetailScreen
import dev.iamqwert.fonts.ui.fonts.FontsScreen
import dev.iamqwert.fonts.ui.fonts.FontsViewModel
import dev.iamqwert.fonts.ui.fonts.NotoScreen
import dev.iamqwert.fonts.ui.icons.IconDetailSheet
import dev.iamqwert.fonts.ui.icons.IconsScreen
import dev.iamqwert.fonts.ui.icons.IconsViewModel
import dev.iamqwert.fonts.ui.knowledge.KnowledgeScreen
import dev.iamqwert.fonts.ui.library.LibraryScreen
import dev.iamqwert.fonts.ui.library.LibraryViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainNavigation(
    app: FontsApp,
    themeMode: ThemeMode,
    pendingLaunchTarget: AppLaunchTarget? = null,
    onConsumeLaunchTarget: () -> Unit = {},
    onToggleTheme: () -> Unit,
) {
    val backStack = rememberNavBackStack(HomeRoute)
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.ICONS) }
    var selectedWideFontFamily by rememberSaveable { mutableStateOf<String?>(null) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showOverlayIconDetail by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val searchFocusTrigger = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    val scope = rememberCoroutineScope()
    val cacheClearedMsg = stringResource(R.string.cache_cleared)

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
        showOverlayIconDetail = false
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
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    val handleKeyEvent: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            val isPrimaryMod = event.isCtrlPressed || event.isMetaPressed
            when {
                isPrimaryMod && event.key == Key.K -> {
                    searchFocusTrigger.tryEmit(Unit)
                    true
                }
                isPrimaryMod && backStack.size == 1 && event.key == Key.One -> {
                    selectedTab = MainTab.ICONS
                    true
                }
                isPrimaryMod && backStack.size == 1 && event.key == Key.Two -> {
                    selectedTab = MainTab.FONTS
                    true
                }
                isPrimaryMod && backStack.size == 1 && event.key == Key.Three -> {
                    selectedTab = MainTab.KNOWLEDGE
                    true
                }
                event.key == Key.Escape -> {
                    when {
                        showAboutDialog -> {
                            showAboutDialog = false
                            true
                        }
                        showOverlayIconDetail -> {
                            showOverlayIconDetail = false
                            iconsViewModel.selectIcon(null)
                            true
                        }
                        backStack.size > 1 -> {
                            backStack.removeLastOrNull()
                            true
                        }
                        selectedTab == MainTab.ICONS && iconsViewModel.uiState.value.selectedIcon != null -> {
                            iconsViewModel.selectIcon(null)
                            true
                        }
                        selectedTab == MainTab.FONTS && selectedWideFontFamily != null -> {
                            selectedWideFontFamily = null
                            true
                        }
                        else -> false
                    }
                }
                else -> false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent(handleKeyEvent),
    ) {
        SharedTransitionLayout {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this,
                LocalSearchFocusTrigger provides searchFocusTrigger,
            ) {
                NavDisplay(
                    backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = {
                (slideInHorizontally(animationSpec = spatialSpec, initialOffsetX = { it / 4 }) + fadeIn(animationSpec = effectsSpec)) togetherWith
                    (slideOutHorizontally(animationSpec = spatialSpec, targetOffsetX = { -it / 6 }) + fadeOut(animationSpec = effectsSpec))
            },
            popTransitionSpec = {
                (slideInHorizontally(animationSpec = spatialSpec, initialOffsetX = { -it / 6 }) + fadeIn(animationSpec = effectsSpec)) togetherWith
                    (slideOutHorizontally(animationSpec = spatialSpec, targetOffsetX = { it / 4 }) + fadeOut(animationSpec = effectsSpec))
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
                        val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
                        val isWideScreen = windowSizeClass.isWidthAtLeastBreakpoint(
                            WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
                        )
                        val isExpandedScreen = windowSizeClass.isWidthAtLeastBreakpoint(
                            WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
                        )
                        val detailPaneWidth = if (isExpandedScreen) 480.dp else 400.dp
                        val bagState by bagViewModel.bagState.collectAsStateWithLifecycle()

                        val mainContent: @Composable (Modifier) -> Unit = { contentMod ->
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = effectsSpec) togetherWith fadeOut(animationSpec = effectsSpec)
                                },
                                label = "tabTransition",
                                modifier = contentMod,
                            ) { tab ->
                                when (tab) {
                                    MainTab.ICONS -> IconsScreen(
                                        viewModel = iconsViewModel,
                                        themeMode = themeMode,
                                        onToggleTheme = onToggleTheme,
                                        onOpenBag = { backStack.add(BagRoute) },
                                        onOpenLibrary = { backStack.add(LibraryRoute) },
                                        onShowMessage = showMessage,
                                        isWideScreen = isWideScreen,
                                        onOpenAbout = { showAboutDialog = true },
                                    )
                                    MainTab.FONTS -> if (isWideScreen) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            FontsScreen(
                                                viewModel = fontsViewModel,
                                                themeMode = themeMode,
                                                onToggleTheme = onToggleTheme,
                                                onOpenBag = { backStack.add(BagRoute) },
                                                onOpenLibrary = { backStack.add(LibraryRoute) },
                                                onOpenFontDetail = { family -> selectedWideFontFamily = family },
                                                onOpenCompare = { backStack.add(FontCompareRoute) },
                                                onOpenNoto = { backStack.add(NotoRoute) },
                                                onShowMessage = showMessage,
                                                isWideScreen = true,
                                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                                onOpenAbout = { showAboutDialog = true },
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
                                                    onFilterByTag = fontsViewModel::filterByTag,
                                                    onFilterByDesigner = fontsViewModel::filterByDesigner,
                                                    onFilterBySubset = fontsViewModel::filterBySubset,
                                                    modifier = Modifier.width(detailPaneWidth).fillMaxHeight(),
                                                )
                                            }
                                        }
                                    } else {
                                        FontsScreen(
                                            viewModel = fontsViewModel,
                                            themeMode = themeMode,
                                            onToggleTheme = onToggleTheme,
                                            onOpenBag = { backStack.add(BagRoute) },
                                            onOpenLibrary = { backStack.add(LibraryRoute) },
                                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                                            onOpenCompare = { backStack.add(FontCompareRoute) },
                                            onOpenNoto = { backStack.add(NotoRoute) },
                                            onShowMessage = showMessage,
                                            isWideScreen = false,
                                            onOpenAbout = { showAboutDialog = true },
                                        )
                                    }
                                    MainTab.KNOWLEDGE -> {
                                        val libState by libraryViewModel.state.collectAsStateWithLifecycle()
                                        KnowledgeScreen(
                                            themeMode = themeMode,
                                            onToggleTheme = onToggleTheme,
                                            bagCount = bagState.totalCount,
                                            favoritesCount = libState.totalFavorites,
                                            onOpenBag = { backStack.add(BagRoute) },
                                            onOpenLibrary = { backStack.add(LibraryRoute) },
                                            isWideScreen = isWideScreen,
                                            onOpenAbout = { showAboutDialog = true },
                                        )
                                    }
                                }
                            }
                        }

                        NavigationSuiteScaffold(
                            layoutType = if (isWideScreen) {
                                NavigationSuiteType.NavigationRail
                            } else {
                                NavigationSuiteType.None
                            },
                            navigationSuiteColors = NavigationSuiteDefaults.colors(
                                navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            navigationSuiteItems = {
                                item(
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
                                item(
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
                                item(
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
                            },
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                mainContent(Modifier.fillMaxSize())
                                if (!isWideScreen) {
                                    FloatingNavBar(
                                        selectedTab = selectedTab,
                                        onSelectTab = { selectedTab = it },
                                        bagCount = bagState.totalCount,
                                        onOpenBag = { backStack.add(BagRoute) },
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
                            onFilterByTag = { tag ->
                                fontsViewModel.filterByTag(tag)
                                selectedTab = MainTab.FONTS
                                while (backStack.size > 1) backStack.removeLastOrNull()
                            },
                            onFilterByDesigner = { designer ->
                                fontsViewModel.filterByDesigner(designer)
                                selectedTab = MainTab.FONTS
                                while (backStack.size > 1) backStack.removeLastOrNull()
                            },
                            onFilterBySubset = { subset ->
                                fontsViewModel.filterBySubset(subset)
                                selectedTab = MainTab.FONTS
                                while (backStack.size > 1) backStack.removeLastOrNull()
                            },
                        )
                    }
                }

                entry<FontCompareRoute> {
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
                        FontCompareScreen(
                            viewModel = fontsViewModel,
                            onBack = { backStack.removeLastOrNull() },
                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                            onShowMessage = showMessage,
                        )
                    }
                }

                entry<LibraryRoute> {
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
                        LibraryScreen(
                            viewModel = libraryViewModel,
                            onBack = { backStack.removeLastOrNull() },
                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                            onOpenIcon = { name, style ->
                                iconsViewModel.selectIconByName(name, style)
                                showOverlayIconDetail = true
                            },
                        )
                    }
                }

                entry<BagRoute> {
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
                        BagScreen(
                            viewModel = bagViewModel,
                            onBack = { backStack.removeLastOrNull() },
                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                            onOpenIcon = { name, style ->
                                iconsViewModel.selectIconByName(name, style)
                                showOverlayIconDetail = true
                            },
                        )
                    }
                }

                entry<NotoRoute> {
                    CompositionLocalProvider(LocalNavTransitionScope provides LocalNavAnimatedContentScope.current) {
                        NotoScreen(
                            viewModel = fontsViewModel,
                            onBack = { backStack.removeLastOrNull() },
                            onOpenFontDetail = { family -> backStack.add(FontDetailRoute(family)) },
                        )
                    }
                }

                entry<LicensesRoute> {
                    LicensesScreen(
                        onBack = { backStack.removeLastOrNull() },
                        onShowMessage = showMessage,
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

        if (showOverlayIconDetail && backStack.lastOrNull() != HomeRoute) {
            val iconsState by iconsViewModel.uiState.collectAsStateWithLifecycle()
            val selected = iconsState.selectedIcon
            if (selected != null) {
                IconDetailSheet(
                    icon = selected,
                    style = iconsState.filter.style,
                    axes = iconsState.selectedIconAxes,
                    svg = iconsState.selectedIconSvg,
                    isLoadingSvg = iconsState.isLoadingSvg,
                    inBag = iconsState.bag.containsIcon(selected.name, iconsState.filter.style),
                    isFavorite = iconsState.library.isIconFavorite(selected.name, iconsState.filter.style),
                    typefaceCache = iconsViewModel.typefaceCache,
                    onAxesChange = iconsViewModel::updateSelectedIconAxes,
                    onAxesFinished = { iconsViewModel.refreshSelectedSvg() },
                    onResetAxes = {
                        iconsViewModel.resetSelectedIconAxes()
                        iconsViewModel.refreshSelectedSvg()
                    },
                    onToggleBag = { iconsViewModel.toggleIconInBag(selected) },
                    onToggleFavorite = { iconsViewModel.toggleFavoriteIcon(selected) },
                    onExportSvg = { ctx -> iconsViewModel.exportSvg(ctx, selected) },
                    onExportPng = { ctx, sizePx, tintColor -> iconsViewModel.exportPng(ctx, selected, sizePx, tintColor) },
                    onExportXml = { ctx -> iconsViewModel.exportVectorXml(ctx, selected) },
                    onSharePng = { ctx, sizePx, tintColor -> iconsViewModel.sharePng(ctx, selected, sizePx, tintColor) },
                    onShareSvg = { ctx -> iconsViewModel.shareSvg(ctx, selected) },
                    onShowMessage = showMessage,
                    onDismiss = {
                        showOverlayIconDetail = false
                        iconsViewModel.selectIcon(null)
                    },
                )
            }
        }

        if (showAboutDialog) {
            StorageAboutDialog(
                typefaceCache = app.typefaceCache,
                metadataCache = app.metadataCache,
                onDismiss = { showAboutDialog = false },
                onCacheCleared = { showMessage(cacheClearedMsg) },
                onOpenLicenses = {
                    showAboutDialog = false
                    backStack.add(LicensesRoute)
                },
            )
        }
    }
}
