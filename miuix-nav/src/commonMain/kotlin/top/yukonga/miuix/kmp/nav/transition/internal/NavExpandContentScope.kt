// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.translate
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import top.yukonga.miuix.kmp.sharedtransition.SharedCompositeScope
import top.yukonga.miuix.kmp.sharedtransition.SharedContentScope
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedContentScratchProvider
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedRotatedCompositeScope
import top.yukonga.miuix.kmp.sharedtransition.internal.recordAndDrawNestedCompositeLayer
import top.yukonga.miuix.kmp.sharedtransition.internal.recordAndDrawObliqueCompositeLayer
import top.yukonga.miuix.kmp.sharedtransition.internal.recordAndDrawRootCompositeLayer

internal typealias NavExpandLayerDrawer = DrawScope.(
    destRect: Rect,
    alpha: Float,
    offset: Offset,
    scale: Float,
    alphaPaint: Paint,
) -> Unit

/**
 * [SharedContentScope] adapter for [NavExpandRenderer], letting any [top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition]
 * blend an expanding source card with the destination page inside the moving container silhouette.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class NavExpandContentScope(
    private val drawScope: DrawScope,
    override val destRect: Rect,
    override val startBounds: Rect,
    override val endBounds: Rect,
    override val silhouettePath: Path,
    override val progress: Float,
    override val hasSource: Boolean,
    override val hasTarget: Boolean,
    override val scaleMode: SharedElementScaleMode = SharedElementScaleMode.Crop,
    private val alphaPaint: Paint,
    private val layerPaint: Paint,
    private val localClipPath: Path,
    private val transitionPath: Path,
    private val decoratedSilhouettePath: Path,
    private val acquireCompositeLayer: () -> GraphicsLayer?,
    private val drawSourceInRect: NavExpandLayerDrawer,
    private val drawTargetInRect: NavExpandLayerDrawer,
) : SharedContentScope,
    SharedContentScratchProvider {
    override val scratchTransitionPath: Path get() = transitionPath
    override val scratchLayerPaint: Paint get() = layerPaint
    override val scratchLocalSilhouettePath: Path get() = decoratedSilhouettePath

    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        if (!hasSource) return
        drawScope.drawSourceInRect(destRect, alpha, offset, scale, alphaPaint)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        if (!hasTarget) return
        drawScope.drawTargetInRect(destRect, alpha, offset, scale, alphaPaint)
    }

    override fun withDecoratorCompositeLayer(
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        withCompositeLayer(
            clipToSilhouette = false,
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
            acquireLayer = acquireCompositeLayer,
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
            localClipPathScratch = localClipPath,
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            acquireLayer = acquireCompositeLayer,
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
            localClipPathScratch = localClipPath,
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            acquireLayer = acquireCompositeLayer,
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
        return true
    }

    override fun withCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        drawScope.recordAndDrawRootCompositeLayer(
            destRect = destRect,
            silhouettePath = silhouettePath,
            localClipPathScratch = localClipPath,
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            acquireLayer = acquireCompositeLayer,
            createCompositeScope = ::createCompositeScope,
            configure = configure,
            recordContent = recordContent,
        )
    }

    private fun createCompositeScope(scope: DrawScope, localRect: Rect): SharedCompositeScope = NavExpandCompositeScope(
        drawScope = scope,
        localRect = localRect,
        hasSource = hasSource,
        hasTarget = hasTarget,
        alphaPaint = alphaPaint,
        drawSourceInRect = drawSourceInRect,
        drawTargetInRect = drawTargetInRect,
    )
}

@OptIn(InternalSharedTransitionApi::class)
private class NavExpandCompositeScope(
    private val drawScope: DrawScope,
    private val localRect: Rect,
    private val hasSource: Boolean,
    private val hasTarget: Boolean,
    private val alphaPaint: Paint,
    private val drawSourceInRect: NavExpandLayerDrawer,
    private val drawTargetInRect: NavExpandLayerDrawer,
) : SharedCompositeScope,
    SharedRotatedCompositeScope {
    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        if (!hasSource) return
        drawScope.drawSourceInRect(localRect, alpha, offset, scale, alphaPaint)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        if (!hasTarget) return
        drawScope.drawTargetInRect(localRect, alpha, offset, scale, alphaPaint)
    }

    override fun drawTargetPreRotated(
        preRotationDegrees: Float,
        swapDimensions: Boolean,
        alpha: Float,
        offset: Offset,
        scale: Float,
    ) {
        if (!hasTarget) return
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
            drawTargetInRect(targetRect, alpha, Offset.Zero, scale, alphaPaint)
        }
    }
}

/** Draws a full-rect recorded [GraphicsLayer] with optional [alpha], [offset], and center-pivoted [scale]. */
internal fun DrawScope.drawExpandTargetLayer(
    layer: GraphicsLayer,
    destRect: Rect,
    alpha: Float,
    offset: Offset,
    scale: Float,
    alphaPaint: Paint,
) {
    if (alpha <= 0.001f || scale <= 0f || layer.isReleased) return
    val srcW = layer.size.width.toFloat()
    val srcH = layer.size.height.toFloat()
    if (srcW <= 0f || srcH <= 0f) return
    val scaleX = (destRect.width / srcW) * scale
    val scaleY = (destRect.height / srcH) * scale
    val drawLeft = destRect.left + offset.x + (destRect.width - srcW * scaleX) / 2f
    val drawTop = destRect.top + offset.y + (destRect.height - srcH * scaleY) / 2f
    if (alpha >= 0.999f) {
        withTransform({
            translate(left = drawLeft, top = drawTop)
            scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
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
                scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
            }) {
                drawLayer(layer)
            }
        } finally {
            canvas.restore()
        }
    }
}
