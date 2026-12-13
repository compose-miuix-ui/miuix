// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.math.expm1
import kotlin.math.ln1p
import kotlin.math.pow

/** Shared default constants for every squircle API in this module. */
object SquircleDefaults {

    /** Maximum corner span relative to `cornerRadius`. 1.0 = circular arc, 1.1 = continuous corner. */
    val Extension = 1.1f

    /** Inclusive lower bound for [Extension]. */
    val ExtensionMin = 1f

    /** Inclusive upper bound for [Extension]. */
    val ExtensionMax = 2f
}

// Finite cap for Dp.Infinity so RoundedCornerShape fallback never computes Inf / Inf = NaN.
private const val MAX_SAFE_CORNER_DP = 1_048_576f

// Distance from either rectangle edge to the 45° point on a unit-radius circular corner.
private const val CIRCULAR_DIAGONAL_INSET = 0.29289323f

private const val LN_HALF = -0.6931472f
private const val HALF_CORNER_SEGMENTS = 3
private const val HALF_CORNER_POINT_COUNT = HALF_CORNER_SEGMENTS * 3 + 1
private const val CORNER_POINT_COUNT = HALF_CORNER_SEGMENTS * 2 * 3 + 1

/**
 * Reusable scratch buffers and last-used normalized `(unitX, unitY)` corner contour so repeated
 * main-thread `addSquircleRect` calls allocate 0 bytes and skip transcendental math across matching
 * corners and animation frames.
 */
private class SquirclePathScratch {
    val px = FloatArray(CORNER_POINT_COUNT)
    val py = FloatArray(CORNER_POINT_COUNT)
    val hull = IntArray(CORNER_POINT_COUNT)
    val unitX = FloatArray(CORNER_POINT_COUNT)
    val unitY = FloatArray(CORNER_POINT_COUNT)
    var cachedSmoothingX = Float.NaN
    var cachedSmoothingY = Float.NaN

    fun ensureUnitCorner(smoothingX: Float, smoothingY: Float) {
        if (smoothingX == cachedSmoothingX && smoothingY == cachedSmoothingY) return
        val ex = 2f + smoothingX
        val ey = 2f + smoothingY
        val midInsetX = -expm1(LN_HALF / ex)
        val midInsetY = if (smoothingX == smoothingY) midInsetX else -expm1(LN_HALF / ey)

        writeUnitCornerHalf(
            smoothing = smoothingX,
            exponent = ex,
            otherExponent = ey,
            end = 1f - midInsetX,
            midInset = midInsetX,
            otherMidInset = midInsetY,
            forward = true,
            unitX = unitX,
            unitY = unitY,
        )
        if (smoothingX == smoothingY) {
            for (i in 0 until HALF_CORNER_POINT_COUNT - 1) {
                val mirror = CORNER_POINT_COUNT - 1 - i
                unitX[mirror] = unitY[i]
                unitY[mirror] = unitX[i]
            }
        } else {
            writeUnitCornerHalf(
                smoothing = smoothingY,
                exponent = ey,
                otherExponent = ex,
                end = 1f - midInsetY,
                midInset = midInsetY,
                otherMidInset = midInsetX,
                forward = false,
                unitX = unitX,
                unitY = unitY,
            )
        }
        cachedSmoothingX = smoothingX
        cachedSmoothingY = smoothingY
    }
}

@OptIn(ExperimentalAtomicApi::class)
private val scratchSlot = AtomicReference<SquirclePathScratch?>(SquirclePathScratch())

/**
 * Appends the same continuous-corner silhouette used by the squircle modifiers.
 * Use this for custom drawing, outlines, and path-based effects.
 *
 * Pass `squircleEnabled = false` (typically forwarded from [isSquircleEnabled]) to append a
 * plain rounded rectangle of the same dimensions.
 *
 * @param width The width of the rectangle in pixels; nothing is appended when not positive.
 * @param height The height of the rectangle in pixels; nothing is appended when not positive.
 * @param cornerRadius The corner radius in pixels, clamped to half the smaller side.
 * @param extension The corner-tile size as a multiple of [cornerRadius], clamped to
 *   [SquircleDefaults.ExtensionMin]..[SquircleDefaults.ExtensionMax].
 * @param squircleEnabled When `false`, appends a plain rounded rectangle instead of the squircle
 *   silhouette; typically forwarded from [isSquircleEnabled].
 */
fun Path.addSquircleRect(
    width: Float,
    height: Float,
    cornerRadius: Float,
    extension: Float = SquircleDefaults.Extension,
    squircleEnabled: Boolean = true,
) = addSquircleRect(width, height, cornerRadius, cornerRadius, cornerRadius, cornerRadius, extension, squircleEnabled)

