// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import navigation.GlassMorphAnchor
import navigation.GlassMorphDefaults
import navigation.GlassMorphOverlay
import navigation.GlassNavTransitionContainer
import navigation.GlassNavTransitionState
import navigation.GlassPageNavTransition
import navigation.LocalGlassNavTransitionState
import navigation.Route
import navigation.glassNavBackdropHost
import navigation.glassNavTransitionSource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.sharedtransition.BindSharedTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionHost
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionScopeBox
import top.yukonga.miuix.kmp.sharedtransition.rememberSharedTransitionHostState
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.isInDarkTheme
import utils.LocalTopAppBarCenterObstructionStart
import utils.appPageTopBarInsets
import utils.pageContentPadding
import utils.rememberBlurBackdrop
import kotlin.math.roundToInt

@Serializable
private sealed interface GlassInnerNavRoute : NavKey {
    @Serializable
    data class Level(val depth: Int) : GlassInnerNavRoute
}

private val GlassStagePalettes = listOf(
    Color(0xFF0EA5E9) to Color(0xFF14B8A6),
    Color(0xFFF97316) to Color(0xFFEC4899),
    Color(0xFF6366F1) to Color(0xFF3B82F6),
    Color(0xFF10B981) to Color(0xFF84CC16),
)

/**
 * Branch 6: Liquid glass morph transitions (in-page SharedTransitionHost and NavDisplay variants).
 */
@Composable
fun GlassSharedTransitionBranch() {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        SmallTitle(text = "6. Glass Morph (SharedTransitionHost & NavDisplay)")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                InPageSharedGlassSection()
                NavDisplayGlassSection()
            }
        }
    }
}

