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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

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

private val DefaultBorderExtensionProvider: () -> Float = { SquircleDefaults.Extension }

/**
 * Fully deferred variant of [squircleBorder] sampling width, color/brush, corner radius, and
 * extension in the draw phase without requiring a `@Composable` scope. Suitable for Style
 * resolvers that animate border width, color, or corner radius without recomposition.
 *
 * @param width Lambda returning the stroke width, read inside the draw scope.
 * @param color Lambda returning the stroke [Color], read inside the draw scope.
 * @param cornerRadius Lambda returning the uniform corner radius, read inside the draw scope.
 * @param extension Lambda returning the corner-tile extension multiplier, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param brush Optional lambda returning a stroke [Brush]; when non-null, overrides [color].
 */
fun Modifier.squircleBorder(
    width: () -> Dp,
    color: () -> Color,
    cornerRadius: () -> Dp,
    extension: () -> Float = DefaultBorderExtensionProvider,
    brush: (() -> Brush?)? = null,
): Modifier = squircleBorder(
    width = width,
    color = color,
    topStart = cornerRadius,
    topEnd = cornerRadius,
    bottomEnd = cornerRadius,
    bottomStart = cornerRadius,
    extension = extension,
    brush = brush,
)

/**
 * Per-corner fully deferred variant of [squircleBorder]. Corner ordering matches
 * [RoundedCornerShape] and respects `LocalLayoutDirection`.
 *
 * @param width Lambda returning the stroke width, read inside the draw scope.
 * @param color Lambda returning the stroke [Color], read inside the draw scope.
 * @param topStart Lambda returning the top-start corner radius.
 * @param topEnd Lambda returning the top-end corner radius.
 * @param bottomEnd Lambda returning the bottom-end corner radius.
 * @param bottomStart Lambda returning the bottom-start corner radius.
 * @param extension Lambda returning the corner-tile extension multiplier, clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param brush Optional lambda returning a stroke [Brush]; when non-null, overrides [color].
 */