/** Physical-corner variant of [addSquircleRect], for grouped surfaces with square joining edges. */
fun Path.addSquircleRect(
    width: Float,
    height: Float,
    topLeft: Float,
    topRight: Float,
    bottomRight: Float,
    bottomLeft: Float,
    extension: Float = SquircleDefaults.Extension,
    squircleEnabled: Boolean = true,
) {
    if (!(width > 0f && height > 0f)) return
    if (!squircleEnabled) {
        val halfMin = minOf(width, height) * 0.5f
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = width,
                bottom = height,
                topLeftCornerRadius = CornerRadius(sanitizeCornerPx(topLeft, halfMin)),
                topRightCornerRadius = CornerRadius(sanitizeCornerPx(topRight, halfMin)),
                bottomRightCornerRadius = CornerRadius(sanitizeCornerPx(bottomRight, halfMin)),
                bottomLeftCornerRadius = CornerRadius(sanitizeCornerPx(bottomLeft, halfMin)),
            ),
        )
        return
    }
    SquircleGeometry(width, height, topLeft, topRight, bottomRight, bottomLeft, extension).addPath(this)
}

internal fun sanitizePositiveDp(value: Dp): Dp {
    val raw = value.value
    if (!(raw > 0f)) return 0.dp
    return if (raw <= MAX_SAFE_CORNER_DP) value else MAX_SAFE_CORNER_DP.dp
}

internal fun sanitizeExtension(extension: Float): Float = if (extension.isNaN()) {
    SquircleDefaults.Extension
} else {
    extension.coerceIn(SquircleDefaults.ExtensionMin, SquircleDefaults.ExtensionMax)
}

private fun sanitizeCornerPx(px: Float, limit: Float): Float = if (px > 0f) px.coerceAtMost(limit) else 0f

internal data class SquircleCorner(
    val width: Float,
    val height: Float,
    val smoothingX: Float,
    val smoothingY: Float,
) {
    companion object {
        val Empty = SquircleCorner(0f, 0f, 0f, 0f)
    }
}

internal class SquircleGeometry(
    val width: Float,
    val height: Float,
    topLeftRadius: Float,
    topRightRadius: Float,
    bottomRightRadius: Float,
    bottomLeftRadius: Float,
    extension: Float,
) {
    private val scale = sanitizeExtension(extension)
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
        val smoothing = smoothingForScale(scale)
        topLeft = resolveCorner(tl, smoothing)
        topRight = if (tr == tl) topLeft else resolveCorner(tr, smoothing)
        bottomRight = if (br == tl) topLeft else resolveCorner(br, smoothing)
        bottomLeft = if (bl == tl) topLeft else resolveCorner(bl, smoothing)
        isEmpty = maxOf(tl, tr, br, bl) == 0f
    }

    private fun resolveCorner(radius: Float, smoothing: Float): SquircleCorner {
        if (radius == 0f) return SquircleCorner.Empty
        val desiredSpan = radius * scale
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
        return SquircleCorner(
            width = x,
            height = y,
            smoothingX = smoothingX,
            smoothingY = smoothingY,
        )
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
        if (scale == 1f) {
            path.addRoundRect(
                RoundRect(0f, 0f, w, h, CornerRadius(tl.width), CornerRadius(tr.width), CornerRadius(br.width), CornerRadius(bl.width)),
                Path.Direction.Clockwise,
            )
            return
        }

        @OptIn(ExperimentalAtomicApi::class)
        val scratch = scratchSlot.exchange(null) ?: SquirclePathScratch()
        try {
            path.moveTo(tl.width, 0f)
            path.lineTo(w - tr.width, 0f)
            path.addCorner(tr, ox = w, oy = 0f, sx = -tr.width, sy = tr.height, horizontalFirst = true, scratch)
            path.lineTo(w, h - br.height)
            path.addCorner(br, ox = w, oy = h, sx = -br.width, sy = -br.height, horizontalFirst = false, scratch)
            path.lineTo(bl.width, h)
            path.addCorner(bl, ox = 0f, oy = h, sx = bl.width, sy = -bl.height, horizontalFirst = true, scratch)
            path.lineTo(0f, tl.height)
            path.addCorner(tl, ox = 0f, oy = 0f, sx = tl.width, sy = tl.height, horizontalFirst = false, scratch)
            path.close()
        } finally {
            @OptIn(ExperimentalAtomicApi::class)
            scratchSlot.store(scratch)
        }
    }
}

// Set each term of the implicit contour to 1/2 at the circular corner's 45° point.
private fun smoothingForScale(scale: Float): Float = if (scale > 1f) {
    (LN_HALF / ln1p(-CIRCULAR_DIAGONAL_INSET / scale) - 2f).coerceAtLeast(0f)
} else {
    0f
}

