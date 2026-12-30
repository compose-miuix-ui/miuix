// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.prefersAnalyticPathRendering

/**
 * Draws a border inside the same outline as [squircleBackground] and [squircleSurface].
 * Falls back to `Modifier.border(...)` with [RoundedCornerShape] when squircle rendering is disabled.
 *
 * @param width The stroke width of the border.
 * @param color The stroke [Color] of the border.
 * @param cornerRadius The radius applied uniformly to all four corners.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleBorder(
    width: Dp,
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    if (!(width.value > 0f) || !color.isSpecified || color.alpha <= 0f) return this
    val radius = sanitizePositiveDp(cornerRadius)
    if (!isSquircleEnabled()) {
        return this.border(width, color, RoundedCornerShape(radius))
    }
    return this then SquircleBorderElement(
        width = width,
        color = color,
        cornerRadius = radius,
        extension = sanitizeExtension(extension),
    )
}

/**
 * Deferred-read variant of [squircleBorder]. [width] and [color] are sampled inside the draw
 * scope, so animating either via `animateDpAsState` / `animateColorAsState` updates the stroke
 * without recomposing this composable or its subtree. Falls back to a stroked rounded-rect path
 * (rather than [Modifier.border]) when [isSquircleEnabled] is `false`.
 *
 * @param width Lambda returning the stroke width, read inside the draw scope each frame.
 * @param color Lambda returning the stroke [Color], read inside the draw scope each frame.
 * @param cornerRadius The radius applied uniformly to all four corners.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 */
