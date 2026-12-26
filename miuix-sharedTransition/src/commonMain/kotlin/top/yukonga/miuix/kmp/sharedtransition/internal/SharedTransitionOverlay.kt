// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.sharedtransition.LocalSharedTransitionDebug
import top.yukonga.miuix.kmp.sharedtransition.SharedCompositeScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayPinTransformScratch
import top.yukonga.miuix.kmp.sharedtransition.computeQuarterTurnCardRect
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFraction
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFrame
import top.yukonga.miuix.kmp.sharedtransition.requiresTransposedBounds
import top.yukonga.miuix.kmp.sharedtransition.skipsTargetCapture
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import kotlin.math.roundToInt

/**
 * Host-level overlay that renders all actively flying shared elements, shared bounds, and elevated
 * overlay pins across all active [SharedTransitionSession]s registered in [coordinator].
 *
 * Emits zero nodes while [SharedTransitionCoordinator.activeSessions] is empty. During active
 * transitions, all geometry and layer blending runs inside the deferred draw phase without
 * recomposing the host.
 */
@OptIn(InternalSharedTransitionApi::class)
@InternalSharedTransitionApi
@Composable
fun SharedTransitionOverlay(
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    hostSizeProvider: () -> IntSize,
    modifier: Modifier = Modifier,
    forceMount: Boolean = false,
) {
    val debugEnabled = LocalSharedTransitionDebug.current
    if (!forceMount && !debugEnabled && coordinator.activeSessions.isEmpty()) return
    val scratch = remember { SharedElementDrawScratch() }
    val debugScratch = if (debugEnabled) remember { SharedTransitionDebugScratch() } else null
    val debugTextMeasurer = if (debugEnabled) rememberTextMeasurer() else null
    DisposableEffect(scratch, coordinator) {
        coordinator.onOverlayMounted()
        onDispose {
            coordinator.onOverlayDisposed()
            scratch.releaseAllCompositeLayers(coordinator.allocator)
        }
    }
    if (debugEnabled) {
        DisposableEffect(coordinator) {
            coordinator.onDebugOverlayMounted()
            onDispose { coordinator.onDebugOverlayDisposed() }
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { }
            .drawWithContent {
                val hostSize = hostSizeProvider()
                val liveSessions = coordinator.activeSessions
                if (liveSessions.isNotEmpty()) {
                    try {
                        for (s in liveSessions.indices) {
                            val session = liveSessions[s]
                            drawSessionFlightsAndPins(
                                session = session,
                                coordinator = coordinator,
                                hostSize = hostSize,
                                scratch = scratch,
                            )
                        }
                    } finally {
                        scratch.pruneUnusedCompositeLayers(coordinator.allocator)
                    }
                } else {
                    scratch.pruneUnusedCompositeLayers(coordinator.allocator)
                }
                if (debugEnabled && debugScratch != null && debugTextMeasurer != null) {
                    // Read debug version so idle node/scroll updates invalidate the debug overlay.
                    val _ = coordinator.debugOverlayVersion
                    drawSharedTransitionDebugOverlay(
                        coordinator = coordinator,
                        hostSize = hostSize,
                        textMeasurer = debugTextMeasurer,
                        scratch = debugScratch,
                    )
                }
            },
    )
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawSessionFlightsAndPins(
    session: SharedTransitionSession,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    hostSize: IntSize,
    scratch: SharedElementDrawScratch,
) {
    val flights = coordinator.resolveFlights(
        hostSize = hostSize,
        boundary = session.boundary,
        allowFrozenFallback = session.allowFrozenFallback,
    )
    if (flights.isEmpty()) return
    val pins = coordinator.resolveActivePins(
        hostSize = hostSize,
        boundary = session.boundary,
        allowFrozenFallback = session.allowFrozenFallback,
    )
    val rawProgress = session.progressProvider()
    val progress = if (rawProgress.isNaN()) 0f else rawProgress.coerceIn(0f, 1f)
    var fi = 0
    var pi = 0
    while (fi < flights.size || pi < pins.size) {
        val drawFlightNext = fi < flights.size && (pi >= pins.size || flights[fi].zIndex <= pins[pi].zIndex)
        if (drawFlightNext) {
            drawFlightWithClips(
                session = session,
                flight = flights[fi++],
                allFlights = flights,
                coordinator = coordinator,
                hostSize = hostSize,
                progress = progress,
                scratch = scratch,
            )
        } else {
            drawOverlayPin(
                pin = pins[pi++],
                boundary = session.boundary,
                progress = progress,
                coordinator = coordinator,
                scratch = scratch,
            )
        }
    }
}

/** Reusable scratch objects and lazy per-flight composite layers for the overlay draw loop. */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedElementDrawScratch {
    val clipPath: Path = Path()
    val localClipPath: Path = Path()
    val viewportClipPath: Path = Path()
    val parentClipPath: Path = Path()
    val cutoutPath: Path = Path()
    val singleCutoutPath: Path = Path()
    val transitionPath: Path = Path()
    val decoratedSilhouettePath: Path = Path()
    val alphaPaint: Paint = Paint()
    val pinMatrix: Matrix = Matrix()
    val overlayTransform: SharedOverlayPinTransformScratch = SharedOverlayPinTransformScratch()
    val startCornerPx: FloatArray = FloatArray(4)
    val endCornerPx: FloatArray = FloatArray(4)
    val interpolatedCornerPx: FloatArray = FloatArray(4)
    val warpCornerPx: FloatArray = FloatArray(4)
    val clipCornerPx: FloatArray = FloatArray(4)
    val shapeMorph: SharedCustomToRoundedMorph = SharedCustomToRoundedMorph()
    val sourceWarpEffect: SharedSourceWarpEffect = SharedSourceWarpEffect()

    /** Unmodified default paint reserved for full-opacity `Canvas.saveLayer` calls. */
    val layerPaint: Paint = Paint()
    private val compositeLayers = FrameScopedLayerPool<GraphicsLayer> { !it.isReleased }
    private val sourceWarpLayers = FrameScopedLayerPool<GraphicsLayer> { !it.isReleased }
    private val targetWarpLayers = FrameScopedLayerPool<GraphicsLayer> { !it.isReleased }

    fun acquireCompositeLayer(
        sessionId: Any,
        key: Any,
        allocator: SharedLayerAllocator<GraphicsLayer>,
    ): GraphicsLayer? = compositeLayers.acquire(sessionId, key, allocator)

    fun acquireWarpLayer(
        sessionId: Any,
        key: Any,
        isSource: Boolean,
        allocator: SharedLayerAllocator<GraphicsLayer>,
    ): GraphicsLayer? = if (isSource) {
        sourceWarpLayers.acquire(sessionId, key, allocator)
    } else {
        targetWarpLayers.acquire(sessionId, key, allocator)
    }

    fun pruneUnusedCompositeLayers(allocator: SharedLayerAllocator<GraphicsLayer>) {
        compositeLayers.pruneUnused(allocator)
        sourceWarpLayers.pruneUnused(allocator)
        targetWarpLayers.pruneUnused(allocator)
    }

    fun releaseAllCompositeLayers(allocator: SharedLayerAllocator<GraphicsLayer>) {
        compositeLayers.releaseAll(allocator)
        sourceWarpLayers.releaseAll(allocator)
        targetWarpLayers.releaseAll(allocator)
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawFlightWithClips(
    session: SharedTransitionSession,
    flight: SharedElementFlight<GraphicsLayer>,
    allFlights: List<SharedElementFlight<GraphicsLayer>>,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    hostSize: IntSize,
    progress: Float,
    scratch: SharedElementDrawScratch,
) {
    val sizeFraction = evaluateSharedElementFraction(progress, flight.spec.boundsTransform)
    val startClip = flight.resolveStartClipRegion()
    val endClip = flight.resolveEndClipRegion()
    val viewportClipBounds = evaluateInterpolatedClipBounds(
        startClip = startClip,
        endClip = endClip,
        hostSize = hostSize,
        sizeFraction = sizeFraction,
    )
    val drawInsideViewport: DrawScope.() -> Unit = {
        withParentBoundsClip(
            flight = flight,
            allFlights = allFlights,
            progress = progress,
            scratch = scratch,
        ) {
            if (flight.isSharedBounds) {
                drawSharedBoundsFlight(
                    session = session,
                    flight = flight,
                    coordinator = coordinator,
                    hostSize = hostSize,
                    progress = progress,
                    scratch = scratch,
                )
            } else {
                drawSharedElementFlight(
                    sessionId = session.sessionId,
                    flight = flight,
                    coordinator = coordinator,
                    progress = progress,
                    scratch = scratch,
                )
            }
        }
    }
    if (viewportClipBounds == null) {
        drawInsideViewport()
        return
    }
    val rect = viewportClipBounds
    if (rect.width <= 0.5f || rect.height <= 0.5f) return
    val hasRoundedOrCustomShape = isNonRectangularShape(startClip?.shape) ||
        isNonRectangularShape(endClip?.shape)
    if (!hasRoundedOrCustomShape) {
        clipRect(
            left = rect.left,
            top = rect.top,
            right = rect.right,
            bottom = rect.bottom,
        ) {
            drawInsideViewport()
        }
    } else {
        val resolvedStartSquircle = startClip?.squircleEnabled ?: endClip?.squircleEnabled ?: false
        val resolvedEndSquircle = endClip?.squircleEnabled ?: startClip?.squircleEnabled ?: false
        buildInterpolatedSharedClipPath(
            path = scratch.viewportClipPath,
            bounds = rect,
            startShape = startClip?.shape ?: RectangleShape,
            endShape = endClip?.shape ?: RectangleShape,
            startSquircleEnabled = resolvedStartSquircle,
            endSquircleEnabled = resolvedEndSquircle,
            sizeFraction = sizeFraction,
            scratch = scratch,
            startSize = startClip?.bounds?.size ?: rect.size,
            endSize = endClip?.bounds?.size ?: rect.size,
        )
        clipPath(scratch.viewportClipPath) {
            drawInsideViewport()
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
private inline fun DrawScope.withParentBoundsClip(
    flight: SharedElementFlight<GraphicsLayer>,
    allFlights: List<SharedElementFlight<GraphicsLayer>>,
    progress: Float,
    scratch: SharedElementDrawScratch,
    block: DrawScope.() -> Unit,
) {
    if (!flight.clipToParentBounds || flight.parentBoundsSharedKey == null) {
        block()
        return
    }
    val canvas = drawContext.canvas
    var saved = false
    var current: SharedElementFlight<GraphicsLayer> = flight
    var depth = 0
    try {
        while (current.clipToParentBounds && depth < MAX_PARENT_CLIP_DEPTH) {
            val parentKey = current.parentBoundsSharedKey ?: break
            if (parentKey == current.sharedKey) break
            val parentFlight = findActiveBoundsFlight(allFlights, parentKey) ?: break
            val parentStart = parentFlight.resolveStartBounds() ?: break
            val parentEnd = parentFlight.upperHandle.boundsInHost?.takeIf(::isValidRect) ?: break
            val parentFrame = evaluateSharedElementFrame(
                startBounds = parentStart,
                endBounds = parentEnd,
                progress = progress,
                transform = parentFlight.spec.boundsTransform,
            )
            val parentRect = parentFrame.bounds
            if (parentRect.width <= 0.5f || parentRect.height <= 0.5f) return
            buildInterpolatedSharedClipPath(
                path = scratch.parentClipPath,
                bounds = parentRect,
                startShape = parentFlight.resolveStartShape(),
                endShape = parentFlight.upperHandle.shape,
                startSquircleEnabled = parentFlight.resolveStartSquircleEnabled(),
                endSquircleEnabled = parentFlight.upperHandle.squircleEnabled,
                sizeFraction = parentFrame.sizeFraction,
                scratch = scratch,
                startSize = parentStart.size,
                endSize = parentEnd.size,
            )
            if (!saved) {
                canvas.save()
                saved = true
            }
            canvas.clipPath(scratch.parentClipPath)
            current = parentFlight
            depth++
        }
        block()
    } finally {
        if (saved) {
            canvas.restore()
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun findActiveBoundsFlight(
    flights: List<SharedElementFlight<GraphicsLayer>>,
    sharedKey: Any,
): SharedElementFlight<GraphicsLayer>? {
    for (i in flights.indices) {
        val candidate = flights[i]
        if (candidate.isSharedBounds && candidate.sharedKey == sharedKey) return candidate
    }
    return null
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawOverlayPin(
    pin: SharedOverlayPinHandle<GraphicsLayer>,
    boundary: SharedTransitionBoundary,
    progress: Float,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    scratch: SharedElementDrawScratch,
) {
    val layer = pin.usableLayer(coordinator.allocator)
    val hostCoords = pin.hostCoordinatesProvider?.invoke()?.takeIf { it.isAttached }
    val pinCoords = pin.coordinates?.takeIf { it.isAttached }
    if (layer == null || hostCoords == null || pinCoords == null) {
        coordinator.markOverlayMissedPin(pin)
        return
    }
    coordinator.markOverlayDrewPin(pin)

    val transition = pin.transition
    val transform = scratch.overlayTransform
    val pinAlpha: Float
    // Host entryAlpha is derived from finite Animatable progress; only clamped here.
    if (transition.isNone) {
        transform.reset()
        pinAlpha = (pin.entryAlphaProvider?.invoke() ?: 1f).coerceIn(0f, 1f)
    } else {
        val isUpper = coordinator.isPinInUpperScope(pin, boundary)
        val visibility = if (isUpper) progress else 1f - progress
        transition.evaluateInto(visibility, layer.size, layoutDirection, transform)
        pinAlpha = if (transform.hasAlpha) {
            transform.alpha.coerceIn(0f, 1f)
        } else {
            (pin.entryAlphaProvider?.invoke() ?: 1f).coerceIn(0f, 1f)
        }
    }
    if (pinAlpha <= 0.001f || transform.scaleX <= 0.001f || transform.scaleY <= 0.001f) return

    val layerW = layer.size.width.toFloat()
    val layerH = layer.size.height.toFloat()
    scratch.pinMatrix.reset()
    hostCoords.transformFrom(pinCoords, scratch.pinMatrix)
    withTransform({
        transform(scratch.pinMatrix)
        if (transform.offsetX != 0f || transform.offsetY != 0f) {
            translate(left = transform.offsetX, top = transform.offsetY)
        }
        if (transform.scaleX != 1f || transform.scaleY != 1f) {
            scale(
                scaleX = transform.scaleX,
                scaleY = transform.scaleY,
                pivot = Offset(
                    x = layerW * transform.transformOrigin.pivotFractionX,
                    y = layerH * transform.transformOrigin.pivotFractionY,
                ),
            )
        }
    }) {
        if (pinAlpha >= 0.999f) {
            drawLayer(layer)
        } else {
            val layerBounds = Rect(0f, 0f, layerW, layerH)
            scratch.alphaPaint.alpha = pinAlpha
            val canvas = drawContext.canvas
            canvas.saveLayer(layerBounds, scratch.alphaPaint)
            try {
                drawLayer(layer)
            } finally {
                canvas.restore()
            }
        }
    }
}

/** Interpolates endpoint viewport clip rects; returns `null` if neither end clips, or lerps against full host bounds if only one end clips. */
@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateInterpolatedClipBounds(
    startClip: SharedClipRegion?,
    endClip: SharedClipRegion?,
    hostSize: IntSize,
    sizeFraction: Float,
): Rect? {
    if (startClip == null && endClip == null) return null
    val t = sizeFraction.coerceIn(0f, 1f)
    val hostW = hostSize.width.toFloat()
    val hostH = hostSize.height.toFloat()
    val sLeft = startClip?.bounds?.left ?: 0f
    val sTop = startClip?.bounds?.top ?: 0f
    val sRight = startClip?.bounds?.right ?: hostW
    val sBottom = startClip?.bounds?.bottom ?: hostH
    val eLeft = endClip?.bounds?.left ?: 0f
    val eTop = endClip?.bounds?.top ?: 0f
    val eRight = endClip?.bounds?.right ?: hostW
    val eBottom = endClip?.bounds?.bottom ?: hostH
    return Rect(
        left = lerp(sLeft, eLeft, t),
        top = lerp(sTop, eTop, t),
        right = lerp(sRight, eRight, t),
        bottom = lerp(sBottom, eBottom, t),
    )
}

private const val MAX_PARENT_CLIP_DEPTH = 8

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawSharedElementFlight(
    sessionId: Any,
    flight: SharedElementFlight<GraphicsLayer>,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    progress: Float,
    scratch: SharedElementDrawScratch,
) {
    val allocator = coordinator.allocator
    val startBounds = flight.resolveStartBounds() ?: return
    val endBounds = flight.upperHandle.boundsInHost?.takeIf(::isValidRect) ?: return
    val sourceLayer = flight.resolveSourceLayer(allocator)
    val targetLayer = flight.resolveTargetLayer(allocator)
    if (isFlightMissingActiveEndpointLayer(flight, sourceLayer, targetLayer, progress)) {
        coordinator.markOverlayMissedFlight(flight)
        return
    }
    coordinator.markOverlayDrewFlight(flight)

    val frame = evaluateSharedElementFrame(
        startBounds = startBounds,
        endBounds = endBounds,
        progress = progress,
        transform = flight.spec.boundsTransform,
    )
    val rect = frame.bounds
    if (rect.width <= 0.5f || rect.height <= 0.5f) return

    val contentTransition = flight.spec.contentTransition
    val hasRotateLayers = if (contentTransition.skipsTargetCapture) {
        sourceLayer != null || targetLayer != null
    } else {
        sourceLayer != null && targetLayer != null
    }
    val isQuarterTurn = contentTransition.requiresTransposedBounds() && hasRotateLayers
    val effectiveRect = if (isQuarterTurn) {
        computeQuarterTurnCardRect(rect, startBounds.size, endBounds.size, frame.sizeFraction)
    } else {
        rect
    }
    val effectiveEndSize = if (isQuarterTurn) Size(endBounds.height, endBounds.width) else endBounds.size
    val startShape = flight.resolveStartShape()
    val endShape = flight.upperHandle.shape
    buildInterpolatedSharedClipPath(
        path = scratch.clipPath,
        bounds = effectiveRect,
        startShape = startShape,
        endShape = endShape,
        startSquircleEnabled = flight.resolveStartSquircleEnabled(),
        endSquircleEnabled = flight.upperHandle.squircleEnabled,
        sizeFraction = frame.sizeFraction,
        scratch = scratch,
        startSize = startBounds.size,
        endSize = effectiveEndSize,
    )

    val scaleMode = flight.spec.scaleMode
    val drawElementLayer: SharedLayerDrawer = { layer, targetRect, alpha, offset, extraScale, alphaPaint ->
        val isSource = layer === sourceLayer
        val warped = scaleMode == SharedElementScaleMode.Warp && tryDrawWarpedFlightLayer(
            sessionId = sessionId,
            layer = layer,
            sharedKey = flight.sharedKey,
            isSource = isSource,
            destRect = targetRect,
            endpointShape = if (isSource) startShape else endShape,
            startShape = startShape,
            endShape = endShape,
            startSize = startBounds.size,
            endSize = endBounds.size,
            sizeFraction = frame.sizeFraction,
            alpha = alpha,
            offset = offset,
            extraScale = extraScale,
            cutoutPath = null,
            allocator = allocator,
            scratch = scratch,
        )
        if (!warped) {
            drawScaledLayer(layer, targetRect, alpha, offset, extraScale, scaleMode, alphaPaint)
        }
    }
    if (contentTransition === SharedContentTransition.Skip) {
        // Fall back to target layer when source capture is disabled (e.g. captureLayer = false).
        clipPath(scratch.clipPath) {
            val layerToDraw = sourceLayer ?: targetLayer
            if (layerToDraw != null) {
                drawElementLayer(layerToDraw, rect, 1f, Offset.Zero, 1f, scratch.alphaPaint)
            }
        }
        return
    }
    val contentScope = SharedContentScopeImpl(
        drawScope = this,
        sessionId = sessionId,
        sharedKey = flight.sharedKey,
        destRect = effectiveRect,
        startBounds = startBounds,
        endBounds = endBounds,
        silhouettePath = scratch.clipPath,
        progress = frame.sizeFraction,
        scaleMode = scaleMode,
        sourceLayer = sourceLayer,
        targetLayer = targetLayer,
        allocator = allocator,
        scratch = scratch,
        drawLayerInRect = drawElementLayer,
    )
    if (contentTransition.clipExternally) {
        clipPath(scratch.clipPath) {
            with(contentTransition) {
                drawContent(contentScope)
            }
        }
    } else {
        with(contentTransition) {
            drawContent(contentScope)
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
internal fun isFlightMissingActiveEndpointLayer(
    flight: SharedElementFlight<GraphicsLayer>,
    sourceLayer: GraphicsLayer?,
    targetLayer: GraphicsLayer?,
    progress: Float,
): Boolean {
    val expectsSource = flight.lowerHandle?.captureLayer == true
    val expectsTarget = flight.upperHandle.captureLayer && !flight.skipsUpperCapture
    if (sourceLayer == null && targetLayer == null) {
        return expectsSource || expectsTarget
    }
    if (progress >= 0.85f && targetLayer == null && expectsTarget) {
        return true
    }
    if (progress <= 0.15f && sourceLayer == null && expectsSource) {
        return true
    }
    return false
}

/** Builds a clip [Path] for [shape] at [bounds], using a squircle contour when enabled and no corner exceeds half the short side. */
@InternalSharedTransitionApi
fun DrawScope.buildSharedClipPath(
    path: Path,
    bounds: Rect,
    shape: Shape,
    squircleEnabled: Boolean,
    scratchRadii: FloatArray? = null,
) {
    path.reset()
    val ext = resolveCornerExtension(shape, squircleEnabled)
    if (hasSquircleExtension(ext)) {
        val radii = scratchRadii ?: FloatArray(4)
        if (extractInterpolatableCornerRadiiPx(shape, bounds.size, layoutDirection, this, radii) &&
            !exceedsHalfMinDimension(radii[0], radii[1], radii[2], radii[3], bounds.width, bounds.height)
        ) {
            path.addSquircleRect(
                width = bounds.width,
                height = bounds.height,
                topLeft = radii[0],
                topRight = radii[1],
                bottomRight = radii[2],
                bottomLeft = radii[3],
                extension = ext,
                squircleEnabled = true,
            )
            if (bounds.left != 0f || bounds.top != 0f) {
                path.translate(bounds.topLeft)
            }
            return
        }
    }
    when (val outline = shape.createOutline(bounds.size, layoutDirection, this)) {
        is Outline.Generic -> path.addPath(outline.path, bounds.topLeft)
        is Outline.Rounded -> path.addRoundRect(outline.roundRect.translate(bounds.topLeft))
        is Outline.Rectangle -> path.addRect(outline.rect.translate(bounds.topLeft))
    }
}

/**
 * Builds an interpolated clip [Path] at [bounds]:
 * - Two rounded/rectangular endpoints interpolate corner radii and squircle extension.
 * - One custom convex/star shape and one rounded rect morph via the 64-plane support hull.
 * - Two custom shapes or multi-contour shapes switch discretely at the midpoint.
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun DrawScope.buildInterpolatedSharedClipPath(
    path: Path,
    bounds: Rect,
    startShape: Shape,
    endShape: Shape,
    startSquircleEnabled: Boolean,
    endSquircleEnabled: Boolean,
    sizeFraction: Float,
    scratch: SharedElementDrawScratch,
    startSize: Size = bounds.size,
    endSize: Size = bounds.size,
) {
    val t = sizeFraction.coerceIn(0f, 1f)
    val cornerResolution = resolveInterpolatedCornerRadiiPx(
        startShape = startShape,
        endShape = endShape,
        startSize = startSize,
        endSize = endSize,
        boundsSize = bounds.size,
        sizeFraction = t,
        layoutDirection = layoutDirection,
        density = this,
        startOut = scratch.startCornerPx,
        endOut = scratch.endCornerPx,
        out = scratch.interpolatedCornerPx,
    )
    if (cornerResolution == CornerRadiiResolution.Both) {
        val topLeft = scratch.interpolatedCornerPx[0]
        val topRight = scratch.interpolatedCornerPx[1]
        val bottomRight = scratch.interpolatedCornerPx[2]
        val bottomLeft = scratch.interpolatedCornerPx[3]
        val sameShape = startShape == endShape
        val startEvalSize = resolveCornerEvaluationSize(sameShape, startSize, bounds.size)
        val endEvalSize = resolveCornerEvaluationSize(sameShape, endSize, bounds.size)
        val startLargeCorner = exceedsHalfMinDimension(
            scratch.startCornerPx[0],
            scratch.startCornerPx[1],
            scratch.startCornerPx[2],
            scratch.startCornerPx[3],
            startEvalSize.width,
            startEvalSize.height,
        )
        val endLargeCorner = exceedsHalfMinDimension(
            scratch.endCornerPx[0],
            scratch.endCornerPx[1],
            scratch.endCornerPx[2],
            scratch.endCornerPx[3],
            endEvalSize.width,
            endEvalSize.height,
        )
        val startExt = if (startLargeCorner) SquircleDefaults.ExtensionMin else resolveCornerExtension(startShape, startSquircleEnabled)
        val endExt = if (endLargeCorner) SquircleDefaults.ExtensionMin else resolveCornerExtension(endShape, endSquircleEnabled)
        val extension = lerp(startExt, endExt, t)
        val useSquircle = hasSquircleExtension(extension) &&
            !exceedsHalfMinDimension(topLeft, topRight, bottomRight, bottomLeft, bounds.width, bounds.height)
        path.reset()
        if (useSquircle) {
            path.addSquircleRect(
                width = bounds.width,
                height = bounds.height,
                topLeft = topLeft,
                topRight = topRight,
                bottomRight = bottomRight,
                bottomLeft = bottomLeft,
                extension = extension,
                squircleEnabled = true,
            )
            if (bounds.left != 0f || bounds.top != 0f) {
                path.translate(bounds.topLeft)
            }
        } else {
            // Standard RoundRect preserves asymmetric >minDim/2 corners that addSquircleRect clamps.
            path.addRoundRect(
                RoundRect(
                    rect = bounds,
                    topLeft = CornerRadius(topLeft),
                    topRight = CornerRadius(topRight),
                    bottomRight = CornerRadius(bottomRight),
                    bottomLeft = CornerRadius(bottomLeft),
                ),
            )
        }
        return
    }

    val useStart = t < 0.5f
    if (startShape == endShape) {
        buildSharedClipPath(path, bounds, startShape, if (useStart) startSquircleEnabled else endSquircleEnabled, scratch.clipCornerPx)
        return
    }
    if (t <= MORPH_ENDPOINT_EPSILON || t >= 1f - MORPH_ENDPOINT_EPSILON) {
        val isStart = t <= MORPH_ENDPOINT_EPSILON
        buildSharedClipPath(
            path = path,
            bounds = bounds,
            shape = if (isStart) startShape else endShape,
            squircleEnabled = if (isStart) startSquircleEnabled else endSquircleEnabled,
            scratchRadii = scratch.clipCornerPx,
        )
        return
    }
    if (cornerResolution == CornerRadiiResolution.StartOnly || cornerResolution == CornerRadiiResolution.EndOnly) {
        val customIsStart = cornerResolution == CornerRadiiResolution.EndOnly
        val customShape = if (customIsStart) startShape else endShape
        val targetShape = if (customIsStart) endShape else startShape
        val targetCornersPx = if (customIsStart) scratch.endCornerPx else scratch.startCornerPx
        val targetEvalSize = if (customIsStart) endSize else startSize
        val targetSquircle = !exceedsHalfMinDimension(
            targetCornersPx[0],
            targetCornersPx[1],
            targetCornersPx[2],
            targetCornersPx[3],
            targetEvalSize.width,
            targetEvalSize.height,
        ) && hasSquircleExtension(
            resolveCornerExtension(
                shape = targetShape,
                squircleEnabled = if (customIsStart) endSquircleEnabled else startSquircleEnabled,
            ),
        )
        val morphed = scratch.shapeMorph.morphToRoundedRect(
            shape = customShape,
            sourceSize = if (customIsStart) startSize else endSize,
            boundsSize = bounds.size,
            targetCornersPx = targetCornersPx,
            targetSquircle = targetSquircle,
            fraction = if (customIsStart) t else 1f - t,
            layoutDirection = layoutDirection,
            density = this,
            outPath = path,
        )
        if (morphed) {
            if (bounds.left != 0f || bounds.top != 0f) path.translate(bounds.topLeft)
            return
        }
    }

    buildSharedClipPath(
        path = path,
        bounds = bounds,
        shape = if (useStart) startShape else endShape,
        squircleEnabled = if (useStart) startSquircleEnabled else endSquircleEnabled,
        scratchRadii = scratch.clipCornerPx,
    )
}

/**
 * Extracts physical corner radii `(topLeft, topRight, bottomRight, bottomLeft)` into [out] for
 * shapes supporting continuous corner interpolation ([RectangleShape], [RoundedCornerShape],
 * [AbsoluteRoundedCornerShape], and other [CornerBasedShape] implementations producing isotropic
 * [Outline.Rounded] or full-bounds [Outline.Rectangle]). Returns `false` immediately for cut
 * corners or arbitrary custom paths without allocating a [Path].
 */
@InternalSharedTransitionApi
fun extractInterpolatableCornerRadiiPx(
    shape: Shape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
    out: FloatArray,
): Boolean {
    when (shape) {
        RectangleShape -> {
            out[0] = 0f
            out[1] = 0f
            out[2] = 0f
            out[3] = 0f
            return true
        }

        is CutCornerShape, is AbsoluteCutCornerShape -> return false

        is RoundedCornerShape -> {
            val width = size.width
            val height = size.height
            val minDim = minOf(width, height)
            var ts = sanitizeShapeCornerPx(shape.topStart.toPx(size, density), minDim)
            var te = sanitizeShapeCornerPx(shape.topEnd.toPx(size, density), minDim)
            var be = sanitizeShapeCornerPx(shape.bottomEnd.toPx(size, density), minDim)
            var bs = sanitizeShapeCornerPx(shape.bottomStart.toPx(size, density), minDim)
            // Match Compose CornerBasedShape: normalize each vertical pair against minDimension first.
            val startSum = ts.toDouble() + bs.toDouble()
            if (startSum > minDim.toDouble() && startSum > 0.0) {
                val scale = minDim.toDouble() / startSum
                ts = (ts.toDouble() * scale).toFloat()
                bs = (bs.toDouble() * scale).toFloat()
            }
            val endSum = te.toDouble() + be.toDouble()
            if (endSum > minDim.toDouble() && endSum > 0.0) {
                val scale = minDim.toDouble() / endSum
                te = (te.toDouble() * scale).toFloat()
                be = (be.toDouble() * scale).toFloat()
            }
            val tl = if (layoutDirection == LayoutDirection.Ltr) ts else te
            val tr = if (layoutDirection == LayoutDirection.Ltr) te else ts
            val br = if (layoutDirection == LayoutDirection.Ltr) be else bs
            val bl = if (layoutDirection == LayoutDirection.Ltr) bs else be
            writeNormalizedCornerRadii(tl, tr, br, bl, width, height, out)
            return true
        }

        is AbsoluteRoundedCornerShape -> {
            val width = size.width
            val height = size.height
            val minDim = minOf(width, height)
            var tl = sanitizeShapeCornerPx(shape.topStart.toPx(size, density), minDim)
            var tr = sanitizeShapeCornerPx(shape.topEnd.toPx(size, density), minDim)
            var br = sanitizeShapeCornerPx(shape.bottomEnd.toPx(size, density), minDim)
            var bl = sanitizeShapeCornerPx(shape.bottomStart.toPx(size, density), minDim)
            val leftSum = tl.toDouble() + bl.toDouble()
            if (leftSum > minDim.toDouble() && leftSum > 0.0) {
                val scale = minDim.toDouble() / leftSum
                tl = (tl.toDouble() * scale).toFloat()
                bl = (bl.toDouble() * scale).toFloat()
            }
            val rightSum = tr.toDouble() + br.toDouble()
            if (rightSum > minDim.toDouble() && rightSum > 0.0) {
                val scale = minDim.toDouble() / rightSum
                tr = (tr.toDouble() * scale).toFloat()
                br = (br.toDouble() * scale).toFloat()
            }
            writeNormalizedCornerRadii(tl, tr, br, bl, width, height, out)
            return true
        }

        is CornerBasedShape -> {
            val width = size.width
            val height = size.height
            // Guard untrusted third-party CornerBasedShape implementations against non-positive/non-finite sizes.
            if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
                out.fill(0f)
                return true
            }
            return when (val outline = shape.createOutline(size, layoutDirection, density)) {
                is Outline.Rectangle -> {
                    val rect = outline.rect
                    if (matchesFullBounds(rect, width, height)) {
                        out.fill(0f)
                        true
                    } else {
                        false
                    }
                }

                is Outline.Rounded -> {
                    val rr = outline.roundRect
                    if (!matchesFullBounds(Rect(rr.left, rr.top, rr.right, rr.bottom), width, height) ||
                        !isIsotropicCorner(rr.topLeftCornerRadius) ||
                        !isIsotropicCorner(rr.topRightCornerRadius) ||
                        !isIsotropicCorner(rr.bottomRightCornerRadius) ||
                        !isIsotropicCorner(rr.bottomLeftCornerRadius)
                    ) {
                        false
                    } else {
                        val minDim = minOf(width, height)
                        val tl = sanitizeShapeCornerPx(rr.topLeftCornerRadius.x, minDim)
                        val tr = sanitizeShapeCornerPx(rr.topRightCornerRadius.x, minDim)
                        val br = sanitizeShapeCornerPx(rr.bottomRightCornerRadius.x, minDim)
                        val bl = sanitizeShapeCornerPx(rr.bottomLeftCornerRadius.x, minDim)
                        writeNormalizedCornerRadii(tl, tr, br, bl, width, height, out)
                        true
                    }
                }

                is Outline.Generic -> false
            }
        }

        else -> return false
    }
}

private fun matchesFullBounds(rect: Rect, width: Float, height: Float): Boolean = kotlin.math.abs(rect.left) <= 0.5f &&
    kotlin.math.abs(rect.top) <= 0.5f &&
    kotlin.math.abs(rect.right - width) <= 0.5f &&
    kotlin.math.abs(rect.bottom - height) <= 0.5f

private fun isIsotropicCorner(radius: CornerRadius): Boolean = kotlin.math.abs(radius.x - radius.y) <= 0.5f

/** Returns `true` when any corner exceeds half the short side so callers bypass `addSquircleRect` clamping. */
@InternalSharedTransitionApi
fun exceedsHalfMinDimension(
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
    width: Float,
    height: Float,
): Boolean = maxOf(tl, tr, br, bl) > minOf(width, height) * 0.5f + 0.5f

/** Scales adjacent overflowing corner radii proportionally per Skia/Compose `RoundRect` rules. */
private fun writeNormalizedCornerRadii(
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
    width: Float,
    height: Float,
    out: FloatArray,
) {
    val w = width.toDouble()
    val h = height.toDouble()
    var scale = 1.0
    val topSum = tl.toDouble() + tr.toDouble()
    val bottomSum = bl.toDouble() + br.toDouble()
    val leftSum = tl.toDouble() + bl.toDouble()
    val rightSum = tr.toDouble() + br.toDouble()
    if (topSum > w && topSum > 0.0) scale = minOf(scale, w / topSum)
    if (bottomSum > w && bottomSum > 0.0) scale = minOf(scale, w / bottomSum)
    if (leftSum > h && leftSum > 0.0) scale = minOf(scale, h / leftSum)
    if (rightSum > h && rightSum > 0.0) scale = minOf(scale, h / rightSum)
    out[0] = (tl.toDouble() * scale).toFloat()
    out[1] = (tr.toDouble() * scale).toFloat()
    out[2] = (br.toDouble() * scale).toFloat()
    out[3] = (bl.toDouble() * scale).toFloat()
}

private val FullPercentRoundedShape = RoundedCornerShape(100)
private val AbsoluteCircleShape = AbsoluteRoundedCornerShape(50)
private val FullPercentAbsoluteRoundedShape = AbsoluteRoundedCornerShape(100)

/**
 * Resolves the squircle extension factor for an interpolatable rounded endpoint: returns
 * [SquircleDefaults.Extension] when [squircleEnabled] is `true` except for full circles/capsules
 * and cut corners, which stay at [SquircleDefaults.ExtensionMin].
 */
@InternalSharedTransitionApi
fun resolveCornerExtension(
    shape: Shape,
    squircleEnabled: Boolean,
): Float {
    if (!squircleEnabled ||
        shape == CircleShape ||
        shape == FullPercentRoundedShape ||
        shape == AbsoluteCircleShape ||
        shape == FullPercentAbsoluteRoundedShape
    ) {
        return SquircleDefaults.ExtensionMin
    }
    return when (shape) {
        is CutCornerShape, is AbsoluteCutCornerShape -> SquircleDefaults.ExtensionMin
        is RoundedCornerShape, is AbsoluteRoundedCornerShape, is CornerBasedShape -> SquircleDefaults.Extension
        else -> SquircleDefaults.ExtensionMin
    }
}

private fun sanitizeShapeCornerPx(rawPx: Float, minDim: Float): Float = when {
    rawPx.isNaN() || rawPx <= 0f -> 0f
    !rawPx.isFinite() -> minDim
    else -> rawPx
}

private fun isNonRectangularShape(shape: Shape?): Boolean = shape != null && shape !== RectangleShape

@InternalSharedTransitionApi
const val SQUIRCLE_EXTENSION_EPSILON: Float = 1e-4f

/** Returns true when [extension] exceeds the minimum squircle activation threshold. */
@InternalSharedTransitionApi
fun hasSquircleExtension(extension: Float): Boolean = extension > SquircleDefaults.ExtensionMin + SQUIRCLE_EXTENSION_EPSILON

internal typealias SharedLayerDrawer = DrawScope.(
    layer: GraphicsLayer,
    destRect: Rect,
    alpha: Float,
    offset: Offset,
    extraScale: Float,
    alphaPaint: Paint,
) -> Unit

@OptIn(InternalSharedTransitionApi::class)
private class SharedCompositeScopeImpl(
    private val drawScope: DrawScope,
    private val localRect: Rect,
    private val sourceLayer: GraphicsLayer?,
    private val targetLayer: GraphicsLayer?,
    private val alphaPaint: Paint,
    private val drawLayerInRect: SharedLayerDrawer,
) : SharedCompositeScope,
    SharedRotatedCompositeScope {
    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        val layer = sourceLayer ?: return
        drawScope.drawLayerInRect(layer, localRect, alpha, offset, scale, alphaPaint)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        val layer = targetLayer ?: return
        drawScope.drawLayerInRect(layer, localRect, alpha, offset, scale, alphaPaint)
    }

    override fun drawTargetPreRotated(
        preRotationDegrees: Float,
        swapDimensions: Boolean,
        alpha: Float,
        offset: Offset,
        scale: Float,
    ) {
        val layer = targetLayer ?: return
        val cx = localRect.width / 2f
        val cy = localRect.height / 2f
        val targetRect = if (swapDimensions) {
            Rect(
                left = cx - localRect.height / 2f,
                top = cy - localRect.width / 2f,
                right = cx + localRect.height / 2f,
                bottom = cy + localRect.width / 2f,
            )
        } else {
            localRect
        }
        drawScope.withTransform({
            if (offset != Offset.Zero) {
                translate(left = offset.x, top = offset.y)
            }
            if (preRotationDegrees != 0f) {
                rotate(degrees = preRotationDegrees, pivot = Offset(cx, cy))
            }
        }) {
            drawLayerInRect(layer, targetRect, alpha, Offset.Zero, scale, alphaPaint)
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
internal class SharedContentScopeImpl(
    private val drawScope: DrawScope,
    private val sessionId: Any,
    private val sharedKey: Any,
    override val destRect: Rect,
    override val startBounds: Rect,
    override val endBounds: Rect,
    override val silhouettePath: Path,
    override val progress: Float,
    override val scaleMode: SharedElementScaleMode,
    private val sourceLayer: GraphicsLayer?,
    private val targetLayer: GraphicsLayer?,
    private val allocator: SharedLayerAllocator<GraphicsLayer>,
    private val scratch: SharedElementDrawScratch,
    private val compositeBackgroundColor: Color = Color.Unspecified,
    private val drawLayerInRect: SharedLayerDrawer,
) : SharedContentScope,
    SharedContentScratchProvider {
    override val scratchTransitionPath: Path get() = scratch.transitionPath
    override val scratchLayerPaint: Paint get() = scratch.layerPaint
    override val scratchLocalSilhouettePath: Path get() = scratch.decoratedSilhouettePath

    override fun withDecoratorCompositeLayer(
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        withCompositeLayerInternal(
            clipToSilhouette = false,
            outsetPx = 0f,
            includeBackground = false,
            configure = configure,
            recordContent = recordContent,
        )
    }

    override fun drawNestedCompositeLayer(
        targetDrawScope: DrawScope,
        localRect: Rect,
        localSilhouettePath: Path?,
        clipToSilhouette: Boolean,
        outsetPx: Float,
        includeBackground: Boolean,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ): Boolean {
        targetDrawScope.recordAndDrawNestedCompositeLayer(
            localRect = localRect,
            localSilhouettePath = localSilhouettePath,
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            backgroundColor = if (includeBackground) compositeBackgroundColor else Color.Unspecified,
            acquireLayer = { scratch.acquireCompositeLayer(sessionId, sharedKey, allocator) },
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
        return true
    }

    override fun withObliqueCompositeLayer(
        pivot: TransformOrigin,
        preRotateDegrees: Float,
        clipToSilhouette: Boolean,
        configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        drawScope.recordAndDrawObliqueCompositeLayer(
            rect = destRect,
            silhouettePath = silhouettePath,
            silhouetteOffset = Offset(-destRect.left, -destRect.top),
            localClipPathScratch = scratch.localClipPath,
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            backgroundColor = compositeBackgroundColor,
            acquireLayer = { scratch.acquireCompositeLayer(sessionId, sharedKey, allocator) },
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
    }

    override fun drawNestedObliqueCompositeLayer(
        targetDrawScope: DrawScope,
        localRect: Rect,
        localSilhouettePath: Path?,
        pivot: TransformOrigin,
        preRotateDegrees: Float,
        clipToSilhouette: Boolean,
        includeBackground: Boolean,
        configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ): Boolean {
        targetDrawScope.recordAndDrawObliqueCompositeLayer(
            rect = localRect,
            silhouettePath = localSilhouettePath,
            silhouetteOffset = Offset.Zero,
            localClipPathScratch = scratch.localClipPath,
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            backgroundColor = if (includeBackground) compositeBackgroundColor else Color.Unspecified,
            acquireLayer = { scratch.acquireCompositeLayer(sessionId, sharedKey, allocator) },
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
        return true
    }

    override val hasSource: Boolean
        get() = sourceLayer != null && !sourceLayer.isReleased

    override val hasTarget: Boolean
        get() = targetLayer != null && !targetLayer.isReleased

    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        val layer = sourceLayer ?: return
        drawScope.drawLayerInRect(layer, destRect, alpha, offset, scale, scratch.alphaPaint)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        val layer = targetLayer ?: return
        drawScope.drawLayerInRect(layer, destRect, alpha, offset, scale, scratch.alphaPaint)
    }

    override fun withCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        withCompositeLayerInternal(
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            includeBackground = true,
            configure = configure,
            recordContent = recordContent,
        )
    }

    private fun withCompositeLayerInternal(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        includeBackground: Boolean,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        drawScope.recordAndDrawRootCompositeLayer(
            destRect = destRect,
            silhouettePath = silhouettePath,
            localClipPathScratch = scratch.localClipPath,
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            backgroundColor = if (includeBackground) compositeBackgroundColor else Color.Unspecified,
            acquireLayer = { scratch.acquireCompositeLayer(sessionId, sharedKey, allocator) },
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
    }

    private fun createCompositeScope(scope: DrawScope, localRect: Rect): SharedCompositeScope = SharedCompositeScopeImpl(
        drawScope = scope,
        localRect = localRect,
        sourceLayer = sourceLayer,
        targetLayer = targetLayer,
        alphaPaint = scratch.alphaPaint,
        drawLayerInRect = drawLayerInRect,
    )
}

private fun DrawScope.drawScaledLayer(
    layer: GraphicsLayer,
    destRect: Rect,
    alpha: Float,
    offset: Offset,
    extraScale: Float,
    scaleMode: SharedElementScaleMode,
    alphaPaint: Paint,
) {
    if (alpha <= 0.001f || extraScale <= 0f || layer.isReleased) return
    val srcW = layer.size.width.toFloat()
    val srcH = layer.size.height.toFloat()
    if (srcW <= 0f || srcH <= 0f) return

    val baseScale = when (scaleMode) {
        SharedElementScaleMode.Crop, SharedElementScaleMode.Warp -> maxOf(destRect.width / srcW, destRect.height / srcH)
        SharedElementScaleMode.Fit -> minOf(destRect.width / srcW, destRect.height / srcH)
    }
    val scale = baseScale * extraScale
    val drawLeft = destRect.left + offset.x + (destRect.width - srcW * scale) / 2f
    val drawTop = destRect.top + offset.y + (destRect.height - srcH * scale) / 2f

    if (alpha >= 0.999f) {
        withTransform({
            translate(left = drawLeft, top = drawTop)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            drawLayer(layer)
        }
    } else {
        alphaPaint.alpha = alpha
        val canvas = drawContext.canvas
        val saveBounds = if (offset == Offset.Zero) destRect else destRect.translate(offset)
        canvas.saveLayer(saveBounds, alphaPaint)
        try {
            withTransform({
                translate(left = drawLeft, top = drawTop)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawLayer(layer)
            }
        } finally {
            canvas.restore()
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
internal fun DrawScope.tryDrawWarpedFlightLayer(
    sessionId: Any,
    layer: GraphicsLayer,
    sharedKey: Any,
    isSource: Boolean,
    destRect: Rect,
    endpointShape: Shape,
    startShape: Shape,
    endShape: Shape,
    startSize: Size = destRect.size,
    endSize: Size = destRect.size,
    sizeFraction: Float,
    alpha: Float,
    offset: Offset,
    extraScale: Float,
    cutoutPath: Path?,
    allocator: SharedLayerAllocator<GraphicsLayer>,
    scratch: SharedElementDrawScratch,
): Boolean {
    val sameShape = startShape == endShape
    val srcSize = Size(layer.size.width.toFloat(), layer.size.height.toFloat())
    val srcR = minCornerRadiusPx(endpointShape, srcSize, scratch.warpCornerPx)
    val startDstR = minCornerRadiusPx(startShape, resolveCornerEvaluationSize(sameShape, startSize, destRect.size), scratch.warpCornerPx)
    val endDstR = minCornerRadiusPx(endShape, resolveCornerEvaluationSize(sameShape, endSize, destRect.size), scratch.warpCornerPx)
    val dstR = lerp(startDstR, endDstR, sizeFraction.coerceIn(0f, 1f))
    val warpLayer = scratch.acquireWarpLayer(sessionId, sharedKey, isSource, allocator)
    return drawWarpedLayer(
        layer = layer,
        warpLayer = warpLayer,
        warpEffect = scratch.sourceWarpEffect,
        destRect = destRect,
        srcRadiusPx = srcR,
        dstRadiusPx = dstR,
        alpha = alpha,
        offset = offset,
        extraScale = extraScale,
        cutoutPath = cutoutPath,
    )
}

internal enum class CornerRadiiResolution {
    Both,
    StartOnly,
    EndOnly,
    Neither,
}

/**
 * Chooses the corner evaluation size: same-shape flights (e.g. `CircleShape <-> CircleShape`)
 * evaluate against live [boundsSize] to preserve proportions, while cross-shape flights evaluate
 * against resting [endpointSize] so a small circle expanding to a large rect does not overshoot mid-flight.
 */
internal fun resolveCornerEvaluationSize(
    sameShape: Boolean,
    endpointSize: Size,
    boundsSize: Size,
): Size = if (sameShape || endpointSize.width <= 0f || endpointSize.height <= 0f) {
    boundsSize
} else {
    endpointSize
}

/**
 * Resolves and interpolates endpoint corner radii: writes interpolated radii into [out] for
 * [CornerRadiiResolution.Both], or preserves the single rounded side in [startOut]/[endOut] for custom morphing.
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun resolveInterpolatedCornerRadiiPx(
    startShape: Shape,
    endShape: Shape,
    startSize: Size,
    endSize: Size,
    boundsSize: Size,
    sizeFraction: Float,
    layoutDirection: LayoutDirection,
    density: Density,
    startOut: FloatArray,
    endOut: FloatArray,
    out: FloatArray,
): CornerRadiiResolution {
    val t = sizeFraction.coerceIn(0f, 1f)
    val sameShape = startShape == endShape
    val startResolved = extractInterpolatableCornerRadiiPx(
        shape = startShape,
        size = resolveCornerEvaluationSize(sameShape, startSize, boundsSize),
        layoutDirection = layoutDirection,
        density = density,
        out = startOut,
    )
    val endResolved = extractInterpolatableCornerRadiiPx(
        shape = endShape,
        size = resolveCornerEvaluationSize(sameShape, endSize, boundsSize),
        layoutDirection = layoutDirection,
        density = density,
        out = endOut,
    )
    return when {
        startResolved && endResolved -> {
            for (i in 0..3) {
                out[i] = lerp(startOut[i], endOut[i], t).coerceAtLeast(0f)
            }
            CornerRadiiResolution.Both
        }

        startResolved -> CornerRadiiResolution.StartOnly

        endResolved -> CornerRadiiResolution.EndOnly

        else -> CornerRadiiResolution.Neither
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.minCornerRadiusPx(
    shape: Shape,
    size: Size,
    out: FloatArray,
): Float {
    if (!extractInterpolatableCornerRadiiPx(shape, size, layoutDirection, this, out)) return 0f
    return minOf(out[0], out[1], out[2], out[3])
}
