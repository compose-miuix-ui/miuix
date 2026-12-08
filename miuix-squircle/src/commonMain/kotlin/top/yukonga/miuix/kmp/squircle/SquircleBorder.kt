// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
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
 * Squircle stroke around this layout, inset by half the stroke width so it lines up with a
 * same-radius [squircleBackground] / [squircleSurface]. Path-based; no shader required, rebuilt
 * only when geometry changes. Falls back to `Modifier.border(...)` with `RoundedCornerShape`
 * whenever [isSquircleEnabled] is `false`, keeping borders aligned with the fill APIs' fallback.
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
 * Fully deferred-read variant of [squircleBorder] supporting dynamic corner radii and optional
 * [Brush] strokes, sampled entirely in the draw phase without recomposition.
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
 * Per-corner fully deferred-read variant of [squircleBorder]. Corner ordering matches
 * [RoundedCornerShape] and respects `LocalLayoutDirection`.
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
): Modifier = this then DynamicSquircleBorderElement(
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

private data class DynamicSquircleBorderElement(
    val width: () -> Dp,
    val color: () -> Color,
    val brush: (() -> Brush?)?,
    val topStart: () -> Dp,
    val topEnd: () -> Dp,
    val bottomEnd: () -> Dp,
    val bottomStart: () -> Dp,
    val extension: () -> Float,
) : ModifierNodeElement<DynamicSquircleBorderNode>() {
    override fun create(): DynamicSquircleBorderNode = DynamicSquircleBorderNode(
        width = width,
        color = color,
        brush = brush,
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        extension = extension,
    )

    override fun update(node: DynamicSquircleBorderNode) {
        node.updateParams(width, color, brush, topStart, topEnd, bottomEnd, bottomStart, extension)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "squircleBorder"
    }
}

private class DynamicSquircleBorderNode(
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
        val strokeBrush = brush?.invoke()
        val strokeColor = if (strokeBrush == null) color() else Color.Unspecified
        if (strokeBrush != null || (strokeColor.isSpecified && strokeColor.alpha > 0f)) {
            val rawWidth = width()
            if (rawWidth.value > 0f) {
                val ts = sanitizePositiveDp(topStart()).toPx()
                val te = sanitizePositiveDp(topEnd()).toPx()
                val be = sanitizePositiveDp(bottomEnd()).toPx()
                val bs = sanitizePositiveDp(bottomStart()).toPx()
                val flip = layoutDirection == LayoutDirection.Rtl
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
                    squircleEnabled = currentValueOf(LocalSquircleEnabled) && isRuntimeShaderSupported(),
                )
            }
        }
        drawContent()
    }

    override fun onDetach() {
        strokeCache.clear()
    }
}

private class SquircleStrokeCache {
    private var path: Path? = null
    private var cachedStroke: Stroke? = null
    private var lastSize: Size = Size.Unspecified
    private var lastWidthPx: Float = Float.NaN
    private var lastTopLeftPx: Float = Float.NaN
    private var lastTopRightPx: Float = Float.NaN
    private var lastBottomRightPx: Float = Float.NaN
    private var lastBottomLeftPx: Float = Float.NaN
    private var lastExtension: Float = Float.NaN
    private var lastSquircleEnabled: Boolean = true

    fun drawStroke(
        scope: ContentDrawScope,
        color: Color,
        widthPx: Float,
        cornerRadiusPx: Float,
        extension: Float,
        squircleEnabled: Boolean,
    ) = drawStroke(
        scope = scope,
        color = color,
        brush = null,
        widthPx = widthPx,
        topLeftPx = cornerRadiusPx,
        topRightPx = cornerRadiusPx,
        bottomRightPx = cornerRadiusPx,
        bottomLeftPx = cornerRadiusPx,
        extension = extension,
        squircleEnabled = squircleEnabled,
    )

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
        val halfStroke = widthPx * 0.5f
        val existingStroke = cachedStroke
        val existingPath = path
        val targetPath: Path
        val targetStroke: Stroke
        if (existingStroke != null &&
            existingPath != null &&
            lastSize == size &&
            lastWidthPx == widthPx &&
            lastTopLeftPx == topLeftPx &&
            lastTopRightPx == topRightPx &&
            lastBottomRightPx == bottomRightPx &&
            lastBottomLeftPx == bottomLeftPx &&
            lastExtension == extension &&
            lastSquircleEnabled == squircleEnabled
        ) {
            targetPath = existingPath
            targetStroke = existingStroke
        } else {
            targetPath = (existingPath ?: Path().also { path = it }).apply {
                rewind()
                addSquircleRect(
                    width = innerW,
                    height = innerH,
                    topLeft = if (topLeftPx > 0f) (topLeftPx - halfStroke).coerceAtLeast(0f) else 0f,
                    topRight = if (topRightPx > 0f) (topRightPx - halfStroke).coerceAtLeast(0f) else 0f,
                    bottomRight = if (bottomRightPx > 0f) (bottomRightPx - halfStroke).coerceAtLeast(0f) else 0f,
                    bottomLeft = if (bottomLeftPx > 0f) (bottomLeftPx - halfStroke).coerceAtLeast(0f) else 0f,
                    extension = extension,
                    squircleEnabled = squircleEnabled,
                )
            }
            targetStroke = (existingStroke?.takeIf { it.width == widthPx } ?: Stroke(width = widthPx)).also {
                cachedStroke = it
            }
            lastSize = size
            lastWidthPx = widthPx
            lastTopLeftPx = topLeftPx
            lastTopRightPx = topRightPx
            lastBottomRightPx = bottomRightPx
            lastBottomLeftPx = bottomLeftPx
            lastExtension = extension
            lastSquircleEnabled = squircleEnabled
        }
        scope.translate(halfStroke, halfStroke) {
            if (brush != null) {
                drawPath(path = targetPath, brush = brush, style = targetStroke)
            } else {
                drawPath(path = targetPath, color = color, style = targetStroke)
            }
        }
    }

    fun clear() {
        path = null
        cachedStroke = null
        lastSize = Size.Unspecified
        lastWidthPx = Float.NaN
        lastTopLeftPx = Float.NaN
        lastTopRightPx = Float.NaN
        lastBottomRightPx = Float.NaN
        lastBottomLeftPx = Float.NaN
    }
}
