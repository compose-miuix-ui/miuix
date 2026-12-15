// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.internal

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.DropShadowPainter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
internal fun Modifier.squircleDropShadow(
    cornerRadius: Dp,
    shadow: Shadow,
): Modifier = dropShadow(rememberSquircleShadowShape(cornerRadius, shadow), shadow)

@Composable
private fun rememberSquircleShadowShape(cornerRadius: Dp, shadow: Shadow): Shape {
    val safeCornerRadius = sanitizeShadowCorner(cornerRadius)
    return if (isSquircleEnabled()) {
        remember(safeCornerRadius, shadow.radius, shadow.spread) {
            SquircleShadowShape(safeCornerRadius, shadow.radius, shadow.spread)
        }
    } else {
        remember(safeCornerRadius) { RoundedCornerShape(safeCornerRadius) }
    }
}

private data class SquircleShadowShape(
    private val cornerRadius: Dp,
    private val blurRadius: Dp,
    private val spread: Dp,
) : Shape {
    private val roundedShape = RoundedCornerShape(cornerRadius)

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val radiusPx = cornerRadius.toPx().coerceAtLeast(0f)
        if (radiusPx == 0f) return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        val halfMin = size.minDimension * 0.5f
        val halfMax = size.maxDimension * 0.5f
        val clampedRadius = radiusPx.coerceAtMost(halfMin)
        if (clampedRadius >= halfMax) {
            return roundedShape.createOutline(size, layoutDirection, density)
        }
        // Bound the smooth-path bitmap; larger surfaces retain the original rounded shadow.
        val outset = 2f * blurRadius.toPx() + 2f * spread.toPx()
        val width = ceil(size.width + outset)
        val height = ceil(size.height + outset)
        if (maxOf(width, height) <= MAX_SHADOW_DIMENSION && width * height <= MAX_SHADOW_AREA) {
            Outline.Generic(Path().apply { addSquircleRect(size.width, size.height, clampedRadius) })
        } else {
            roundedShape.createOutline(size, layoutDirection, density)
        }
    }
}

// Finite cap for Dp.Infinity so RoundedCornerShape fallback never computes Inf / Inf = NaN.
private const val MAX_SAFE_CORNER_DP = 1_048_576f

private fun sanitizeShadowCorner(cornerRadius: Dp): Dp = when {
    cornerRadius.value <= 0f || cornerRadius.value.isNaN() -> 0.dp
    cornerRadius.value > MAX_SAFE_CORNER_DP -> MAX_SAFE_CORNER_DP.dp
    else -> cornerRadius
}

private const val MAX_SHADOW_DIMENSION = 4096f
private const val MAX_SHADOW_AREA = MAX_SHADOW_DIMENSION * 2160f