@Composable
@ReadOnlyComposable
fun Modifier.squircleBorder(
    width: () -> Dp,
    color: () -> Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = this then DeferredSquircleBorderElement(
    width = width,
    color = color,
    cornerRadius = sanitizePositiveDp(cornerRadius),
    extension = sanitizeExtension(extension),
    squircleEnabled = isSquircleEnabled(),
)

private data class SquircleBorderElement(
    val width: Dp,
    val color: Color,
    val cornerRadius: Dp,
    val extension: Float,
) : ModifierNodeElement<SquircleBorderNode>() {
    override fun create(): SquircleBorderNode = SquircleBorderNode(
        width = width,
        color = color,
        cornerRadius = cornerRadius,
        extension = extension,
    )

    override fun update(node: SquircleBorderNode) {
        node.updateParams(width, color, cornerRadius, extension)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleBorder"
        properties["width"] = width
        properties["color"] = color
        properties["cornerRadius"] = cornerRadius
        properties["extension"] = extension
    }
}

private class SquircleBorderNode(
    private var width: Dp,
    private var color: Color,
    private var cornerRadius: Dp,
    private var extension: Float,
) : Modifier.Node(),
    DrawModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val strokeCache = SquircleStrokeCache()

    fun updateParams(
        width: Dp,
        color: Color,
        cornerRadius: Dp,
        extension: Float,
    ) {
        if (this.width != width ||
            this.color != color ||
            this.cornerRadius != cornerRadius ||
            this.extension != extension
        ) {
            this.width = width
            this.color = color
            this.cornerRadius = cornerRadius
            this.extension = extension
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        strokeCache.drawStroke(
            scope = this,
            color = color,
            widthPx = width.toPx(),
            cornerRadiusPx = cornerRadius.toPx(),
            extension = extension,
            squircleEnabled = true,
        )
        drawContent()
    }

    override fun onDetach() {
        strokeCache.clear()
    }
}

private data class DeferredSquircleBorderElement(
    val width: () -> Dp,
    val color: () -> Color,
    val cornerRadius: Dp,
    val extension: Float,
    val squircleEnabled: Boolean,
) : ModifierNodeElement<DeferredSquircleBorderNode>() {
    override fun create(): DeferredSquircleBorderNode = DeferredSquircleBorderNode(
        width = width,
        color = color,
        cornerRadius = cornerRadius,
        extension = extension,
        squircleEnabled = squircleEnabled,
    )

    override fun update(node: DeferredSquircleBorderNode) {
        node.updateParams(width, color, cornerRadius, extension, squircleEnabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleBorder"
        properties["cornerRadius"] = cornerRadius
        properties["extension"] = extension
    }
}

private class DeferredSquircleBorderNode(
    private var width: () -> Dp,
    private var color: () -> Color,
    private var cornerRadius: Dp,
    private var extension: Float,
    private var squircleEnabled: Boolean,
) : Modifier.Node(),
    DrawModifierNode {

    override val shouldAutoInvalidate: Boolean = false

    private val strokeCache = SquircleStrokeCache()

    fun updateParams(
        width: () -> Dp,
        color: () -> Color,
        cornerRadius: Dp,
        extension: Float,
        squircleEnabled: Boolean,
    ) {
        if (this.width != width ||
            this.color != color ||
            this.cornerRadius != cornerRadius ||
            this.extension != extension ||
            this.squircleEnabled != squircleEnabled
        ) {
            this.width = width
            this.color = color
            this.cornerRadius = cornerRadius
            this.extension = extension
            this.squircleEnabled = squircleEnabled
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val strokeColor = color()
        if (strokeColor.isSpecified && strokeColor.alpha > 0f) {
            val rawWidth = width()
            if (rawWidth.value > 0f) {
                strokeCache.drawStroke(
                    scope = this,
                    color = strokeColor,
                    widthPx = rawWidth.toPx(),
                    cornerRadiusPx = cornerRadius.toPx(),
                    extension = extension,
                    squircleEnabled = squircleEnabled,
                )
            }
        }
        drawContent()
    }

    override fun onDetach() {
        strokeCache.clear()
    }
}

internal expect fun createSquircleInnerStroke(): (Path, Float) -> Path?

private class SquircleStrokeCache {
    private var path: Path? = null
    private var cachedStroke: Stroke? = null
    private var outside: Path? = null
    private var innerStroke: ((Path, Float) -> Path?)? = null
    private var filledStroke: Path? = null
    private var lastWidthPx = Float.NaN
    private var bounds = Rect.Zero
    private var layerPaint: Paint? = null
    private var lastSize: Size = Size.Unspecified
    private var lastCornerRadiusPx: Float = Float.NaN
    private var lastExtension: Float = Float.NaN
    private var lastSquircleEnabled: Boolean = true

    fun drawStroke(
        scope: ContentDrawScope,
        color: Color,
        widthPx: Float,
        cornerRadiusPx: Float,
        extension: Float,
        squircleEnabled: Boolean,
    ) {
        val size = scope.size
        val innerW = size.width - widthPx
        val innerH = size.height - widthPx
        if (!(widthPx > 0f && innerW > 0f && innerH > 0f)) return
        val maskStroke = squircleEnabled && cornerRadiusPx > 0f && sanitizeExtension(extension) > 1f
        val strokeWidth = if (maskStroke) 2f * widthPx else widthPx
        val widthChanged = lastWidthPx != widthPx
        val existingPath = path
        val targetPath = existingPath ?: Path().also { path = it }
        val geometryChanged = existingPath == null ||
            (!maskStroke && widthChanged) ||
            lastSize != size ||
            lastCornerRadiusPx != cornerRadiusPx ||
            lastExtension != extension ||
            lastSquircleEnabled != squircleEnabled
        if (geometryChanged) {
            targetPath.rewind()
            if (maskStroke) {
                targetPath.addSquircleRect(size.width, size.height, cornerRadiusPx, extension)
            } else {
                outside = null
                targetPath.addSquircleRect(innerW, innerH, cornerRadiusPx - widthPx * 0.5f, extension, squircleEnabled)
            }
            lastSize = size
            lastCornerRadiusPx = cornerRadiusPx
            lastExtension = extension
            lastSquircleEnabled = squircleEnabled
        }
        @OptIn(InternalGraphicsResourceApi::class)
        val clipInnerStroke = maskStroke && prefersAnalyticPathRendering()
        if (geometryChanged || widthChanged) {
            filledStroke = if (maskStroke && !clipInnerStroke) {
                val resolver = innerStroke ?: createSquircleInnerStroke().also { innerStroke = it }
                resolver(targetPath, strokeWidth)
            } else {
                null
            }
            lastWidthPx = widthPx
        }
        val fill = filledStroke
        if (fill != null) {
            outside = null
            scope.drawPath(path = fill, color = color)
            return
        }

        val previousStroke = cachedStroke
        val stroke = previousStroke?.takeIf { it.width == strokeWidth } ?: Stroke(width = strokeWidth).also { cachedStroke = it }
        if (!maskStroke) {
            scope.translate(widthPx * 0.5f, widthPx * 0.5f) {
                drawPath(path = targetPath, color = color, style = stroke)
            }
        } else if (clipInnerStroke) {
            scope.clipPath(targetPath) {
                drawPath(path = targetPath, color = color, style = stroke)
            }
        } else {
            val previousMask = outside
            val mask = previousMask ?: Path().also { outside = it }
            if (geometryChanged || previousMask == null) {
                bounds = Rect(0f, 0f, size.width, size.height)
                mask.rewind()
                mask.fillType = PathFillType.EvenOdd
                mask.addRect(bounds)
                mask.addPath(targetPath)
            }
            val paint = layerPaint ?: Paint().also { layerPaint = it }
            // Erase the outer half of the stroke without affecting the surface beneath it.
            scope.clipRect {
                drawContext.canvas.withSaveLayer(bounds, paint) {
                    drawPath(path = targetPath, color = color, style = stroke)
                    drawPath(path = mask, color = Color.Black, blendMode = BlendMode.DstOut)
                }
            }
        }
    }

    fun clear() {
        path = null
        cachedStroke = null
        outside = null
        filledStroke = null
    }
}