/**
 * Maps the cached normalized 6-cubic G1 contour onto the outer rectangle vertex `(ox, oy)` so
 * straight-edge endpoints experience zero cancellation, then projects sub-ULP Float32 rounding
 * jitter onto the clockwise convex hull required by Skia's zero-tolerance `Path.isConvex`.
 */
private fun Path.addCorner(
    corner: SquircleCorner,
    ox: Float,
    oy: Float,
    sx: Float,
    sy: Float,
    horizontalFirst: Boolean,
    scratch: SquirclePathScratch,
) {
    if (corner.width == 0f) return
    scratch.ensureUnitCorner(corner.smoothingX, corner.smoothingY)
    val unitX = scratch.unitX
    val unitY = scratch.unitY
    val px = scratch.px
    val py = scratch.py
    if (horizontalFirst) {
        for (i in 0 until CORNER_POINT_COUNT) {
            px[i] = ox + sx * unitX[i]
            py[i] = oy + sy * unitY[i]
        }
    } else {
        for (i in 0 until CORNER_POINT_COUNT) {
            val src = CORNER_POINT_COUNT - 1 - i
            px[i] = ox + sx * unitX[src]
            py[i] = oy + sy * unitY[src]
        }
    }
    enforceConvexCorner(px, py, ox, oy, scratch.hull)
    for (i in 1 until CORNER_POINT_COUNT step 3) {
        cubicTo(px[i], py[i], px[i + 1], py[i + 1], px[i + 2], py[i + 2])
    }
}

/**
 * Evaluates one 45° normalized half-corner from its straight edge (`u = 0`) to the shared diagonal
 * midpoint into `(unitX, unitY)` ordered from the horizontal tangent `(1, 0)` to `(0, 1)`.
 */
private fun writeUnitCornerHalf(
    smoothing: Float,
    exponent: Float,
    otherExponent: Float,
    end: Float,
    midInset: Float,
    otherMidInset: Float,
    forward: Boolean,
    unitX: FloatArray,
    unitY: FloatArray,
) {
    fun setUnit(halfIndex: Int, alongInset: Float, edgeInset: Float) {
        if (forward) {
            unitX[halfIndex] = alongInset
            unitY[halfIndex] = edgeInset
        } else {
            val target = CORNER_POINT_COUNT - 1 - halfIndex
            unitX[target] = edgeInset
            unitY[target] = alongInset
        }
    }

    setUnit(0, alongInset = 1f, edgeInset = 0f)
    var q = 0f
    var inset = 0f
    var slope = 0f
    for (step in 1..HALF_CORNER_SEGMENTS) {
        val isMid = step == HALF_CORNER_SEGMENTS
        val nextQ = if (isMid) end else end * (step.toFloat() / HALF_CORNER_SEGMENTS)
        val nextInset = if (isMid) otherMidInset else cornerInset(nextQ, exponent, otherExponent)
        val nextSlope = cornerInsetSlope(nextQ, nextInset, exponent, otherExponent)
        val u1: Float
        val d1: Float
        val u2: Float
        val d2: Float
        if (step == 1 && smoothing > 0f) {
            val joinU = if (nextSlope > 0f) (nextQ - nextInset / nextSlope).coerceIn(0f, nextQ) else nextQ * (2f / 3f)
            val midD = nextInset * 0.125f
            val exactMidU = if (midD > 0f) (-expm1(otherExponent * ln1p(-midD))).pow(1f / exponent) else 0f
            u1 = ((8f * exactMidU - nextQ) / 3f - joinU).coerceIn(0f, joinU)
            d1 = 0f
            u2 = joinU
            d2 = 0f
        } else {
            val handle = (nextQ - q) / 3f
            val apexU = if (nextSlope > slope) {
                ((nextInset - inset + slope * q - nextSlope * nextQ) / (slope - nextSlope)).coerceIn(q, nextQ)
            } else {
                (q + nextQ) * 0.5f
            }
            val h1 = minOf(handle, apexU - q)
            val h2 = minOf(handle, nextQ - apexU)
            u1 = q + h1
            d1 = (inset + h1 * slope).coerceIn(inset, nextInset)
            u2 = nextQ - h2
            d2 = (nextInset - h2 * nextSlope).coerceIn(inset, nextInset)
        }
        val base = (step - 1) * 3
        setUnit(base + 1, 1f - u1, d1)
        setUnit(base + 2, 1f - u2, d2)
        if (!isMid) {
            setUnit(base + 3, 1f - nextQ, nextInset)
        } else if (forward) {
            setUnit(base + 3, midInset, nextInset)
        }
        q = nextQ
        inset = nextInset
        slope = nextSlope
    }
}

/**
 * Repairs Float32 rounding at collinear G1 joins so every distinct consecutive triple turns strictly
 * clockwise (or stays collinear on an axis-aligned rectangle edge), guaranteeing `Path.isConvex`
 * across FMA and non-FMA pipelines with at most a 1-2 ULP shift toward `(ox, oy)`.
 */
