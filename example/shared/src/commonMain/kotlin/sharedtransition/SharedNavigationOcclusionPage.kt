// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.isNativeBackdropBlurSupported
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop

@Serializable
private sealed interface SharedInnerRoute : NavKey {
    @Serializable
    data class Depth(val level: Int) : SharedInnerRoute
}

private const val OCCLUSION_HERO_KEY = "st-nav-occlusion-hero"

/**
 * Category 5: Navigation & Occlusion — cross-nested `NavDisplay`, `MultiPush ×3` / `MultiPop`,
 * top-bar occlusion (`sharedClipBounds` / `renderInSharedOverlay` + `SharedOverlayPinTransition`),
 * explicit `zIndex` ordering, and `captureLayer = false` placeholder targets.
 */
@Composable
fun SharedNavigationOcclusionPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val contentUnderTopBar by remember(listState, scrollBehavior) {
        derivedStateOf {
            listState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f
        }
    }
    val occlusionMode = sharedTopBarOcclusionMode
    val pinPreset = sharedTopBarPinPreset
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = "5. Navigation & Occlusion",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                pinPreset = pinPreset,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "nav-occlusion-controls") {
                    TopBarOcclusionSection(
                        backdrop = backdrop,
                        occlusionMode = occlusionMode,
                        pinPreset = pinPreset,
                        useNativeBackdropBar = useNativeBackdropBar,
                        onOpenDetail = { navigator.push(Route.SharedOcclusionDetail) },
                    )
                }
                item(key = "nav-nested") {
                    CrossNestedNavSection()
                }
                item(key = "nav-multipush") {
                    MultiPushSpanSection()
                }
                item(key = "nav-zindex") {
                    ExplicitZIndexSection()
                }
                item(key = "nav-capture-layer") {
                    PlaceholderCaptureLayerSection()
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = scrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

@Composable
private fun TopBarOcclusionSection(
    backdrop: LayerBackdrop?,
    occlusionMode: TopBarOcclusionMode,
    pinPreset: TopBarPinPreset,
    useNativeBackdropBar: Boolean,
    onOpenDetail: () -> Unit,
) {
    val heroItem = SharedTransitionDemoItems[0]
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Top Bar Occlusion & SharedOverlayPinTransition")
        Card(modifier = Modifier.fillMaxWidth()) {
            GlassDropdownPreference(
                backdrop = backdrop,
                title = "Occlusion mode",
                summary = when (occlusionMode) {
                    TopBarOcclusionMode.Clip -> "sharedClipBounds(clipPadding = innerPadding)"

                    TopBarOcclusionMode.Overlay -> if (useNativeBackdropBar) {
                        "renderInSharedOverlay + RenderNode backdrop blur (SDK >= 37.2)"
                    } else {
                        "renderInSharedOverlay(zIndex = 2f)"
                    }

                    TopBarOcclusionMode.Off -> "Flights draw above the top bar without clipping or elevation"
                },
                items = TopBarOcclusionModeOptions,
                selectedIndex = occlusionMode.ordinal,
                onSelectedIndexChange = { index ->
                    sharedTopBarOcclusionMode = TopBarOcclusionMode.entries[index]
                },
            )
            GlassDropdownPreference(
                backdrop = backdrop,
                title = "Overlay pin transition",
                summary = if (occlusionMode == TopBarOcclusionMode.Overlay) {
                    "SharedOverlayPinTransition applied while elevated"
                } else {
                    "Switch occlusion mode to Overlay to animate the top bar pin"
                },
                items = TopBarPinPresetOptions,
                selectedIndex = pinPreset.ordinal,
                enabled = occlusionMode == TopBarOcclusionMode.Overlay,
                onSelectedIndexChange = { index ->
                    sharedTopBarPinPreset = TopBarPinPreset.entries[index]
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DemoCoverArtwork(
                    item = heroItem,
                    cornerRadius = 12.dp,
                    label = "CLIP",
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .sharedElement(
                            key = OCCLUSION_HERO_KEY,
                            shape = RoundedCornerShape(12.dp),
                        ),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Open Scrollable Occlusion Detail",
                        style = MiuixTheme.textStyles.body1,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Scroll the cover partly or fully behind the top bar, then swipe back to inspect clipping, pin elevation, and off-screen fallback.",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
    }
}

/** Scrollable detail page designed to test top-bar clipping, overlay pin elevation, and off-screen fallback. */
@Composable
fun SharedOcclusionDetailPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val contentUnderTopBar by remember(listState, scrollBehavior) {
        derivedStateOf {
            listState.canScrollBackward || scrollBehavior.state.overscrollOffset < -1f
        }
    }
    val occlusionMode = sharedTopBarOcclusionMode
    val pinPreset = sharedTopBarPinPreset
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur
    val heroItem = SharedTransitionDemoItems[0]

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = "Occlusion Detail (${occlusionMode.label})",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                pinPreset = pinPreset,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "occlusion-detail-hero") {
                    DemoCoverArtwork(
                        item = heroItem,
                        cornerRadius = 22.dp,
                        label = "CLIP · ${occlusionMode.label.uppercase()}",
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(22.dp))
                            .sharedElement(
                                key = OCCLUSION_HERO_KEY,
                                shape = RoundedCornerShape(22.dp),
                            ),
                    )
                }
                items(8, key = { "occlusion-scroll-item-$it" }) { idx ->
                    Card(modifier = Modifier.padding(horizontal = 16.dp)) {
                        BasicComponent(
                            title = "Scrollable Section ${idx + 1}",
                            summary = "Scroll the banner behind the top bar and swipe back to verify ${occlusionMode.label} behavior.",
                        )
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = scrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

@Composable
private fun CrossNestedNavSection() {
    val outerNavigator = LocalNavigator.current
    val innerBackStack = rememberNavBackStack<SharedInnerRoute>(SharedInnerRoute.Depth(1))

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Cross-Nested NavDisplay")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Inner NavDisplay reuses the outer coordinator and auto-clips to its own bounds; tap the card to fly out to a full-screen outer route.",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MiuixTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                ) {
                    NavDisplay(
                        backStack = innerBackStack,
                        modifier = Modifier.fillMaxSize(),
                        onBack = {
                            if (innerBackStack.size > 1) {
                                innerBackStack.removeLastOrNull()
                            }
                        },
                    ) {
                        entry<SharedInnerRoute.Depth> { route ->
                            val item = SharedTransitionDemoItems[(route.level + 1) % SharedTransitionDemoItems.size]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MiuixTheme.colorScheme.surface)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Inner Stack Level ${route.level}",
                                        style = MiuixTheme.textStyles.body2,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (route.level > 1) {
                                            Button(
                                                onClick = { innerBackStack.removeLastOrNull() },
                                                insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            ) {
                                                Text("Inner Pop", style = MiuixTheme.textStyles.footnote1)
                                            }
                                        }
                                        Button(
                                            onClick = { innerBackStack.add(SharedInnerRoute.Depth(route.level + 1)) },
                                            insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Text("Inner Push", style = MiuixTheme.textStyles.footnote1)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MiuixTheme.colorScheme.surfaceContainer)
                                        .clickable {
                                            outerNavigator.push(Route.SharedNestedDetail(index = item.id))
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    DemoCoverArtwork(
                                        item = item,
                                        cornerRadius = 12.dp,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .sharedElement(
                                                key = "st-nested-cover-${item.id}",
                                                shape = RoundedCornerShape(12.dp),
                                                spec = CoverStaggerSpec,
                                            ),
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        DemoTagPill(
                                            text = item.title,
                                            containerColor = MiuixTheme.colorScheme.surface,
                                            contentColor = MiuixTheme.colorScheme.onSurface,
                                            modifier = Modifier.sharedBounds(
                                                key = "st-nested-title-${item.id}",
                                                shape = RoundedCornerShape(8.dp),
                                                containerColor = MiuixTheme.colorScheme.surface,
                                                spec = TitleStaggerSpec,
                                            ),
                                        )
                                        Text(
                                            text = "Tap to fly out of nested NavDisplay to full-screen detail",
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiPushSpanSection() {
    val outerNavigator = LocalNavigator.current
    val multiItem = SharedTransitionDemoItems[3]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "MultiPush ×3 / MultiPop Span Flight")
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val stack = outerNavigator.backStack
                        val step1 = Route.SharedMultiStep(step = 1, itemId = multiItem.id)
                        val step2 = Route.SharedMultiStep(step = 2, itemId = multiItem.id)
                        val step3 = Route.SharedMultiStep(step = 3, itemId = multiItem.id)
                        if (step1 !in stack) stack.add(step1)
                        if (step2 !in stack) stack.add(step2)
                        if (step3 !in stack) stack.add(step3)
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DemoCoverArtwork(
                    item = multiItem,
                    cornerRadius = 12.dp,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .sharedElement(
                            key = "st-multi-cover-${multiItem.id}",
                            shape = RoundedCornerShape(12.dp),
                            spec = CoverStaggerSpec,
                        ),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "MultiPush ×3 -> Step 3",
                        style = MiuixTheme.textStyles.body1,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Flies directly across 3 stack depths; one-tap MultiPop flies straight back.",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                DemoTagPill(
                    text = multiItem.tag,
                    containerColor = MiuixTheme.colorScheme.secondaryContainer,
                    contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.sharedBounds(
                        key = "st-multi-tag-${multiItem.id}",
                        shape = RoundedCornerShape(8.dp),
                        containerColor = MiuixTheme.colorScheme.secondaryContainer,
                        spec = TagStaggerSpec,
                    ),
                )
            }
        }
    }
}

/** Demonstrates explicit `zIndex` ordering when two concurrent shared flights cross paths. */
@Composable
private fun ExplicitZIndexSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val progress = contentState.progressFor(true)
    var blueOnTop by rememberSaveable { mutableStateOf(true) }
    val blueZ = if (blueOnTop) 2f else 0f
    val orangeZ = if (blueOnTop) 0f else 2f

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Explicit zIndex Layering (Crossing Flights)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (blueOnTop) "Blue zIndex=2f crosses ABOVE Orange zIndex=0f" else "Orange zIndex=2f crosses ABOVE Blue zIndex=0f",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { blueOnTop = !blueOnTop },
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text("Swap zIndex", style = MiuixTheme.textStyles.footnote1)
                    }
                }
                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(progress <= 0.5f) }
                        },
                ) { swapped ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(if (!swapped) Alignment.TopStart else Alignment.BottomEnd)
                                .size(width = 112.dp, height = 66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .sharedElement(
                                    key = "st-zindex-blue",
                                    shape = RoundedCornerShape(14.dp),
                                    zIndex = blueZ,
                                )
                                .background(Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF38BDF8)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Blue z=${blueZ.toInt()}",
                                style = MiuixTheme.textStyles.footnote1,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(if (!swapped) Alignment.BottomEnd else Alignment.TopStart)
                                .size(width = 112.dp, height = 66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .sharedElement(
                                    key = "st-zindex-orange",
                                    shape = RoundedCornerShape(14.dp),
                                    zIndex = orangeZ,
                                )
                                .background(Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFFACC15)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Orange z=${orangeZ.toInt()}",
                                style = MiuixTheme.textStyles.footnote1,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
                ScrubControlRow(
                    progress = progress,
                    toggleLabel = if (progress > 0.5f) "Reset" else "Cross",
                    onToggle = { scope.launch { contentState.animateTo(progress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
}

/** Demonstrates `captureLayer = false` on a skeleton placeholder target so the crisp source layer stays visible. */
@Composable
private fun PlaceholderCaptureLayerSection() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val progress = contentState.progressFor(true)
    var skipTargetCapture by rememberSaveable { mutableStateOf(true) }
    val item = SharedTransitionDemoItems[2]

    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "Placeholder Target (captureLayer = false)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (skipTargetCapture) {
                            "captureLayer = false: target supplies bounds only, keeping the crisp source artwork during flight."
                        } else {
                            "captureLayer = true: gray placeholder fades in and covers the source artwork mid-flight."
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { skipTargetCapture = !skipTargetCapture },
                        colors = if (skipTargetCapture) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (skipTargetCapture) "capture=false" else "capture=true",
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (skipTargetCapture) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSecondaryVariant,
                        )
                    }
                }
                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(progress <= 0.5f) }
                        },
                ) { expanded ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    ) {
                        if (!expanded) {
                            DemoCoverArtwork(
                                item = item,
                                cornerRadius = 14.dp,
                                label = "HD SRC",
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(width = 108.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .sharedElement(
                                        key = "st-capture-placeholder",
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxWidth(0.76f)
                                    .height(114.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .sharedElement(
                                        key = "st-capture-placeholder",
                                        shape = RoundedCornerShape(20.dp),
                                        captureLayer = !skipTargetCapture,
                                    )
                                    .background(MiuixTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Async Loading Skeleton Target",
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }
                    }
                }
                ScrubControlRow(
                    progress = progress,
                    toggleLabel = if (progress > 0.5f) "Compact" else "Expand",
                    onToggle = { scope.launch { contentState.animateTo(progress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
}

/** Detail page reached from inside the nested `NavDisplay`. */
@Composable
fun SharedNestedDetailPage(
    index: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val item = SharedTransitionDemoItems[index.coerceIn(0, SharedTransitionDemoItems.lastIndex)]

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Nested Detail",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = scrollBehavior,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(onClick = { navigator.pop() })
                    },
                )
            }
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .sharedClipBounds(clipPadding = innerPadding)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "nested-detail-hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(24.dp))
                                .sharedElement(
                                    key = "st-nested-cover-${item.id}",
                                    shape = RoundedCornerShape(24.dp),
                                    spec = CoverStaggerSpec,
                                ),
                        )
                        DemoTagPill(
                            text = item.title,
                            containerColor = MiuixTheme.colorScheme.surfaceContainer,
                            contentColor = MiuixTheme.colorScheme.onSurface,
                            modifier = Modifier.sharedBounds(
                                key = "st-nested-title-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.surfaceContainer,
                                spec = TitleStaggerSpec,
                            ),
                        )
                    }
                }
                item(key = "nested-detail-note") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        BasicComponent(
                            title = "Cross-nested flight",
                            summary = "Flew across an embedded NavDisplay boundary into the outer full-screen route. Swipe back to return 1:1 into the active inner stack entry.",
                        )
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = scrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

/** MultiPush / MultiPop sub-page; MultiPop returns directly to [Route.SharedNavigationOcclusion]. */
@Composable
fun SharedMultiStepPage(
    step: Int,
    itemId: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val item = SharedTransitionDemoItems[itemId.coerceIn(0, SharedTransitionDemoItems.lastIndex)]

    Scaffold(
        topBar = {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = "Multi-Step · Step $step",
                    showTopAppBar = appState.showTopAppBar,
                    isWideScreen = isWideScreen,
                    scrollBehavior = scrollBehavior,
                    color = barColor,
                    navigationIcon = {
                        BackNavigationIcon(onClick = { navigator.pop() })
                    },
                )
            }
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .sharedClipBounds(clipPadding = innerPadding)
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        scrollBehavior,
                    ),
            ) {
                item(key = "multi-step-hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DemoCoverArtwork(
                            item = item,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.5f)
                                .clip(RoundedCornerShape(24.dp))
                                .sharedElement(
                                    key = "st-multi-cover-${item.id}",
                                    shape = RoundedCornerShape(24.dp),
                                    spec = CoverStaggerSpec,
                                ),
                        )
                        DemoTagPill(
                            text = "${item.tag} · Depth $step",
                            containerColor = MiuixTheme.colorScheme.primaryVariant,
                            contentColor = MiuixTheme.colorScheme.onPrimaryVariant,
                            modifier = Modifier.sharedBounds(
                                key = "st-multi-tag-${item.id}",
                                shape = RoundedCornerShape(12.dp),
                                containerColor = MiuixTheme.colorScheme.primaryVariant,
                                spec = TagStaggerSpec,
                            ),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = { navigator.pop() },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Single Pop")
                            }
                            Button(
                                onClick = { navigator.popUntil { it is Route.SharedNavigationOcclusion } },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColorsPrimary(),
                            ) {
                                Text("MultiPop to Root", color = MiuixTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
                items(6, key = { "multi-step-extra-$it" }) { extraIndex ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        BasicComponent(
                            title = "Step $step · Section ${extraIndex + 1}",
                            summary = "Scroll freely on any screen height and trigger Single Pop or MultiPop back to Category 5.",
                        )
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(listState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = scrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}
