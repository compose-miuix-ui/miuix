// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material.internal

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import kotlin.math.ln
import kotlin.math.ln1p
import kotlin.math.pow

@InternalGraphicsResourceApi
const val DEFAULT_SQUIRCLE_EXTENSION = 1.1f

@InternalGraphicsResourceApi
const val MIN_SQUIRCLE_EXTENSION = 1f

@InternalGraphicsResourceApi
const val MAX_SQUIRCLE_EXTENSION = 2f

@InternalGraphicsResourceApi
fun sanitizeSquircleExtension(extension: Float): Float = if (extension.isNaN()) {
    DEFAULT_SQUIRCLE_EXTENSION
} else {
    extension.coerceIn(MIN_SQUIRCLE_EXTENSION, MAX_SQUIRCLE_EXTENSION)
}

// Distance from either rectangle edge to the 45° point on a unit-radius circular corner.
private const val CIRCULAR_DIAGONAL_INSET = 0.29289323f

private fun sanitizeCornerPx(px: Float, limit: Float): Float = if (px > 0f) px.coerceAtMost(limit) else 0f

@InternalGraphicsResourceApi
data class SquircleCorner(
    val width: Float,
    val height: Float,
    val smoothingX: Float,
    val smoothingY: Float,
) {
    companion object {
        val Empty = SquircleCorner(0f, 0f, 0f, 0f)
    }
}

@InternalGraphicsResourceApi
class SquircleGeometry(
    val width: Float,
    val height: Float,
    topLeftRadius: Float,
    topRightRadius: Float,
    bottomRightRadius: Float,
    bottomLeftRadius: Float,
    extension: Float,
) {
    private val scale = extension
    private val halfWidth = width * 0.5f
    private val halfHeight = height * 0.5f

    val topLeft: SquircleCorner
    val topRight: SquircleCorner
    val bottomRight: SquircleCorner
    val bottomLeft: SquircleCorner
    val isEmpty: Boolean

    init {
        val halfMin = minOf(halfWidth, halfHeight)
        val tl = sanitizeCornerPx(topLeftRadius, halfMin)
        val tr = sanitizeCornerPx(topRightRadius, halfMin)
        val br = sanitizeCornerPx(bottomRightRadius, halfMin)
        val bl = sanitizeCornerPx(bottomLeftRadius, halfMin)
        val smoothing = squircleSmoothingForExtension(scale)
        topLeft = resolveCorner(tl, smoothing)
        topRight = if (tr == tl) topLeft else resolveCorner(tr, smoothing)
        bottomRight = if (br == tl) topLeft else resolveCorner(br, smoothing)
        bottomLeft = if (bl == tl) topLeft else resolveCorner(bl, smoothing)
        isEmpty = maxOf(tl, tr, br, bl) == 0f
    }

    private fun resolveCorner(radius: Float, smoothing: Float): SquircleCorner {
        if (radius == 0f) return SquircleCorner.Empty
        return withSquircleCorner(halfWidth, halfHeight, radius, scale, smoothing, ::SquircleCorner)
    }

    fun addPath(path: Path) {
        val w = width
        val h = height
        if (isEmpty) {
            path.addRect(Rect(0f, 0f, w, h))
            return
        }
        val tl = topLeft
        val tr = topRight
        val br = bottomRight
        val bl = bottomLeft
        if (scale == 1f || (w == h && tl.width == halfWidth && tl == tr && tl == br && tl == bl)) {
            path.addRoundRect(
                RoundRect(0f, 0f, w, h, CornerRadius(tl.width), CornerRadius(tr.width), CornerRadius(br.width), CornerRadius(bl.width)),
                Path.Direction.Clockwise,
            )
            return
        }

        path.moveTo(tl.width, 0f)
        path.lineTo(w - tr.width, 0f)
        path.addCorner(tr, w - tr.width, tr.height, tr.width, -tr.height, horizontalFirst = true)
        path.lineTo(w, h - br.height)
        path.addCorner(br, w - br.width, h - br.height, br.width, br.height, horizontalFirst = false)
        path.lineTo(bl.width, h)
        path.addCorner(bl, bl.width, h - bl.height, -bl.width, bl.height, horizontalFirst = true)
        path.lineTo(0f, tl.height)
        path.addCorner(tl, tl.width, tl.height, -tl.width, -tl.height, horizontalFirst = false)
        path.close()
    }
}

