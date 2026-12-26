// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import component.GlassBottomSheetDemo
import component.GlassDemoDefaults
import component.GlassDialogDemo
import component.GlassHalfBottomSheetDemo
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassActionBar
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassSearchOverlay
import top.yukonga.miuix.kmp.glass.GlassSecondaryPopup
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.glassSearchBarTransition
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.glass.rememberGlassSearchBarAlpha
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Desktop
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Image
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.MoveFile
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.layout.CascadingPopupDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.shared.generated.resources.Res
import top.yukonga.miuix.kmp.shared.generated.resources.blur_test
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme
import utils.LocalAppPageInsets
import utils.LocalTopAppBarCenterObstructionStart
import utils.TopLayer
import utils.appPageHorizontalInsets
import utils.appPageTopBarInsets
import utils.pageContentPadding
import utils.pageScrollModifiers
import kotlin.time.Duration.Companion.milliseconds

private val NavItems: List<GlassNavigationItem> = listOf(
    GlassNavigationItem(MiuixIcons.Symbol.Desktop.toImageVector(), "Home"),
    GlassNavigationItem(MiuixIcons.Symbol.Add.toImageVector(), "Add"),
    GlassNavigationItem(MiuixIcons.Symbol.Image.toImageVector(), "Image"),
    GlassNavigationItem(MiuixIcons.Symbol.Settings.toImageVector(), "Settings"),
)

private val NavigationActionItems = listOf(
    GlassNavigationItem(MiuixIcons.Symbol.Share.toImageVector(), "Share"),
    GlassNavigationItem(MiuixIcons.Symbol.MoveFile.toImageVector(), "Move"),
    GlassNavigationItem(MiuixIcons.Symbol.Delete.toImageVector(), "Delete"),
    GlassNavigationItem(MiuixIcons.Symbol.More.toImageVector(), "More"),
)

private val TabRowPlacements = listOf("TopAppBar", "List")
private val TopBarTabRowCounts = listOf("1", "2", "3", "4")
private const val TABS_IN_TOP_BAR = 0
private const val TABS_IN_LIST = 1
private const val OVERLAY_NONE = 0
private const val OVERLAY_POPUP = 1
private const val OVERLAY_DIALOG = 2
private const val OVERLAY_BOTTOM_SHEET = 3
private const val OVERLAY_HALF_BOTTOM_SHEET = 4

private val LogLevels = listOf("Verbose", "Debug", "Info", "Warn", "Error")
private val LongDropdownItems = (1..20).map { "Option $it" }

private val SortOrders = listOf("Updated", "Created", "Title")
private val PrimaryTabTitles = listOf("Sound", "Haptics")
private val ScrollableTabTitles = listOf("All", "Apps", "Games", "Media", "Tools", "Updates")
private val NeutralTabTitles = listOf("Home", "Widget", "Theme", "Paper")
private val SegmentedTabTitles = listOf("Privacy", "Security")
private val AlignedPopupLabels = listOf("Start", "Center", "End")
private val AlignedPopupModes = listOf(Alignment.Start, Alignment.CenterHorizontally, Alignment.End)

/**
 * Demonstrates glass components on solid or wallpaper backgrounds.
 *
 * @param padding Window padding supplied by the host scaffold.
 */
