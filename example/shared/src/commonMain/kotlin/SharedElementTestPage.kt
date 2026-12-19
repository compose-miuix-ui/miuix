// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import component.BackNavigationIcon
import kotlinx.coroutines.launch
import navigation.Route
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.nav.transition.NavExpansionReturnSource
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayPinTransition
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.sharedtransition.withRotate
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme
import utils.AdaptiveTopAppBar
import utils.BlurredBar
import utils.appPageTopBarInsets
import utils.isNativeBackdropBlurSupported
import utils.nativeBackdropBlur
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ScenarioKind {
    HeroAndText,
    CurvedArc,
    ContainerTransform,
    LiveReflow,
}

private enum class TopBarOcclusionMode(val label: String) {
    Clip("Clip"),
    Overlay("Overlay"),
    Off("Off"),
}

private val TopBarOcclusionModeOptions = TopBarOcclusionMode.entries.map { it.label }

/** Shared top-bar occlusion showcase mode synchronized across list and detail pages. */
private var sharedTopBarOcclusionMode by mutableStateOf(TopBarOcclusionMode.Clip)

/** Enables fade + vertical slide enter/exit animation for the elevated overlay top bar. */
private var sharedTopBarOverlayTransitionEnabled by mutableStateOf(false)

private val SharedDemoTopBarOverlayTransition =
    SharedOverlayPinTransition.fade() + SharedOverlayPinTransition.slideVertically { -it }

@Immutable
private data class SharedScenarioItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val accent: Color,
    val kind: ScenarioKind,
)

private val SharedScenarioItems = listOf(
    SharedScenarioItem(
        id = 1,
        title = "Hero image & text",
        subtitle = "sharedElement + sharedBounds",
        description = "The circular badge morphs into a wide 16:9 banner via sharedElement " +
            "while the title and subtitle independently animate via sharedBounds.",
        accent = Color(0xFF3B82F6),
        kind = ScenarioKind.HeroAndText,
    ),
    SharedScenarioItem(
        id = 2,
        title = "Container transform",
        subtitle = "scaleToBounds + staggered fade",
        description = "Expands the list card boundary into the detail card with zero remeasurement " +
            "and staggered fade-through blending while the nested badge, title, and subtitle fly " +
            "above it automatically at the same default zIndex.",
        accent = Color(0xFFF59E0B),
        kind = ScenarioKind.ContainerTransform,
    ),
    SharedScenarioItem(
        id = 3,
        title = "Curved arc motion",
        subtitle = "arcBias trajectory + 1:1 predictive back",
        description = "Uses a pronounced arcBias center-lead trajectory for the hero badge while " +
            "keeping 1:1 finger tracking and velocity continuity during predictive back.",
        accent = Color(0xFF10B981),
        kind = ScenarioKind.CurvedArc,
    ),
    SharedScenarioItem(
        id = 4,
        title = "Live reflow",
        subtitle = "RemeasureToBounds (50% -> 100% width)",
        description = "Drag back slowly to watch this paragraph wrap live as the container width " +
            "changes from 50% to 100% without scaling the font, while adjacent sibling cards stay " +
            "completely stationary.",
        accent = Color(0xFF8B5CF6),
        kind = ScenarioKind.LiveReflow,
    ),
)

@Immutable
private data class SharedScenarioKey(
    val id: Int,
    val part: String,
)

private val TextBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.FillWidth,
        alignment = Alignment.CenterStart,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.4f,
        enterStart = 0.2f,
        enterEnd = 0.9f,
    ),
)

private val CurvedTextBoundsSpec = TextBoundsSpec.copy(
    boundsTransform = SharedBoundsTransform(arcBias = 0.75f),
)

private val DefaultMediaSpec = SharedElementSpec(
    scaleMode = SharedElementScaleMode.Crop,
)

private val CurvedMediaSpec = SharedElementSpec(
    scaleMode = SharedElementScaleMode.Crop,
    boundsTransform = SharedBoundsTransform(arcBias = 0.85f),
)

/** Matches the media arcBias so the nested `#N` label stays centered inside the morphing badge. */
private val BadgeLabelBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.scaleToBounds(
        contentScale = ContentScale.Fit,
        alignment = Alignment.Center,
    ),
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.4f,
        enterStart = 0.2f,
        enterEnd = 0.9f,
    ),
    boundsTransform = DefaultMediaSpec.boundsTransform,
)

private val CurvedBadgeLabelBoundsSpec = SharedBoundsSpec(
    resizeMode = BadgeLabelBoundsSpec.resizeMode,
    contentTransition = BadgeLabelBoundsSpec.contentTransition,
    boundsTransform = CurvedMediaSpec.boundsTransform,
)

/** Keeps the reflowing target visible across most of the flight so live text wrapping is clear. */
private val LiveReflowBoundsSpec = SharedBoundsSpec(
    resizeMode = SharedBoundsResizeMode.RemeasureToBounds,
    contentTransition = SharedContentTransition.fade(
        exitStart = 0f,
        exitEnd = 0.3f,
        enterStart = 0.1f,
        enterEnd = 0.45f,
    ),
)

/** Encodes a scenario id into negative indices on [Route.SharedElementDetail] to reuse the route. */
private fun scenarioDetailRoute(id: Int): Route.SharedElementDetail = Route.SharedElementDetail(index = -id)

private fun scenarioIdOrNull(routeIndex: Int): Int? = if (routeIndex in -99..-1) -routeIndex else null

private const val CONTENT_TRANSITION_ROUTE_OFFSET = 100
private const val CONTENT_TRANSITION_FLAG_STRIDE = 100

/**
 * Encodes a content-transition showcase id plus
 * `(combineWithBlur, useSharedBounds, useSharedElement, combineWithExpansion, expansionUsesContentTransition)`
 * flags into negative route indices, choosing [Route.SharedElementExpansionDetail] when
 * [combineWithExpansion] is enabled.
 */
private fun contentTransitionDetailRoute(
    id: Int,
    combineWithBlur: Boolean,
    combineWithRotate: Boolean,
    useSharedBounds: Boolean,
    useSharedElement: Boolean,
    combineWithExpansion: Boolean,
    expansionUsesContentTransition: Boolean,
    clipToParentBounds: Boolean,
): Route {
    val flags = (if (combineWithBlur) 1 else 0) +
        (if (useSharedBounds) 2 else 0) +
        (if (useSharedElement) 4 else 0) +
        (if (combineWithExpansion) 8 else 0) +
        (if (expansionUsesContentTransition) 16 else 0) +
        (if (clipToParentBounds) 32 else 0) +
        (if (combineWithRotate) 64 else 0)
    val encodedIndex = -(CONTENT_TRANSITION_ROUTE_OFFSET + flags * CONTENT_TRANSITION_FLAG_STRIDE + id)
    return if (combineWithExpansion) {
        Route.SharedElementExpansionDetail(index = encodedIndex)
    } else {
        Route.SharedElementDetail(index = encodedIndex)
    }
}