/** Branch 6A: In-page glass morph expansion over SharedTransitionHost. */
@Composable
private fun InPageSharedGlassSection() {
    val hostState = rememberSharedTransitionHostState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val isDark = isInDarkTheme()
    val glassStyle = remember(isDark) { GlassDefaults.style(isDark) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val wallpaperBackdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)
    val stageBackdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)

    val progress = remember { Animatable(0f) }
    var overlayMounted by remember { mutableStateOf(false) }
    var isAnimating by remember { mutableStateOf(false) }
    var useGlass by rememberSaveable { mutableStateOf(true) }
    var anchorFloating by rememberSaveable { mutableStateOf(true) }
    val anchorCoords = remember { InPageAnchorCoords() }
    var anchorRect by remember { mutableStateOf<Rect?>(null) }

    fun refreshAnchorRect() {
        val host = anchorCoords.host?.takeIf { it.isAttached } ?: return
        val button = anchorCoords.button?.takeIf { it.isAttached } ?: return
        val local = host.localBoundingBoxOf(button, clipBounds = false)
        if (local.isFinite && !local.isEmpty) {
            anchorRect = local
        }
    }

    val progressProvider = remember(progress) { { progress.value } }
    val isTransitioning by remember(progress) {
        derivedStateOf {
            overlayMounted && (isAnimating || progress.value in 0.001f..0.999f)
        }
    }
    val anchorCornerRadiusPx = with(density) { (40.dp / 2).toPx() }
    val companionAccent = GlassStagePalettes[1]

    fun animateTo(target: Float) {
        scope.launch {
            if (target > 0f && !overlayMounted) {
                hostState.prepareTransition(GLASS_HOST_BASE_SCOPE, GLASS_HOST_OVERLAY_SCOPE)
                overlayMounted = true
            }
            isAnimating = true
            try {
                progress.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
                )
            } finally {
                isAnimating = false
            }
            if (target <= 0f && progress.value <= 0.001f) {
                overlayMounted = false
                hostState.onScopeRemoved(GLASS_HOST_OVERLAY_SCOPE)
            }
        }
    }

    fun seekTo(value: Float) {
        scope.launch {
            val clamped = value.coerceIn(0f, 1f)
            isAnimating = false
            if (clamped > 0f && !overlayMounted) {
                hostState.prepareTransition(GLASS_HOST_BASE_SCOPE, GLASS_HOST_OVERLAY_SCOPE)
                overlayMounted = true
            }
            progress.snapTo(clamped)
            if (clamped <= 0f && overlayMounted) {
                overlayMounted = false
                hostState.onScopeRemoved(GLASS_HOST_OVERLAY_SCOPE)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "A. In-Page SharedTransitionHost (Live Glass Shell + SharedElement)",
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "Tap + or drag the slider: real-time refracting glassPanel morphs from the button while the artwork flies 1:1 via SharedTransitionHost.",
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )

        SharedTransitionHost(
            state = hostState,
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MiuixTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .onGloballyPositioned {
                    anchorCoords.host = it
                    refreshAnchorRect()
                },
        ) {
            // Attach stageBackdrop only while transitioning for zero idle recording; keep wallpaper separate to prevent self-sampling.
            SharedTransitionScopeBox(
                scopeKey = GLASS_HOST_BASE_SCOPE,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isTransitioning) Modifier.layerBackdrop(stageBackdrop) else Modifier),
            ) {
                GlassRefractionStageWallpaper(
                    palette = GlassStagePalettes[0],
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (anchorFloating) Modifier.layerBackdrop(wallpaperBackdrop) else Modifier),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Liquid Glass Stage",
                                style = MiuixTheme.textStyles.headline2,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Backdrop refracts live during flight",
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        GlassIconButton(
                            onClick = { animateTo(1f) },
                            size = 40.dp,
                            backdrop = if (anchorFloating) wallpaperBackdrop else null,
                            surfaceAlpha = if (anchorFloating) 1f else 0f,
                            shadow = if (anchorFloating) GlassShadows.Regular else null,
                            style = glassStyle,
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    anchorCoords.button = coords
                                    refreshAnchorRect()
                                }
                                .graphicsLayer {
                                    val p = progressProvider()
                                    alpha = if (p > 0f && p < 1f) 0f else 1f
                                },
                        ) {
                            GlassDemoAddIcon()
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f))
                            .clickable { animateTo(1f) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassDemoArtwork(
                            label = "SYNC",
                            palette = companionAccent,
                            cornerRadius = 10.dp,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .sharedElement(
                                    key = GLASS_HOST_COVER_KEY,
                                    shape = RoundedCornerShape(10.dp),
                                ),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Companion SharedElement",
                                style = MiuixTheme.textStyles.body2,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Flies 1:1 with the glass shell on the same progress",
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (overlayMounted || progress.value > 0f) {
                val morphAnchor = remember(anchorCornerRadiusPx, anchorFloating) {
                    GlassMorphAnchor(
                        boundsProvider = { anchorRect },
                        cornerRadiusPx = anchorCornerRadiusPx,
                        floating = anchorFloating,
                    )
                }
                GlassMorphOverlay(
                    progressProvider = progressProvider,
                    anchor = morphAnchor,
                    backdrop = stageBackdrop,
                    sourceIconContent = { GlassDemoAddIcon() },
                    sharedScopeKey = GLASS_HOST_OVERLAY_SCOPE,
                    isTransitioning = isTransitioning,
                    appearance = GlassMorphDefaults.appearance(
                        glass = useGlass,
                        targetCornerRadius = 16.dp,
                        surfaceColor = surfaceColor,
                        style = glassStyle,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(surfaceColor)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (useGlass) "Expanded Glass Sheet" else "Expanded Plain Sheet",
                                style = MiuixTheme.textStyles.headline2,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Button(
                                onClick = { animateTo(0f) },
                                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text("Close", style = MiuixTheme.textStyles.footnote1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassDemoArtwork(
                                label = "SYNC",
                                palette = companionAccent,
                                cornerRadius = 16.dp,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .sharedElement(
                                        key = GLASS_HOST_COVER_KEY,
                                        shape = RoundedCornerShape(16.dp),
                                    ),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Dual-Layer Handoff",
                                    style = MiuixTheme.textStyles.body1,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = "GlassMorphOverlay refracts the stage backdrop live; SharedTransitionScopeBox projects drift-free bounds for the cover.",
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                )
                            }
                        }

                        Text(
                            text = "Drag the slider below to inspect refraction, de-blur, icon handoff, and shared cover alignment.",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }

                BindSharedTransition(
                    active = isTransitioning,
                    sessionId = GLASS_HOST_SESSION_ID,
                    lowerScopeKey = GLASS_HOST_BASE_SCOPE,
                    upperScopeKey = GLASS_HOST_OVERLAY_SCOPE,
                    progressProvider = progressProvider,
                    hideLowerWhenSettled = true,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { animateTo(if (progress.value > 0.5f) 0f else 1f) },
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(if (progress.value > 0.5f) "Collapse" else "Expand")
            }
            Text(
                text = "${(progress.value * 100f).roundToInt()}%",
                style = MiuixTheme.textStyles.footnote1,
                modifier = Modifier.width(36.dp),
            )
            Slider(
                value = progress.value,
                onValueChange = ::seekTo,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { useGlass = !useGlass },
                modifier = Modifier.weight(1f),
                insideMargin = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(if (useGlass) "Mode: Glass" else "Mode: Plain", style = MiuixTheme.textStyles.footnote1)
            }
            Button(
                onClick = { anchorFloating = !anchorFloating },
                modifier = Modifier.weight(1f),
                insideMargin = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    if (anchorFloating) "Anchor: Floating Pill" else "Anchor: Bare Icon",
                    style = MiuixTheme.textStyles.footnote1,
                )
            }
        }
    }
}

/** Branch 6B: NavDisplay glass morph expansion with swipe-back and fullscreen multi-layer push. */
@Composable
private fun NavDisplayGlassSection() {
    val outerNavigator = LocalNavigator.current
    val rootGlassState = LocalGlassNavTransitionState.current
    val appState = LocalAppState.current
    val isDark = isInDarkTheme()
    val glassStyle = remember(isDark) { GlassDefaults.style(isDark) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val swipeDirection = when {
        !appState.enableSwipeBack -> NavSwipeDirection.None
        LocalLayoutDirection.current == LayoutDirection.Rtl -> NavSwipeDirection.RightToLeft
        else -> NavSwipeDirection.LeftToRight
    }

    val innerBackStack = rememberNavBackStack<GlassInnerNavRoute>(GlassInnerNavRoute.Level(1))
    val innerGlassState = remember(innerBackStack) { GlassNavTransitionState(innerBackStack) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "B. NavDisplay Glass Morph (Embedded Swipe-Back + Full-Screen)",
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "Tap + inside the pane to push recursive glass layers, then swipe back 1:1 into the source button.",
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MiuixTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
        ) {
            CompositionLocalProvider(LocalGlassNavTransitionState provides innerGlassState) {
                NavDisplay(
                    backStack = innerBackStack,
                    modifier = Modifier.fillMaxSize(),
                    transition = GlassPageNavTransition,
                    onBack = {
                        if (innerBackStack.size > 1) {
                            innerBackStack.removeLastOrNull()
                        }
                    },
                ) {
                    entry<GlassInnerNavRoute.Level>(
                        transition = GlassPageNavTransition,
                        swipeDismiss = swipeDirection,
                    ) { route ->
                        val nextRoute = GlassInnerNavRoute.Level(route.depth + 1)
                        val palette = GlassStagePalettes[(route.depth - 1).mod(GlassStagePalettes.size)]
                        val pageWallpaperBackdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)
                        val pageBody: @Composable () -> Unit = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .glassNavBackdropHost(route)
                                    .background(surfaceColor),
                            ) {
                                GlassRefractionStageWallpaper(
                                    palette = palette,
                                    isDark = isDark,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .layerBackdrop(pageWallpaperBackdrop),
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (route.depth > 1) {
                                                GlassIconButton(
                                                    onClick = { innerBackStack.removeLastOrNull() },
                                                    size = 36.dp,
                                                    backdrop = pageWallpaperBackdrop,
                                                    style = glassStyle,
                                                ) {
                                                    Icon(
                                                        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronBackward),
                                                        contentDescription = "Back",
                                                        modifier = Modifier.size(22.dp),
                                                        tint = MiuixTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Glass Nav Depth #${route.depth}",
                                                    style = MiuixTheme.textStyles.headline2,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = if (route.depth == 1) {
                                                        "Root layer · tap + to morph"
                                                    } else {
                                                        "Swipe from left edge to shrink back"
                                                    },
                                                    style = MiuixTheme.textStyles.footnote1,
                                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        GlassIconButton(
                                            onClick = {
                                                innerGlassState.preparePush(route, nextRoute)
                                                innerBackStack.add(nextRoute)
                                            },
                                            size = 38.dp,
                                            backdrop = pageWallpaperBackdrop,
                                            style = glassStyle,
                                            modifier = Modifier.glassNavTransitionSource(
                                                originKey = route,
                                                cornerRadius = 19.dp,
                                                floating = true,
                                            ),
                                        ) {
                                            GlassDemoAddIcon()
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (route.depth > 1) {
                                            Button(
                                                onClick = {
                                                    while (innerBackStack.size > 1) {
                                                        innerBackStack.removeLastOrNull()
                                                    }
                                                },
                                                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            ) {
                                                Text("Pop to #1", style = MiuixTheme.textStyles.footnote1)
                                            }
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = "Stack size: ${innerBackStack.size}",
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        )
                                    }
                                }
                            }
                        }

                        if (route.depth == 1) {
                            pageBody()
                        } else {
                            GlassNavTransitionContainer(
                                entryKey = route,
                                sourceIconContent = { GlassDemoAddIcon() },
                                glass = innerGlassState.useGlassTransition,
                                fallbackOriginKey = GlassInnerNavRoute.Level(1),
                                targetCornerRadius = 16.dp,
                                surfaceColor = surfaceColor,
                                style = glassStyle,
                                content = pageBody,
                            )
                        }
                    }
                }
            }
        }

        // Use a dedicated entryBackdrop without outer clipping so the settled GlassIconButton matches
        // GlassMorphOverlay's refraction and shadow seamlessly on handoff.
        val fullScreenEntryBackdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaceColor)
                    .layerBackdrop(fullScreenEntryBackdrop),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Full-Screen Glass NavDisplay",
                        style = MiuixTheme.textStyles.body2,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "Tap the + pill to morph into a full-screen recursive GlassNavTransition page",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                GlassIconButton(
                    onClick = {
                        val dest = Route.GlassMorphNav(depth = 1)
                        rootGlassState?.preparePush(Route.SharedTransition, dest)
                        outerNavigator.push(dest)
                    },
                    size = 42.dp,
                    backdrop = fullScreenEntryBackdrop,
                    style = glassStyle,
                    modifier = Modifier.glassNavTransitionSource(
                        originKey = Route.SharedTransition,
                        cornerRadius = 21.dp,
                        floating = true,
                    ),
                ) {
                    GlassDemoAddIcon()
                }
            }
        }
    }
}

