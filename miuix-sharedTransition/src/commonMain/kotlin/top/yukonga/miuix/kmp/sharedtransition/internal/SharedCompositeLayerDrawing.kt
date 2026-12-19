// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.DefaultCameraDistance
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.sharedtransition.SharedCompositeScope
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Resets every pooled [GraphicsLayer] transform, clip, and blend property before reuse to prevent cross-effect leakage. */
@InternalSharedTransitionApi
fun GraphicsLayer.resetForCompositeReuse() {
    alpha = 1f
    scaleX = 1f
    scaleY = 1f
    translationX = 0f
    translationY = 0f
    shadowElevation = 0f
    ambientShadowColor = Color.Black
    spotShadowColor = Color.Black
    rotationX = 0f
    rotationY = 0f
    rotationZ = 0f
    cameraDistance = DefaultCameraDistance
    pivotOffset = Offset.Unspecified
    topLeft = IntOffset.Zero
    setRectOutline(Offset.Zero, Size.Unspecified)
    setOutsets(0, 0, 0, 0)
    clip = false
    renderEffect = null
    colorFilter = null
    blendMode = BlendMode.SrcOver
    compositingStrategy = CompositingStrategy.Auto
}

/**
 * Records and draws a root-level composite layer at [destRect], falling back to translated in-place
 * drawing when layer allocation fails.
 */
@InternalSharedTransitionApi
fun DrawScope.recordAndDrawRootCompositeLayer(
    destRect: Rect,
    silhouettePath: Path,
    localClipPathScratch: Path,
    clipToSilhouette: Boolean,
    outsetPx: Float = 0f,
    backgroundColor: Color = Color.Unspecified,
    acquireLayer: () -> GraphicsLayer?,
    createCompositeScope: (DrawScope, Rect) -> SharedCompositeScope,
    configure: GraphicsLayer.() -> Unit,
    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
) {
    val drawBg = backgroundColor.isSpecified && backgroundColor.alpha > 0.001f
    val widthPx = destRect.width.roundToInt().coerceAtLeast(1)
    val heightPx = destRect.height.roundToInt().coerceAtLeast(1)
    val padPx = if (outsetPx.isFinite() && outsetPx > 0f) ceil(outsetPx).toInt() else 0
    val pad = padPx.toFloat()
    val localRect = Rect(0f, 0f, destRect.width, destRect.height)
    val composite = acquireLayer()?.takeIf { !it.isReleased }
    if (composite == null) {
        val drawFallback: DrawScope.() -> Unit = {
            withTransform({ translate(left = destRect.left, top = destRect.top) }) {
                val fallbackScope = createCompositeScope(this, localRect)
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(fallbackScope)
            }
        }
        if (clipToSilhouette) {
            clipPath(silhouettePath) { drawFallback() }
        } else {
            drawFallback()
        }
        return
    }
    composite.record(
        density = this,
        layoutDirection = layoutDirection,
        size = IntSize(widthPx + padPx * 2, heightPx + padPx * 2),
    ) {
        val drawLocal: DrawScope.() -> Unit = {
            val compositeScope = createCompositeScope(this, localRect)
            if (clipToSilhouette) {
                localClipPathScratch.reset()
                localClipPathScratch.addPath(silhouettePath, Offset(-destRect.left, -destRect.top))
                clipPath(localClipPathScratch) {
                    if (drawBg) {
                        drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                    }
                    recordContent(compositeScope)
                }
            } else {
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(compositeScope)
            }
        }
        if (pad > 0f) {
            withTransform({ translate(left = pad, top = pad) }) {
                drawLocal()
            }
        } else {
            drawLocal()
        }
    }
    composite.resetForCompositeReuse()
    composite.configure()
    if (pad > 0f && composite.pivotOffset.isSpecified) {
        composite.pivotOffset = Offset(composite.pivotOffset.x + pad, composite.pivotOffset.y + pad)
    }
    withTransform({
        translate(left = destRect.left - pad, top = destRect.top - pad)
    }) {
        drawLayer(composite)
    }
}

/**
 * Records and draws a nested composite layer in [localRect], falling back to in-place drawing when
 * layer allocation fails.
 */