private data class ContentTransitionRouteArgs(
    val id: Int,
    val combineWithBlur: Boolean,
    val combineWithRotate: Boolean,
    val useSharedBounds: Boolean,
    val useSharedElement: Boolean,
    val combineWithExpansion: Boolean,
    val expansionUsesContentTransition: Boolean,
    val clipToParentBounds: Boolean,
)

private fun contentTransitionArgsOrNull(routeIndex: Int): ContentTransitionRouteArgs? {
    if (routeIndex > -(CONTENT_TRANSITION_ROUTE_OFFSET + 1)) return null
    val encoded = -routeIndex - CONTENT_TRANSITION_ROUTE_OFFSET
    val flags = encoded / CONTENT_TRANSITION_FLAG_STRIDE
    val id = encoded % CONTENT_TRANSITION_FLAG_STRIDE
    if (id <= 0) return null
    return ContentTransitionRouteArgs(
        id = id,
        combineWithBlur = (flags and 1) != 0,
        combineWithRotate = (flags and 64) != 0,
        useSharedBounds = (flags and 2) != 0,
        useSharedElement = (flags and 4) != 0,
        combineWithExpansion = (flags and 8) != 0,
        expansionUsesContentTransition = (flags and 16) != 0,
        clipToParentBounds = (flags and 32) != 0,
    )
}

private fun resolveDemoTransition(
    item: ContentTransitionDemoItem,
    combineWithBlur: Boolean,
    combineWithRotate: Boolean,
): SharedContentTransition {
    var resolved = item.transition
    if (combineWithRotate) {
        resolved = resolved.withRotate(direction = SharedContentTransition.RotateDirection.Clockwise)
    }
    if (combineWithBlur) {
        resolved = resolved.withBlur(maxRadius = 16.dp, directional = true)
    }
    return resolved
}

@Stable
private data class ContentTransitionDemoItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val sourceStart: Color,
    val sourceEnd: Color,
    val targetStart: Color,
    val targetEnd: Color,
    val transition: SharedContentTransition,
)

private val ContentTransitionDemoItems = listOf(
    ContentTransitionDemoItem(
        id = 1,
        title = "Crossfade",
        subtitle = "0..0.45 alpha blend",
        description = "Default strategy: keeps the source artwork opaque underneath while fading " +
            "the destination artwork in across 0..45% progress.",
        sourceStart = Color(0xFF1D4ED8),
        sourceEnd = Color(0xFF38BDF8),
        targetStart = Color(0xFFDB2777),
        targetEnd = Color(0xFFF59E0B),
        transition = SharedContentTransition.crossfade(endFraction = 0.45f),
    ),
    ContentTransitionDemoItem(
        id = 2,
        title = "ScaleDissolve",
        subtitle = "Smoothstep counter-zoom",
        description = "Eases side A out with a gentle outward drift while focusing side B in " +
            "along a smoothstep curve, giving a subtle lens-focus handoff.",
        sourceStart = Color(0xFF0F766E),
        sourceEnd = Color(0xFF2DD4BF),
        targetStart = Color(0xFF7C3AED),
        targetEnd = Color(0xFFF472B6),
        transition = SharedContentTransition.scaleDissolve(),
    ),
    ContentTransitionDemoItem(
        id = 3,
        title = "Dissolve",
        subtitle = "Feathered gradient sweep",
        description = "Sweeps a wide 45% soft-feathered alpha mask along the flight vector so side " +
            "A melts smoothly into side B with directional flow and zero hard seam.",
        sourceStart = Color(0xFF0E7490),
        sourceEnd = Color(0xFF22D3EE),
        targetStart = Color(0xFFC026D3),
        targetEnd = Color(0xFFFB7185),
        transition = SharedContentTransition.dissolve(featherFraction = 0.45f, followTravelDirection = true),
    ),
    ContentTransitionDemoItem(
        id = 4,
        title = "DipThrough",
        subtitle = "Color-relay midpoint veil",
        description = "Smoothly crossfades A into B while peaking a restrained dark veil near " +
            "mid-flight so high-contrast complementary colors stay crisp instead of muddy.",
        sourceStart = Color(0xFF1E3A8A),
        sourceEnd = Color(0xFF3B82F6),
        targetStart = Color(0xFFB45309),
        targetEnd = Color(0xFFFBBF24),
        transition = SharedContentTransition.dipThrough(dipColor = Color.Black, dipAlpha = 0.42f),
    ),
    ContentTransitionDemoItem(
        id = 5,
        title = "Flip",
        subtitle = "3D card flip (Y axis)",
        description = "Rotates the rounded card in 3D perspective around the Y axis and swaps from " +
            "side A to side B edge-on at the 50% midpoint with zero alpha ghosting.",
        sourceStart = Color(0xFF0369A1),
        sourceEnd = Color(0xFF6366F1),
        targetStart = Color(0xFFEA580C),
        targetEnd = Color(0xFFFACC15),
        transition = SharedContentTransition.flip(axis = SharedContentTransition.FlipAxis.Horizontal),
    ),
    ContentTransitionDemoItem(
        id = 6,
        title = "Wipe",
        subtitle = "Circular clip reveal",
        description = "Zero-alpha hard-edge reveal: expands a circular clip from the center of " +
            "destRect to unveil the destination artwork at full opacity.",
        sourceStart = Color(0xFF15803D),
        sourceEnd = Color(0xFF84CC16),
        targetStart = Color(0xFFBE123C),
        targetEnd = Color(0xFFFB7185),
        transition = SharedContentTransition.wipe(direction = SharedContentTransition.WipeDirection.CircularReveal),
    ),
    ContentTransitionDemoItem(
        id = 7,
        title = "Slide",
        subtitle = "Parallax layered slide",
        description = "Slides side B smoothly over side A with symmetric smoothstep easing, " +
            "subtle source parallax, a light dimming scrim, and a soft leading-edge shadow.",
        sourceStart = Color(0xFF334155),
        sourceEnd = Color(0xFF64748B),
        targetStart = Color(0xFF0284C7),
        targetEnd = Color(0xFF34D399),
        transition = SharedContentTransition.slide(direction = SharedContentTransition.SlideDirection.EndToStart),
    ),
    ContentTransitionDemoItem(
        id = 8,
        title = "Skip",
        subtitle = "Source-only (skip target)",
        description = "Flies only the lower source layer with zero alpha blending and skips " +
            "upper layer capture on sharedElement (SharedBoundsSpec automatically falls back to Fade).",
        sourceStart = Color(0xFF4338CA),
        sourceEnd = Color(0xFFA855F7),
        targetStart = Color(0xFFD97706),
        targetEnd = Color(0xFFEF4444),
        transition = SharedContentTransition.Skip,
    ),
)

