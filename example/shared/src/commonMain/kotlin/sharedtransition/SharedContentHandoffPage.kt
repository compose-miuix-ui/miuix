// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalScrollBarApi::class)

package sharedtransition

import LocalAppState
import LocalIsWideScreen
import LocalNavigator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalScrollBar
import top.yukonga.miuix.kmp.basic.rememberScrollBarAdapter
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.nav.transition.NavExpansionReturnSource
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.sharedtransition.SharedAnimatedContent
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedContentScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedAnimatedContentState
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.sharedtransition.withEasing
import top.yukonga.miuix.kmp.sharedtransition.withRenderEffect
import top.yukonga.miuix.kmp.sharedtransition.withRotate
import top.yukonga.miuix.kmp.theme.MiuixTheme
import utils.isNativeBackdropBlurSupported
import utils.pageContentPadding
import utils.pageScrollModifiers
import utils.rememberBlurBackdrop
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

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
            "upper capture on sharedElement. Falls back to Fade on SharedBoundsSpec, and " +
            "falls back to the default veil reveal (null) on NavTransitions.Expansion " +
            "(including decorated Skip chains).",
        sourceStart = Color(0xFF4338CA),
        sourceEnd = Color(0xFFA855F7),
        targetStart = Color(0xFFD97706),
        targetEnd = Color(0xFFEF4444),
        transition = SharedContentTransition.Skip,
    ),
)

/**
 * Custom transition demonstrating `compositesAllContent = true` + `withCompositeLayer(outsetPx)`
 * so an overflowing mid-flight glow halo renders unclipped and shares a single offscreen pass with
 * chained decorators like `.withBlur(...)`.
 */
private val OutsetGlowCustomTransition: SharedContentTransition = object : SharedContentTransition {
    override val clipExternally: Boolean
        get() = false

    override val compositesAllContent: Boolean
        get() = true

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        val t = scope.progress.coerceIn(0f, 1f)
        val pulse = sin(t * PI.toFloat()).coerceAtLeast(0f)
        val glowOutsetPx = 14.dp.toPx()
        val haloInflate = 5.dp.toPx() * pulse
        val localRect = Rect(0f, 0f, scope.destRect.width, scope.destRect.height)
        val localSilhouette = androidx.compose.ui.graphics.Path().apply {
            addPath(scope.silhouettePath, Offset(-scope.destRect.left, -scope.destRect.top))
        }
        scope.withCompositeLayer(
            clipToSilhouette = false,
            outsetPx = glowOutsetPx,
            configure = {
                val boost = 1f + 0.03f * pulse
                scaleX = boost
                scaleY = boost
            },
        ) { layer ->
            if (pulse > 0.02f) {
                drawRoundRect(
                    color = Color(0xFF38BDF8).copy(alpha = 0.55f * pulse),
                    topLeft = Offset(-haloInflate, -haloInflate),
                    size = Size(localRect.width + haloInflate * 2f, localRect.height + haloInflate * 2f),
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    style = Stroke(width = 4.dp.toPx()),
                )
            }
            clipPath(localSilhouette) {
                if (scope.hasSource && t < 0.999f) {
                    layer.drawSource(alpha = 1f)
                }
                if (scope.hasTarget && t > 0.001f) {
                    layer.drawTarget(alpha = t)
                }
            }
        }
    }
}

private val DecoratorLabLabels = listOf(
    "Flip 45° (Oblique Axis)",
    "Flip Book Page (Left Pivot)",
    "Flip 360° (2 Half-Turns)",
    "Rotate +90° + Crossfade",
    "Flip + Rotate -90°",
    "Rotate 180° + Easing",
    "withRenderEffect (Streak Blur)",
    "Custom outsetPx Glow + Blur",
)

