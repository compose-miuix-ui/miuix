// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsContext
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.nav.core.LiveNavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavSourceDrawing
import top.yukonga.miuix.kmp.nav.transition.NavTransitionAnchor
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.computeQuarterTurnCardRect
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedSourceOutline
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedSourceWarpEffect
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.buildSharedClipPath
import top.yukonga.miuix.kmp.sharedtransition.internal.buildSharedLayerCutoutPath
import top.yukonga.miuix.kmp.sharedtransition.internal.drawWarpedLayer
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.requiresTransposedBounds
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** The entry's own layer renders both the moving container and the settled page. */
@OptIn(InternalSharedTransitionApi::class)
internal class NavExpandRenderer(
    private val transition: NavExpandTransition,
    initialScope: NavTransitionScope,
    private val anchor: NavTransitionAnchor?,
    private val sharedElements: SharedTransitionCoordinator<GraphicsLayer>? = null,
    private val graphicsContext: GraphicsContext? = null,
    private val sharedSessionId: Any? = null,
) : NavEntryRenderer {
    private var scope by mutableStateOf(initialScope)
    private var exitAcknowledged by mutableStateOf(false)
    private val sourceOutline = SharedSourceOutline()
    private val alphaPaint = Paint()
    private val layerPaint = Paint()
    private val cutoutPath = Path()
    private val singleCutoutPath = Path()
    private val silhouettePath = Path()
    private val localClipPath = Path()
    private val transitionPath = Path()
    private val decoratedSilhouettePath = Path()
    private val outlineMorph by lazy(LazyThreadSafetyMode.NONE) { NavOutlineMorph() }
    private val sourceWarpEffect by lazy(LazyThreadSafetyMode.NONE) { SharedSourceWarpEffect() }
    private val sourceCornerPx = FloatArray(4)
    private var targetLayer: GraphicsLayer? = null
    private val compositeLayers = ArrayList<GraphicsLayer>(2)
    private var compositeLayerCursor = 0
    private var sourceWarpLayer: GraphicsLayer? = null

    override val retainEntry: Boolean
        get() = scope.relativeDepth <= -1f && !exitAcknowledged

    fun update(scope: NavTransitionScope) {
        this.scope = scope
    }

    /** Releases lazily allocated offscreen layers used when rendering a content transition. */
    fun releaseLayers() {
        val ctx = graphicsContext ?: return
        targetLayer?.let {
            if (!it.isReleased) ctx.releaseGraphicsLayer(it)
            targetLayer = null
        }
        for (i in compositeLayers.indices) {
            val layer = compositeLayers[i]
            if (!layer.isReleased) ctx.releaseGraphicsLayer(layer)
        }
        compositeLayers.clear()
        compositeLayerCursor = 0
        sourceWarpLayer?.let {
            if (!it.isReleased) ctx.releaseGraphicsLayer(it)
            sourceWarpLayer = null
        }
    }

    override fun GraphicsLayerScope.transformPage() {
        val d = scope.relativeDepth
        if (d < 0f) {
            alpha = if (transition.effectiveContentTransition(anchor) != null) {
                1f
            } else {
                navExpandFraction(navExpandProgress(1f + d), 0f, 0.92f)
            }
        }
    }

    override fun drawContent(scope: ContentDrawScope) {
        val live = this.scope
        val d = live.relativeDepth
        // Covered pages never participate in their own expansion. At the page endpoint this
        // is already the real content, in the same layer and coordinate space as every frame.
        if (d >= 0f) {
            scope.drawContent()
            return
        }
        // The source node reads this same depth and draws in place in this very frame.
        if (d <= -1f || live.layoutSize.width <= 0 || live.layoutSize.height <= 0) return
        val frame = transition.frame(live)
        val progress = frame.progress
        if (progress <= 0f) return
        if (frame.scale <= 0f || frame.bounds.isEmpty) return
        val contentTransition = transition.effectiveContentTransition(anchor)
        if (contentTransition != null) {
            drawWithContentTransition(scope, live, frame, contentTransition)
            return
        }
        // Draw the source inside its expanded silhouette when a custom content transition is active.
        with(scope) {
            val revealSize = Size(frame.bounds.width / frame.scale, frame.bounds.height / frame.scale)
            val containerOrigin = Offset((size.width - revealSize.width) / 2f, 0f)
            val containerBounds = Rect(containerOrigin, revealSize)
            val source = anchor?.source
            val sourceAvailable = source == null || (source.hasLivePlacement && frame.sourceVisible)
            val alpha = if (frame.hasSource && sourceAvailable) 1f else navExpandFraction(progress, 0f, 0.25f)
            withAlpha(alpha, containerBounds) {
                val anchorColor = anchor?.containerColor ?: Color.Unspecified
                val targetColor = navExpansionContainerColor(transition.containerColor(), anchorColor)
                val sourceColor = navExpansionContainerColor(anchorColor, targetColor)
                val hasTargetFill = targetColor.isOpaqueContainerColor()
                val hasSourceFill = sourceColor.isOpaqueContainerColor()
                val sourceCover = if (frame.hasSource) navExpandFraction(progress, 0f, SOURCE_COVER_END) else 1f
                if (hasTargetFill && hasSourceFill) {
                    // Both ends are opaque: keep the growing surface equal to the source background
                    // until covered, then blend to the destination surface color.
                    val surfaceColor = if (!frame.hasSource) {
                        targetColor
                    } else {
                        androidx.compose.ui.graphics.lerp(sourceColor, targetColor, navExpandFraction(progress, SOURCE_COVER_END, 0.8f))
                    }
                    drawRect(
                        surfaceColor,
                        topLeft = containerOrigin,
                        size = revealSize,
                    )
                    if (sourceCover < 1f) {
                        drawSource(frame, containerOrigin)
                        drawRect(surfaceColor, topLeft = containerOrigin, size = revealSize, alpha = sourceCover)
                    }
                } else {
                    // At least one end opted into transparency: fade out the source (with its own
                    // opaque fill if any) and only fade in an opaque destination fill progressively.
                    if (sourceCover < 1f) {
                        withAlpha(1f - sourceCover, containerBounds) {
                            if (hasSourceFill) {
                                drawRect(sourceColor, topLeft = containerOrigin, size = revealSize)
                            }
                            drawSource(frame, containerOrigin)
                        }
                    }
                    if (hasTargetFill && sourceCover > 0f) {
                        drawRect(targetColor, topLeft = containerOrigin, size = revealSize, alpha = sourceCover)
                    }
                }
                // Reveal the page through the container-colour veil while the source fades below.
                scope.drawContent()
            }
        }
    }

    /** Renders the expanding container using a pluggable [SharedContentTransition]. */
    private fun drawWithContentTransition(
        scope: ContentDrawScope,
        live: NavTransitionScope,
        frame: NavExpandFrame,
        contentTransition: SharedContentTransition,
    ) {
        val revealSize = Size(frame.bounds.width / frame.scale, frame.bounds.height / frame.scale)
        val containerOrigin = Offset((scope.size.width - revealSize.width) / 2f, 0f)
        val containerBounds = Rect(containerOrigin, revealSize)
        val source = anchor?.source
        val sourceAvailable = source == null || (source.hasLivePlacement && frame.sourceVisible)
        val sourceLayer = source?.layer?.takeIf { !it.isReleased && it.size.width > 0 && it.size.height > 0 }
        val hasSource = frame.hasSource && sourceAvailable && sourceLayer != null
        val alpha = if (frame.hasSource && sourceAvailable) 1f else navExpandFraction(frame.progress, 0f, 0.25f)
        val anchorColor = anchor?.containerColor ?: Color.Unspecified
        val targetSurfaceColor = navExpansionContainerColor(transition.containerColor(), anchorColor)
        val sourceColor = navExpansionContainerColor(anchorColor, targetSurfaceColor)

        val widthPx = revealSize.width.roundToInt().coerceAtLeast(1)
        val heightPx = revealSize.height.roundToInt().coerceAtLeast(1)
        val needsTargetLayer = contentTransition.requiresTargetLayer || !hasSource
        val recordedTarget = if (needsTargetLayer) {
            acquireTargetLayer()?.also { layer ->
                with(scope) {
                    layer.record(size = IntSize(widthPx, heightPx)) {
                        if (targetSurfaceColor.isOpaqueContainerColor()) {
                            drawRect(targetSurfaceColor, topLeft = Offset.Zero, size = revealSize)
                        }
                        scope.withTransform({ translate(-containerOrigin.x, -containerOrigin.y) }) {
                            scope.drawContent()
                        }
                    }
                }
            }
        } else {
            null
        }
        if (needsTargetLayer && recordedTarget == null) {
            with(scope) {
                withAlpha(alpha, containerBounds) {
                    if (targetSurfaceColor.isOpaqueContainerColor()) {
                        drawRect(targetSurfaceColor, topLeft = containerOrigin, size = revealSize)
                    }
                    scope.drawContent()
                }
            }
            return
        }

        val viewport = Rect(0f, 0f, live.layoutSize.width.toFloat(), live.layoutSize.height.toFloat())
        val isQuarterTurn = contentTransition.requiresTransposedBounds() && hasSource
        val effectiveBounds = if (isQuarterTurn) {
            val startLocalSize = Size(frame.origin.width / frame.scale, frame.origin.height / frame.scale)
            val endLocalSize = Size(viewport.width / frame.scale, viewport.height / frame.scale)
            computeQuarterTurnCardRect(containerBounds, startLocalSize, endLocalSize, frame.progress)
        } else {
            containerBounds
        }
        if (isQuarterTurn) {
            val squircleEnabled = (live as? LiveNavTransitionScope)?.squircleEnabled == true
            val radiusPx = (frame.cornerRadius / frame.scale).coerceAtLeast(0f)
            scope.buildSharedClipPath(
                path = silhouettePath,
                bounds = effectiveBounds,
                shape = RoundedCornerShape(radiusPx),
                squircleEnabled = squircleEnabled,
                scratchRadii = sourceCornerPx,
            )
        } else {
            updateSilhouettePath(scope, live, frame, containerOrigin)
        }
        compositeLayerCursor = 0
        val contentScope = NavExpandContentScope(
            drawScope = scope,
            destRect = effectiveBounds,
            startBounds = frame.origin,
            endBounds = viewport,
            silhouettePath = silhouettePath,
            progress = frame.progress,
            hasSource = hasSource,
            hasTarget = recordedTarget != null,
            scaleMode = transition.scaleMode,
            alphaPaint = alphaPaint,
            layerPaint = layerPaint,
            localClipPath = localClipPath,
            transitionPath = transitionPath,
            decoratedSilhouettePath = decoratedSilhouettePath,
            acquireCompositeLayer = ::acquireCompositeLayer,
            drawSourceInRect = { targetRect, sourceAlpha, offset, extraScale, paint ->
                drawSourceInBounds(frame, sourceColor, targetRect, sourceAlpha, offset, extraScale, paint)
            },
            drawTargetInRect = { targetRect, targetAlpha, offset, extraScale, paint ->
                if (recordedTarget != null) {
                    drawExpandTargetLayer(recordedTarget, targetRect, targetAlpha, offset, extraScale, paint)
                }
            },
        )
        with(scope) {
            withAlpha(alpha, containerBounds) {
                with(contentTransition) {
                    drawContent(contentScope)
                }
            }
        }
    }

    private fun acquireTargetLayer(): GraphicsLayer? {
        val ctx = graphicsContext ?: return null
        val existing = targetLayer
        if (existing != null && !existing.isReleased) return existing
        return ctx.createGraphicsLayer().also { targetLayer = it }
    }

    private fun acquireCompositeLayer(): GraphicsLayer? {
        val ctx = graphicsContext ?: return null
        val index = compositeLayerCursor
        if (index < compositeLayers.size) {
            val existing = compositeLayers[index]
            if (!existing.isReleased) {
                compositeLayerCursor = index + 1
                return existing
            }
            val created = ctx.createGraphicsLayer()
            compositeLayers[index] = created
            compositeLayerCursor = index + 1
            return created
        }
        val created = ctx.createGraphicsLayer()
        compositeLayers.add(created)
        compositeLayerCursor = index + 1
        return created
    }

    private fun acquireSourceWarpLayer(): GraphicsLayer? {
        val ctx = graphicsContext ?: return null
        val existing = sourceWarpLayer
        if (existing != null && !existing.isReleased) return existing
        return ctx.createGraphicsLayer().also { sourceWarpLayer = it }
    }

    private fun updateSilhouettePath(
        drawScope: DrawScope,
        live: NavTransitionScope,
        frame: NavExpandFrame,
        containerOrigin: Offset,
    ) {
        val squircleEnabled = (live as? LiveNavTransitionScope)?.squircleEnabled == true
        val sourceBounds = frame.sourceBounds?.takeIf { frame.hasSource }
        val outline = outlineMorph.outline(
            source = anchor?.shapeFor(live, squircleEnabled),
            sourceSize = anchor?.source?.size ?: sourceBounds?.size ?: frame.origin.size,
            sourceBounds = sourceBounds,
            frame = frame,
            squircleEnabled = squircleEnabled,
            layoutDirection = drawScope.layoutDirection,
            density = drawScope,
        )
        silhouettePath.reset()
        when (outline) {
            is Outline.Generic -> silhouettePath.addPath(outline.path, containerOrigin)
            is Outline.Rounded -> silhouettePath.addRoundRect(outline.roundRect.translate(containerOrigin))
            is Outline.Rectangle -> silhouettePath.addRect(outline.rect.translate(containerOrigin))
        }
    }

    private fun DrawScope.drawSourceInBounds(
        frame: NavExpandFrame,
        sourceColor: Color,
        destRect: Rect,
        alpha: Float,
        offset: Offset,
        scale: Float,
        paint: Paint,
    ) {
        if (alpha <= 0.001f || scale <= 0f) return
        val drawTransformed: DrawScope.() -> Unit = {
            if (offset != Offset.Zero || scale != 1f) {
                withTransform({
                    translate(offset.x, offset.y)
                    scale(scale, scale, pivot = destRect.center)
                }) {
                    drawRawSourceInBounds(frame, sourceColor, destRect)
                }
            } else {
                drawRawSourceInBounds(frame, sourceColor, destRect)
            }
        }
        if (alpha >= 0.999f) {
            drawTransformed()
        } else {
            paint.alpha = alpha
            val saveBounds = if (offset == Offset.Zero) destRect else destRect.translate(offset)
            val canvas = drawContext.canvas
            canvas.saveLayer(saveBounds, paint)
            try {
                drawTransformed()
            } finally {
                canvas.restore()
            }
        }
    }

    private fun DrawScope.drawRawSourceInBounds(
        frame: NavExpandFrame,
        sourceColor: Color,
        destRect: Rect,
    ) {
        if (sourceColor.isOpaqueContainerColor()) {
            drawRect(sourceColor, topLeft = destRect.topLeft, size = destRect.size)
        }
        drawSource(frame, destRect.topLeft, destRect.width, destRect.height)
    }

    private fun DrawScope.drawSource(
        frame: NavExpandFrame,
        containerOrigin: Offset,
        revealWidth: Float = frame.bounds.width / frame.scale,
        revealHeight: Float = frame.bounds.height / frame.scale,
    ) {
        val source = anchor?.source ?: return
        val layer = source.layer ?: return
        if (layer.isReleased || layer.size.width <= 0 || layer.size.height <= 0) return
        val original = frame.sourceBounds ?: return
        val visible = frame.origin
        if (visible.isEmpty) return
        val sourceSize = Size(layer.size.width.toFloat(), layer.size.height.toFloat())
        val sourceShape = anchor.shapeFor(scope, source.squircleEnabled)
        if (!sourceOutline.update(sourceShape, sourceSize, scope.layoutDirection, scope.density)) return
        val hasCutout = buildChildSharedCutoutPath(original, sourceSize)
        if (tryDrawWarpedSource(frame, layer, sourceShape, sourceSize, original, visible, containerOrigin, revealWidth, revealHeight, hasCutout)) {
            return
        }
        val factor = revealWidth / visible.width
        withTransform({
            translate(containerOrigin.x, containerOrigin.y)
            scale(factor, factor, pivot = Offset.Zero)
            translate(original.left - visible.left, original.top - visible.top)
            scale(original.width / layer.size.width, original.height / layer.size.height, pivot = Offset.Zero)
        }) {
            // The container owns the moving silhouette. Retain the source's interior drawing,
            // without magnifying its external shadow inside the newly expanded container.
            clipPath(sourceOutline.path) {
                if (hasCutout) {
                    clipPath(cutoutPath, clipOp = ClipOp.Difference) { drawLayer(layer) }
                } else {
                    drawLayer(layer)
                }
            }
        }
    }

    /**
     * When [NavExpandTransition.scaleMode] is [SharedElementScaleMode.Warp], UV-warps the recorded
     * source layer into the expanding rounded-rectangle silhouette so circular/pill surfaces and
     * rims stretch smoothly to the outer contour instead of leaving gaps.
     */
    private fun DrawScope.tryDrawWarpedSource(
        frame: NavExpandFrame,
        layer: GraphicsLayer,
        sourceShape: Shape,
        sourceSize: Size,
        original: Rect,
        visible: Rect,
        containerOrigin: Offset,
        revealWidth: Float,
        revealHeight: Float,
        hasCutout: Boolean,
    ): Boolean {
        if (transition.scaleMode != SharedElementScaleMode.Warp) return false
        if (!isRuntimeShaderSupported() || frame.progress <= 0.001f) return false
        if (abs(visible.width - original.width) > 1f || abs(visible.height - original.height) > 1f) return false
        val srcRadiusPx = resolveUniformSourceCornerPx(sourceShape, sourceSize) ?: 0f
        return drawWarpedLayer(
            layer = layer,
            warpLayer = acquireSourceWarpLayer(),
            warpEffect = sourceWarpEffect,
            destRect = Rect(containerOrigin, Size(revealWidth, revealHeight)),
            srcRadiusPx = srcRadiusPx,
            dstRadiusPx = frame.cornerRadius / frame.scale,
            sourceClipPath = sourceOutline.path,
            cutoutPath = if (hasCutout) cutoutPath else null,
        )
    }

    private fun resolveUniformSourceCornerPx(
        shape: Shape,
        sourceSize: Size,
    ): Float? {
        val rawShape = if (shape is NavSquircleShape) shape.shape else shape
        val corners = extractInterpolatableCornerRadiiPx(rawShape, sourceSize, scope.layoutDirection, scope.density, sourceCornerPx)
        if (!corners) return null
        return min(min(sourceCornerPx[0], sourceCornerPx[1]), min(sourceCornerPx[2], sourceCornerPx[3]))
    }

    /**
     * Maps actively flying nested shared elements from host coordinates into the source layer's
     * pixel space so [drawSource] punches holes (`ClipOp.Difference`) and eliminates double-drawn
     * ghosting when `Expansion` and `sharedElement` run together.
     */
    private fun DrawScope.buildChildSharedCutoutPath(
        originalContainerBounds: Rect,
        layerSize: Size,
    ): Boolean {
        val coordinator = sharedElements ?: return false
        val session = if (sharedSessionId != null) {
            coordinator.activeSessions.firstOrNull { it.sessionId === sharedSessionId }
        } else {
            coordinator.activeSession
        } ?: return false
        val cutouts = coordinator.activeCutoutsForSession(
            session = session,
            scopeKey = session.lowerScopeKey,
            containerBoundsInHost = originalContainerBounds,
            hostSize = scope.layoutSize,
        )
        return buildSharedLayerCutoutPath(
            cutouts = cutouts,
            containerBoundsInHost = originalContainerBounds,
            layerWidth = layerSize.width,
            layerHeight = layerSize.height,
            outPath = cutoutPath,
            singleCutoutScratch = singleCutoutPath,
            cornerRadiiScratch = sourceCornerPx,
        )
    }

    override suspend fun trackLifetime(): Unit = coroutineScope {
        if (anchor != null) {
            launch {
                val drawing = derivedStateOf(structuralEqualityPolicy()) {
                    val live = scope
                    val depth = live.relativeDepth
                    val progress = navExpandProgress(1f + depth)
                    val frame = if (depth < 0f && live.layoutSize.width > 0 && live.layoutSize.height > 0) transition.frame(live) else null
                    val usesContentTransition = transition.effectiveContentTransition(anchor) != null
                    when {
                        progress <= 0f -> NavSourceDrawing.InPlace
                        frame != null && (!frame.hasSource || !frame.sourceVisible) -> NavSourceDrawing.InPlace
                        !usesContentTransition && progress >= SOURCE_COVER_END -> NavSourceDrawing.Covered
                        usesContentTransition && progress >= 1f -> NavSourceDrawing.Covered
                        else -> NavSourceDrawing.Handoff
                    }
                }
                snapshotFlow { anchor.source }.collectLatest { source ->
                    if (source == null) return@collectLatest
                    source.claimDrawing(this@NavExpandRenderer, drawing)
                    try {
                        awaitCancellation()
                    } finally {
                        source.releaseDrawing(this@NavExpandRenderer)
                    }
                }
            }
        }
        launch {
            snapshotFlow {
                val live = scope
                live.relativeDepth <= -1f || (live.relativeDepth >= 0f && !live.isRunning && live.gesture == null)
            }.collect { idle ->
                if (idle) releaseLayers()
            }
        }
        snapshotFlow { scope.relativeDepth <= -1f }.collectLatest { atSource ->
            exitAcknowledged = false
            if (atSource) {
                // Keep resources for the endpoint draw before removing the host.
                withFrameNanos { }
                withFrameNanos { }
                exitAcknowledged = true
            }
        }
    }

    private inline fun DrawScope.withAlpha(alpha: Float, bounds: Rect, block: DrawScope.() -> Unit) {
        if (alpha <= 0f) return
        if (alpha >= 1f) {
            block()
        } else {
            val canvas = drawContext.canvas
            alphaPaint.alpha = alpha
            canvas.saveLayer(bounds, alphaPaint)
            try {
                block()
            } finally {
                canvas.restore()
            }
        }
    }

    private companion object {
        const val SOURCE_COVER_END = 0.24f
    }
}