/** A small shadow tile reused for every height of a popup's vertical reveal. */
internal class PopupRevealShadow(
    private val cornerRadius: Dp,
    private val squircleEnabled: Boolean,
    private val shadow: Shadow,
) {
    private val x = ShadowSlices()
    private val y = ShadowSlices()
    private var tile: ShadowTile? = null
    private var panelSize = Size.Zero
    private var panelDensity = 0f
    private var rasterScale = 1f
    private var padding = 0

    fun draw(scope: DrawScope, visibleHeight: Float) = with(scope) {
        if (size.width <= 0f || size.height <= 0f) return@with
        val cached = tile
        val current = if (cached != null && size == panelSize && density == panelDensity) cached else prepareTile(size, density)
        y.set(current.height, current.padding, visibleHeight.roundToInt().coerceAtLeast(1), padding, rasterScale)
        val blurDiameter = 2f * shadow.radius.toPx()
        val sourceHeight = current.height / rasterScale
        val alpha = if (blurDiameter > 0f && visibleHeight < minOf(sourceHeight, blurDiameter)) {
            // Account for the overlapping blur bands without shortening their reach.
            shadowCoverage(visibleHeight / blurDiameter) / shadowCoverage(sourceHeight / blurDiameter)
        } else {
            1f
        }
        translate(shadow.offset.x.toPx(), shadow.offset.y.toPx()) {
            for (row in 0 until y.count) {
                for (column in 0 until x.count) {
                    drawImage(
                        image = current.image,
                        srcOffset = IntOffset(x.source[column], y.source[row]),
                        srcSize = IntSize(x.sourceLength(column), y.sourceLength(row)),
                        dstOffset = IntOffset(x.destination[column], y.destination[row]),
                        dstSize = IntSize(x.destinationLength(column), y.destinationLength(row)),
                        alpha = alpha,
                    )
                }
            }
        }
    }

    private fun shadowCoverage(relativeHeight: Float): Float {
        val uncovered = 1f - relativeHeight.coerceAtMost(1f)
        return 1f - uncovered * uncovered * uncovered
    }

    private fun prepareTile(size: Size, density: Float): ShadowTile {
        val rasterDensity = density.coerceAtMost(MAX_POPUP_SHADOW_DENSITY)
        rasterScale = rasterDensity / density
        val safeCornerRadius = sanitizeShadowCorner(cornerRadius)
        val cornerSpan = safeCornerRadius.value * (if (squircleEnabled) SquircleDefaults.Extension else 1f)
        // Sample a flat center pixel beyond the corner and the blur's transition on both sides.
        val margin = (shadow.radius + shadow.spread).value
        val maxSide = 2 * ceil((cornerSpan + 2 * margin) * rasterDensity).toInt() + 1
        val sourceWidth = (size.width * rasterScale).roundToInt().coerceIn(1, maxSide)
        val sourceHeight = (size.height * rasterScale).roundToInt().coerceIn(1, maxSide)
        val current = tile?.takeIf { it.width == sourceWidth && it.height == sourceHeight && it.density == rasterDensity }
            ?: recordTile(sourceWidth, sourceHeight, rasterDensity).also { tile = it }

        panelSize = size
        panelDensity = density
        padding = ceil(margin * density).toInt()
        x.set(current.width, current.padding, size.width.roundToInt().coerceAtLeast(1), padding, rasterScale)
        return current
    }

    private fun recordTile(width: Int, height: Int, density: Float): ShadowTile {
        val safeCornerRadius = sanitizeShadowCorner(cornerRadius)
        val shape = if (squircleEnabled) {
            SquircleShadowShape(safeCornerRadius, shadow.radius, shadow.spread)
        } else {
            RoundedCornerShape(safeCornerRadius)
        }
        // Don't add temporary tile sizes to the host's shadow cache.
        val painter = DropShadowPainter(shape, shadow)
        val padding = ceil((shadow.radius + shadow.spread).value * density).toInt()
        val image = ImageBitmap(width + padding * 2, height + padding * 2)
        CanvasDrawScope().draw(
            density = Density(density),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image),
            size = Size(image.width.toFloat(), image.height.toFloat()),
        ) {
            translate(padding - shadow.offset.x.toPx(), padding - shadow.offset.y.toPx()) {
                with(painter) { draw(Size(width.toFloat(), height.toFloat())) }
            }
        }
        return ShadowTile(image, width, height, padding, density)
    }

    private class ShadowTile(val image: ImageBitmap, val width: Int, val height: Int, val padding: Int, val density: Float)

    private class ShadowSlices {
        val source = IntArray(4)
        val destination = IntArray(4)
        var count = 0
            private set

        fun sourceLength(index: Int): Int = source[index + 1] - source[index]

        fun destinationLength(index: Int): Int = destination[index + 1] - destination[index]

        fun set(sourceSize: Int, sourcePadding: Int, targetSize: Int, targetPadding: Int, rasterScale: Float) {
            destination[0] = -targetPadding
            if (sourceSize == targetSize && sourcePadding == targetPadding) {
                source[1] = sourceSize + 2 * sourcePadding
                destination[1] = targetSize + targetPadding
                count = 1
                return
            }

            source[3] = sourceSize + 2 * sourcePadding
            destination[3] = targetSize + targetPadding
            val sourceEdge = sourceSize / 2
            val targetEdge = (sourceEdge / rasterScale).roundToInt()
            if (targetSize > 2 * targetEdge) {
                // Keep the soft corners and stretch only the flat pixel along the center.
                source[1] = sourcePadding + sourceEdge
                source[2] = source[1] + 1
                destination[1] = targetEdge
                destination[2] = targetSize - targetEdge
            } else {
                // Small reveals compress the corner bands, but keep the outer blur on each edge.
                source[1] = sourcePadding
                source[2] = sourcePadding + sourceSize
                destination[1] = 0
                destination[2] = targetSize
            }
            count = 3
        }
    }
}

// Very dense displays scale the tile instead of increasing the offscreen bitmap without limit.
private const val MAX_POPUP_SHADOW_DENSITY = 4f