private fun decoratorLabTransitionAt(index: Int): SharedContentTransition = when (index) {
    0 -> SharedContentTransition.flip(axisAngleDegrees = 45f)

    1 -> SharedContentTransition.flip(
        axis = SharedContentTransition.FlipAxis.Horizontal,
        pivot = TransformOrigin(0f, 0.5f),
    )

    2 -> SharedContentTransition.flip(
        axis = SharedContentTransition.FlipAxis.Horizontal,
        halfTurns = 2,
    )

    3 -> SharedContentTransition.Crossfade.withRotate(
        direction = SharedContentTransition.RotateDirection.Clockwise,
    )

    4 -> SharedContentTransition.flip().withRotate(
        direction = SharedContentTransition.RotateDirection.CounterClockwise,
    )

    5 -> SharedContentTransition.Crossfade.withRotate(
        direction = SharedContentTransition.RotateDirection.Clockwise,
        quarterTurns = 2,
    ).withEasing(FastOutSlowInEasing)

    6 -> SharedContentTransition.scaleDissolve().withRenderEffect { scope ->
        val bell = sin(PI * scope.progress.coerceIn(0f, 1f)).toFloat().coerceAtLeast(0f).pow(1.3f)
        val rx = 24.dp.toPx() * bell
        val ry = 3.dp.toPx() * bell
        if (rx > 0.5f) BlurEffect(radiusX = rx, radiusY = ry, edgeTreatment = TileMode.Decal) else null
    }

    else -> OutsetGlowCustomTransition.withBlur(maxRadius = 10.dp, directional = false)
}

private fun contentTransitionKey(id: Int): String = "shared-content-transition-$id"

private fun contentTransitionContainerKey(id: Int): String = "shared-content-transition-container-$id"

private fun contentTransitionCardSourceKey(id: Int): String = "shared-content-transition-card-$id"

private val DefaultGalleryStrategyOrder = List(ContentTransitionDemoItems.size) { it }

/**
 * Shared inner-card strategy permutation so list cards and the detail pager stay synchronized
 * when shuffling inner covers independently of outer slots.
 */
private var galleryInnerStrategyOrder by mutableStateOf(DefaultGalleryStrategyOrder)

private fun computeShuffledInnerOrder(current: List<Int>): List<Int> {
    repeat(12) {
        val candidate = DefaultGalleryStrategyOrder.shuffled()
        val isDerangement = candidate.indices.none { candidate[it] == it }
        if (isDerangement && candidate != current) return candidate
    }
    val shift = if (current[0] == 1) 2 else 1
    return List(DefaultGalleryStrategyOrder.size) { idx -> (idx + shift) % DefaultGalleryStrategyOrder.size }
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
    val keepsOuterDecorators: Boolean = false,
)

/** Resolves outer container display metadata, surfacing concrete fallback targets when Skip is used on containers. */
private fun resolveOuterDisplayInfo(
    outerItem: ContentTransitionDemoItem,
    useSharedBounds: Boolean,
    combineWithExpansion: Boolean,
    expansionUsesContentTransition: Boolean,
): OuterDisplayInfo {
    val isSkip = outerItem.transition === SharedContentTransition.Skip
    return when {
        combineWithExpansion && !expansionUsesContentTransition -> OuterDisplayInfo(
            title = "Expansion Default",
            subtitle = "Built-in veil reveal",
            description = "Uses NavTransitions.Expansion's built-in container curve and veil reveal (contentTransition = null).",
            keepsOuterDecorators = false,
        )

        useSharedBounds && isSkip -> OuterDisplayInfo(
            title = "Skip -> Fade",
            subtitle = "SharedBounds fallback (Fade)",
            description = "SharedBoundsSpec replaces Skip (and decorated Skip chains) with Fade so the destination container blends in smoothly.",
            keepsOuterDecorators = true,
        )

        combineWithExpansion && expansionUsesContentTransition && isSkip -> OuterDisplayInfo(
            title = "Skip -> Default Veil",
            subtitle = "Expansion fallback (null veil)",
            description = "NavTransitions.Expansion falls back Skip (including decorated chains) to its built-in veil reveal (contentTransition = null) without recording a target layer.",
            keepsOuterDecorators = false,
        )

        useSharedBounds || combineWithExpansion -> OuterDisplayInfo(
            title = outerItem.title,
            subtitle = outerItem.subtitle,
            description = outerItem.description,
            keepsOuterDecorators = true,
        )

        else -> OuterDisplayInfo(
            title = "Page Default",
            subtitle = "Standard page transition",
            description = "No container handoff enabled; the outer page uses the host's default transition.",
            keepsOuterDecorators = false,
        )
    }
}

/**
 * Category 3: Content Handoff & Decorators — interactive decorator/custom lab (`Flip` oblique &
 * book pivot, `withRotate`, `withEasing`, `withRenderEffect`, `outsetPx`), plus the 8-strategy
 * gallery with Shuffle deal, combinatorial toggles, and `HorizontalPager` redirect return.
 */