internal inline fun <T> withSquircleCorner(
    halfWidth: Float,
    halfHeight: Float,
    radius: Float,
    extension: Float,
    smoothing: Float,
    block: (Float, Float, Float, Float) -> T,
): T {
    if (radius == 0f) return block(0f, 0f, 0f, 0f)
    val desiredSpan = radius * extension
    // Keep half the room between each circular tangent and the middle of its edge.
    // At a capsule tip the short-axis span reaches the midpoint with a quadratic term.
    val x = minOf(desiredSpan, radius + (halfWidth - radius) * 0.5f)
    val y = minOf(desiredSpan, radius + (halfHeight - radius) * 0.5f)
    val smoothingX = if (x == desiredSpan) smoothing else smoothingForScale(x / radius)
    val smoothingY = when (y) {
        x -> smoothingX
        desiredSpan -> smoothing
        else -> smoothingForScale(y / radius)
    }
    return block(x, y, smoothingX, smoothingY)
}

@OptIn(InternalGraphicsResourceApi::class)
private val defaultSquircleSmoothing = smoothingForScale(DEFAULT_SQUIRCLE_EXTENSION)

@OptIn(InternalGraphicsResourceApi::class)
internal fun squircleSmoothingForExtension(extension: Float): Float = if (extension == DEFAULT_SQUIRCLE_EXTENSION) {
    defaultSquircleSmoothing
} else {
    smoothingForScale(extension)
}

// Set each term of the implicit contour to 1/2 at the circular corner's 45° point.
private fun smoothingForScale(scale: Float): Float = if (scale > 1f) {
    (ln(0.5f) / ln1p(-CIRCULAR_DIAGONAL_INSET / scale) - 2f).coerceAtLeast(0f)
} else {
    0f
}

@OptIn(InternalGraphicsResourceApi::class)
private fun Path.addCorner(corner: SquircleCorner, cx: Float, cy: Float, dx: Float, dy: Float, horizontalFirst: Boolean) {
    if (corner.width == 0f) return
    val firstSmoothing = if (horizontalFirst) corner.smoothingX else corner.smoothingY
    val secondSmoothing = if (horizontalFirst) corner.smoothingY else corner.smoothingX
    addCornerHalf(cx, cy, dx, dy, firstSmoothing, secondSmoothing, horizontalFirst, reverse = false)
    addCornerHalf(cx, cy, dx, dy, secondSmoothing, firstSmoothing, !horizontalFirst, reverse = true)
}

/** Cubic Hermite approximation of the same implicit contour used by the shader. */
private fun Path.addCornerHalf(
    cx: Float,
    cy: Float,
    dx: Float,
    dy: Float,
    smoothing: Float,
    otherSmoothing: Float,
    horizontal: Boolean,
    reverse: Boolean,
) {
    val exponent = 2f + smoothing
    val otherExponent = 2f + otherSmoothing
    val end = 0.5f.pow(1f / exponent)
    val first = end * 0.2f * smoothing.coerceAtMost(1f)
    val segments = if (first > 0f) 4 else 3

    fun position(index: Int): Float {
        val step = if (reverse) segments - index else index
        return when (step) {
            0 -> 0f
            segments -> end
            else -> first + (end - first) * (step - (segments - 3)) / 3f
        }
    }

    var q = position(0)
    var v = cornerHeight(q, exponent, otherExponent)
    var slope = cornerSlope(q, v, exponent, otherExponent)
    for (index in 1..segments) {
        val nextQ = position(index)
        val nextV = cornerHeight(nextQ, exponent, otherExponent)
        val nextSlope = cornerSlope(nextQ, nextV, exponent, otherExponent)
        val handle = (nextQ - q) / 3f
        val u1 = q + handle
        val u2 = nextQ - handle
        // Align the endpoint and its adjacent control points with the straight edge for zero curvature.
        val v1 = if (smoothing > 0f && nextQ == 0f) nextV else v + handle * slope
        val v2 = if (smoothing > 0f && q == 0f) v else nextV - handle * nextSlope
        if (horizontal) {
            cubicTo(cx + dx * u1, cy + dy * v1, cx + dx * u2, cy + dy * v2, cx + dx * nextQ, cy + dy * nextV)
        } else {
            cubicTo(cx + dx * v1, cy + dy * u1, cx + dx * v2, cy + dy * u2, cx + dx * nextV, cy + dy * nextQ)
        }
        q = nextQ
        v = nextV
        slope = nextSlope
    }
}

// The shared contour is qx^ex + qy^ey = 1. An exponent above two gives zero
// curvature at the straight edge. An exponent of two restores the curved cap tip.
private fun cornerHeight(q: Float, exponent: Float, otherExponent: Float): Float = if (q == 0f) 1f else (1f - q.pow(exponent)).pow(1f / otherExponent)

private fun cornerSlope(q: Float, height: Float, exponent: Float, otherExponent: Float): Float = if (q == 0f) -0f else -exponent * q.pow(exponent - 1f) / (otherExponent * height.pow(otherExponent - 1f))