@InternalSharedTransitionApi
fun DrawScope.recordAndDrawNestedCompositeLayer(
    localRect: Rect,
    localSilhouettePath: Path?,
    clipToSilhouette: Boolean,
    outsetPx: Float = 0f,
    backgroundColor: Color = Color.Unspecified,
    acquireLayer: () -> GraphicsLayer?,
    createCompositeScope: (DrawScope, Rect) -> SharedCompositeScope,
    configure: GraphicsLayer.() -> Unit,
    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
) {
    val drawBg = backgroundColor.isSpecified && backgroundColor.alpha > 0.001f
    val nested = acquireLayer()?.takeIf { !it.isReleased }
    if (nested == null) {
        val fallbackScope = createCompositeScope(this, localRect)
        if (clipToSilhouette && localSilhouettePath != null) {
            clipPath(localSilhouettePath) {
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(fallbackScope)
            }
        } else {
            if (drawBg) {
                drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
            }
            recordContent(fallbackScope)
        }
        return
    }
    val widthPx = localRect.width.roundToInt().coerceAtLeast(1)
    val heightPx = localRect.height.roundToInt().coerceAtLeast(1)
    val padPx = if (outsetPx.isFinite() && outsetPx > 0f) ceil(outsetPx).toInt() else 0
    val pad = padPx.toFloat()
    nested.record(
        density = this,
        layoutDirection = layoutDirection,
        size = IntSize(widthPx + padPx * 2, heightPx + padPx * 2),
    ) {
        val drawLocal: DrawScope.() -> Unit = {
            val nestedScope = createCompositeScope(this, localRect)
            if (clipToSilhouette && localSilhouettePath != null) {
                clipPath(localSilhouettePath) {
                    if (drawBg) {
                        drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                    }
                    recordContent(nestedScope)
                }
            } else {
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(nestedScope)
            }
        }
        if (pad > 0f) {
            withTransform({ translate(left = pad, top = pad) }) {
                drawLocal()
            }
        } else {
            drawLocal()
        }
    }
    nested.resetForCompositeReuse()
    nested.configure()
    if (pad > 0f && nested.pivotOffset.isSpecified) {
        nested.pivotOffset = Offset(nested.pivotOffset.x + pad, nested.pivotOffset.y + pad)
    }
    if (pad > 0f) {
        withTransform({ translate(left = -pad, top = -pad) }) {
            drawLayer(nested)
        }
    } else {
        drawLayer(nested)
    }
}

/**
 * Records a card pre-rotated by `-[preRotateDegrees]` around [pivot] into an expanded bounding
 * layer so a single-axis `rotationY` achieves an arbitrary oblique 3D flip with identical
 * projection across Android and Skiko, then draws it back rotated by `+[preRotateDegrees]`.
 */
@InternalSharedTransitionApi
fun DrawScope.recordAndDrawObliqueCompositeLayer(
    rect: Rect,
    silhouettePath: Path?,
    silhouetteOffset: Offset,
    localClipPathScratch: Path,
    pivot: TransformOrigin,
    preRotateDegrees: Float,
    clipToSilhouette: Boolean,
    backgroundColor: Color = Color.Unspecified,
    acquireLayer: () -> GraphicsLayer?,
    createCompositeScope: (DrawScope, Rect) -> SharedCompositeScope,
    configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
) {
    val w = rect.width
    val h = rect.height
    if (w <= 0f || h <= 0f) return
    val drawBg = backgroundColor.isSpecified && backgroundColor.alpha > 0.001f
    val localRect = Rect(0f, 0f, w, h)
    val px = w * pivot.pivotFractionX
    val py = h * pivot.pivotFractionY
    val rad = -preRotateDegrees * (PI / 180.0)
    val c = cos(rad).toFloat()
    val s = sin(rad).toFloat()
    var minX = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    var minY = Float.POSITIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY
    for (cornerIndex in 0..3) {
        val dx = (if ((cornerIndex and 1) == 0) 0f else w) - px
        val dy = (if ((cornerIndex and 2) == 0) 0f else h) - py
        val rx = dx * c - dy * s
        val ry = dx * s + dy * c
        if (rx < minX) minX = rx
        if (rx > maxX) maxX = rx
        if (ry < minY) minY = ry
        if (ry > maxY) maxY = ry
    }
    val layerW = ceil(maxX - minX).toInt().coerceAtLeast(1)
    val layerH = ceil(maxY - minY).toInt().coerceAtLeast(1)
    val pivotInLayer = Offset(-minX, -minY)
    val composite = acquireLayer()?.takeIf { !it.isReleased }
    if (composite == null) {
        val drawFallback: DrawScope.() -> Unit = {
            withTransform({ translate(left = rect.left, top = rect.top) }) {
                val fallbackScope = createCompositeScope(this, localRect)
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(fallbackScope)
            }
        }
        if (clipToSilhouette && silhouettePath != null) {
            clipPath(silhouettePath) { drawFallback() }
        } else {
            drawFallback()
        }
        return
    }
    composite.record(
        density = this,
        layoutDirection = layoutDirection,
        size = IntSize(layerW, layerH),
    ) {
        withTransform({
            translate(left = pivotInLayer.x, top = pivotInLayer.y)
            rotate(degrees = -preRotateDegrees, pivot = Offset.Zero)
            translate(left = -px, top = -py)
        }) {
            val compositeScope = createCompositeScope(this, localRect)
            if (clipToSilhouette && silhouettePath != null) {
                val clipTarget = if (silhouetteOffset == Offset.Zero) {
                    silhouettePath
                } else {
                    localClipPathScratch.reset()
                    localClipPathScratch.addPath(silhouettePath, silhouetteOffset)
                    localClipPathScratch
                }
                clipPath(clipTarget) {
                    if (drawBg) {
                        drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                    }
                    recordContent(compositeScope)
                }
            } else {
                if (drawBg) {
                    drawRect(color = backgroundColor, topLeft = Offset.Zero, size = localRect.size)
                }
                recordContent(compositeScope)
            }
        }
    }
    composite.resetForCompositeReuse()
    composite.pivotOffset = pivotInLayer
    composite.configure(pivotInLayer)
    val pivotInTarget = Offset(rect.left + px, rect.top + py)
    withTransform({
        rotate(degrees = preRotateDegrees, pivot = pivotInTarget)
        translate(left = pivotInTarget.x - pivotInLayer.x, top = pivotInTarget.y - pivotInLayer.y)
    }) {
        drawLayer(composite)
    }
}
