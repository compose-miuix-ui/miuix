// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared.internal

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathIterator
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.nav.shared.NavSharedTransitionScope
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

/**
 * [NavSharedTransitionScope.OverlayClip] backed by a standard Compose [Shape].
 */
@Immutable
internal data class ShapeOverlayClip(
    val shape: Shape,
) : NavSharedTransitionScope.OverlayClip {
    override fun getClipPath(
        userState: NavSharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path? {
        if (!bounds.isFinite || bounds.isEmpty) return null
        val path = Path()
        if (!appendOutlineAtBounds(path, shape.createOutline(bounds.size, layoutDirection, density), bounds)) {
            return null
        }
        return path
    }
}

/**
 * Reusable zero-hot-path-allocation outline morpher between two arbitrary single-contour [Shape]s
 * (rectangles, rounded rectangles, circles/pills, Miuix squircles, and custom polygons).
 */
internal class NavShapeMorph {
    private val outputPath by lazy(LazyThreadSafetyMode.NONE) { Path() }
    private val scratchMatrix by lazy(LazyThreadSafetyMode.NONE) { Matrix() }
    private val lowerSampler = NormalizedOutlineSampler()
    private val upperSampler = NormalizedOutlineSampler()

    fun morphClipPath(
        lowerShape: Shape,
        lowerSize: Size,
        upperShape: Shape,
        upperSize: Size,
        currentBounds: Rect,
        progress: Float,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path? {
        if (!currentBounds.isFinite || currentBounds.isEmpty) return null
        val t = progress.coerceIn(0f, 1f)
        outputPath.reset()

        if (lowerShape == upperShape) {
            val outline = lowerShape.createOutline(currentBounds.size, layoutDirection, density)
            return if (appendOutlineAtBounds(outputPath, outline, currentBounds)) outputPath else null
        }

        val lowerResolvedSize = if (lowerSize.width > 0f && lowerSize.height > 0f) lowerSize else currentBounds.size
        val upperResolvedSize = if (upperSize.width > 0f && upperSize.height > 0f) upperSize else currentBounds.size

        val lowerOutline = lowerShape.createOutline(lowerResolvedSize, layoutDirection, density)
        val upperOutline = upperShape.createOutline(upperResolvedSize, layoutDirection, density)

        // Fast path: Rectangle <-> Rectangle / Rounded <-> Rounded (zero vertex sampling).
        val lowerRound = lowerOutline.asRoundSpec(lowerResolvedSize)
        val upperRound = upperOutline.asRoundSpec(upperResolvedSize)
        if (lowerRound != null && upperRound != null) {
            val w = currentBounds.width
            val h = currentBounds.height
            val limit = min(w, h) * 0.5f
            if (lowerRound.isCircular && upperRound.isCircular) {
                // Keep circular/pill corners circular (rx == ry) even while aspect ratio changes.
                val tl = lerp(lowerRound.circularRadiusAt(0, limit), upperRound.circularRadiusAt(0, limit), t).coerceIn(0f, limit)
                val tr = lerp(lowerRound.circularRadiusAt(1, limit), upperRound.circularRadiusAt(1, limit), t).coerceIn(0f, limit)
                val br = lerp(lowerRound.circularRadiusAt(2, limit), upperRound.circularRadiusAt(2, limit), t).coerceIn(0f, limit)
                val bl = lerp(lowerRound.circularRadiusAt(3, limit), upperRound.circularRadiusAt(3, limit), t).coerceIn(0f, limit)
                if (tl == 0f && tr == 0f && br == 0f && bl == 0f) {
                    outputPath.addRect(currentBounds)
                } else {
                    outputPath.addRoundRect(
                        RoundRect(
                            rect = currentBounds,
                            topLeft = CornerRadius(tl, tl),
                            topRight = CornerRadius(tr, tr),
                            bottomRight = CornerRadius(br, br),
                            bottomLeft = CornerRadius(bl, bl),
                        ),
                    )
                }
            } else {
                val tlX = lerp(lowerRound.normTlX * w, upperRound.normTlX * w, t).coerceIn(0f, limit)
                val tlY = lerp(lowerRound.normTlY * h, upperRound.normTlY * h, t).coerceIn(0f, limit)
                val trX = lerp(lowerRound.normTrX * w, upperRound.normTrX * w, t).coerceIn(0f, limit)
                val trY = lerp(lowerRound.normTrY * h, upperRound.normTrY * h, t).coerceIn(0f, limit)
                val brX = lerp(lowerRound.normBrX * w, upperRound.normBrX * w, t).coerceIn(0f, limit)
                val brY = lerp(lowerRound.normBrY * h, upperRound.normBrY * h, t).coerceIn(0f, limit)
                val blX = lerp(lowerRound.normBlX * w, upperRound.normBlX * w, t).coerceIn(0f, limit)
                val blY = lerp(lowerRound.normBlY * h, upperRound.normBlY * h, t).coerceIn(0f, limit)
                if (tlX == 0f && tlY == 0f && trX == 0f && trY == 0f && brX == 0f && brY == 0f && blX == 0f && blY == 0f) {
                    outputPath.addRect(currentBounds)
                } else {
                    outputPath.addRoundRect(
                        RoundRect(
                            rect = currentBounds,
                            topLeft = CornerRadius(tlX, tlY),
                            topRight = CornerRadius(trX, trY),
                            bottomRight = CornerRadius(brX, brY),
                            bottomLeft = CornerRadius(blX, blY),
                        ),
                    )
                }
            }
            return outputPath
        }

        // General path: arc-length resampled contour morphing (handles Squircle, Star, Circle, etc.).
        val lowerReady = lowerSampler.ensureSampled(lowerShape, lowerOutline, lowerResolvedSize, layoutDirection, density)
        val upperReady = upperSampler.ensureSampled(upperShape, upperOutline, upperResolvedSize, layoutDirection, density)
        if (!lowerReady || !upperReady) {
            val fallback = if (t < 0.5f) {
                lowerShape.createOutline(currentBounds.size, layoutDirection, density)
            } else {
                upperShape.createOutline(currentBounds.size, layoutDirection, density)
            }
            return if (appendOutlineAtBounds(outputPath, fallback, currentBounds, scratchMatrix)) outputPath else null
        }

        val a = lowerSampler.samples
        val b = upperSampler.samples
        val left = currentBounds.left
        val top = currentBounds.top
        val width = currentBounds.width
        val height = currentBounds.height
        for (i in 0 until SAMPLE_COUNT) {
            val idx = i * 2
            val x = left + lerp(a[idx], b[idx], t) * width
            val y = top + lerp(a[idx + 1], b[idx + 1], t) * height
            if (i == 0) outputPath.moveTo(x, y) else outputPath.lineTo(x, y)
        }
        outputPath.close()
        return outputPath
    }
}

private class RoundOutlineSpec(
    val isCircular: Boolean,
    val pxTl: Float,
    val pxTr: Float,
    val pxBr: Float,
    val pxBl: Float,
    val pillMask: Int,
    val normTlX: Float,
    val normTlY: Float,
    val normTrX: Float,
    val normTrY: Float,
    val normBrX: Float,
    val normBrY: Float,
    val normBlX: Float,
    val normBlY: Float,
) {
    fun circularRadiusAt(cornerIndex: Int, currentLimit: Float): Float {
        if ((pillMask and (1 shl cornerIndex)) != 0) return currentLimit
        val px = when (cornerIndex) {
            0 -> pxTl
            1 -> pxTr
            2 -> pxBr
            else -> pxBl
        }
        return px.coerceAtMost(currentLimit)
    }
}

private fun Outline.asRoundSpec(size: Size): RoundOutlineSpec? {
    if (size.width <= 0f || size.height <= 0f) return null
    return when (this) {
        is Outline.Rectangle -> RoundOutlineSpec(
            isCircular = true,
            pxTl = 0f,
            pxTr = 0f,
            pxBr = 0f,
            pxBl = 0f,
            pillMask = 0,
            normTlX = 0f,
            normTlY = 0f,
            normTrX = 0f,
            normTrY = 0f,
            normBrX = 0f,
            normBrY = 0f,
            normBlX = 0f,
            normBlY = 0f,
        )

        is Outline.Rounded -> {
            val rr = roundRect
            if (rr.left != 0f || rr.top != 0f || rr.width <= 0f || rr.height <= 0f) return null
            val invW = 1f / rr.width
            val invH = 1f / rr.height
            val limit = min(rr.width, rr.height) * 0.5f
            val isCircular = abs(rr.topLeftCornerRadius.x - rr.topLeftCornerRadius.y) <= 0.5f &&
                abs(rr.topRightCornerRadius.x - rr.topRightCornerRadius.y) <= 0.5f &&
                abs(rr.bottomRightCornerRadius.x - rr.bottomRightCornerRadius.y) <= 0.5f &&
                abs(rr.bottomLeftCornerRadius.x - rr.bottomLeftCornerRadius.y) <= 0.5f
            var pillMask = 0
            if (limit > 0f) {
                if (rr.topLeftCornerRadius.x >= limit - 0.5f) pillMask = pillMask or 1
                if (rr.topRightCornerRadius.x >= limit - 0.5f) pillMask = pillMask or 2
                if (rr.bottomRightCornerRadius.x >= limit - 0.5f) pillMask = pillMask or 4
                if (rr.bottomLeftCornerRadius.x >= limit - 0.5f) pillMask = pillMask or 8
            }
            RoundOutlineSpec(
                isCircular = isCircular,
                pxTl = rr.topLeftCornerRadius.x,
                pxTr = rr.topRightCornerRadius.x,
                pxBr = rr.bottomRightCornerRadius.x,
                pxBl = rr.bottomLeftCornerRadius.x,
                pillMask = pillMask,
                normTlX = rr.topLeftCornerRadius.x * invW,
                normTlY = rr.topLeftCornerRadius.y * invH,
                normTrX = rr.topRightCornerRadius.x * invW,
                normTrY = rr.topRightCornerRadius.y * invH,
                normBrX = rr.bottomRightCornerRadius.x * invW,
                normBrY = rr.bottomRightCornerRadius.y * invH,
                normBlX = rr.bottomLeftCornerRadius.x * invW,
                normBlY = rr.bottomLeftCornerRadius.y * invH,
            )
        }

        is Outline.Generic -> null
    }
}

internal fun appendOutlineAtBounds(
    target: Path,
    outline: Outline,
    bounds: Rect,
    scratchMatrix: Matrix? = null,
): Boolean {
    when (outline) {
        is Outline.Rectangle -> {
            target.addRect(outline.rect.translate(bounds.topLeft))
            return true
        }

        is Outline.Rounded -> {
            val rr = outline.roundRect
            target.addRoundRect(
                RoundRect(
                    rect = Rect(
                        left = rr.left + bounds.left,
                        top = rr.top + bounds.top,
                        right = rr.right + bounds.left,
                        bottom = rr.bottom + bounds.top,
                    ),
                    topLeft = rr.topLeftCornerRadius,
                    topRight = rr.topRightCornerRadius,
                    bottomRight = rr.bottomRightCornerRadius,
                    bottomLeft = rr.bottomLeftCornerRadius,
                ),
            )
            return true
        }

        is Outline.Generic -> {
            target.addPath(outline.path, Offset(bounds.left, bounds.top))
            scratchMatrix?.reset()
            return true
        }
    }
}

private const val SAMPLE_COUNT = 96
private const val CURVE_SUBDIVISIONS = 8
private const val INITIAL_POLYLINE_CAPACITY = 256

/**
 * Flattens a single-contour [Outline] into [SAMPLE_COUNT] arc-length-equidistant vertices in
 * `[0, 1] x [0, 1]`, normalized to clockwise winding and anchored near top-center `(0.5, 0)` so
 * shapes with different start vertices (e.g. `CircleShape` starting at 3 o'clock vs `StarShape` at
 * 12 o'clock) morph without rotational twist.
 */
private class NormalizedOutlineSampler {
    val samples = FloatArray(SAMPLE_COUNT * 2)

    private var cachedShape: Shape? = null
    private var cachedSize: Size = Size.Zero
    private var cachedDirection: LayoutDirection = LayoutDirection.Ltr
    private var cachedDensity: Float = 0f
    private var cachedFontScale: Float = 0f
    private var valid: Boolean = false

    private val scratchPath by lazy(LazyThreadSafetyMode.NONE) { Path() }
    private val segmentBuffer = FloatArray(8)
    private var rawPoints = FloatArray(INITIAL_POLYLINE_CAPACITY * 2)
    private var cumulativeLengths = FloatArray(INITIAL_POLYLINE_CAPACITY)

    fun ensureSampled(
        shape: Shape,
        outline: Outline,
        size: Size,
        direction: LayoutDirection,
        density: Density,
    ): Boolean {
        if (cachedShape == shape &&
            cachedSize == size &&
            cachedDirection == direction &&
            cachedDensity == density.density &&
            cachedFontScale == density.fontScale
        ) {
            return valid
        }
        cachedShape = shape
        cachedSize = size
        cachedDirection = direction
        cachedDensity = density.density
        cachedFontScale = density.fontScale
        valid = sampleOutline(outline, size)
        return valid
    }

    private fun sampleOutline(outline: Outline, size: Size): Boolean {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return false
        }
        scratchPath.reset()
        when (outline) {
            is Outline.Rectangle -> scratchPath.addRect(outline.rect)
            is Outline.Rounded -> scratchPath.addRoundRect(outline.roundRect)
            is Outline.Generic -> scratchPath.addPath(outline.path)
        }

        val invW = 1f / size.width
        val invH = 1f / size.height
        val iterator = PathIterator(scratchPath, PathIterator.ConicEvaluation.AsConic)
        var contours = 0
        var pointCount = 0
        var curX = 0f
        var curY = 0f
        var startX = 0f
        var startY = 0f

        fun pushPoint(nx: Float, ny: Float) {
            if (pointCount > 0) {
                val prevX = rawPoints[(pointCount - 1) * 2]
                val prevY = rawPoints[(pointCount - 1) * 2 + 1]
                if (hypot(nx - prevX, ny - prevY) < 1e-5f) return
            }
            if (pointCount * 2 >= rawPoints.size) {
                rawPoints = rawPoints.copyOf(rawPoints.size * 2)
                cumulativeLengths = cumulativeLengths.copyOf(rawPoints.size / 2)
            }
            rawPoints[pointCount * 2] = nx
            rawPoints[pointCount * 2 + 1] = ny
            pointCount++
        }

        while (iterator.hasNext()) {
            when (iterator.next(segmentBuffer, 0)) {
                PathSegment.Type.Move -> {
                    if (++contours > 1) return false
                    curX = segmentBuffer[0] * invW
                    curY = segmentBuffer[1] * invH
                    if (!curX.isFinite() || !curY.isFinite()) return false
                    startX = curX
                    startY = curY
                    pushPoint(curX, curY)
                }

                PathSegment.Type.Line -> {
                    val x1 = segmentBuffer[2] * invW
                    val y1 = segmentBuffer[3] * invH
                    if (!x1.isFinite() || !y1.isFinite()) return false
                    pushPoint(x1, y1)
                    curX = x1
                    curY = y1
                }

                PathSegment.Type.Quadratic -> {
                    val cx = segmentBuffer[2] * invW
                    val cy = segmentBuffer[3] * invH
                    val x2 = segmentBuffer[4] * invW
                    val y2 = segmentBuffer[5] * invH
                    if (!cx.isFinite() || !cy.isFinite() || !x2.isFinite() || !y2.isFinite()) return false
                    for (step in 1..CURVE_SUBDIVISIONS) {
                        val u = step.toFloat() / CURVE_SUBDIVISIONS
                        val inv = 1f - u
                        val px = inv * inv * curX + 2f * inv * u * cx + u * u * x2
                        val py = inv * inv * curY + 2f * inv * u * cy + u * u * y2
                        pushPoint(px, py)
                    }
                    curX = x2
                    curY = y2
                }

                PathSegment.Type.Cubic -> {
                    val c1x = segmentBuffer[2] * invW
                    val c1y = segmentBuffer[3] * invH
                    val c2x = segmentBuffer[4] * invW
                    val c2y = segmentBuffer[5] * invH
                    val x3 = segmentBuffer[6] * invW
                    val y3 = segmentBuffer[7] * invH
                    if (!c1x.isFinite() || !c1y.isFinite() || !c2x.isFinite() || !c2y.isFinite() || !x3.isFinite() || !y3.isFinite()) return false
                    for (step in 1..CURVE_SUBDIVISIONS) {
                        val u = step.toFloat() / CURVE_SUBDIVISIONS
                        val inv = 1f - u
                        val inv2 = inv * inv
                        val u2 = u * u
                        val px = inv2 * inv * curX + 3f * inv2 * u * c1x + 3f * inv * u2 * c2x + u2 * u * x3
                        val py = inv2 * inv * curY + 3f * inv2 * u * c1y + 3f * inv * u2 * c2y + u2 * u * y3
                        pushPoint(px, py)
                    }
                    curX = x3
                    curY = y3
                }

                PathSegment.Type.Close -> {
                    pushPoint(startX, startY)
                    curX = startX
                    curY = startY
                }

                PathSegment.Type.Conic -> {
                    val cx = segmentBuffer[2] * invW
                    val cy = segmentBuffer[3] * invH
                    val x2 = segmentBuffer[4] * invW
                    val y2 = segmentBuffer[5] * invH
                    val weight = segmentBuffer[6]
                    if (!cx.isFinite() || !cy.isFinite() || !x2.isFinite() || !y2.isFinite() || !weight.isFinite() || weight <= 0f) {
                        return false
                    }
                    for (step in 1..CURVE_SUBDIVISIONS) {
                        val u = step.toFloat() / CURVE_SUBDIVISIONS
                        val inv = 1f - u
                        val b0 = inv * inv
                        val b1 = 2f * weight * inv * u
                        val b2 = u * u
                        val denom = b0 + b1 + b2
                        if (denom <= 1e-6f) return false
                        val px = (b0 * curX + b1 * cx + b2 * x2) / denom
                        val py = (b0 * curY + b1 * cy + b2 * y2) / denom
                        pushPoint(px, py)
                    }
                    curX = x2
                    curY = y2
                }

                PathSegment.Type.Done -> break
            }
        }

        if (contours != 1 || pointCount < 3) return false

        // Ensure closed loop (first == last) for perimeter walk.
        val firstX = rawPoints[0]
        val firstY = rawPoints[1]
        val lastX = rawPoints[(pointCount - 1) * 2]
        val lastY = rawPoints[(pointCount - 1) * 2 + 1]
        if (hypot(lastX - firstX, lastY - firstY) >= 1e-5f) {
            pushPoint(firstX, firstY)
        }
        val uniqueCount = pointCount - 1
        if (uniqueCount < 3) return false

        // Normalize winding to clockwise in screen coordinates (positive signed area in Y-down).
        var signedArea2 = 0f
        for (i in 0 until uniqueCount) {
            val j = (i + 1) % uniqueCount
            val xi = rawPoints[i * 2]
            val yi = rawPoints[i * 2 + 1]
            val xj = rawPoints[j * 2]
            val yj = rawPoints[j * 2 + 1]
            signedArea2 += xi * yj - xj * yi
        }
        if (signedArea2 < 0f) {
            var l = 1
            var r = uniqueCount - 1
            while (l < r) {
                val tx = rawPoints[l * 2]
                val ty = rawPoints[l * 2 + 1]
                rawPoints[l * 2] = rawPoints[r * 2]
                rawPoints[l * 2 + 1] = rawPoints[r * 2 + 1]
                rawPoints[r * 2] = tx
                rawPoints[r * 2 + 1] = ty
                l++
                r--
            }
        }

        // Rotate vertex ring so index 0 is closest to top-center (0.5, 0.0).
        var anchorIdx = 0
        var bestDistSq = Float.POSITIVE_INFINITY
        for (i in 0 until uniqueCount) {
            val dx = rawPoints[i * 2] - 0.5f
            val dy = rawPoints[i * 2 + 1]
            val distSq = dx * dx + dy * dy
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                anchorIdx = i
            }
        }

        cumulativeLengths[0] = 0f
        var perimeter = 0f
        for (step in 1..uniqueCount) {
            val prev = (anchorIdx + step - 1) % uniqueCount
            val curr = (anchorIdx + step) % uniqueCount
            val segLen = hypot(
                rawPoints[curr * 2] - rawPoints[prev * 2],
                rawPoints[curr * 2 + 1] - rawPoints[prev * 2 + 1],
            )
            perimeter += segLen
            cumulativeLengths[step] = perimeter
        }
        if (perimeter <= 1e-5f) return false

        var cursor = 0
        for (s in 0 until SAMPLE_COUNT) {
            val targetDist = perimeter * s / SAMPLE_COUNT
            while (cursor < uniqueCount - 1 && cumulativeLengths[cursor + 1] < targetDist) {
                cursor++
            }
            val d0 = cumulativeLengths[cursor]
            val d1 = cumulativeLengths[cursor + 1]
            val localT = if (d1 > d0) ((targetDist - d0) / (d1 - d0)).coerceIn(0f, 1f) else 0f
            val i0 = (anchorIdx + cursor) % uniqueCount
            val i1 = (anchorIdx + cursor + 1) % uniqueCount
            samples[s * 2] = lerp(rawPoints[i0 * 2], rawPoints[i1 * 2], localT)
            samples[s * 2 + 1] = lerp(rawPoints[i0 * 2 + 1], rawPoints[i1 * 2 + 1], localT)
        }
        return true
    }
}