private fun contentTransitionKey(id: Int): String = "shared-content-transition-$id"

private fun contentTransitionContainerKey(id: Int): String = "shared-content-transition-container-$id"

private fun contentTransitionCardSourceKey(id: Int): String = "shared-content-transition-card-$id"

private val DefaultGalleryStrategyOrder = List(ContentTransitionDemoItems.size) { it }

/**
 * Shared inner-card strategy permutation for the content-handoff gallery. Outer slots remain fixed
 * at `0..7` so shuffling only the inner covers creates distinct inner/outer pairings while keeping
 * list cards and the detail pager strictly synchronized.
 */
private var galleryInnerStrategyOrder by mutableStateOf(DefaultGalleryStrategyOrder)

/** Generates a derangement of `0..7` (every slot pairs a distinct inner strategy) differing from [current]. */
private fun computeShuffledInnerOrder(current: List<Int>): List<Int> {
    repeat(12) {
        val candidate = DefaultGalleryStrategyOrder.shuffled()
        val isDerangement = candidate.indices.none { candidate[it] == it }
        if (isDerangement && candidate != current) return candidate
    }
    val shift = if (current[0] == 1) 2 else 1
    return List(DefaultGalleryStrategyOrder.size) { idx -> (idx + shift) % DefaultGalleryStrategyOrder.size }
}

/** Coordinates direct slot-to-slot translation when inner gallery covers shuffle or reset. */
@Stable
private class GalleryDealAnimationState {
    var isDealing by mutableStateOf(false)
        private set
    var generation by mutableIntStateOf(0)
        private set
    var fromOrder by mutableStateOf(DefaultGalleryStrategyOrder)
        private set
    var toOrder by mutableStateOf(DefaultGalleryStrategyOrder)
        private set
    var hostOriginInRoot by mutableStateOf(Offset.Zero)
    val slotBoundsInRoot = arrayOfNulls<Rect>(ContentTransitionDemoItems.size)
    val progress = Animatable(0f)

    fun start(targetOrder: List<Int>) {
        val current = galleryInnerStrategyOrder
        if (current == targetOrder) return
        val hasVisibleSlots = slotBoundsInRoot.any { it != null && !it.isEmpty }
        galleryInnerStrategyOrder = targetOrder
        if (!hasVisibleSlots) {
            isDealing = false
            return
        }
        fromOrder = current
        toOrder = targetOrder
        isDealing = true
        generation++
    }

    fun finishImmediately() {
        isDealing = false
    }

    internal fun complete() {
        isDealing = false
    }
}

@Immutable
private data class OuterDisplayInfo(
    val title: String,
    val subtitle: String,
    val description: String,
)

private fun resolveOuterDisplayInfo(
    outerItem: ContentTransitionDemoItem,
    useSharedBounds: Boolean,
    combineWithExpansion: Boolean,
    expansionUsesContentTransition: Boolean,
): OuterDisplayInfo = when {
    combineWithExpansion && !expansionUsesContentTransition -> OuterDisplayInfo(
        title = "Expansion Default",
        subtitle = "Built-in veil reveal",
        description = "Uses NavTransitions.Expansion's built-in container curve and veil reveal (contentTransition = null).",
    )

    useSharedBounds || combineWithExpansion -> OuterDisplayInfo(
        title = outerItem.title,
        subtitle = outerItem.subtitle,
        description = outerItem.description,
    )

    else -> OuterDisplayInfo(
        title = "Page Default",
        subtitle = "Standard page transition",
        description = "No container handoff enabled; the outer page uses the host's default transition.",
    )
}

/**
 * Showcase page with two sections:
 * 1. Base cases (`sharedElement` + `sharedBounds` hero/text, curved arc, container transform,
 *    and live reflow).
 * 2. Custom content handoff & gallery (`Crossfade`, `scaleDissolve`, `dissolve`, `dipThrough`,
 *    `flip`, `wipe`, `slide`, `Skip`, `.withRotate(...)`, `.withBlur(...)`) with composable SharedBounds, Expansion cutout, Blur,
 *    `hideDuringSharedFlight`, and pager-redirected return flights.
 */
