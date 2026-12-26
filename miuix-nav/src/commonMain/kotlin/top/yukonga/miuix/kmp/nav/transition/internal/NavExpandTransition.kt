// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.nav.core.LiveNavTransitionScope
import top.yukonga.miuix.kmp.nav.runtime.NavDriverSpec
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionAnchor
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.containsSkip
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedExpandBounds
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedExpandProgress
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedSmoothstep
import kotlin.math.max

@OptIn(InternalSharedTransitionApi::class)
internal class NavExpandTransition(
    private val anchor: (NavTransitionScope) -> NavTransitionAnchor?,
    private val initialScale: Float,
    private val cornerRadius: Dp,
    private val targetCornerRadius: () -> Dp,
    internal val containerColor: () -> Color,
    override val motion: NavMotion,
    internal val sharedElements: SharedTransitionCoordinator<GraphicsLayer>? = null,
    internal val sharedSessionId: Any? = null,
    internal val contentTransition: SharedContentTransition? = null,
    internal val scaleMode: SharedElementScaleMode = SharedElementScaleMode.Crop,
) : NavTransition,
    NavHostTransition {
    override fun handlesCornerClip(scope: NavTransitionScope): Boolean = true

    internal fun effectiveContentTransition(anchor: NavTransitionAnchor?): SharedContentTransition? = normalizeExpansionContentTransition(anchor?.contentTransition ?: contentTransition)

    internal fun frame(scope: NavTransitionScope): NavExpandFrame = if (scope is LiveNavTransitionScope) {
        scope.expansionFrame(this) { derivedStateOf { calculateFrame(scope) } }
    } else {
        calculateFrame(scope)
    }

    private fun calculateFrame(scope: NavTransitionScope): NavExpandFrame {
        val source = anchor(scope)
        val live = scope as? LiveNavTransitionScope
        // Route-bound anchors also enter the returning path when detached (e.g. redirected to an
        // off-screen item) so they fall back to centered fade instead of collapsing to the stale card.
        val returning = source != null && (source.source != null || source.sourceOrigin != null) && live?.isReturningExpansion == true
        val bounds = source?.let { live?.expansionReturnBounds(it, returning) }
        val sourceBounds = if (returning) bounds?.full else source?.boundsInHost(scope)
        return navExpandFrame(
            anchor = source,
            layoutSize = scope.layoutSize,
            layoutPosition = scope.layoutPositionInWindow,
            progress = (1f + scope.relativeDepth).coerceIn(0f, 1f),
            initialScale = initialScale,
            cornerRadius = with(scope.density) { cornerRadius.toPx() },
            targetCornerRadius = with(scope.density) { targetCornerRadius().toPx() },
            density = scope.density,
            layoutDirection = scope.layoutDirection,
            windowToLocal = { it },
            sourceBounds = sourceBounds,
            visibleSourceBounds = if (returning) bounds?.visible else sourceBounds,
            sourceVisible = bounds?.isLiveVisible != false,
        )
    }

    @Composable
    override fun rememberRenderer(scope: NavTransitionScope): NavEntryRenderer {
        val entryAnchor = anchor(scope)
        val graphicsContext = LocalGraphicsContext.current
        val renderer = remember(this, entryAnchor, graphicsContext) {
            NavExpandRenderer(this, scope, entryAnchor, sharedElements, graphicsContext, sharedSessionId)
        }
        DisposableEffect(renderer) {
            onDispose { renderer.releaseLayers() }
        }
        SideEffect { renderer.update(scope) }
        return renderer
    }

    override fun Modifier.transformEntry(scope: NavTransitionScope): Modifier {
        val live = scope as? LiveNavTransitionScope
        val squircleEnabled = live?.squircleEnabled == true
        var fallbackMorph: NavOutlineMorph? = null
        return graphicsLayer {
            try {
                val d = scope.relativeDepth
                if (d > 0f || scope.layoutSize.width <= 0 || scope.layoutSize.height <= 0) return@graphicsLayer
                val hasUpperEntry = live?.coveredByEntry == true
                val frame = frame(scope)
                // Gesture ownership alone does not enable clipping at the square page endpoint.
                if (frame.progress == 1f && (scope.gesture != null || !scope.isRunning || hasUpperEntry)) {
                    clip = false
                    return@graphicsLayer
                }
                // Keep the endpoint hit region at the source while the host awaits handoff. An
                // invisible full-screen entry would otherwise block other sources for those frames.
                if (frame.progress <= 0f) alpha = 0f
                transformOrigin = TransformOrigin(0f, 0f)
                translationX = frame.bounds.left
                translationY = frame.bounds.top
                scaleX = frame.scale
                scaleY = frame.scale
                val source = anchor(scope)
                val sourceBounds = frame.sourceBounds?.takeIf { frame.hasSource }
                val activeContentTransition = effectiveContentTransition(source)
                // Effects whose 3D perspective extends past the flat silhouette (such as Flip) clip
                // inside their own composite layer rather than on the flat outer container.
                if (activeContentTransition != null && !activeContentTransition.clipExternally) {
                    clip = false
                } else {
                    shape = NavExpandShape(
                        morph = live?.expansionOutline ?: (fallbackMorph ?: NavOutlineMorph().also { fallbackMorph = it }),
                        frame = frame,
                        sourceShape = source?.shapeFor(scope, squircleEnabled),
                        sourceSize = source?.source?.size ?: sourceBounds?.size ?: frame.origin.size,
                        sourceBounds = sourceBounds,
                        squircleEnabled = squircleEnabled,
                    )
                    clip = true
                }
            } finally {
                live?.lastEntryAlpha = alpha
            }
        }
    }

    override fun Modifier.transformContent(scope: NavTransitionScope): Modifier = graphicsLayer {
        if (scope.relativeDepth > 0f || scope.layoutSize.width <= 0 || scope.layoutSize.height <= 0) return@graphicsLayer
        val frame = frame(scope)
        // Keep the same anchor as the renderer until this host leaves composition.
        translationX = (frame.bounds.width / frame.scale - size.width) / 2f
    }
}