@Composable
fun SharedContentHandoffPage(padding: PaddingValues) {
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val navigator = LocalNavigator.current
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
    var combineWithBlur by rememberSaveable { mutableStateOf(false) }
    var combineWithRotate by rememberSaveable { mutableStateOf(false) }
    var useBoundsForHandoff by rememberSaveable { mutableStateOf(false) }
    var useSharedElement by rememberSaveable { mutableStateOf(true) }
    var combineWithExpansion by rememberSaveable { mutableStateOf(false) }
    var expansionUsesContentTransition by rememberSaveable { mutableStateOf(false) }
    var clipToParentBounds by rememberSaveable { mutableStateOf(false) }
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
                title = "3. Content Handoff",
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
                    BackNavigationIcon(onClick = { navigator.pop() })
                },
            )
        },
    ) { innerPadding ->
        val contentPadding = pageContentPadding(innerPadding, padding, extraBottom = 24.dp)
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
                item(key = "handoff-decorator-lab") {
                    DecoratorAndCustomHandoffLab()
                }
                item(key = "handoff-gallery-controls") {
                    Column {
                        SmallTitle(text = "8-Strategy Gallery & Pager Redirect")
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
                                    dealState.start(targetOrder = DefaultGalleryStrategyOrder)
                                },
                                enabled = canShuffle && isShuffled,
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }
                items(transitionRows.size, key = { "handoff-row-$it" }) { rowIndex ->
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
                            val effectiveClip = clipToParentBounds && useBoundsForHandoff
                            val destination: Route = if (combineWithExpansion) {
                                Route.SharedContentHandoffExpansionDetail(
                                    demoId = demo.id,
                                    combineWithBlur = combineWithBlur,
                                    combineWithRotate = combineWithRotate,
                                    useSharedBounds = useBoundsForHandoff,
                                    useSharedElement = useSharedElement,
                                    expansionUsesContentTransition = expansionUsesContentTransition,
                                    clipToParentBounds = effectiveClip,
                                )
                            } else {
                                Route.SharedContentHandoffDetail(
                                    demoId = demo.id,
                                    combineWithBlur = combineWithBlur,
                                    combineWithRotate = combineWithRotate,
                                    useSharedBounds = useBoundsForHandoff,
                                    useSharedElement = useSharedElement,
                                    combineWithExpansion = false,
                                    expansionUsesContentTransition = expansionUsesContentTransition,
                                    clipToParentBounds = effectiveClip,
                                )
                            }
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
                                clipToParentBounds = effectiveClip,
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
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                trackPadding = contentPadding,
                topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
            )
        }
    }
}