@Composable
fun SharedElementGalleryPage(
    padding: PaddingValues,
    useBlurLoopTransition: Boolean = true,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()
    val contentUnderTopBar by remember(lazyListState, topAppBarScrollBehavior) {
        derivedStateOf {
            lazyListState.canScrollBackward || topAppBarScrollBehavior.state.overscrollOffset < -1f
        }
    }
    val navigator = LocalNavigator.current
    val isDark = isInDarkTheme()
    val glassButtonStyle = remember(isDark) { GlassDefaults.style(isDark) }
    val isGlassTopBar = appState.topAppBarStyle == 1
    var combineWithBlur by rememberSaveable { mutableStateOf(false) }
    var combineWithRotate by rememberSaveable { mutableStateOf(false) }
    var useBoundsForHandoff by rememberSaveable { mutableStateOf(false) }
    var useSharedElement by rememberSaveable { mutableStateOf(true) }
    var combineWithExpansion by rememberSaveable { mutableStateOf(false) }
    var expansionUsesContentTransition by rememberSaveable { mutableStateOf(false) }
    var clipToParentBounds by rememberSaveable { mutableStateOf(false) }
    val nextLoopRoute = if (useBlurLoopTransition) Route.GlassLoop(depth = 1) else Route.PlainLoop(depth = 1)
    val dealState = remember { GalleryDealAnimationState() }

    LaunchedEffect(dealState.generation) {
        if (dealState.generation == 0 || !dealState.isDealing) return@LaunchedEffect
        dealState.progress.snapTo(0f)
        dealState.progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = LinearEasing),
        )
        dealState.complete()
    }
    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (lazyListState.isScrollInProgress && dealState.isDealing) {
            dealState.finishImmediately()
        }
    }

    val occlusionMode = sharedTopBarOcclusionMode
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = "Shared Element",
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(
                        onClick = { navigator.pop() },
                    )
                },
                actions = {
                    GlassIconButton(
                        onClick = { navigator.push(nextLoopRoute) },
                        inheritTopBarMaterial = isGlassTopBar && !useNativeBackdropBar,
                        backdrop = if (isGlassTopBar && !useNativeBackdropBar) null else backdrop,
                        style = glassButtonStyle,
                        modifier = Modifier.navTransitionSource(
                            route = nextLoopRoute,
                            shape = CircleShape,
                            containerColor = MiuixTheme.colorScheme.surface,
                            sourceKey = "loop-action",
                        ),
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                            contentDescription = "Open expansion transition loop",
                            modifier = Modifier.size(28.dp),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp)
        val scenarioRows = SharedScenarioItems.chunked(2)
        val transitionRows = ContentTransitionDemoItems.chunked(2)

        Box(
            modifier = (if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                .onGloballyPositioned { coords ->
                    if (coords.isAttached) {
                        dealState.hostOriginInRoot = coords.positionInRoot()
                    }
                },
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = contentPadding,
            ) {
                item(key = "shared_scenarios_title") {
                    SmallTitle(text = "Base cases")
                }
                items(scenarioRows.size, key = { "shared_scenario_row_$it" }) { rowIndex ->
                    val rowItems = scenarioRows[rowIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { scenario ->
                            SharedScenarioListCard(
                                item = scenario,
                                onClick = { navigator.push(scenarioDetailRoute(scenario.id)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(212.dp),
                            )
                        }
                    }
                }
                item(key = "shared_content_transition_title") {
                    Column {
                        SmallTitle(text = "Content handoff & gallery (switch page in detail to redirect return)")
                        Card(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                            SwitchPreference(
                                title = "Enable SharedElement",
                                summary = "Flies the inner cover via sharedElement (turn off to test container handoff alone)",
                                checked = useSharedElement,
                                onCheckedChange = { useSharedElement = it },
                            )
                            SwitchPreference(
                                title = "Combine with SharedBounds",
                                summary = "Morphs the enclosing Card via sharedBounds using the selected contentTransition",
                                checked = useBoundsForHandoff,
                                onCheckedChange = { enabled ->
                                    useBoundsForHandoff = enabled
                                    if (enabled) combineWithExpansion = false
                                },
                            )
                            SwitchPreference(
                                title = "Combine with Expansion",
                                summary = "Expands the Card into the destination page with NavTransitions.Expansion",
                                checked = combineWithExpansion,
                                onCheckedChange = { enabled ->
                                    combineWithExpansion = enabled
                                    if (enabled) useBoundsForHandoff = false
                                },
                            )
                            SwitchPreference(
                                title = "Expansion contentTransition",
                                summary = "Apply card strategy to Expansion (off passes null for default veil reveal)",
                                checked = expansionUsesContentTransition,
                                enabled = combineWithExpansion,
                                onCheckedChange = { expansionUsesContentTransition = it },
                            )
                            SwitchPreference(
                                title = "Combine with Blur",
                                summary = "Overlays directional motion blur (.withBlur) onto every handoff strategy",
                                checked = combineWithBlur,
                                onCheckedChange = { combineWithBlur = it },
                            )
                            SwitchPreference(
                                title = "Combine with Rotate",
                                summary = "Overlays 90° clockwise rotation (.withRotate) onto every handoff strategy",
                                checked = combineWithRotate,
                                onCheckedChange = { combineWithRotate = it },
                            )
                            SwitchPreference(
                                title = "Clip to parent bounds",
                                summary = "Clips inner cover flight against the morphing outer SharedBounds silhouette",
                                checked = clipToParentBounds,
                                enabled = useSharedElement && useBoundsForHandoff,
                                onCheckedChange = { clipToParentBounds = it },
                            )
                            GlassDropdownPreference(
                                backdrop = backdrop,
                                title = "Top bar occlusion",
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
                            SwitchPreference(
                                title = "Animate overlay top bar",
                                summary = "Fades and slides the elevated top bar with SharedOverlayPinTransition",
                                checked = sharedTopBarOverlayTransitionEnabled,
                                enabled = occlusionMode == TopBarOcclusionMode.Overlay,
                                onCheckedChange = { sharedTopBarOverlayTransitionEnabled = it },
                            )
                        }
                        val isShuffled = galleryInnerStrategyOrder != DefaultGalleryStrategyOrder
                        val canShuffle = useSharedElement && (useBoundsForHandoff || (combineWithExpansion && expansionUsesContentTransition))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = {
                                    dealState.start(
                                        targetOrder = computeShuffledInnerOrder(galleryInnerStrategyOrder),
                                    )
                                },
                                enabled = canShuffle,
                                colors = ButtonDefaults.buttonColorsPrimary(),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = "Shuffle inner",
                                    color = if (canShuffle) {
                                        MiuixTheme.colorScheme.onPrimary
                                    } else {
                                        MiuixTheme.colorScheme.disabledOnPrimaryButton
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = {
                                    dealState.start(
                                        targetOrder = DefaultGalleryStrategyOrder,
                                    )
                                },
                                enabled = canShuffle && isShuffled,
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }
                items(transitionRows.size, key = { "shared_transition_row_$it" }) { rowIndex ->
                    val rowItems = transitionRows[rowIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { demo ->
                            val slotIndex = demo.id - 1
                            val innerItem = ContentTransitionDemoItems[galleryInnerStrategyOrder[slotIndex]]
                            val destination = contentTransitionDetailRoute(
                                id = demo.id,
                                combineWithBlur = combineWithBlur,
                                combineWithRotate = combineWithRotate,
                                useSharedBounds = useBoundsForHandoff,
                                useSharedElement = useSharedElement,
                                combineWithExpansion = combineWithExpansion,
                                expansionUsesContentTransition = expansionUsesContentTransition,
                                clipToParentBounds = clipToParentBounds && useBoundsForHandoff,
                            )
                            DisposableEffect(dealState, slotIndex) {
                                onDispose { dealState.slotBoundsInRoot[slotIndex] = null }
                            }
                            ContentTransitionDemoCard(
                                item = demo,
                                innerItem = innerItem,
                                outerItem = demo,
                                combineWithBlur = combineWithBlur,
                                combineWithRotate = combineWithRotate,
                                useSharedBounds = useBoundsForHandoff,
                                useSharedElement = useSharedElement,
                                combineWithExpansion = combineWithExpansion,
                                expansionUsesContentTransition = expansionUsesContentTransition,
                                clipToParentBounds = clipToParentBounds && useBoundsForHandoff,
                                hideInnerForDeal = dealState.isDealing,
                                onInnerPositioned = { bounds ->
                                    dealState.slotBoundsInRoot[slotIndex] = bounds
                                },
                                destination = destination,
                                onClick = {
                                    dealState.finishImmediately()
                                    navigator.push(destination)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            if (dealState.isDealing) {
                GalleryCardDealOverlay(
                    dealState = dealState,
                    showInnerLabel = useSharedElement,
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds(),
                )
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(lazyListState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

@Composable
private fun SharedScenarioListCard(
    item: SharedScenarioItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val mediaSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedMediaSpec else DefaultMediaSpec
    val labelSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedBadgeLabelBoundsSpec else BadgeLabelBoundsSpec
    val textSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedTextBoundsSpec else TextBoundsSpec
    val containerModifier = when (item.kind) {
        ScenarioKind.ContainerTransform -> Modifier.sharedBounds(
            key = SharedScenarioKey(item.id, "container"),
            containerColor = surfaceColor,
            shape = RoundedCornerShape(CardDefaults.CornerRadius),
            spec = SharedBoundsSpec.ContainerTransform,
        )

        ScenarioKind.LiveReflow -> Modifier.sharedBounds(
            key = SharedScenarioKey(item.id, "container"),
            containerColor = surfaceColor,
            shape = RoundedCornerShape(CardDefaults.CornerRadius),
            spec = LiveReflowBoundsSpec,
        )

        else -> Modifier
    }

    Card(
        modifier = modifier.then(containerModifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ScenarioBadge(
                item = item,
                mediaSpec = mediaSpec,
                labelSpec = labelSpec,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MiuixTheme.textStyles.headline1,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (item.kind != ScenarioKind.LiveReflow) {
                        Modifier.sharedBounds(
                            key = SharedScenarioKey(item.id, "title"),
                            spec = textSpec,
                        )
                    } else {
                        Modifier
                    },
                )
                if (item.kind == ScenarioKind.LiveReflow) {
                    Text(
                        text = item.description,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = item.subtitle,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.sharedBounds(
                            key = SharedScenarioKey(item.id, "subtitle"),
                            spec = textSpec,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScenarioBadge(
    item: SharedScenarioItem,
    mediaSpec: SharedElementSpec,
    labelSpec: SharedBoundsSpec,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .sharedElement(
                key = SharedScenarioKey(item.id, "media"),
                shape = CircleShape,
                spec = mediaSpec,
            )
            .background(item.accent),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "#${item.id}",
            color = Color.White,
            style = MiuixTheme.textStyles.title4,
            modifier = Modifier.sharedBounds(
                key = SharedScenarioKey(item.id, "badge-label"),
                spec = labelSpec,
            ),
        )
    }
}

@Composable
private fun SharedScenarioDetailPage(
    scenarioId: Int,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val navigator = LocalNavigator.current
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val lazyListState = rememberLazyListState()
    val contentUnderTopBar by remember(lazyListState, topAppBarScrollBehavior) {
        derivedStateOf {
            lazyListState.canScrollBackward || topAppBarScrollBehavior.state.overscrollOffset < -1f
        }
    }
    val item = SharedScenarioItems.firstOrNull { it.id == scenarioId } ?: SharedScenarioItems.first()
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val bannerCorner = 20.dp
    val bannerShape = RoundedCornerShape(bannerCorner)
    val mediaSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedMediaSpec else DefaultMediaSpec
    val labelSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedBadgeLabelBoundsSpec else BadgeLabelBoundsSpec
    val textSpec = if (item.kind == ScenarioKind.CurvedArc) CurvedTextBoundsSpec else TextBoundsSpec

    val occlusionMode = sharedTopBarOcclusionMode
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = item.title,
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(
                        onClick = { navigator.pop() },
                    )
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp)
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    )
                    .pageScrollModifiers(
                        appState.enableScrollEndHaptic,
                        appState.showTopAppBar,
                        topAppBarScrollBehavior,
                    ),
                overscrollEffect = null,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "detail_hero") {
                    val containerModifier = when (item.kind) {
                        ScenarioKind.ContainerTransform -> Modifier.sharedBounds(
                            key = SharedScenarioKey(item.id, "container"),
                            containerColor = surfaceColor,
                            shape = RoundedCornerShape(CardDefaults.CornerRadius),
                            spec = SharedBoundsSpec.ContainerTransform,
                        )

                        ScenarioKind.LiveReflow -> Modifier.sharedBounds(
                            key = SharedScenarioKey(item.id, "container"),
                            containerColor = surfaceColor,
                            shape = RoundedCornerShape(CardDefaults.CornerRadius),
                            spec = LiveReflowBoundsSpec,
                        )

                        else -> Modifier
                    }

                    Card(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth()
                            .then(containerModifier),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(bannerShape)
                                    .sharedElement(
                                        key = SharedScenarioKey(item.id, "media"),
                                        shape = bannerShape,
                                        spec = mediaSpec,
                                    )
                                    .background(item.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#${item.id}",
                                    color = Color.White,
                                    style = MiuixTheme.textStyles.title1,
                                    modifier = Modifier.sharedBounds(
                                        key = SharedScenarioKey(item.id, "badge-label"),
                                        spec = labelSpec,
                                    ),
                                )
                            }
                            Text(
                                text = item.title,
                                style = MiuixTheme.textStyles.title2,
                                color = MiuixTheme.colorScheme.onSurface,
                                modifier = if (item.kind != ScenarioKind.LiveReflow) {
                                    Modifier.sharedBounds(
                                        key = SharedScenarioKey(item.id, "title"),
                                        spec = textSpec,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            Text(
                                text = item.subtitle,
                                style = MiuixTheme.textStyles.body1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = if (item.kind != ScenarioKind.LiveReflow) {
                                    Modifier.sharedBounds(
                                        key = SharedScenarioKey(item.id, "subtitle"),
                                        spec = textSpec,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            Text(
                                text = item.description,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
                item(key = "detail_notes") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        BasicComponent(
                            title = "Predictive back & swipe back",
                            summary = "Swipe back or trigger system predictive back to scrub the shared " +
                                "elements 1:1 with the finger and release with spring velocity continuity.",
                        )
                    }
                }
                item(key = "detail_scroll_title") {
                    SmallTitle(text = "Scrollable detail content")
                }
                item(key = "detail_scroll_card") {
                    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                        repeat(8) { index ->
                            BasicComponent(
                                title = "Detail section ${index + 1}",
                                summary = "Scroll the hero partially or completely behind the top bar, " +
                                    "then swipe back to verify viewport clipping and off-screen fallback.",
                            )
                        }
                    }
                }
            }
            VerticalScrollBar(
                adapter = rememberScrollBarAdapter(lazyListState),
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

/**
 * Detail entry point dispatching either a base shared-bounds scenario card or the pager-backed
 * content-handoff gallery detail view.
 */
@Composable
fun SharedElementDetailPage(
    initialIndex: Int,
    padding: PaddingValues,
) {
    val transitionArgs = contentTransitionArgsOrNull(initialIndex)
    if (transitionArgs != null) {
        SharedContentTransitionDetailPage(
            demoId = transitionArgs.id,
            combineWithBlur = transitionArgs.combineWithBlur,
            combineWithRotate = transitionArgs.combineWithRotate,
            useSharedBounds = transitionArgs.useSharedBounds,
            useSharedElement = transitionArgs.useSharedElement,
            combineWithExpansion = transitionArgs.combineWithExpansion,
            expansionUsesContentTransition = transitionArgs.expansionUsesContentTransition,
            clipToParentBounds = transitionArgs.clipToParentBounds,
            padding = padding,
        )
        return
    }
    val scenarioId = scenarioIdOrNull(initialIndex)
    if (scenarioId != null) {
        SharedScenarioDetailPage(scenarioId = scenarioId, padding = padding)
        return
    }
    SharedContentTransitionDetailPage(
        demoId = (initialIndex + 1).coerceIn(1, ContentTransitionDemoItems.size),
        combineWithBlur = false,
        combineWithRotate = false,
        useSharedBounds = false,
        useSharedElement = true,
        combineWithExpansion = false,
        expansionUsesContentTransition = false,
        clipToParentBounds = false,
        padding = padding,
    )
}

@Composable
private fun ContentTransitionDemoCard(
    item: ContentTransitionDemoItem,
    innerItem: ContentTransitionDemoItem,
    outerItem: ContentTransitionDemoItem,
    combineWithBlur: Boolean,
    combineWithRotate: Boolean,
    useSharedBounds: Boolean,
    useSharedElement: Boolean,
    combineWithExpansion: Boolean,
    expansionUsesContentTransition: Boolean,
    clipToParentBounds: Boolean,
    hideInnerForDeal: Boolean,
    onInnerPositioned: (Rect) -> Unit,
    destination: Route,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val coverKey = contentTransitionKey(item.id)
    val outerInfo = resolveOuterDisplayInfo(
        outerItem = outerItem,
        useSharedBounds = useSharedBounds,
        combineWithExpansion = combineWithExpansion,
        expansionUsesContentTransition = expansionUsesContentTransition,
    )
    val outerUsesCustomTransition = useSharedBounds || (combineWithExpansion && expansionUsesContentTransition)
    val effectiveInnerTransition = remember(innerItem, combineWithBlur, combineWithRotate) {
        resolveDemoTransition(innerItem, combineWithBlur, combineWithRotate)
    }
    val effectiveOuterTransition = remember(outerItem, combineWithBlur, combineWithRotate) {
        resolveDemoTransition(outerItem, combineWithBlur, combineWithRotate)
    }
    val elementSpec = remember(effectiveInnerTransition) {
        SharedElementSpec(
            scaleMode = SharedElementScaleMode.Crop,
            contentTransition = effectiveInnerTransition,
        )
    }
    val boundsSpec = remember(effectiveOuterTransition) {
        SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.scaleToBounds(
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
            ),
            contentTransition = effectiveOuterTransition,
        )
    }
    val cardOuterTitle = outerInfo.title
    val subtitle = buildString {
        append(outerInfo.subtitle)
        if (combineWithRotate && outerUsesCustomTransition) {
            append(" + Rotate")
        }
        if (combineWithBlur && outerUsesCustomTransition) {
            append(" + Blur")
        }
        if (useSharedBounds) append(" · Bounds")
        if (combineWithExpansion && expansionUsesContentTransition) append(" · Expand")
        if (!useSharedElement) append(" · No Elem")
    }
    val cardModifier = when {
        combineWithExpansion -> modifier.navTransitionSource(
            route = destination,
            containerColor = surfaceColor,
            shape = RoundedCornerShape(CardDefaults.CornerRadius),
            sourceKey = contentTransitionCardSourceKey(item.id),
            contentTransition = if (expansionUsesContentTransition) effectiveOuterTransition else null,
        )

        useSharedBounds -> modifier.sharedBounds(
            key = contentTransitionContainerKey(item.id),
            containerColor = surfaceColor,
            shape = RoundedCornerShape(CardDefaults.CornerRadius),
            spec = boundsSpec,
        )

        else -> modifier
    }
    Card(
        modifier = cardModifier,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached && coords.size.width > 0 && coords.size.height > 0) {
                            // Use unclipped positionInRoot + layout size so partially scrolled cards
                            // keep their full aspect ratio instead of collapsing to a thin strip.
                            val origin = coords.positionInRoot()
                            onInnerPositioned(
                                Rect(
                                    left = origin.x,
                                    top = origin.y,
                                    right = origin.x + coords.size.width,
                                    bottom = origin.y + coords.size.height,
                                ),
                            )
                        }
                    },
            ) {
                if (hideInnerForDeal) {
                    // Empty recessed card slot while inner covers lift into the deal overlay.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.25f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MiuixTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .border(
                                width = 1.dp,
                                color = MiuixTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp),
                            ),
                    )
                }
                ContentTransitionFaceSurface(
                    badge = "A",
                    label = if (useSharedElement) innerItem.title else "",
                    startColor = innerItem.sourceStart,
                    endColor = innerItem.sourceEnd,
                    cornerRadius = 14.dp,
                    sharedKey = coverKey,
                    enabled = useSharedElement,
                    clipToParentBounds = clipToParentBounds,
                    spec = elementSpec,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f)
                        .graphicsLayer { alpha = if (hideInnerForDeal) 0f else 1f },
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .then(if (useSharedElement) Modifier.hideDuringSharedFlight(coverKey) else Modifier)
                        .graphicsLayer { alpha = if (hideInnerForDeal) 0f else 1f }
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = item.id.toString().padStart(2, '0'),
                        style = MiuixTheme.textStyles.footnote1,
                        color = Color.White,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = cardOuterTitle,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SharedContentTransitionDetailPage(
    demoId: Int,
    combineWithBlur: Boolean,
    combineWithRotate: Boolean,
    useSharedBounds: Boolean,
    useSharedElement: Boolean,
    combineWithExpansion: Boolean,
    expansionUsesContentTransition: Boolean,
    clipToParentBounds: Boolean,
    padding: PaddingValues,
) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val backdrop = rememberBlurBackdrop()
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surface
    val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
    val navigator = LocalNavigator.current
    val coroutineScope = rememberCoroutineScope()
    val topAppBarScrollBehavior = MiuixScrollBehavior()
    val initialPage = (demoId - 1).coerceIn(0, ContentTransitionDemoItems.lastIndex)
    val pagerState = rememberPagerState(initialPage = initialPage) { ContentTransitionDemoItems.size }
    val currentSlot = pagerState.currentPage
    val currentOuter = ContentTransitionDemoItems[currentSlot]
    val currentInner = ContentTransitionDemoItems[galleryInnerStrategyOrder[currentSlot]]
    // Keep Expansion's return container aligned with the active pager page and shared cover.
    NavExpansionReturnSource(sourceKey = contentTransitionCardSourceKey(currentOuter.id))

    val currentOuterInfo = resolveOuterDisplayInfo(
        outerItem = currentOuter,
        useSharedBounds = useSharedBounds,
        combineWithExpansion = combineWithExpansion,
        expansionUsesContentTransition = expansionUsesContentTransition,
    )
    val hasOuterContainer = useSharedBounds || combineWithExpansion
    val barBaseTitle = if (hasOuterContainer) currentOuterInfo.title else currentInner.title
    val titleSuffix = buildString {
        if (combineWithRotate && (!combineWithExpansion || expansionUsesContentTransition || useSharedElement)) {
            append(" + Rotate")
        }
        if (combineWithBlur && (!combineWithExpansion || expansionUsesContentTransition || useSharedElement)) {
            append(" + Blur")
        }
        if (useSharedBounds) append(" (Bounds)")
    }
    val barTitle = "$barBaseTitle$titleSuffix (${currentSlot + 1}/${ContentTransitionDemoItems.size})"

    val occlusionMode = sharedTopBarOcclusionMode
    val useNativeBackdropBar = isNativeBackdropBlurSupported() && appState.enableBlur
    val contentUnderTopBar by remember(topAppBarScrollBehavior) {
        derivedStateOf {
            topAppBarScrollBehavior.state.heightOffset < -1f ||
                topAppBarScrollBehavior.state.overscrollOffset < -1f
        }
    }

    Scaffold(
        topBar = {
            SharedDemoTopBar(
                title = barTitle,
                showTopAppBar = appState.showTopAppBar,
                isWideScreen = isWideScreen,
                scrollBehavior = topAppBarScrollBehavior,
                backdrop = backdrop,
                blurActive = blurActive,
                barColor = barColor,
                useNativeBackdropBlur = useNativeBackdropBar,
                occlusionMode = occlusionMode,
                isContentScrolled = contentUnderTopBar,
                navigationIcon = {
                    BackNavigationIcon(
                        onClick = { navigator.pop() },
                    )
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 16.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .sharedClipBounds(
                        clipPadding = innerPadding,
                        enabled = occlusionMode == TopBarOcclusionMode.Clip,
                    ),
                beyondViewportPageCount = 1,
            ) { page ->
                val outerItem = ContentTransitionDemoItems[page]
                val innerItem = ContentTransitionDemoItems[galleryInnerStrategyOrder[page]]
                val isCurrentPage = pagerState.currentPage == page
                val pageListState = rememberLazyListState()
                val outerInfo = resolveOuterDisplayInfo(
                    outerItem = outerItem,
                    useSharedBounds = useSharedBounds,
                    combineWithExpansion = combineWithExpansion,
                    expansionUsesContentTransition = expansionUsesContentTransition,
                )
                val effectiveInnerTransition = remember(innerItem, combineWithBlur, combineWithRotate) {
                    resolveDemoTransition(innerItem, combineWithBlur, combineWithRotate)
                }
                val effectiveOuterTransition = remember(outerItem, combineWithBlur, combineWithRotate) {
                    resolveDemoTransition(outerItem, combineWithBlur, combineWithRotate)
                }
                val elementSpec = remember(effectiveInnerTransition) {
                    SharedElementSpec(
                        scaleMode = SharedElementScaleMode.Crop,
                        contentTransition = effectiveInnerTransition,
                    )
                }
                val boundsSpec = remember(effectiveOuterTransition) {
                    SharedBoundsSpec(
                        resizeMode = SharedBoundsResizeMode.scaleToBounds(
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                        ),
                        contentTransition = effectiveOuterTransition,
                    )
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = pageListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pageScrollModifiers(
                                appState.enableScrollEndHaptic,
                                appState.showTopAppBar,
                                topAppBarScrollBehavior,
                            ),
                        overscrollEffect = null,
                        contentPadding = contentPadding,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item(key = "hero_section_$page") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                if (useSharedBounds) {
                                    Card(
                                        modifier = Modifier
                                            .widthIn(max = 460.dp)
                                            .fillMaxWidth()
                                            .sharedBounds(
                                                key = contentTransitionContainerKey(outerItem.id),
                                                containerColor = surfaceColor,
                                                shape = RoundedCornerShape(CardDefaults.CornerRadius),
                                                enabled = isCurrentPage,
                                                spec = boundsSpec,
                                            ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(14.dp),
                                        ) {
                                            ContentTransitionFaceSurface(
                                                badge = "B",
                                                label = if (useSharedElement) innerItem.title else "",
                                                startColor = innerItem.targetStart,
                                                endColor = innerItem.targetEnd,
                                                cornerRadius = 18.dp,
                                                sharedKey = contentTransitionKey(outerItem.id),
                                                enabled = useSharedElement && isCurrentPage,
                                                clipToParentBounds = clipToParentBounds,
                                                spec = elementSpec,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1.45f),
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = if (useSharedElement) {
                                                        "Inner · ${innerItem.title}"
                                                    } else {
                                                        "Inner · Disabled"
                                                    },
                                                    style = MiuixTheme.textStyles.headline1,
                                                    color = MiuixTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = if (useSharedElement) {
                                                        innerItem.subtitle
                                                    } else {
                                                        "SharedElement off"
                                                    },
                                                    style = MiuixTheme.textStyles.body2,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "Outer · ${outerInfo.title}",
                                                    style = MiuixTheme.textStyles.headline1,
                                                    color = MiuixTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = outerInfo.subtitle,
                                                    style = MiuixTheme.textStyles.body2,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    ContentTransitionFaceSurface(
                                        badge = "B",
                                        label = if (useSharedElement) innerItem.title else "",
                                        startColor = innerItem.targetStart,
                                        endColor = innerItem.targetEnd,
                                        cornerRadius = 24.dp,
                                        sharedKey = contentTransitionKey(outerItem.id),
                                        enabled = useSharedElement && isCurrentPage,
                                        spec = elementSpec,
                                        modifier = Modifier
                                            .widthIn(max = 460.dp)
                                            .fillMaxWidth()
                                            .aspectRatio(1.35f),
                                    )
                                    Card(
                                        modifier = Modifier
                                            .widthIn(max = 460.dp)
                                            .fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = if (useSharedElement) {
                                                        "Inner · ${innerItem.title}"
                                                    } else {
                                                        "Inner · Disabled"
                                                    },
                                                    style = MiuixTheme.textStyles.headline1,
                                                    color = MiuixTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = if (useSharedElement) {
                                                        innerItem.subtitle
                                                    } else {
                                                        "SharedElement off"
                                                    },
                                                    style = MiuixTheme.textStyles.body2,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "Outer · ${outerInfo.title}",
                                                    style = MiuixTheme.textStyles.headline1,
                                                    color = MiuixTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = outerInfo.subtitle,
                                                    style = MiuixTheme.textStyles.body2,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "pager_controls_$page") {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .widthIn(max = 460.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Button(
                                    onClick = {
                                        if (page > 0) {
                                            coroutineScope.launch { pagerState.animateScrollToPage(page - 1) }
                                        }
                                    },
                                    enabled = page > 0,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Previous")
                                }
                                Button(
                                    onClick = {
                                        if (page < ContentTransitionDemoItems.lastIndex) {
                                            coroutineScope.launch { pagerState.animateScrollToPage(page + 1) }
                                        }
                                    },
                                    enabled = page < ContentTransitionDemoItems.lastIndex,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Next")
                                }
                            }
                        }
                        item(key = "pager_notes_$page") {
                            Card(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .widthIn(max = 460.dp)
                                    .fillMaxWidth(),
                            ) {
                                BasicComponent(
                                    title = "Pager redirect & 1:1 scrub",
                                    summary = "Switch strategies with Previous/Next or horizontal swipe, then " +
                                        "swipe back slowly to redirect the return flight to the active card.",
                                )
                            }
                        }
                        item(key = "pager_scroll_items_$page") {
                            Card(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp)
                                    .widthIn(max = 460.dp)
                                    .fillMaxWidth(),
                            ) {
                                repeat(6) { index ->
                                    BasicComponent(
                                        title = "Handoff note ${index + 1}",
                                        summary = if (index == 0) {
                                            innerItem.description
                                        } else {
                                            "Scroll vertically before swiping back to verify top-bar occlusion " +
                                                "and off-screen return fallback."
                                        },
                                    )
                                }
                            }
                        }
                    }
                    VerticalScrollBar(
                        adapter = rememberScrollBarAdapter(pageListState),
                        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                        trackPadding = contentPadding,
                        topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
                    )
                }
            }
        }
    }
}

/**
 * Top bar used across the shared-element showcase pages:
 * - Elevates into the shared-element overlay when [occlusionMode] is [TopBarOcclusionMode.Overlay].
 * - On Android SDK >= 37.2 with blur enabled, renders a custom frosted top bar powered by
 *   `RenderNode.setBackdropRenderEffect` so flying shared elements passing underneath are blurred
 *   live by hardware rendering.
 */
@Composable
private fun SharedDemoTopBar(
    title: String,
    showTopAppBar: Boolean,
    isWideScreen: Boolean,
    scrollBehavior: ScrollBehavior,
    backdrop: LayerBackdrop?,
    blurActive: Boolean,
    barColor: Color,
    useNativeBackdropBlur: Boolean,
    occlusionMode: TopBarOcclusionMode,
    isContentScrolled: Boolean? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (!showTopAppBar) return
    val overlayModifier = if (occlusionMode == TopBarOcclusionMode.Overlay) {
        Modifier.renderInSharedOverlay(
            zIndex = 2f,
            transition = if (sharedTopBarOverlayTransitionEnabled) {
                SharedDemoTopBarOverlayTransition
            } else {
                SharedOverlayPinTransition.None
            },
        )
    } else {
        Modifier
    }
    if (useNativeBackdropBlur) {
        Box(
            modifier = overlayModifier.nativeBackdropBlur(
                blurRadius = 25.dp,
                tintColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.72f),
            ),
        ) {
            TopAppBar(
                title = title,
                modifier = Modifier.appPageTopBarInsets(),
                expandable = !isWideScreen,
                color = Color.Transparent,
                scrollBehavior = scrollBehavior,
                defaultWindowInsetsPadding = false,
                navigationIcon = navigationIcon,
                actions = actions,
            )
        }
    } else {
        Box(modifier = overlayModifier) {
            BlurredBar(backdrop, blurActive) {
                AdaptiveTopAppBar(
                    title = title,
                    showTopAppBar = true,
                    isWideScreen = isWideScreen,
                    scrollBehavior = scrollBehavior,
                    color = barColor,
                    isContentScrolled = isContentScrolled,
                    navigationIcon = navigationIcon,
                    actions = actions,
                )
            }
        }
    }
}

@Composable
private fun ContentTransitionFaceSurface(
    badge: String,
    label: String,
    startColor: Color,
    endColor: Color,
    cornerRadius: Dp,
    sharedKey: Any,
    spec: SharedElementSpec,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    clipToParentBounds: Boolean = false,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .sharedElement(
                key = sharedKey,
                shape = RoundedCornerShape(cornerRadius),
                enabled = enabled,
                clipToParentBounds = clipToParentBounds,
                spec = spec,
            )
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f))
                .size(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = badge,
                style = MiuixTheme.textStyles.title4,
                color = Color.White,
            )
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MiuixTheme.textStyles.title3,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

/**
 * Direct slot-to-slot cover swap overlay: translates each inner card straight from its previous
 * slot to its newly assigned slot with subtle lift and staggered timing.
 */
@Composable
private fun GalleryCardDealOverlay(
    dealState: GalleryDealAnimationState,
    showInnerLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val hostOrigin = dealState.hostOriginInRoot
    val localSlots = Array(ContentTransitionDemoItems.size) { index ->
        dealState.slotBoundsInRoot[index]
            ?.takeIf { it.isFinite && !it.isEmpty }
            ?.translate(-hostOrigin.x, -hostOrigin.y)
    }
    val t = dealState.progress.value
    val shadowMaxPx = with(density) { 12.dp.toPx() }
    val cardShape = RoundedCornerShape(14.dp)

    Box(modifier = modifier) {
        for (strategyIdx in ContentTransitionDemoItems.indices) {
            val fromSlot = dealState.fromOrder.indexOf(strategyIdx)
            val toSlot = dealState.toOrder.indexOf(strategyIdx)
            if (fromSlot < 0 || toSlot < 0) continue
            val startRect = localSlots[fromSlot]
            val endRect = localSlots[toSlot]
            if (startRect == null && endRect == null) continue

            val stagger = strategyIdx * 0.024f
            val localT = ((t - stagger) / (1f - 7f * 0.024f)).coerceIn(0f, 1f)
            val eased = easeInOutCubic(localT)
            val lift = sin(localT * PI.toFloat())

            val baseRect = startRect ?: endRect!!
            val widthDp = with(density) { baseRect.width.toDp() }
            val heightDp = with(density) { baseRect.height.toDp() }

            val currentX: Float
            val currentY: Float
            val alpha: Float
            if (startRect != null && endRect != null) {
                currentX = lerp(startRect.left, endRect.left, eased)
                currentY = lerp(startRect.top, endRect.top, eased)
                alpha = 1f
            } else if (startRect != null) {
                currentX = startRect.left
                currentY = startRect.top
                alpha = 1f - eased
            } else {
                currentX = endRect!!.left
                currentY = endRect.top
                alpha = eased
            }
            val scale = 1f + 0.04f * lift

            GalleryDealCardFront(
                item = ContentTransitionDemoItems[strategyIdx],
                showLabel = showInnerLabel,
                modifier = Modifier
                    .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
                    .size(widthDp, heightDp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        shadowElevation = shadowMaxPx * lift
                        shape = cardShape
                        clip = true
                    },
            )
        }
    }
}

@Composable
private fun GalleryDealCardFront(
    item: ContentTransitionDemoItem,
    showLabel: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(Brush.linearGradient(listOf(item.sourceStart, item.sourceEnd)))
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f))
                .size(34.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "A",
                style = MiuixTheme.textStyles.title4,
                color = Color.White,
            )
        }
        if (showLabel) {
            Text(
                text = item.title,
                style = MiuixTheme.textStyles.title3,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart),
            )
        }
    }
}

private fun easeInOutCubic(t: Float): Float = if (t < 0.5f) {
    4f * t * t * t
} else {
    val inv = -2f * t + 2f
    1f - inv * inv * inv / 2f
}