private fun enforceConvexCorner(
    px: FloatArray,
    py: FloatArray,
    ox: Float,
    oy: Float,
    hull: IntArray,
) {
    val last = CORNER_POINT_COUNT - 1
    val xAsc = px[last] >= px[0]
    val yAsc = py[last] >= py[0]
    for (i in 1 until last) {
        px[i] = if (xAsc) px[i].coerceIn(px[i - 1], px[last]) else px[i].coerceIn(px[last], px[i - 1])
        py[i] = if (yAsc) py[i].coerceIn(py[i - 1], py[last]) else py[i].coerceIn(py[last], py[i - 1])
    }

    var hullSize = 0
    for (i in 0..last) {
        val xi = px[i]
        val yi = py[i]
        if (hullSize > 0 && xi == px[hull[hullSize - 1]] && yi == py[hull[hullSize - 1]]) {
            if (i == last) hull[hullSize - 1] = last
            continue
        }
        while (hullSize >= 2) {
            val a = hull[hullSize - 2]
            val b = hull[hullSize - 1]
            if (isConvexTurn(px[a], py[a], px[b], py[b], xi, yi)) break
            hullSize--
        }
        hull[hullSize++] = i
    }

    if (hullSize == CORNER_POINT_COUNT) return

    var activePrev = -1
    for (h in 0 until hullSize - 1) {
        var prev = activePrev
        var cur = hull[h]
        val c = hull[h + 1]
        if (c > cur + 1) {
            val next = if (h + 2 < hullSize) hull[h + 2] else -1
            val cx = px[c]
            val cy = py[c]
            for (i in (cur + 1) until c) {
                val curX = px[cur]
                val curY = py[cur]
                val x0 = if (xAsc) px[i].coerceIn(curX, cx) else px[i].coerceIn(cx, curX)
                val y0 = if (yAsc) py[i].coerceIn(curY, cy) else py[i].coerceIn(cy, curY)
                val x1 = stepTowards(x0, ox)
                val y1 = stepTowards(y0, oy)
                val x2 = stepTowards(x1, ox)
                val y2 = stepTowards(y1, oy)
                var placed = false
                for (attempt in 0 until 5) {
                    val qx = when (attempt) {
                        0 -> x1
                        1 -> x0
                        2, 3 -> x1
                        else -> x2
                    }
                    val qy = when (attempt) {
                        0 -> y0
                        1, 2 -> y1
                        3 -> y2
                        else -> y2
                    }
                    val inX = if (xAsc) qx >= curX && qx <= cx else qx >= cx && qx <= curX
                    val inY = if (yAsc) qy >= curY && qy <= cy else qy >= cy && qy <= curY
                    if (!inX || !inY) continue
                    if ((qx == curX && qy == curY) || (qx == cx && qy == cy)) continue
                    if (prev >= 0 && !isConvexTurn(px[prev], py[prev], curX, curY, qx, qy)) continue
                    if (!isConvexTurn(curX, curY, qx, qy, cx, cy)) continue
                    if (next >= 0 && !isConvexTurn(qx, qy, cx, cy, px[next], py[next])) continue
                    px[i] = qx
                    py[i] = qy
                    prev = cur
                    cur = i
                    placed = true
                    break
                }
                if (!placed) {
                    px[i] = curX
                    py[i] = curY
                }
            }
        }
        activePrev = cur
    }
}

private fun stepTowards(value: Float, target: Float): Float {
    if (value == target) return target
    if (value == 0f) return Float.fromBits(if (target > 0f) 1 else (Int.MIN_VALUE or 1))
    val delta = if ((target > value) == (value > 0f)) 1 else -1
    return Float.fromBits(value.toRawBits() + delta)
}

private fun isConvexTurn(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float): Boolean {
    if ((ay == by && by == cy) || (ax == bx && bx == cx)) return true
    val dx1 = bx - ax
    val dy1 = by - ay
    val dx2 = cx - bx
    val dy2 = cy - by
    return dx1 * dy2 - dy1 * dx2 > 0f
}

// The shared contour is qx^ex + qy^ey = 1. Evaluating inset = 1 - qy via expm1/ln1p preserves full
// mantissa precision near q = 0 where 1f - q.pow(ex) would suffer catastrophic cancellation.
private fun cornerInset(q: Float, exponent: Float, otherExponent: Float): Float = if (q <= 0f) 0f else -expm1(ln1p(-q.pow(exponent)) / otherExponent)

private fun cornerInsetSlope(q: Float, inset: Float, exponent: Float, otherExponent: Float): Float = if (q <= 0f) 0f else exponent * q.pow(exponent - 1f) / (otherExponent * (1f - inset).pow(otherExponent - 1f))