fun Modifier.squircleBorder(
    width: () -> Dp,
    color: () -> Color,
    topStart: () -> Dp,
    topEnd: () -> Dp,
    bottomEnd: () -> Dp,
    bottomStart: () -> Dp,
    extension: () -> Float = DefaultBorderExtensionProvider,
    brush: (() -> Brush?)? = null,
): Modifier = this then FullyDeferredSquircleBorderElement(
    width = width,
    color = color,
    brush = brush,
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
    extension = extension,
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
        val radiusPx = cornerRadius.toPx()
        strokeCache.drawStroke(
            scope = this,
            color = color,
            brush = null,
            widthPx = width.toPx(),
            topLeftPx = radiusPx,
            topRightPx = radiusPx,
            bottomRightPx = radiusPx,
            bottomLeftPx = radiusPx,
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
                val radiusPx = cornerRadius.toPx()
                strokeCache.drawStroke(
                    scope = this,
                    color = strokeColor,
                    brush = null,
                    widthPx = rawWidth.toPx(),
                    topLeftPx = radiusPx,
                    topRightPx = radiusPx,
                    bottomRightPx = radiusPx,
                    bottomLeftPx = radiusPx,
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

private data class FullyDeferredSquircleBorderElement(
    val width: () -> Dp,
    val color: () -> Color,
    val brush: (() -> Brush?)?,
    val topStart: () -> Dp,
    val topEnd: () -> Dp,
    val bottomEnd: () -> Dp,
    val bottomStart: () -> Dp,
    val extension: () -> Float,
) : ModifierNodeElement<FullyDeferredSquircleBorderNode>() {
    override fun create(): FullyDeferredSquircleBorderNode = FullyDeferredSquircleBorderNode(
        width = width,
        color = color,
        brush = brush,
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        extension = extension,
    )

    override fun update(node: FullyDeferredSquircleBorderNode) {
        node.updateParams(width, color, brush, topStart, topEnd, bottomEnd, bottomStart, extension)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleBorder"
    }
}

private class FullyDeferredSquircleBorderNode(
    private var width: () -> Dp,
    private var color: () -> Color,
    private var brush: (() -> Brush?)?,
    private var topStart: () -> Dp,
    private var topEnd: () -> Dp,
    private var bottomEnd: () -> Dp,
    private var bottomStart: () -> Dp,
    private var extension: () -> Float,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    DrawModifierNode {

    private val strokeCache = SquircleStrokeCache()

    fun updateParams(
        width: () -> Dp,
        color: () -> Color,
        brush: (() -> Brush?)?,
        topStart: () -> Dp,
        topEnd: () -> Dp,
        bottomEnd: () -> Dp,
        bottomStart: () -> Dp,
        extension: () -> Float,
    ) {
        if (this.width != width ||
            this.color != color ||
            this.brush != brush ||
            this.topStart != topStart ||
            this.topEnd != topEnd ||
            this.bottomEnd != bottomEnd ||
            this.bottomStart != bottomStart ||
            this.extension != extension
        ) {
            this.width = width
            this.color = color
            this.brush = brush
            this.topStart = topStart
            this.topEnd = topEnd
            this.bottomEnd = bottomEnd
            this.bottomStart = bottomStart
            this.extension = extension
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val rawWidth = width()
        if (rawWidth.value > 0f) {
            val strokeBrush = brush?.invoke()
            val strokeColor = if (strokeBrush == null) color() else Color.Unspecified
            if (strokeBrush != null || (strokeColor.isSpecified && strokeColor.alpha > 0f)) {
                val ts = sanitizePositiveDp(topStart()).toPx()
                val te = sanitizePositiveDp(topEnd()).toPx()
                val be = sanitizePositiveDp(bottomEnd()).toPx()
                val bs = sanitizePositiveDp(bottomStart()).toPx()
                val flip = layoutDirection == LayoutDirection.Rtl
                val squircleEnabled = currentValueOf(LocalSquircleEnabled) && isRuntimeShaderSupported()
                strokeCache.drawStroke(
                    scope = this,
                    color = strokeColor,
                    brush = strokeBrush,
                    widthPx = rawWidth.toPx(),
                    topLeftPx = if (flip) te else ts,
                    topRightPx = if (flip) ts else te,
                    bottomRightPx = if (flip) bs else be,
                    bottomLeftPx = if (flip) be else bs,
                    extension = sanitizeExtension(extension()),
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
    private val innerStroke by lazy { createSquircleInnerStroke() }
    private var filledStroke: Path? = null
    private var lastWidthPx = Float.NaN
    private var bounds = Rect.Zero
    private val layerPaint by lazy { Paint() }
    private var lastSize: Size = Size.Unspecified
    private var lastTopLeftPx: Float = Float.NaN
    private var lastTopRightPx: Float = Float.NaN
    private var lastBottomRightPx: Float = Float.NaN
    private var lastBottomLeftPx: Float = Float.NaN
    private var lastExtension: Float = Float.NaN
    private var lastSquircleEnabled: Boolean = true

    fun drawStroke(
        scope: ContentDrawScope,
        color: Color,
        brush: Brush?,
        widthPx: Float,
        topLeftPx: Float,
        topRightPx: Float,
        bottomRightPx: Float,
        bottomLeftPx: Float,
        extension: Float,
        squircleEnabled: Boolean,
    ) {
        val size = scope.size
        val innerW = size.width - widthPx
        val innerH = size.height - widthPx
        if (!(widthPx > 0f && innerW > 0f && innerH > 0f)) return
        val hasCorner = topLeftPx > 0f || topRightPx > 0f || bottomRightPx > 0f || bottomLeftPx > 0f
        val maskStroke = squircleEnabled && hasCorner && sanitizeExtension(extension) > 1f
        val strokeWidth = if (maskStroke) 2f * widthPx else widthPx
        val widthChanged = lastWidthPx != widthPx
        val existingPath = path
        val targetPath = existingPath ?: Path().also { path = it }
        val geometryChanged = existingPath == null ||
            (!maskStroke && widthChanged) ||
            lastSize != size ||
            lastTopLeftPx != topLeftPx ||
            lastTopRightPx != topRightPx ||
            lastBottomRightPx != bottomRightPx ||
            lastBottomLeftPx != bottomLeftPx ||
            lastExtension != extension ||
            lastSquircleEnabled != squircleEnabled
        if (geometryChanged) {
            targetPath.rewind()
            if (maskStroke) {
                targetPath.addSquircleRect(
                    width = size.width,
                    height = size.height,
                    topLeft = topLeftPx,
                    topRight = topRightPx,
                    bottomRight = bottomRightPx,
                    bottomLeft = bottomLeftPx,
                    extension = extension,
                )
                bounds = Rect(0f, 0f, size.width, size.height)
            } else {
                outside = null
                val inset = widthPx * 0.5f
                targetPath.addSquircleRect(
                    width = innerW,
                    height = innerH,
                    topLeft = (topLeftPx - inset).coerceAtLeast(0f),
                    topRight = (topRightPx - inset).coerceAtLeast(0f),
                    bottomRight = (bottomRightPx - inset).coerceAtLeast(0f),
                    bottomLeft = (bottomLeftPx - inset).coerceAtLeast(0f),
                    extension = extension,
                    squircleEnabled = squircleEnabled,
                )
            }
            lastSize = size
            lastTopLeftPx = topLeftPx
            lastTopRightPx = topRightPx
            lastBottomRightPx = bottomRightPx
            lastBottomLeftPx = bottomLeftPx
            lastExtension = extension
            lastSquircleEnabled = squircleEnabled
        }
        if (geometryChanged || widthChanged) {
            filledStroke = if (maskStroke) innerStroke(targetPath, strokeWidth) else null
            lastWidthPx = widthPx
        }
        val fill = filledStroke
        if (fill != null) {
            outside = null
            if (brush != null) {
                scope.drawPath(path = fill, brush = brush)
            } else {
                scope.drawPath(path = fill, color = color)
            }
            return
        }

        val previousStroke = cachedStroke
        val stroke = previousStroke?.takeIf { it.width == strokeWidth } ?: Stroke(width = strokeWidth).also { cachedStroke = it }
        if (!maskStroke) {
            scope.translate(widthPx * 0.5f, widthPx * 0.5f) {
                if (brush != null) {
                    drawPath(path = targetPath, brush = brush, style = stroke)
                } else {
                    drawPath(path = targetPath, color = color, style = stroke)
                }
            }
        } else {
            val previousMask = outside
            val mask = previousMask ?: Path().also { outside = it }
            if (geometryChanged || previousMask == null) {
                mask.rewind()
                mask.fillType = PathFillType.EvenOdd
                mask.addRect(bounds)
                mask.addPath(targetPath)
            }
            // Erase the outer half of the stroke without affecting the surface beneath it.
            scope.clipRect {
                drawContext.canvas.withSaveLayer(bounds, layerPaint) {
                    if (brush != null) {
                        drawPath(path = targetPath, brush = brush, style = stroke)
                    } else {
                        drawPath(path = targetPath, color = color, style = stroke)
                    }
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
        lastSize = Size.Unspecified
        lastWidthPx = Float.NaN
        lastTopLeftPx = Float.NaN
        lastTopRightPx = Float.NaN
        lastBottomRightPx = Float.NaN
        lastBottomLeftPx = Float.NaN
    }
}