/** Fullscreen liquid-glass destination supporting recursive pushes and 1:1 swipe-back. */
@Composable
fun GlassMorphNavDemoPage(
    depth: Int,
    padding: PaddingValues,
) {
    val navigator = LocalNavigator.current
    val appState = LocalAppState.current
    val isWideScreen = LocalIsWideScreen.current
    val glassNavState = LocalGlassNavTransitionState.current
    val barBackdrop = rememberBlurBackdrop()
    val scrollBehavior = MiuixScrollBehavior()
    val isDark = isInDarkTheme()
    val glassStyle = remember(isDark) { GlassDefaults.style(isDark) }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val bandBrush = remember(surfaceColor) { GlassTopAppBarDefaults.bandBrush(surfaceColor) }
    val currentRoute = Route.GlassMorphNav(depth)
    val nextRoute = Route.GlassMorphNav(depth + 1)
    val palette = GlassStagePalettes[(depth - 1).mod(GlassStagePalettes.size)]
    val useGlass = glassNavState?.useGlassTransition ?: true

    GlassNavTransitionContainer(
        entryKey = currentRoute,
        sourceIconContent = { GlassDemoAddIcon() },
        glass = useGlass,
        fallbackOriginKey = Route.SharedTransition,
        surfaceColor = surfaceColor,
        style = glassStyle,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .glassNavBackdropHost(currentRoute),
            topBar = {
                if (appState.showTopAppBar) {
                    GlassTopAppBar(
                        title = "Glass Nav #$depth",
                        subtitle = if (useGlass) "Live Glass Morph" else "Plain Morph",
                        contentModifier = Modifier.appPageTopBarInsets(),
                        expandable = !isWideScreen,
                        defaultWindowInsetsPadding = false,
                        centerObstructionStart = LocalTopAppBarCenterObstructionStart.current(),
                        backdrop = barBackdrop,
                        scrollBehavior = scrollBehavior,
                        progressiveBlur = appState.enableBlur,
                        style = glassStyle,
                        bandBrush = bandBrush,
                        bandOverhang = GlassTopAppBarDefaults.BandOverhang,
                        navigationIcon = {
                            GlassIconButton(onClick = { navigator.pop() }) {
                                Icon(
                                    painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronBackward),
                                    contentDescription = "Back",
                                    modifier = Modifier.size(28.dp),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        },
                        actions = {
                            GlassIconButton(
                                onClick = {
                                    glassNavState?.preparePush(currentRoute, nextRoute)
                                    navigator.push(nextRoute)
                                },
                                modifier = Modifier.glassNavTransitionSource(
                                    originKey = currentRoute,
                                    cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                                    floating = false,
                                ),
                            ) {
                                GlassDemoAddIcon()
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            val contentPadding = pageContentPadding(innerPadding, padding, extraTop = 12.dp, extraBottom = 24.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (barBackdrop != null) Modifier.layerBackdrop(barBackdrop) else Modifier),
            ) {
                GlassRefractionStageWallpaper(
                    palette = palette,
                    isDark = isDark,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Full-Screen Glass Morph · Depth #$depth",
                                style = MiuixTheme.textStyles.headline1,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Driven by NavDisplay relativeDepth via GlassMorphOverlay. Tap top-right + to push another refracting glass layer, or swipe back 1:1 into the source button.",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = {
                                        if (glassNavState != null) {
                                            glassNavState.useGlassTransition = !glassNavState.useGlassTransition
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(if (useGlass) "Mode: Glass" else "Mode: Plain")
                                }
                                Button(
                                    onClick = {
                                        navigator.popUntil { it !is Route.GlassMorphNav }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColorsPrimary(),
                                ) {
                                    Text("Pop All", color = MiuixTheme.colorScheme.onPrimary)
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
private fun GlassRefractionStageWallpaper(
    palette: Pair<Color, Color>,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val topAlpha = if (isDark) 0.28f else 0.22f
    val bottomAlpha = if (isDark) 0.14f else 0.10f
    Box(
        modifier = modifier
            .background(MiuixTheme.colorScheme.surface)
            .background(
                Brush.linearGradient(
                    listOf(
                        palette.first.copy(alpha = topAlpha),
                        palette.second.copy(alpha = bottomAlpha),
                    ),
                ),
            ),
    ) {
        // High-saturation swatches make refraction offsets and specular edges easy to inspect.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 24.dp, end = 48.dp)
                .size(92.dp)
                .clip(CircleShape)
                .background(palette.first.copy(alpha = if (isDark) 0.45f else 0.35f)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 36.dp, start = 28.dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(palette.second.copy(alpha = if (isDark) 0.38f else 0.30f)),
        )
    }
}

@Composable
private fun GlassDemoArtwork(
    label: String,
    palette: Pair<Color, Color>,
    cornerRadius: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            brush = Brush.linearGradient(listOf(palette.first, palette.second)),
            shape = RoundedCornerShape(cornerRadius),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun GlassDemoAddIcon() {
    Icon(
        painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
        contentDescription = "Expand",
        modifier = Modifier.size(24.dp),
        tint = MiuixTheme.colorScheme.onSurface,
    )
}

private class InPageAnchorCoords {
    var host: LayoutCoordinates? = null
    var button: LayoutCoordinates? = null
}

private const val GLASS_HOST_BASE_SCOPE = "st-glass-host-base"
private const val GLASS_HOST_OVERLAY_SCOPE = "st-glass-host-overlay"
private const val GLASS_HOST_SESSION_ID = "st-glass-host-session"
private const val GLASS_HOST_COVER_KEY = "st-glass-host-cover"