@Composable
fun GlassPage(padding: PaddingValues) {
    val navigator = LocalNavigator.current
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val horizontalPadding = GlassTopAppBarDefaults.HorizontalPadding
    val isInDark = isInDarkTheme()
    val backdrop = rememberLayerBackdrop()
    val primaryPopupBackdrop = rememberLayerBackdrop()
    val wallpaperBackdrop = rememberLayerBackdrop()
    val pageBackdrop = rememberLayerBackdrop()
    val secondaryBackdrop = remember(pageBackdrop, primaryPopupBackdrop) {
        object : Backdrop {
            override val isCoordinatesDependent = true
            override val offsetResidualX: Float get() = pageBackdrop.offsetResidualX
            override val offsetResidualY: Float get() = pageBackdrop.offsetResidualY

            override fun DrawScope.drawBackdrop(
                density: Density,
                coordinates: LayoutCoordinates?,
                layerBlock: (GraphicsLayerScope.() -> Unit)?,
                downscaleFactor: Float,
            ) {
                with(pageBackdrop) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
                with(primaryPopupBackdrop) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
            }
        }
    }
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val contentUnderTopBar = remember(listState, scrollBehavior) {
        computedStateOf { listState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f }
    }

    var materialIndex by remember { mutableIntStateOf(0) }
    var strokeIndex by remember { mutableIntStateOf(2) }
    var cornerRadius by remember { mutableFloatStateOf(GlassNavigationBarDefaults.Height.value / 2f) }
    var cornerExtension by remember { mutableFloatStateOf(GlassDefaults.Extension) }
    val squircleEnabled = isSquircleEnabled()
    val navigationExtension = if (squircleEnabled) cornerExtension else 1f
    var alpha by remember { mutableFloatStateOf(1f) }
    var overlayIndex by remember { mutableIntStateOf(OVERLAY_NONE) }
    var tabRowPlacement by remember { mutableIntStateOf(TABS_IN_LIST) }
    var topBarTabRowCount by remember { mutableIntStateOf(4) }
    var topAppBarProgressiveBlur by remember { mutableStateOf(true) }
    var navIndex by remember { mutableIntStateOf(0) }
    var showNavigationActions by remember { mutableStateOf(false) }
    var showTopAppBarCloseButton by remember { mutableStateOf(false) }
    var navigationBarSearchButton by remember(navIndex) { mutableStateOf(navIndex == 0 || navIndex == 2) }
    var primaryTab by remember { mutableIntStateOf(0) }
    var neutralTab by remember { mutableIntStateOf(0) }
    var joinedTab by remember { mutableIntStateOf(0) }
    var wallpaper by remember { mutableStateOf(false) }
    val menuAnchor = rememberGlassPopupAnchor()
    val startPopupAnchor = rememberGlassPopupAnchor()
    val centerPopupAnchor = rememberGlassPopupAnchor()
    val endPopupAnchor = rememberGlassPopupAnchor()
    val alignedAnchors = remember(startPopupAnchor, centerPopupAnchor, endPopupAnchor) {
        listOf(startPopupAnchor, centerPopupAnchor, endPopupAnchor)
    }
    var alignedPopupIndex by remember { mutableIntStateOf(-1) }
    var logLevel by remember { mutableIntStateOf(2) }
    var longDropdownIndex by remember { mutableIntStateOf(0) }
    var groupedLogLevel by remember { mutableIntStateOf(2) }
    var groupedLogFormat by remember { mutableIntStateOf(0) }
    var dialogActive by remember { mutableStateOf(false) }
    var sheetActive by remember { mutableStateOf(false) }
    var popupActive by remember { mutableStateOf(false) }
    LaunchedEffect(overlayIndex, alignedPopupIndex) {
        if (overlayIndex == OVERLAY_POPUP || alignedPopupIndex >= 0) {
            popupActive = true
        } else if (popupActive) {
            delay(350.milliseconds)
            popupActive = false
        }
    }

    val material = GlassDemoDefaults.material(materialIndex)
    val style = GlassDefaults.style(isInDark)
    val stroke = GlassDemoDefaults.stroke(strokeIndex, isInDark)
    val popupVisuals = GlassPopupDefaults.visuals(
        style = style,
        alpha = alpha,
        stroke = stroke,
        material = material ?: GlassPopupDefaults.material(),
    )
    var searchExpanded by remember { mutableStateOf(false) }
    val searchBarAlpha = rememberGlassSearchBarAlpha(searchExpanded)
    var submenu by remember { mutableStateOf(false) }
    var submenuPresent by remember { mutableStateOf(false) }
    var submenuAnchor by remember { mutableStateOf(Rect.Zero) }
    val latestSubmenuAnchor = remember {
        object {
            var rect = Rect.Zero
        }
    }
    var menuWidth by remember { mutableStateOf(0.dp) }
    var sortOrder by remember { mutableIntStateOf(0) }
    var sortReverted by remember { mutableStateOf(false) }
    val openSearch: () -> Unit = remember {
        {
            submenu = false
            overlayIndex = OVERLAY_NONE
            searchExpanded = true
        }
    }
    val onPrimaryTabSelect: (Int) -> Unit = remember { { primaryTab = it } }
    val onNeutralTabSelect: (Int) -> Unit = remember { { neutralTab = it } }
    val onJoinedTabSelect: (Int) -> Unit = remember { { joinedTab = it } }
    val contentUnderTopBarProvider: () -> Boolean = remember(contentUnderTopBar) { { contentUnderTopBar.value } }
    val density = LocalDensity.current
    val arrowTurn = CascadingPopupDefaults.arrowRotation(LocalLayoutDirection.current)
    val submenuArrowState = animateFloatAsState(
        targetValue = if (submenu) arrowTurn else 0f,
        animationSpec = CascadingPopupDefaults.arrowSpring(submenu),
    )
    val tabsInTopBar = tabRowPlacement == TABS_IN_TOP_BAR
    var previousTabsInTopBar by remember { mutableStateOf(tabsInTopBar) }
    LaunchedEffect(tabsInTopBar) {
        if (previousTabsInTopBar == tabsInTopBar) return@LaunchedEffect
        previousTabsInTopBar = tabsInTopBar
        listState.scrollToItem(0)
        scrollBehavior.state.heightOffset = 0f
        scrollBehavior.state.contentOffset = 0f
    }
    // List tabs sample the wallpaper to avoid sampling their own recording layer.
    val tabBackdrop = if (tabsInTopBar) backdrop else wallpaperBackdrop
    val pageBackdropActive by remember {
        computedStateOf { overlayIndex != OVERLAY_NONE || alignedPopupIndex >= 0 || dialogActive || sheetActive || popupActive }
    }

    GlassPageHost(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = searchBarAlpha.value }
                // Include page bars, excluding overlays and the route scrim.
                .then(if (pageBackdropActive) Modifier.layerBackdrop(pageBackdrop) else Modifier)
                .then(if (searchExpanded) Modifier.clearAndSetSemantics { } else Modifier),
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .appPageHorizontalInsets()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    GlassNavigationBar(
                        modifier = Modifier
                            .widthIn(max = GlassNavigationBarDefaults.maxWidth(NavItems.size) + GlassNavigationBarDefaults.Height + GlassNavigationBarDefaults.ActionSpacing),
                        items = NavItems,
                        selectedIndex = navIndex,
                        onSelect = { navIndex = it },
                        backdrop = backdrop,
                        style = style,
                        shape = remember(cornerRadius, navigationExtension) { GlassShape(cornerRadius.dp, extension = navigationExtension) },
                        alpha = alpha,
                        visible = !showNavigationActions,
                        stroke = stroke,
                        material = material ?: GlassNavigationBarDefaults.material(),
                        capsuleMaxWidth = GlassNavigationBarDefaults.maxWidth(NavItems.size),
                        trailingAction = if (navigationBarSearchButton) {
                            {
                                GlassIconButton(
                                    onClick = openSearch,
                                    backdrop = backdrop,
                                    size = GlassNavigationBarDefaults.Height,
                                    style = style,
                                    material = material,
                                    surfaceAlpha = alpha,
                                    stroke = stroke,
                                    shadow = GlassShadows.Float,
                                ) {
                                    Icon(
                                        imageVector = MiuixIcons.Symbol.Search.toImageVector(),
                                        contentDescription = "Search",
                                        modifier = Modifier.size(28.dp),
                                        tint = MiuixTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        } else {
                            null
                        },
                    )
                    GlassActionBar(
                        items = NavigationActionItems,
                        onAction = {},
                        backdrop = backdrop,
                        visible = showNavigationActions,
                        enterDelayMillis = 100L,
                        style = style,
                        material = material ?: GlassNavigationBarDefaults.material(),
                        stroke = stroke,
                        alpha = alpha,
                    )
                }
            },
            topBar = {
                GlassTopAppBar(
                    title = "Glass Component",
                    contentModifier = Modifier.glassSearchBarTransition(searchExpanded, appState.enableBlur) { 1f }
                        .appPageTopBarInsets(),
                    expandable = !isWideScreen,
                    defaultWindowInsetsPadding = LocalAppPageInsets.current.useDefaultBarInsets,
                    isContentScrolled = contentUnderTopBar.value,
                    centerObstructionStart = LocalTopAppBarCenterObstructionStart.current(),
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    progressiveBlur = topAppBarProgressiveBlur,
                    material = material ?: GlassTopAppBarDefaults.buttonMaterial(),
                    style = style,
                    alpha = alpha,
                    stroke = stroke,
                    navigationIcon = {
                        GlassIconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                                contentDescription = "Back",
                                modifier = Modifier.size(28.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    actions = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIconButton(onClick = openSearch) {
                                Icon(
                                    imageVector = MiuixIcons.Symbol.Search.toImageVector(),
                                    contentDescription = "Search",
                                    modifier = Modifier.size(28.dp),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                            GlassIconButton(
                                onClick = {
                                    submenu = false
                                    overlayIndex = OVERLAY_POPUP
                                },
                                modifier = Modifier.glassPopupAnchor(
                                    anchor = menuAnchor,
                                    cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                    floating = contentUnderTopBar.value,
                                ),
                            ) {
                                Icon(
                                    imageVector = MiuixIcons.Symbol.Settings.toImageVector(),
                                    contentDescription = "Sort",
                                    modifier = Modifier.size(28.dp).glassPopupAnchorContent(menuAnchor),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    },
                    showAlternateButtons = showTopAppBarCloseButton,
                    alternateNavigationIcon = {
                        GlassIconButton(onClick = { showTopAppBarCloseButton = false }) {
                            Icon(
                                imageVector = MiuixIcons.Symbol.Close1.toImageVector(),
                                contentDescription = "Close action mode",
                                modifier = Modifier.size(28.dp),
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    alternateActions = {},
                    bottomContent = {
                        if (tabsInTopBar) {
                            GlassPageTabRows(
                                backdrop = tabBackdrop,
                                style = style,
                                alpha = alpha,
                                stroke = stroke,
                                material = material,
                                primaryTab = primaryTab,
                                onPrimaryTabSelect = onPrimaryTabSelect,
                                neutralTab = neutralTab,
                                onNeutralTabSelect = onNeutralTabSelect,
                                joinedTab = joinedTab,
                                onJoinedTabSelect = onJoinedTabSelect,
                                modifier = Modifier
                                    .padding(horizontal = horizontalPadding)
                                    .padding(top = 6.dp, bottom = 12.dp),
                                surfaceActive = contentUnderTopBarProvider,
                                rowCount = topBarTabRowCount,
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            GlassDialogDemo(
                show = overlayIndex == OVERLAY_DIALOG,
                backdrop = pageBackdrop,
                onDismissRequest = { overlayIndex = OVERLAY_NONE },
                onDismissFinished = { dialogActive = false },
                material = material ?: GlassDialogDefaults.material(),
                stroke = stroke,
            )

            GlassBottomSheetDemo(
                onDismissRequest = { overlayIndex = OVERLAY_NONE },
                show = overlayIndex == OVERLAY_BOTTOM_SHEET,
                onDismissFinished = { sheetActive = false },
                backdrop = pageBackdrop,
                material = material ?: GlassBottomSheetDefaults.material(),
                stroke = stroke,
            )

            GlassHalfBottomSheetDemo(
                onDismissRequest = { overlayIndex = OVERLAY_NONE },
                show = overlayIndex == OVERLAY_HALF_BOTTOM_SHEET,
                onDismissFinished = { sheetActive = false },
                backdrop = pageBackdrop,
                material = material ?: GlassBottomSheetDefaults.material(),
                stroke = stroke,
            )

            Box(modifier = Modifier.fillMaxSize().layerBackdrop(backdrop)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (!tabsInTopBar) Modifier.layerBackdrop(wallpaperBackdrop) else Modifier)
                        .background(MiuixTheme.colorScheme.surface),
                ) {
                    if (wallpaper) {
                        Image(
                            painter = painterResource(Res.drawable.blur_test),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .pageScrollModifiers(
                            appState.enableScrollEndHaptic,
                            true,
                            scrollBehavior,
                        ),
                    overscrollEffect = null,
                    contentPadding = pageContentPadding(innerPadding, padding),
                ) {
                    if (!tabsInTopBar) {
                        item(key = "glass-tabs-title") { SmallTitle(text = "TabRow") }
                        item(key = "glass-tabs") {
                            GlassPageTabRows(
                                backdrop = tabBackdrop,
                                style = style,
                                alpha = alpha,
                                stroke = stroke,
                                material = material,
                                primaryTab = primaryTab,
                                onPrimaryTabSelect = onPrimaryTabSelect,
                                neutralTab = neutralTab,
                                onNeutralTabSelect = onNeutralTabSelect,
                                joinedTab = joinedTab,
                                onJoinedTabSelect = onJoinedTabSelect,
                                modifier = Modifier.padding(horizontal = horizontalPadding).padding(bottom = 12.dp),
                            )
                        }
                    }
                    item(key = "glass-popup-title") { SmallTitle(text = "Popup") }
                    item(key = "glass-popup") {
                        Card(
                            modifier = Modifier
                                .padding(horizontal = horizontalPadding)
                                .padding(bottom = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AlignedPopupLabels.forEachIndexed { index, label ->
                                    GlassIconButton(
                                        onClick = { alignedPopupIndex = index },
                                        style = style,
                                        material = material,
                                        surfaceAlpha = alpha,
                                        fill = Color.Transparent,
                                        stroke = null,
                                        shadow = null,
                                        modifier = Modifier.glassPopupAnchor(
                                            anchor = alignedAnchors[index],
                                            cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = MiuixIcons.Symbol.More.toImageVector(),
                                            contentDescription = label,
                                            modifier = Modifier.size(28.dp).glassPopupAnchorContent(alignedAnchors[index]),
                                            tint = MiuixTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "glass-dropdown-title") { SmallTitle(text = "Dropdown") }
                    item(key = "glass-dropdown") {
                        Card(
                            modifier = Modifier
                                .padding(horizontal = horizontalPadding)
                                .padding(bottom = 12.dp),
                        ) {
                            GlassDropdownPreference(
                                title = "Bluetooth Stack Log",
                                summary = "Select a Bluetooth logging level",
                                items = LogLevels,
                                selectedIndex = logLevel,
                                onSelectedIndexChange = { logLevel = it },
                                backdrop = backdrop,
                                visuals = popupVisuals,
                            )
                            GlassDropdownPreference(
                                title = "Scrollable Dropdown",
                                summary = "Scroll through a long list of options",
                                items = LongDropdownItems,
                                selectedIndex = longDropdownIndex,
                                onSelectedIndexChange = { longDropdownIndex = it },
                                backdrop = backdrop,
                                visuals = popupVisuals,
                            )
                            GlassDropdownPreference(
                                title = "Grouped Dropdown",
                                summary = "Multiple option groups with dividers",
                                entries = listOf(
                                    DropdownEntry(
                                        items = LogLevels.mapIndexed { index, text ->
                                            DropdownItem(
                                                text = text,
                                                selected = groupedLogLevel == index,
                                                onClick = { groupedLogLevel = index },
                                            )
                                        },
                                    ),
                                    DropdownEntry(
                                        items = listOf("Plain", "Threadtime").mapIndexed { index, text ->
                                            DropdownItem(
                                                text = text,
                                                selected = groupedLogFormat == index,
                                                onClick = { groupedLogFormat = index },
                                            )
                                        },
                                    ),
                                ),
                                backdrop = backdrop,
                                visuals = popupVisuals,
                                collapseOnSelection = false,
                            )
                        }
                    }
                    item(key = "layout-title") { SmallTitle(text = "Layout") }
                    item(key = "layout") {
                        Card(
                            modifier = Modifier
                                .padding(horizontal = horizontalPadding)
                                .padding(bottom = 12.dp),
                        ) {
                            if (isRuntimeShaderSupported()) {
                                SwitchPreference(
                                    title = "TopAppBar Progressive Blur",
                                    checked = topAppBarProgressiveBlur,
                                    onCheckedChange = { topAppBarProgressiveBlur = it },
                                )
                            }
                            SwitchPreference(
                                title = "Toggle TopAppBar Button",
                                checked = showTopAppBarCloseButton,
                                onCheckedChange = { showTopAppBarCloseButton = it },
                            )
                            SwitchPreference(
                                title = "NavigationBar Search Button",
                                checked = navigationBarSearchButton,
                                onCheckedChange = { navigationBarSearchButton = it },
                            )
                            SwitchPreference(
                                title = "ActionBar",
                                checked = showNavigationActions,
                                onCheckedChange = { showNavigationActions = it },
                            )
                            GlassDropdownPreference(
                                title = "TabRow Placement",
                                items = TabRowPlacements,
                                selectedIndex = tabRowPlacement,
                                onSelectedIndexChange = { tabRowPlacement = it },
                                backdrop = backdrop,
                                visuals = popupVisuals,
                            )
                            if (tabsInTopBar) {
                                GlassDropdownPreference(
                                    title = "TopAppBar TabRow Count",
                                    items = TopBarTabRowCounts,
                                    selectedIndex = topBarTabRowCount - 1,
                                    onSelectedIndexChange = { topBarTabRowCount = it + 1 },
                                    backdrop = backdrop,
                                    visuals = popupVisuals,
                                )
                            }
                        }
                    }
                    item(key = "controls-title") { SmallTitle(text = "Material") }
                    item(key = "controls") {
                        Card(
                            modifier = Modifier
                                .padding(horizontal = horizontalPadding)
                                .padding(bottom = 12.dp),
                        ) {
                            GlassDropdownPreference(
                                title = "Material",
                                items = GlassDemoDefaults.MaterialNames,
                                selectedIndex = materialIndex,
                                onSelectedIndexChange = { materialIndex = it },
                                backdrop = backdrop,
                                visuals = popupVisuals,
                            )
                            GlassDropdownPreference(
                                title = "Bloom Stroke",
                                items = GlassDemoDefaults.StrokeNames,
                                selectedIndex = strokeIndex,
                                onSelectedIndexChange = { strokeIndex = it },
                                backdrop = backdrop,
                                visuals = popupVisuals,
                            )
                            SwitchPreference(
                                title = "Wallpaper",
                                checked = wallpaper,
                                onCheckedChange = { wallpaper = it },
                            )
                            ArrowPreference(
                                title = "GlassDialog",
                                summary = "Dialog with a glass backdrop",
                                holdDownState = overlayIndex == OVERLAY_DIALOG,
                                onClick = {
                                    dialogActive = true
                                    overlayIndex = OVERLAY_DIALOG
                                },
                            )
                            ArrowPreference(
                                title = "GlassBottomSheet",
                                summary = "Sheet with a glass backdrop",
                                holdDownState = overlayIndex == OVERLAY_BOTTOM_SHEET,
                                onClick = {
                                    sheetActive = true
                                    overlayIndex = OVERLAY_BOTTOM_SHEET
                                },
                            )
                            ArrowPreference(
                                title = "Half GlassBottomSheet",
                                summary = "Half-height sheet with a glass backdrop",
                                holdDownState = overlayIndex == OVERLAY_HALF_BOTTOM_SHEET,
                                onClick = {
                                    sheetActive = true
                                    overlayIndex = OVERLAY_HALF_BOTTOM_SHEET
                                },
                            )
                            HorizontalDivider(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                            SliderPreference(
                                title = "Navigation Bar Corner Radius",
                                valueText = "${cornerRadius.toInt()}",
                                value = cornerRadius / 64f,
                                onValueChange = { cornerRadius = it * 64f },
                                insideMargin = PaddingValues(16.dp, 16.dp, 16.dp, 0.dp),
                            )
                            SliderPreference(
                                title = "Navigation Bar Corner Extension",
                                valueText = "${(navigationExtension * 100).toInt() / 100f}",
                                value = navigationExtension,
                                onValueChange = { cornerExtension = it },
                                enabled = squircleEnabled,
                                valueRange = 1f..2f,
                                insideMargin = PaddingValues(16.dp, 16.dp, 16.dp, 0.dp),
                            )
                            SliderPreference(
                                title = "Alpha",
                                valueText = "${(alpha * 100).toInt() / 100f}",
                                value = alpha,
                                onValueChange = { alpha = it },
                            )
                        }
                    }
                }
            }
        }

        // Above the floating glass sidebar, which overlays the page in wide layouts.
        TopLayer {
            // Record the primary menu outside the page layer so the secondary samples both.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(if (submenuPresent) Modifier.layerBackdrop(primaryPopupBackdrop) else Modifier),
            ) {
                GlassTransformPopup(
                    show = overlayIndex == OVERLAY_POPUP,
                    onDismissRequest = {
                        submenu = false
                        overlayIndex = OVERLAY_NONE
                    },
                    anchor = menuAnchor,
                    backdrop = pageBackdrop,
                    anchorContent = {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Settings.toImageVector(),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    },
                    stacked = submenu,
                    visuals = popupVisuals,
                    gap = 0.dp,
                    onMeasured = { menuWidth = with(density) { it.width.toDp() } },
                ) {
                    GlassPopupItem(
                        text = "View",
                        onClick = { overlayIndex = OVERLAY_NONE },
                        icon = MiuixIcons.Symbol.Image.toImageVector(),
                        summary = "List View",
                        showArrow = true,
                    )
                    GlassPopupItem(
                        text = "Sort By",
                        onClick = {
                            if (overlayIndex == OVERLAY_POPUP) {
                                submenuAnchor = latestSubmenuAnchor.rect
                                submenuPresent = true
                                submenu = true
                            }
                        },
                        modifier = Modifier.onGloballyPositioned {
                            if (!submenuPresent) latestSubmenuAnchor.rect = it.boundsInWindow()
                        },
                        icon = MiuixIcons.Symbol.Edit.toImageVector(),
                        summary = SortOrders[sortOrder],
                        showArrow = true,
                        arrowRotation = { submenuArrowState.value * (1f - menuAnchor.secondaryBackProgress) },
                    )
                    GlassPopupItem(
                        text = "Settings",
                        onClick = { overlayIndex = OVERLAY_NONE },
                        icon = MiuixIcons.Symbol.Settings.toImageVector(),
                    )
                }
            }

            GlassSecondaryPopup(
                show = overlayIndex == OVERLAY_POPUP && submenu,
                onDismissRequest = { submenu = false },
                anchorBounds = submenuAnchor,
                backdrop = secondaryBackdrop,
                materialAnchor = menuAnchor,
                onDismissFinished = { submenuPresent = false },
                sizing = GlassPopupSizing(minWidth = menuWidth),
                visuals = popupVisuals,
            ) {
                GlassPopupItem(
                    text = "Sort By",
                    onClick = { submenu = false },
                    icon = MiuixIcons.Symbol.Edit.toImageVector(),
                    summary = SortOrders[sortOrder],
                    showArrow = true,
                    arrowRotation = { submenuArrowState.value * (1f - menuAnchor.secondaryBackProgress) },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(
                        horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                        vertical = GlassPopupDefaults.DividerPaddingVertical,
                    ),
                    thickness = GlassPopupDefaults.DividerThickness,
                )
                SortOrders.forEachIndexed { position, label ->
                    GlassPopupItem(
                        text = label,
                        onClick = {
                            sortOrder = position
                            submenu = false
                        },
                        selected = position == sortOrder,
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.padding(
                        horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                        vertical = GlassPopupDefaults.DividerPaddingVertical,
                    ),
                    thickness = GlassPopupDefaults.DividerThickness,
                )
                GlassPopupItem(
                    text = "Reverted",
                    onClick = { sortReverted = !sortReverted },
                    selected = sortReverted,
                )
            }
            alignedAnchors.forEachIndexed { index, anchor ->
                GlassTransformPopup(
                    show = alignedPopupIndex == index,
                    onDismissRequest = { alignedPopupIndex = -1 },
                    anchor = anchor,
                    backdrop = pageBackdrop,
                    anchorContent = {
                        Icon(
                            imageVector = MiuixIcons.Symbol.More.toImageVector(),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    },
                    horizontalAlignment = AlignedPopupModes[index],
                    visuals = popupVisuals,
                ) {
                    SortOrders.forEachIndexed { position, label ->
                        GlassPopupItem(
                            text = label,
                            onClick = {
                                sortOrder = position
                                submenu = false
                            },
                            selected = position == sortOrder,
                        )
                    }
                }
            }
        }
        val pageInsets = LocalAppPageInsets.current
        GlassSearchOverlay(
            expanded = searchExpanded,
            onDismissRequest = { searchExpanded = false },
            scrollMaterialThreshold = 0.dp,
            topInsets = pageInsets.safeInsets.only(WindowInsetsSides.Top),
            searchTopPadding = pageInsets.searchTop,
            blurEnabled = appState.enableBlur,
            horizontalInsetsModifier = Modifier.appPageHorizontalInsets(),
            searchIcon = MiuixIcons.Symbol.Search.toImageVector(),
            closeIcon = MiuixIcons.Symbol.Close1.toImageVector(),
        )
    }
}

/** Keeps the root popup host outside the page recording used by the dialog. */
@Composable
private fun GlassPageHost(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0)) {
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
private fun GlassPageTabRows(
    backdrop: Backdrop,
    style: GlassStyle,
    alpha: Float,
    stroke: EdgeStroke?,
    material: GlassMaterial?,
    primaryTab: Int,
    onPrimaryTabSelect: (Int) -> Unit,
    neutralTab: Int,
    onNeutralTabSelect: (Int) -> Unit,
    joinedTab: Int,
    onJoinedTabSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    surfaceActive: () -> Boolean = { false },
    rowCount: Int = 4,
) {
    val tabSurfaceAlpha = if (surfaceActive()) 1f else 0f
    var scrollableTab by remember { mutableIntStateOf(0) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassTabRow(
            tabs = PrimaryTabTitles,
            selectedIndex = primaryTab,
            onSelect = onPrimaryTabSelect,
            backdrop = backdrop,
            style = style,
            alpha = alpha,
            surfaceAlpha = tabSurfaceAlpha,
            stroke = stroke,
            material = material ?: GlassTabRowDefaults.material(),
        )
        if (rowCount >= 2) {
            GlassTabRow(
                tabs = NeutralTabTitles,
                selectedIndex = neutralTab,
                onSelect = onNeutralTabSelect,
                backdrop = backdrop,
                style = style,
                alpha = alpha,
                surfaceAlpha = tabSurfaceAlpha,
                stroke = stroke,
                material = material ?: GlassTabRowDefaults.material(),
                height = GlassTabRowDefaults.NeutralHeight,
                colors = GlassTabRowDefaults.neutralColors(),
            )
        }
        if (rowCount >= 3) {
            GlassSegmentedTabRow(
                tabs = SegmentedTabTitles,
                selectedIndex = joinedTab,
                onSelect = onJoinedTabSelect,
                backdrop = backdrop,
                style = style,
                alpha = alpha,
                surfaceAlpha = tabSurfaceAlpha,
                stroke = stroke,
                material = material ?: GlassSegmentedTabRowDefaults.material(),
            )
        }
        if (rowCount >= 4) {
            GlassScrollableTabRow(
                tabs = ScrollableTabTitles,
                selectedIndex = scrollableTab,
                onSelect = { scrollableTab = it },
                backdrop = backdrop,
                style = style,
                alpha = alpha,
                surfaceAlpha = tabSurfaceAlpha,
                stroke = stroke,
                material = material ?: GlassTabRowDefaults.material(),
            )
        }
    }
}