/**
 * Normalizes a [SharedContentTransition] for container expansion: [SharedContentTransition.Skip]
 * (including any decorator chain wrapping it) falls back to `null` (the default veil reveal).
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun normalizeExpansionContentTransition(
    contentTransition: SharedContentTransition?,
): SharedContentTransition? = contentTransition?.takeUnless { it.containsSkip() }

internal data class NavExpandSourceBounds(val full: Rect, val visible: Rect, val isLiveVisible: Boolean = true)

/** Visible silhouette in host-local pixels; contents use one uniform [scale]. */
internal data class NavExpandFrame(
    val progress: Float,
    val bounds: Rect,
    val scale: Float,
    val cornerRadius: Float,
    val hasSource: Boolean,
    val origin: Rect,
    val sourceFraction: Float,
    val movingRadius: Float,
    val sourceBounds: Rect? = null,
    val sourceVisible: Boolean = true,
)

internal fun navExpandFrame(
    anchor: NavTransitionAnchor?,
    layoutSize: IntSize,
    layoutPosition: Offset,
    progress: Float,
    initialScale: Float,
    cornerRadius: Float,
    targetCornerRadius: Float,
    density: Density,
    windowToLocal: (Offset) -> Offset = { it - layoutPosition },
    sourceBounds: Rect? = anchor?.bounds,
    visibleSourceBounds: Rect? = sourceBounds,
    sourceVisible: Boolean = true,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
): NavExpandFrame {
    val width = layoutSize.width.toFloat()
    val height = layoutSize.height.toFloat()
    val viewport = Rect(0f, 0f, width, height)
    val source = visibleSourceBounds?.takeIf { it.isFinite && !it.isEmpty }
        ?.let { Rect(windowToLocal(it.topLeft), windowToLocal(it.bottomRight)) }
        ?.takeIf { it.isFinite && !it.isEmpty }
        ?.intersect(viewport)
        ?.takeUnless { it.isEmpty }
    val start = source ?: Rect(
        left = width * (1f - initialScale) / 2f,
        top = height * (1f - initialScale) / 2f,
        right = width * (1f + initialScale) / 2f,
        bottom = height * (1f + initialScale) / 2f,
    )
    val p = navExpandProgress(progress)
    // Evaluate start corner radii against the unclipped source size so partially scrolled-out
    // cards do not squash percentage/large corners to their visible height.
    val fullSourceSize = sourceBounds?.takeIf { it.isFinite && !it.isEmpty }
        ?.let { Rect(windowToLocal(it.topLeft), windowToLocal(it.bottomRight)) }
        ?.takeIf { it.isFinite && !it.isEmpty }
        ?.size
        ?: start.size
    val sourceRadius = if (source != null && anchor != null) {
        anchor.maxCornerRadiusPx(fullSourceSize, layoutDirection, density)
    } else {
        cornerRadius
    }
    val startRadius = sourceRadius
    val bounds = navExpandBounds(start = start, end = viewport, p = p)
    val movingRadius = max(max(sourceRadius, cornerRadius), targetCornerRadius)
    val sourceCornerFraction = navExpandFraction(p, 0f, 0.5f)
    return NavExpandFrame(
        progress = p,
        bounds = bounds,
        // Cover the revealed rect while preserving the page's aspect ratio. Only its clip grows;
        // non-uniform X/Y scaling would stretch text when card and page aspect ratios differ.
        scale = max(bounds.width / width, bounds.height / height),
        cornerRadius = lerp(
            lerp(startRadius, movingRadius, sourceCornerFraction),
            targetCornerRadius,
            navExpandFraction(p, 0.5f, 1f),
        ),
        hasSource = source != null,
        origin = start,
        sourceFraction = sourceCornerFraction,
        movingRadius = movingRadius,
        sourceBounds = sourceBounds.takeIf { source != null },
        sourceVisible = sourceVisible,
    )
}

/**
 * Evaluates Expansion's width-lead and asymmetric edge-convergence geometry between arbitrary
 * [start] and [end] rectangles at stabilized progress [p] in `[0, 1]`.
 *
 * - Opposite edges share their final approach while positional imbalance converges faster, so an
 *   offset source centers before filling [end] without pulling the nearer edge back in.
 * - For offset pairs that do not nest, the paired translation moves at the base edge curve (so
 *   equal-size translations never stretch) while any remaining net size change converges via the
 *   asymmetric power curve.
 * - Shrinking axes (`end < start`) mirror the expanding curve at `1 - p` so push and pop stay
 *   monotonically symmetric without edge overshoot.
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun navExpandBounds(
    start: Rect,
    end: Rect,
    p: Float,
): Rect = sharedExpandBounds(start = start, end = end, p = p)

/**
 * Match the real source/page before the driver snaps its final residual distance. The default
 * spring settles in depth units, while an off-centre source can amplify that residual into several
 * pixels. Both endpoint holds are flat; a quintic joins them to the unchanged middle with matching
 * first and second derivatives. Geometry, content and source visibility must use this same value.
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun navExpandProgress(progress: Float): Float = sharedExpandProgress(
    progress = progress,
    restThreshold = NavDriverSpec.VISIBILITY_THRESHOLD * 2f,
)

/** Separate continuous reveal tracks, reversible even if a gesture interrupts a settle. */
@OptIn(InternalSharedTransitionApi::class)
internal fun navExpandFraction(progress: Float, start: Float, end: Float): Float = sharedSmoothstep((progress - start) / (end - start))
