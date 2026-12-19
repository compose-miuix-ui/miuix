// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.sharedtransition.RemeasureToBoundsImpl
import top.yukonga.miuix.kmp.sharedtransition.ScaleToBoundsImpl
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.WarpToBoundsImpl
import top.yukonga.miuix.kmp.sharedtransition.computeAlignedScaledLayerPlacement
import top.yukonga.miuix.kmp.sharedtransition.computeQuarterTurnCardRect
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedBoundsContainerColor
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFrame
import top.yukonga.miuix.kmp.sharedtransition.requiresTransposedBounds
import kotlin.math.abs

/**
 * Renders one `Modifier.sharedBounds` flight frame inside the host overlay:
 * 1. Clips to the interpolated rounded/squircle or custom silhouette.
 * 2. Fills the interpolated container background color when specified on either endpoint.
 * 3. Blends source and target layers according to `SharedBoundsSpec` fade windows,
 *    `contentTransition`, and [SharedBoundsResizeMode].
 */
@OptIn(InternalSharedTransitionApi::class)
internal fun DrawScope.drawSharedBoundsFlight(
    session: SharedTransitionSession,
    flight: SharedElementFlight<GraphicsLayer>,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    hostSize: IntSize,
    progress: Float,
    scratch: SharedElementDrawScratch,
) {
    val sessionId = session.sessionId
    val allocator = coordinator.allocator
    val boundsConfig = flight.boundsConfig ?: return
    val startBounds = flight.resolveStartBounds() ?: return
    val endBounds = flight.upperHandle.boundsInHost?.takeIf(::isValidRect) ?: return
    val sourceLayer = flight.resolveSourceLayer(allocator)
    val targetLayer = flight.resolveTargetLayer(allocator)
    val startColor = flight.resolveStartContainerColor()
    val endColor = flight.resolveEndContainerColor()
    if (isFlightMissingActiveEndpointLayer(flight, sourceLayer, targetLayer, progress)) {
        coordinator.markOverlayMissedFlight(flight)
        return
    }
    if (sourceLayer == null && targetLayer == null && !startColor.isSpecified && !endColor.isSpecified) {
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

    val contentTransition = boundsConfig.spec.contentTransition
    val isQuarterTurn = contentTransition.requiresTransposedBounds() && sourceLayer != null && targetLayer != null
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

    val sourceCutouts = if (sourceLayer != null) {
        coordinator.activeCutoutsForSession(
            session = session,
            scopeKey = flight.lowerScopeKey,
            containerBoundsInHost = startBounds,
            hostSize = hostSize,
            excludeKey = flight.sharedKey,
            minNestingDepth = flight.nestingDepth + 1,
        )
    } else {
        emptyList()
    }
    val targetCutouts = if (targetLayer != null) {
        coordinator.activeCutoutsForSession(
            session = session,
            scopeKey = flight.upperScopeKey,
            containerBoundsInHost = endBounds,
            hostSize = hostSize,
            excludeKey = flight.sharedKey,
            minNestingDepth = flight.nestingDepth + 1,
        )
    } else {
        emptyList()
    }

    val fillColor = evaluateSharedBoundsContainerColor(startColor, endColor, frame.sizeFraction)
    val resizeMode = boundsConfig.spec.resizeMode

    val drawEndpointLayer: SharedLayerDrawer = { layer, targetRect, alpha, offset, extraScale, alphaPaint ->
        val isSource = layer === sourceLayer
        drawSharedBoundsLayer(
            sessionId = sessionId,
            layer = layer,
            sharedKey = flight.sharedKey,
            isSource = isSource,
            destRect = targetRect,
            alpha = alpha,
            offset = offset,
            extraScale = extraScale,
            resizeMode = resizeMode,
            endpointBounds = if (isSource) startBounds else endBounds,
            startSize = startBounds.size,
            endSize = endBounds.size,
            startShape = startShape,
            endShape = endShape,
            sizeFraction = frame.sizeFraction,
            cutouts = if (isSource) sourceCutouts else targetCutouts,
            allocator = allocator,
            scratch = scratch,
            alphaPaint = alphaPaint,
        )
    }

    if (sourceLayer == null && targetLayer == null) {
        if (fillColor.isSpecified && fillColor.alpha > 0.001f) {
            clipPath(scratch.clipPath) {
                drawRect(
                    color = fillColor,
                    topLeft = rect.topLeft,
                    size = rect.size,
                )
            }
        }
        return
    }

    val scaleMode = when (resizeMode) {
        is ScaleToBoundsImpl -> when (resizeMode.contentScale) {
            ContentScale.Fit -> SharedElementScaleMode.Fit
            else -> SharedElementScaleMode.Crop
        }

        WarpToBoundsImpl -> SharedElementScaleMode.Warp

        RemeasureToBoundsImpl -> SharedElementScaleMode.Crop
    }
    val useSelfComposite = !contentTransition.clipExternally && sourceLayer != null && targetLayer != null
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
        compositeBackgroundColor = if (useSelfComposite) fillColor else Color.Unspecified,
        drawLayerInRect = drawEndpointLayer,
    )
    if (useSelfComposite) {
        with(contentTransition) {
            drawContent(contentScope)
        }
    } else {
        clipPath(scratch.clipPath) {
            if (fillColor.isSpecified && fillColor.alpha > 0.001f) {
                drawRect(
                    color = fillColor,
                    topLeft = rect.topLeft,
                    size = rect.size,
                )
            }
            with(contentTransition) {
                drawContent(contentScope)
            }
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawSharedBoundsLayer(
    sessionId: Any,
    layer: GraphicsLayer,
    sharedKey: Any,
    isSource: Boolean,
    destRect: Rect,
    alpha: Float,
    offset: Offset,
    extraScale: Float,
    resizeMode: SharedBoundsResizeMode,
    endpointBounds: Rect,
    startSize: Size,
    endSize: Size,
    startShape: Shape,
    endShape: Shape,
    sizeFraction: Float,
    cutouts: List<SharedElementCutout>,
    allocator: SharedLayerAllocator<GraphicsLayer>,
    scratch: SharedElementDrawScratch,
    alphaPaint: Paint,
) {
    if (alpha <= 0.001f || extraScale <= 0f || layer.isReleased) return
    val srcW = layer.size.width.toFloat()
    val srcH = layer.size.height.toFloat()
    if (srcW <= 0f || srcH <= 0f) return

    val drawLeft: Float
    val drawTop: Float
    val scaleX: Float
    val scaleY: Float
    var isLiveRemeasureLayer = false
    when (resizeMode) {
        is ScaleToBoundsImpl -> {
            val placement = computeAlignedScaledLayerPlacement(
                destRect = destRect,
                layerSize = Size(srcW, srcH),
                contentScale = resizeMode.contentScale,
                alignment = resizeMode.alignment,
                layoutDirection = layoutDirection,
                extraScale = extraScale,
            )
            drawLeft = placement.topLeft.x + offset.x
            drawTop = placement.topLeft.y + offset.y
            scaleX = placement.scaleX
            scaleY = placement.scaleY
        }

        WarpToBoundsImpl -> {
            val hasWarpCutout = cutouts.isNotEmpty() &&
                buildBoundsLayerCutoutPath(cutouts, endpointBounds, srcW, srcH, scratch)
            if (tryDrawWarpedFlightLayer(
                    sessionId = sessionId,
                    layer = layer,
                    sharedKey = sharedKey,
                    isSource = isSource,
                    destRect = destRect,
                    endpointShape = if (isSource) startShape else endShape,
                    startShape = startShape,
                    endShape = endShape,
                    startSize = startSize,
                    endSize = endSize,
                    sizeFraction = sizeFraction,
                    alpha = alpha,
                    offset = offset,
                    extraScale = extraScale,
                    cutoutPath = if (hasWarpCutout) scratch.cutoutPath else null,
                    allocator = allocator,
                    scratch = scratch,
                )
            ) {
                return
            }
            val placement = computeAlignedScaledLayerPlacement(
                destRect = destRect,
                layerSize = Size(srcW, srcH),
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                layoutDirection = layoutDirection,
                extraScale = extraScale,
            )
            drawLeft = placement.topLeft.x + offset.x
            drawTop = placement.topLeft.y + offset.y
            scaleX = placement.scaleX
            scaleY = placement.scaleY
        }

        RemeasureToBoundsImpl -> {
            val matchesLiveBounds = abs(srcW - destRect.width) <= 2f && abs(srcH - destRect.height) <= 2f
            if (matchesLiveBounds) {
                isLiveRemeasureLayer = true
                scaleX = extraScale
                scaleY = extraScale
                drawLeft = destRect.left + offset.x + (destRect.width - srcW * scaleX) / 2f
                drawTop = destRect.top + offset.y + (destRect.height - srcH * scaleY) / 2f
            } else {
                val placement = computeAlignedScaledLayerPlacement(
                    destRect = destRect,
                    layerSize = Size(srcW, srcH),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopStart,
                    layoutDirection = layoutDirection,
                    extraScale = extraScale,
                )
                drawLeft = placement.topLeft.x + offset.x
                drawTop = placement.topLeft.y + offset.y
                scaleX = placement.scaleX
                scaleY = placement.scaleY
            }
        }
    }
    if (scaleX <= 0f || scaleY <= 0f) return

    val hasCutout = !isLiveRemeasureLayer &&
        cutouts.isNotEmpty() &&
        buildBoundsLayerCutoutPath(
            cutouts = cutouts,
            containerBoundsInHost = endpointBounds,
            layerWidth = srcW,
            layerHeight = srcH,
            scratch = scratch,
        )

    if (alpha >= 0.999f) {
        withTransform({
            translate(left = drawLeft, top = drawTop)
            if (scaleX != 1f || scaleY != 1f) {
                scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
            }
        }) {
            if (hasCutout) {
                clipPath(scratch.cutoutPath, clipOp = ClipOp.Difference) { drawLayer(layer) }
            } else {
                drawLayer(layer)
            }
        }
    } else {
        alphaPaint.alpha = alpha
        val canvas = drawContext.canvas
        val saveBounds = if (offset == Offset.Zero) destRect else destRect.translate(offset)
        canvas.saveLayer(saveBounds, alphaPaint)
        try {
            withTransform({
                translate(left = drawLeft, top = drawTop)
                if (scaleX != 1f || scaleY != 1f) {
                    scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
                }
            }) {
                if (hasCutout) {
                    clipPath(scratch.cutoutPath, clipOp = ClipOp.Difference) { drawLayer(layer) }
                } else {
                    drawLayer(layer)
                }
            }
        } finally {
            canvas.restore()
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.buildBoundsLayerCutoutPath(
    cutouts: List<SharedElementCutout>,
    containerBoundsInHost: Rect,
    layerWidth: Float,
    layerHeight: Float,
    scratch: SharedElementDrawScratch,
): Boolean = buildSharedLayerCutoutPath(
    cutouts = cutouts,
    containerBoundsInHost = containerBoundsInHost,
    layerWidth = layerWidth,
    layerHeight = layerHeight,
    outPath = scratch.cutoutPath,
    singleCutoutScratch = scratch.singleCutoutPath,
    cornerRadiiScratch = scratch.clipCornerPx,
)

/**
 * Projects nested shared-element [cutouts] from host space into a container layer's pixel space
 * and unions their clip paths into [outPath] for `ClipOp.Difference` punching.
 */
@InternalSharedTransitionApi
fun DrawScope.buildSharedLayerCutoutPath(
    cutouts: List<SharedElementCutout>,
    containerBoundsInHost: Rect,
    layerWidth: Float,
    layerHeight: Float,
    outPath: Path,
    singleCutoutScratch: Path,
    cornerRadiiScratch: FloatArray,
): Boolean {
    if (cutouts.isEmpty() || containerBoundsInHost.width <= 0f || containerBoundsInHost.height <= 0f) return false
    val scaleX = layerWidth / containerBoundsInHost.width
    val scaleY = layerHeight / containerBoundsInHost.height
    outPath.reset()
    var added = false
    for (i in cutouts.indices) {
        val cutout = cutouts[i]
        val localChild = Rect(
            left = (cutout.boundsInHost.left - containerBoundsInHost.left) * scaleX,
            top = (cutout.boundsInHost.top - containerBoundsInHost.top) * scaleY,
            right = (cutout.boundsInHost.right - containerBoundsInHost.left) * scaleX,
            bottom = (cutout.boundsInHost.bottom - containerBoundsInHost.top) * scaleY,
        )
        if (localChild.width <= 0.5f || localChild.height <= 0.5f) continue
        buildSharedClipPath(
            path = singleCutoutScratch,
            bounds = localChild,
            shape = cutout.shape,
            squircleEnabled = cutout.squircleEnabled,
            scratchRadii = cornerRadiiScratch,
        )
        outPath.addPath(singleCutoutScratch)
        added = true
    }
    return added
}