/** Interactive in-page scrub lab for advanced `flip`, `.withRotate`, `.withEasing`, `.withRenderEffect`, and `outsetPx`. */
@Composable
private fun DecoratorAndCustomHandoffLab() {
    val contentState = rememberSharedAnimatedContentState(initialState = false)
    val scope = rememberCoroutineScope()
    val expandedProgress = contentState.progressFor(true)
    var selectedPreset by rememberSaveable { mutableIntStateOf(0) }
    val spec = remember(selectedPreset) {
        SharedElementSpec(
            scaleMode = SharedElementScaleMode.Crop,
            contentTransition = decoratorLabTransitionAt(selectedPreset),
        )
    }

    Column(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        SmallTitle(text = "Decorators & Custom Handoff Lab (1:1 Scrub)")
        Card(modifier = Modifier.fillMaxWidth()) {
            OverlayDropdownPreference(
                title = "Handoff preset",
                items = DecoratorLabLabels,
                selectedIndex = selectedPreset,
                onSelectedIndexChange = { selectedPreset = it },
            )
            Column(
                modifier = Modifier.padding(horizontal = 14.dp).padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SharedAnimatedContent(
                    state = contentState,
                    isolateHost = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MiuixTheme.colorScheme.surface)
                        .clickable {
                            scope.launch { contentState.animateTo(expandedProgress <= 0.5f) }
                        },
                ) { expanded ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        if (!expanded) {
                            ContentTransitionFaceSurface(
                                badge = "A",
                                label = "Source",
                                startColor = Color(0xFF0369A1),
                                endColor = Color(0xFF6366F1),
                                cornerRadius = 16.dp,
                                sharedKey = "st-decorator-lab-card",
                                spec = spec,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(width = 112.dp, height = 132.dp),
                            )
                        } else {
                            ContentTransitionFaceSurface(
                                badge = "B",
                                label = DecoratorLabLabels[selectedPreset],
                                startColor = Color(0xFFEA580C),
                                endColor = Color(0xFFFACC15),
                                cornerRadius = 22.dp,
                                sharedKey = "st-decorator-lab-card",
                                spec = spec,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxWidth(0.74f)
                                    .height(132.dp),
                            )
                        }
                    }
                }
                ScrubControlRow(
                    progress = expandedProgress,
                    toggleLabel = if (expandedProgress > 0.5f) "Side A" else "Side B",
                    onToggle = { scope.launch { contentState.animateTo(expandedProgress <= 0.5f) } },
                    onSeek = { value -> scope.launch { contentState.seekBetween(false, true, value) } },
                )
            }
        }
    }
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
    val outerUsesCustomTransition = outerInfo.keepsOuterDecorators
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
    val subtitle = buildString {
        append(outerInfo.subtitle)
        if (combineWithRotate && outerUsesCustomTransition) append(" + Rotate")
        if (combineWithBlur && outerUsesCustomTransition) append(" + Blur")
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
                text = outerInfo.title,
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

/** Detail pager page for the 8 content-handoff strategies with `NavExpansionReturnSource` redirect. */
@Composable
fun SharedContentHandoffDetailPage(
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
    NavExpansionReturnSource(sourceKey = contentTransitionCardSourceKey(currentOuter.id))

    val currentOuterInfo = resolveOuterDisplayInfo(
        outerItem = currentOuter,
        useSharedBounds = useSharedBounds,
        combineWithExpansion = combineWithExpansion,
        expansionUsesContentTransition = expansionUsesContentTransition,
    )
    val hasOuterContainer = useSharedBounds || combineWithExpansion
    val barBaseTitle = if (hasOuterContainer) currentOuterInfo.title else currentInner.title
    val showBarDecorators = currentOuterInfo.keepsOuterDecorators || useSharedElement
    val titleSuffix = buildString {
        if (combineWithRotate && showBarDecorators) {
            append(" + Rotate")
        }
        if (combineWithBlur && showBarDecorators) {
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
                    BackNavigationIcon(onClick = { navigator.pop() })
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
                                            HandoffDetailMetaBlock(
                                                innerItem = innerItem,
                                                outerInfo = outerInfo,
                                                useSharedElement = useSharedElement,
                                                combineWithBlur = combineWithBlur,
                                                combineWithRotate = combineWithRotate,
                                            )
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
                                            HandoffDetailMetaBlock(
                                                innerItem = innerItem,
                                                outerInfo = outerInfo,
                                                useSharedElement = useSharedElement,
                                                combineWithBlur = combineWithBlur,
                                                combineWithRotate = combineWithRotate,
                                            )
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
                                            "Scroll vertically before swiping back to verify top-bar occlusion and off-screen return fallback."
                                        },
                                    )
                                }
                            }
                        }
                    }
                    VerticalScrollBar(
                        adapter = rememberScrollBarAdapter(pageListState),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight(),
                        trackPadding = contentPadding,
                        topAppBarScrollBehavior = topAppBarScrollBehavior.takeIf { appState.showTopAppBar },
                    )
                }
            }
        }
    }
}

@Composable
private fun HandoffDetailMetaBlock(
    innerItem: ContentTransitionDemoItem,
    outerInfo: OuterDisplayInfo,
    useSharedElement: Boolean,
    combineWithBlur: Boolean,
    combineWithRotate: Boolean,
) {
    val decoratorSuffix = buildString {
        if (combineWithRotate) append(" + Rotate")
        if (combineWithBlur) append(" + Blur")
    }
    val innerTitle = if (useSharedElement) {
        "Inner · ${innerItem.title}$decoratorSuffix"
    } else {
        "Inner · Disabled"
    }
    val outerTitle = if (outerInfo.keepsOuterDecorators) {
        "Outer · ${outerInfo.title}$decoratorSuffix"
    } else {
        "Outer · ${outerInfo.title}"
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = innerTitle,
                style = MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (useSharedElement) innerItem.subtitle else "SharedElement off",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = outerTitle,
                style = MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 2,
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
