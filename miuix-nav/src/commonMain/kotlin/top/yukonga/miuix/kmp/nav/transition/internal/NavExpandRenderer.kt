// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.nav.transition.NavExpandSurfaceState
import top.yukonga.miuix.kmp.nav.transition.NavSourceDrawing
import top.yukonga.miuix.kmp.nav.transition.NavTransitionAnchor
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope

/** The entry's own layer renders both the moving container and the settled page. */
internal class NavExpandRenderer(
    private val transition: NavExpandTransition,
    initialScope: NavTransitionScope,
    private val anchor: NavTransitionAnchor?,
) : NavEntryRenderer {
    private var scope by mutableStateOf(initialScope)
    private var exitAcknowledged by mutableStateOf(false)
    private val sourceOutline = NavSourceOutline()
    private val alphaPaint = Paint()

    private val surfaceOverlayActive by derivedStateOf {
        val live = scope
        val d = live.relativeDepth
        if (d >= 0f || d <= -1f || live.layoutSize.width <= 0 || live.layoutSize.height <= 0) {
            return@derivedStateOf false
        }
        val frame = transition.frame(live)
        frame.progress > 0f && frame.progress < 1f && !frame.bounds.isEmpty
    }

    private val surfaceState = NavExpandSurfaceState(
        readEntryKey = { scope.entryKey },
        readActive = { surfaceOverlayActive },
        readFrame = {
            val live = scope
            if (live.layoutSize.width > 0 && live.layoutSize.height > 0) {
                transition.frame(live)
            } else {
                null
            }
        },
    )

    override val retainEntry: Boolean
        get() = scope.relativeDepth <= -1f && !exitAcknowledged

    fun update(scope: NavTransitionScope) {
        this.scope = scope
    }

    @Composable
    override fun UnderlayContent() {
        val overlay = transition.surfaceOverlay ?: return
        if (surfaceState.isActive) {
            overlay(surfaceState)
        }
    }

    override fun GraphicsLayerScope.transformPage() {
        val d = scope.relativeDepth
        if (d < 0f) {
            val p = navExpandProgress(1f + d)
            val isCompact = scope.layoutSize.width > 0 && scope.layoutSize.height > 0 && transition.frame(scope).isCompactControl
            if (isCompact) {
                val reveal = navExpandFraction(p, COMPACT_CONTENT_REVEAL_START, COMPACT_CONTENT_REVEAL_END)
                alpha = reveal
                val blur = COMPACT_TRANSFORM_BLUR_PX * (1f - reveal)
                renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
            } else {
                alpha = navExpandFraction(p, 0f, 0.92f)
                renderEffect = null
            }
        } else {
            alpha = 1f
            renderEffect = null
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
        with(scope) {
            // transformEntry owns the one scale/clip; transformContent centres the page inside
            // it. Undo only that centring for the container and source, not for page content.
            val revealSize = Size(frame.bounds.width / frame.scale, frame.bounds.height / frame.scale)
            val containerOrigin = Offset((size.width - revealSize.width) / 2f, 0f)
            val containerBounds = Rect(containerOrigin, revealSize)
            val source = anchor?.source
            val sourceAvailable = source == null || (source.hasLivePlacement && frame.sourceVisible)
            val alpha = if (frame.hasSource && sourceAvailable) 1f else navExpandFraction(progress, 0f, 0.25f)
            withAlpha(alpha, containerBounds) {
                val anchorColor = anchor?.containerColor ?: Color.Unspecified
                val color = navExpansionContainerColor(transition.containerColor(), anchorColor)
                val hasOpaqueSourceColor = anchorColor.isSpecified && anchorColor.alpha == 1f
                val sourceColor = navExpansionContainerColor(anchorColor, color)
                val sourceCoverEnd = if (frame.isCompactControl) COMPACT_SOURCE_COVER_END else SOURCE_COVER_END
                val sourceCover = if (frame.hasSource) navExpandFraction(progress, 0f, sourceCoverEnd) else 1f
                // The recording includes the source background. Keep it equal to the growing
                // surface until covered, so its original rectangular edge cannot show through.
                val surfaceColor = if (!frame.hasSource || color == Color.Unspecified) {
                    color
                } else {
                    val surfaceMorphStart = if (frame.isCompactControl) COMPACT_SURFACE_MORPH_START else SOURCE_COVER_END
                    val surfaceMorphEnd = if (frame.isCompactControl) COMPACT_SURFACE_MORPH_END else 0.8f
                    androidx.compose.ui.graphics.lerp(sourceColor, color, navExpandFraction(progress, surfaceMorphStart, surfaceMorphEnd))
                }
                val useTranslucentSurface = transition.translucentSurface && frame.hasSource
                val surfaceAlpha = when {
                    useTranslucentSurface -> 0f
                    frame.hasSource && !hasOpaqueSourceColor -> navExpandFraction(progress, 0f, TRANSPARENT_SOURCE_SURFACE_END)
                    else -> 1f
                }
                if (color != Color.Unspecified && surfaceAlpha > 0f) {
                    drawRect(
                        surfaceColor,
                        topLeft = containerOrigin,
                        size = revealSize,
                        alpha = surfaceAlpha,
                    )
                }
                // Content handoff is independent of the short outline morph. Cover the source
                // progressively while the incoming page is already visible through its veil.
                if (sourceCover < 1f) {
                    val hasSeparatedContent = frame.isCompactControl && source?.contentLayer?.takeIf { !it.isReleased } != null
                    if (!useTranslucentSurface && !hasSeparatedContent && surfaceColor != Color.Unspecified && hasOpaqueSourceColor) {
                        drawSource(frame, containerOrigin, revealSize)
                        drawRect(surfaceColor, topLeft = containerOrigin, size = revealSize, alpha = sourceCover)
                    } else {
                        withAlpha(1f - sourceCover, containerBounds) { drawSource(frame, containerOrigin, revealSize) }
                    }
                }
                // Reveal the page through the container-colour veil while the source fades below.
                scope.drawContent()
            }
        }
    }

    private fun DrawScope.drawSource(frame: NavExpandFrame, containerOrigin: Offset, revealSize: Size) {
        val source = anchor?.source ?: return
        val original = frame.sourceBounds ?: return
        val visible = frame.origin
        if (visible.isEmpty) return
        val isCompactControl = frame.isCompactControl && visible == original
        val separatedContent = if (isCompactControl) source.contentLayer?.takeIf { !it.isReleased } else null
        if (isCompactControl && separatedContent != null && separatedContent.size.width > 0 && separatedContent.size.height > 0) {
            val coverT = navExpandFraction(frame.progress, 0f, COMPACT_SOURCE_COVER_END)
            val blur = COMPACT_TRANSFORM_BLUR_PX * coverT
            separatedContent.renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
            val screenZoom = minOf(
                frame.bounds.width / visible.width,
                frame.bounds.height / visible.height,
                lerp(1f, COMPACT_CONTROL_MAX_ZOOM, coverT),
            )
            val drawScale = screenZoom / frame.scale
            val contentSize = source.contentLayerSize.takeIf { it.width > 0f && it.height > 0f }
                ?: Size(separatedContent.size.width.toFloat(), separatedContent.size.height.toFloat())
            val drawnW = contentSize.width * drawScale
            val drawnH = contentSize.height * drawScale
            val dx = containerOrigin.x + (revealSize.width - drawnW) / 2f
            val dy = containerOrigin.y + (revealSize.height - drawnH) / 2f
            withTransform({
                translate(dx, dy)
                scale(
                    drawScale * (contentSize.width / separatedContent.size.width),
                    drawScale * (contentSize.height / separatedContent.size.height),
                    pivot = Offset.Zero,
                )
            }) {
                drawLayer(separatedContent)
            }
            return
        }
        val layer = source.layer ?: return
        if (layer.size.width <= 0 || layer.size.height <= 0) return
        val sourceSize = Size(layer.size.width.toFloat(), layer.size.height.toFloat())
        if (!sourceOutline.update(anchor.shapeFor(scope, source.squircleEnabled), sourceSize, scope.layoutDirection, scope.density)) return
        if (isCompactControl) {
            // Compact icon controls (top-bar + buttons, FABs) keep their icon crisp and optically
            // centered inside the expanding container rather than stretching 4x-10x to page width.
            val coverT = navExpandFraction(frame.progress, 0f, COMPACT_SOURCE_COVER_END)
            val blur = COMPACT_TRANSFORM_BLUR_PX * coverT
            layer.renderEffect = if (blur > 0.5f) BlurEffect(blur, blur, TileMode.Decal) else null
            val screenZoom = minOf(
                frame.bounds.width / visible.width,
                frame.bounds.height / visible.height,
                lerp(1f, COMPACT_CONTROL_MAX_ZOOM, coverT),
            )
            val drawScale = screenZoom / frame.scale
            val drawnW = original.width * drawScale
            val drawnH = original.height * drawScale
            val dx = containerOrigin.x + (revealSize.width - drawnW) / 2f
            val dy = containerOrigin.y + (revealSize.height - drawnH) / 2f
            withTransform({
                translate(dx, dy)
                scale(
                    drawScale * (original.width / layer.size.width),
                    drawScale * (original.height / layer.size.height),
                    pivot = Offset.Zero,
                )
            }) {
                clipPath(sourceOutline.path) { drawLayer(layer) }
            }
            return
        }
        layer.renderEffect = null
        val factor = frame.bounds.width / visible.width / frame.scale
        withTransform({
            translate(containerOrigin.x, containerOrigin.y)
            scale(factor, factor, pivot = Offset.Zero)
            translate(original.left - visible.left, original.top - visible.top)
            scale(original.width / layer.size.width, original.height / layer.size.height, pivot = Offset.Zero)
        }) {
            // The container owns the moving silhouette. Retain the source's interior drawing,
            // without magnifying its external shadow inside the newly expanded container.
            clipPath(sourceOutline.path) { drawLayer(layer) }
        }
    }

    override suspend fun trackLifetime(): Unit = coroutineScope {
        if (anchor != null) {
            launch {
                val drawing = derivedStateOf(structuralEqualityPolicy()) {
                    val live = scope
                    val depth = live.relativeDepth
                    val progress = navExpandProgress(1f + depth)
                    val frame = if (depth < 0f && live.layoutSize.width > 0 && live.layoutSize.height > 0) transition.frame(live) else null
                    val coverEnd = if (frame?.isCompactControl == true) COMPACT_SOURCE_COVER_END else SOURCE_COVER_END
                    when {
                        progress <= 0f -> NavSourceDrawing.InPlace
                        frame != null && (!frame.hasSource || !frame.sourceVisible) -> NavSourceDrawing.InPlace
                        progress >= coverEnd -> NavSourceDrawing.Covered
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
        const val COMPACT_SOURCE_COVER_END = 0.36f
        const val COMPACT_SURFACE_MORPH_START = 0.24f
        const val COMPACT_SURFACE_MORPH_END = 0.72f
        const val TRANSPARENT_SOURCE_SURFACE_END = 0.18f
        const val COMPACT_CONTROL_MAX_ZOOM = 1.35f
        const val COMPACT_CONTENT_REVEAL_START = 0.30f
        const val COMPACT_CONTENT_REVEAL_END = 0.80f
        const val COMPACT_TRANSFORM_BLUR_PX = 36f
    }
}
