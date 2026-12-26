// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathHitTester
import androidx.compose.ui.graphics.PathIterator
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import kotlin.math.TAU
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@InternalSharedTransitionApi
class SharedPathSegment(
    val type: PathSegment.Type,
    val points: FloatArray,
    val weight: Float = 0f,
)

/** Extracts finite curve segments from [path]; returns `null` if invalid or multi-contour when required. */
@OptIn(InternalSharedTransitionApi::class)
internal fun readSharedPathSegments(path: Path, requireSingleContour: Boolean): List<SharedPathSegment>? {
    val segments = mutableListOf<SharedPathSegment>()
    val iterator = PathIterator(path, PathIterator.ConicEvaluation.AsConic)
    val buffer = FloatArray(8)
    var contours = 0
    while (iterator.hasNext()) {
        val type = iterator.next(buffer, 0)
        if (type == PathSegment.Type.Done) break
        if (type == PathSegment.Type.Close) continue
        if (type == PathSegment.Type.Move && ++contours > 1) {
            if (requireSingleContour) return null
        }
        val pointCount = when (type) {
            PathSegment.Type.Move -> 2
            PathSegment.Type.Line -> 4
            PathSegment.Type.Quadratic, PathSegment.Type.Conic -> 6
            PathSegment.Type.Cubic -> 8
            PathSegment.Type.Close, PathSegment.Type.Done -> 0
        }
        if (pointCount == 0) continue
        for (i in 0 until pointCount) if (!buffer[i].isFinite()) return null
        val weight = if (type == PathSegment.Type.Conic) buffer[6] else 0f
        if (type == PathSegment.Type.Conic && (!weight.isFinite() || weight <= 0f)) return null
        segments.add(SharedPathSegment(type, buffer.copyOf(pointCount), weight))
    }
    if (!requireSingleContour) {
        require(contours <= 1) { "Morph Shape must have one contour without holes" }
        return segments
    }
    return segments.takeIf { contours == 1 }
}

/** Flattens one curve [PathSegment] into straight-line sample points emitted to [onPoint]. */
internal fun flattenSharedCurveSegment(
    type: PathSegment.Type,
    p: FloatArray,
    weight: Float,
    tolerance: Float,
    onPoint: (x: Float, y: Float) -> Unit,
) {
    val tol = tolerance.coerceAtLeast(0.25f)
    when (type) {
        PathSegment.Type.Move -> onPoint(p[0], p[1])

        PathSegment.Type.Line -> onPoint(p[2], p[3])

        PathSegment.Type.Quadratic -> {
            val steps = flatnessSteps(0.25f * hypot(p[0] - 2f * p[2] + p[4], p[1] - 2f * p[3] + p[5]), tol)
            for (s in 1 until steps) {
                val t = s.toFloat() / steps
                val m = 1f - t
                onPoint(m * m * p[0] + 2f * m * t * p[2] + t * t * p[4], m * m * p[1] + 2f * m * t * p[3] + t * t * p[5])
            }
            onPoint(p[4], p[5])
        }

        PathSegment.Type.Conic -> {
            val err = (weight / (1f + weight)) * hypot(p[2] - 0.5f * (p[0] + p[4]), p[3] - 0.5f * (p[1] + p[5]))
            val steps = flatnessSteps(err, tol)
            for (s in 1 until steps) {
                val t = s.toFloat() / steps
                val m = 1f - t
                val w0 = m * m
                val w1 = 2f * weight * m * t
                val w2 = t * t
                val inv = 1f / (w0 + w1 + w2)
                onPoint((w0 * p[0] + w1 * p[2] + w2 * p[4]) * inv, (w0 * p[1] + w1 * p[3] + w2 * p[5]) * inv)
            }
            onPoint(p[4], p[5])
        }

        PathSegment.Type.Cubic -> {
            val d1 = hypot(p[0] - 2f * p[2] + p[4], p[1] - 2f * p[3] + p[5])
            val d2 = hypot(p[2] - 2f * p[4] + p[6], p[3] - 2f * p[5] + p[7])
            val steps = flatnessSteps(0.75f * max(d1, d2), tol)
            for (s in 1 until steps) {
                val t = s.toFloat() / steps
                val m = 1f - t
                val m2 = m * m
                val t2 = t * t
                onPoint(
                    m2 * m * p[0] + 3f * m2 * t * p[2] + 3f * m * t2 * p[4] + t2 * t * p[6],
                    m2 * m * p[1] + 3f * m2 * t * p[3] + 3f * m * t2 * p[5] + t2 * t * p[7],
                )
            }
            onPoint(p[6], p[7])
        }

        PathSegment.Type.Close, PathSegment.Type.Done -> Unit
    }
}

private fun flatnessSteps(error: Float, tolerance: Float): Int = if (!error.isFinite() || error <= tolerance) 1 else ceil(sqrt(error / tolerance)).toInt().coerceIn(1, 32)

/** Cached source geometry shared by capture validation, outline morphing, and hit testing. */
@InternalSharedTransitionApi
class SharedSourceOutline {
    private var cachedShape: Shape? = null
    private var cachedSize = Size.Zero
    private var cachedDirection = LayoutDirection.Ltr
    private var cachedDensity = 0f
    private var cachedFontScale = 0f
    private var supported = false
    private var hitTester: PathHitTester? = null
    private var hitVersion = -1

    var path = Path()
        private set
    var curves = emptyList<SharedPathSegment>()
        private set
    var concavePolygon: SharedConcavePolygon? = null
        private set
    var version = 0
        private set

    fun update(shape: Shape, size: Size, direction: LayoutDirection, density: Density): Boolean {
        if (cachedShape == shape && cachedSize == size && cachedDirection == direction && cachedDensity == density.density && cachedFontScale == density.fontScale) return supported
        cachedShape = shape
        cachedSize = size
        cachedDirection = direction
        cachedDensity = density.density
        cachedFontScale = density.fontScale
        supported = false
        concavePolygon = null
        curves = emptyList()
        version++
        if (!size.width.isFinite() || !size.height.isFinite() || size.width <= 0f || size.height <= 0f) return false
        path = when (val outline = shape.createOutline(size, direction, density)) {
            is Outline.Rectangle -> Path().apply { addRect(outline.rect) }

            is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }

            is Outline.Generic -> Path().apply {
                fillType = outline.path.fillType
                addPath(outline.path)
            }
        }
        if (path.isEmpty) return false
        curves = readSharedPathSegments(path, requireSingleContour = true) ?: return false
        if (!path.isConvex) concavePolygon = SharedConcavePolygon.create(curves) ?: return false
        supported = true
        return true
    }

    fun contains(position: Offset): Boolean {
        if (!supported) return false
        val tester = hitTester ?: PathHitTester().also { hitTester = it }
        if (hitVersion != version) {
            tester.updatePath(path)
            hitVersion = version
        }
        return position in tester
    }
}

/**
 * Fills a star-shaped concave contour's notches outwards from its visibility kernel into a moving
 * convex outline. Accepts both polygonal and curved single contours.
 */
@InternalSharedTransitionApi
class SharedConcavePolygon private constructor(private val center: Offset, private val profile: FloatArray) {
    private var pointsA = FloatArray(0)
    private var pointsB = FloatArray(0)

    companion object {
        fun create(curves: List<SharedPathSegment>): SharedConcavePolygon? {
            if (curves.isEmpty()) return null
            var minX = Float.POSITIVE_INFINITY
            var minY = Float.POSITIVE_INFINITY
            var maxX = Float.NEGATIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY
            for (seg in curves) {
                for (i in seg.points.indices step 2) {
                    minX = min(minX, seg.points[i])
                    maxX = max(maxX, seg.points[i])
                    minY = min(minY, seg.points[i + 1])
                    maxY = max(maxY, seg.points[i + 1])
                }
            }
            if (!minX.isFinite() || !minY.isFinite()) return null
            val tolerance = max(0.25f, max(maxX - minX, maxY - minY) * 0.002f)
            val vertices = mutableListOf<Offset>()
            for (seg in curves) {
                flattenSharedCurveSegment(seg.type, seg.points, seg.weight, tolerance) { x, y ->
                    if (!x.isFinite() || !y.isFinite()) return@flattenSharedCurveSegment
                    if (vertices.isNotEmpty() && (Offset(x, y) - vertices.last()).getDistanceSquared() <= 1e-6f) return@flattenSharedCurveSegment
                    vertices.add(Offset(x, y))
                }
            }
            if (vertices.size > 1 && (vertices.first() - vertices.last()).getDistanceSquared() <= 1e-6f) {
                vertices.removeAt(vertices.lastIndex)
            }
            if (vertices.size < 3) return null
            var area = 0.0
            for (i in vertices.indices) {
                val a = vertices[i]
                val b = vertices[(i + 1) % vertices.size]
                area += a.x.toDouble() * b.y - a.y.toDouble() * b.x
            }
            if (abs(area) <= 1e-3) return null
            val winding = if (area > 0.0) 1f else -1f
            val bounds = Rect(vertices.minOf { it.x }, vertices.minOf { it.y }, vertices.maxOf { it.x }, vertices.maxOf { it.y })
            var kernel = listOf(bounds.topLeft, bounds.topRight, bounds.bottomRight, bounds.bottomLeft)
            for (i in vertices.indices) {
                if (kernel.isEmpty()) break
                val a = vertices[i]
                val edge = vertices[(i + 1) % vertices.size] - a
                val clipped = mutableListOf<Offset>()
                var previous = kernel.last()
                var previousDistance = cross(edge, previous - a) * winding
                for (point in kernel) {
                    val distance = cross(edge, point - a) * winding
                    if ((previousDistance >= 0f) != (distance >= 0f)) {
                        val t = previousDistance / (previousDistance - distance)
                        clipped.add(previous + (point - previous) * t)
                    }
                    if (distance >= 0f) clipped.add(point)
                    previous = point
                    previousDistance = distance
                }
                kernel = clipped
            }
            if (kernel.size < 3) return null
            val center = Offset(kernel.sumOf { it.x.toDouble() }.toFloat() / kernel.size, kernel.sumOf { it.y.toDouble() }.toFloat() / kernel.size)
            if (vertices.indices.any { i -> cross(vertices[(i + 1) % vertices.size] - vertices[i], center - vertices[i]) * winding <= 0f }) return null
            // Include flattened vertices (deduplicated) so sharp tips and curved corners stay intact.
            val rawAngles = MutableList(RAY_COUNT + vertices.size) { idx ->
                if (idx < RAY_COUNT) {
                    idx * TAU / RAY_COUNT
                } else {
                    val point = vertices[idx - RAY_COUNT]
                    atan2((point.y - center.y).toDouble(), (point.x - center.x).toDouble()).let { if (it < 0.0) it + TAU else it }
                }
            }.apply { sort() }
            val angles = ArrayList<Double>(rawAngles.size)
            for (a in rawAngles) if (angles.isEmpty() || a - angles.last() >= 1e-4) angles.add(a)
            if (angles.size > 1 && TAU - angles.last() + angles.first() < 1e-4) angles.removeAt(angles.lastIndex)
            if (angles.size < 3) return null
            val profile = FloatArray(angles.size * 2)
            for (i in angles.indices) {
                val dx = cos(angles[i])
                val dy = sin(angles[i])
                var distance = Double.POSITIVE_INFINITY
                for (j in vertices.indices) {
                    val a = vertices[j] - center
                    val edge = vertices[(j + 1) % vertices.size] - vertices[j]
                    val denominator = dx * edge.y - dy * edge.x
                    if (abs(denominator) <= 1e-12) continue
                    val t = (a.x.toDouble() * edge.y - a.y.toDouble() * edge.x) / denominator
                    val u = (a.x * dy - a.y * dx) / denominator
                    if (t > 0.0 && u >= -1e-6 && u <= 1.0 + 1e-6) distance = min(distance, t)
                }
                if (!distance.isFinite()) return null
                profile[i * 2] = (center.x + dx * distance).toFloat()
                profile[i * 2 + 1] = (center.y + dy * distance).toFloat()
            }
            return SharedConcavePolygon(center, profile)
        }

        private fun cross(a: Offset, b: Offset): Float = a.x * b.y - a.y * b.x

        private const val RAY_COUNT = 128
    }

    fun writePath(
        outPath: Path,
        sourceSize: Size,
        sourceBounds: Rect,
        frameBounds: Rect,
        normals: FloatArray,
        limits: FloatArray,
        fraction: Float,
    ) {
        val count = profile.size / 2
        val planeCount = limits.size
        val capacity = (count * 3 + planeCount + 4) * 2
        if (pointsA.size < capacity) {
            pointsA = FloatArray(capacity)
            pointsB = FloatArray(capacity)
        }
        val scaleX = sourceBounds.width / sourceSize.width
        val scaleY = sourceBounds.height / sourceSize.height
        val originX = sourceBounds.left - frameBounds.left + center.x * scaleX
        val originY = sourceBounds.top - frameBounds.top + center.y * scaleY
        for (i in 0 until count) {
            val dx = (profile[i * 2] - center.x) * scaleX
            val dy = (profile[i * 2 + 1] - center.y) * scaleY
            var reach = Float.POSITIVE_INFINITY
            for (j in 0 until planeCount) {
                val x = normals[j * 2]
                val y = normals[j * 2 + 1]
                val direction = dx * x + dy * y
                if (direction > 0f) reach = min(reach, (limits[j] - originX * x - originY * y) / direction)
            }
            // Moving points only outward keeps source fan triangles covered while notches close.
            val expansion = lerp(1f, max(1f, reach), fraction)
            pointsA[i * 2] = originX + dx * expansion
            pointsA[i * 2 + 1] = originY + dy * expansion
        }
        var input = pointsA
        var output = pointsB
        var visibleCount = count
        for (i in 0 until planeCount) {
            visibleCount = clipPolygonByHalfPlane(input, visibleCount, output, normals[i * 2], normals[i * 2 + 1], limits[i])
            val swap = input
            input = output
            output = swap
        }
        outPath.reset()
        for (i in 0 until visibleCount) {
            if (i == 0) outPath.moveTo(input[0], input[1]) else outPath.lineTo(input[i * 2], input[i * 2 + 1])
        }
        outPath.close()
    }
}

/** Shared 64-direction analytic support-function envelope primitives used by both `miuix-nav` and `miuix-sharedTransition`. */
@InternalSharedTransitionApi
object SharedOutlinePlanes {
    const val PLANE_COUNT = 64
    val NORMALS: FloatArray = FloatArray(PLANE_COUNT * 2) { index ->
        val angle = TAU * (index / 2) / PLANE_COUNT
        (if (index % 2 == 0) cos(angle) else sin(angle)).toFloat()
    }

    fun fillUnitCornerGaps(out: FloatArray, squircleEnabled: Boolean) {
        val side = 2f * if (squircleEnabled) SquircleDefaults.Extension else 1f
        val cornerCurves = readSharedPathSegments(
            Path().apply { addSquircleRect(side, side, 1f, squircleEnabled = squircleEnabled) },
            requireSingleContour = false,
        ).orEmpty()
        for (i in 0 until PLANE_COUNT) {
            val x = NORMALS[i * 2]
            val y = NORMALS[i * 2 + 1]
            out[i] = max(0f, max(x, 0f) * side + max(y, 0f) * side - curveSupport(cornerCurves, x, y))
        }
    }

    fun curveSupport(curves: List<SharedPathSegment>, x: Float, y: Float): Float {
        var result = Double.NEGATIVE_INFINITY
        for (index in curves.indices) {
            val curve = curves[index]
            val points = curve.points
            val p0 = points[0].toDouble() * x + points[1].toDouble() * y
            var maximum = p0
            if (points.size >= 4) maximum = max(maximum, points[points.size - 2].toDouble() * x + points[points.size - 1].toDouble() * y)
            when (curve.type) {
                PathSegment.Type.Quadratic, PathSegment.Type.Conic -> {
                    val p1 = points[2].toDouble() * x + points[3].toDouble() * y
                    val p2 = points[4].toDouble() * x + points[5].toDouble() * y
                    val weight = if (curve.type == PathSegment.Type.Conic) curve.weight.toDouble() else 1.0
                    val n1 = 2.0 * (weight * p1 - p0)
                    val n2 = p0 - 2.0 * weight * p1 + p2
                    val d1 = 2.0 * (weight - 1.0)
                    val d2 = -d1
                    maximum = extrema(n2 * d1 - n1 * d2, 2.0 * (n2 - p0 * d2), n1 - p0 * d1, maximum) { t ->
                        (p0 + t * (n1 + t * n2)) / (1.0 + t * (d1 + t * d2))
                    }
                }

                PathSegment.Type.Cubic -> {
                    val p1 = points[2].toDouble() * x + points[3].toDouble() * y
                    val p2 = points[4].toDouble() * x + points[5].toDouble() * y
                    val p3 = points[6].toDouble() * x + points[7].toDouble() * y
                    maximum = extrema(-p0 + 3.0 * p1 - 3.0 * p2 + p3, 2.0 * (p0 - 2.0 * p1 + p2), p1 - p0, maximum) { t ->
                        val a = p0 + (p1 - p0) * t
                        val b = p1 + (p2 - p1) * t
                        val c = p2 + (p3 - p2) * t
                        val d = a + (b - a) * t
                        d + (b + (c - b) * t - d) * t
                    }
                }

                else -> Unit
            }
            result = max(result, maximum)
        }
        return result.toFloat()
    }

    private inline fun extrema(a: Double, b: Double, c: Double, initial: Double, value: (Double) -> Double): Double {
        var result = initial
        if (a == 0.0) {
            if (b != 0.0) {
                val t = -c / b
                if (t > 0.0 && t < 1.0) result = max(result, value(t))
            }
        } else {
            val discriminant = b * b - 4.0 * a * c
            if (discriminant >= 0.0) {
                val root = sqrt(discriminant)
                val q = -0.5 * (b + if (b >= 0.0) root else -root)
                val first = q / a
                if (first > 0.0 && first < 1.0) result = max(result, value(first))
                if (q != 0.0) {
                    val second = c / q
                    if (second > 0.0 && second < 1.0) result = max(result, value(second))
                }
            }
        }
        return result
    }
}

@InternalSharedTransitionApi
fun clipPolygonByHalfPlane(input: FloatArray, count: Int, output: FloatArray, x: Float, y: Float, limit: Float): Int {
    if (count == 0) return 0
    var written = 0
    var previousX = input[(count - 1) * 2]
    var previousY = input[(count - 1) * 2 + 1]
    var previousDistance = previousX * x + previousY * y - limit
    for (i in 0 until count) {
        val currentX = input[i * 2]
        val currentY = input[i * 2 + 1]
        val distance = currentX * x + currentY * y - limit
        if ((previousDistance <= 0f) != (distance <= 0f)) {
            val t = previousDistance / (previousDistance - distance)
            output[written++] = previousX + (currentX - previousX) * t
            output[written++] = previousY + (currentY - previousY) * t
        }
        if (distance <= 0f) {
            output[written++] = currentX
            output[written++] = currentY
        }
        previousX = currentX
        previousY = currentY
        previousDistance = distance
    }
    return written / 2
}

/**
 * Morphs one custom convex or star-shaped [Shape] into a rounded/squircle rectangle with
 * per-corner pixel radii `(tl, tr, br, bl)` using the same 64-plane support envelope and concave
 * visibility-kernel fill as `NavOutlineMorph`.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedCustomToRoundedMorph {
    private val sourceOutline = SharedSourceOutline()
    private var cachedSquircle: Boolean? = null
    private val unitGaps = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val limits = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val pointsA = FloatArray((SharedOutlinePlanes.PLANE_COUNT + 4) * 2)
    private val pointsB = FloatArray((SharedOutlinePlanes.PLANE_COUNT + 4) * 2)

    /** Writes the local-space morphed silhouette into [outPath]; returns `false` if [shape] is unsupported. */
    fun morphToRoundedRect(
        shape: Shape,
        sourceSize: Size,
        boundsSize: Size,
        targetCornersPx: FloatArray,
        targetSquircle: Boolean,
        fraction: Float,
        layoutDirection: LayoutDirection,
        density: Density,
        outPath: Path,
    ): Boolean {
        val refSize = if (sourceSize.width > 0f && sourceSize.height > 0f) sourceSize else boundsSize
        if (!sourceOutline.update(shape, refSize, layoutDirection, density)) return false
        if (cachedSquircle != targetSquircle) {
            SharedOutlinePlanes.fillUnitCornerGaps(unitGaps, targetSquircle)
            cachedSquircle = targetSquircle
        }
        val t = fraction.coerceIn(0f, 1f)
        val ext = if (targetSquircle) SquircleDefaults.Extension else 1f
        val maxCorner = min(boundsSize.width, boundsSize.height) / (2f * ext)
        val tl = min(targetCornersPx[0], maxCorner)
        val tr = min(targetCornersPx[1], maxCorner)
        val br = min(targetCornersPx[2], maxCorner)
        val bl = min(targetCornersPx[3], maxCorner)
        val scaleX = boundsSize.width / refSize.width
        val scaleY = boundsSize.height / refSize.height
        val normals = SharedOutlinePlanes.NORMALS
        val curves = sourceOutline.curves
        for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
            val x = normals[i * 2]
            val y = normals[i * 2 + 1]
            val box = max(x, 0f) * boundsSize.width + max(y, 0f) * boundsSize.height
            val sourceGap = max(0f, box - SharedOutlinePlanes.curveSupport(curves, x * scaleX, y * scaleY))
            val cornerRadius = when {
                x < 0f && y < 0f -> tl
                x > 0f && y < 0f -> tr
                x > 0f && y > 0f -> br
                x < 0f && y > 0f -> bl
                else -> 0f
            }
            limits[i] = box - lerp(sourceGap, unitGaps[i] * cornerRadius, t)
        }
        val fillFraction = smoothstep(0f, CONCAVE_FILL_END, t)
        val concave = sourceOutline.concavePolygon?.takeIf { fillFraction < 1f }
        if (concave != null) {
            val localRect = Rect(0f, 0f, boundsSize.width, boundsSize.height)
            concave.writePath(outPath, refSize, localRect, localRect, normals, limits, fillFraction)
            return true
        }
        var input = pointsA
        var output = pointsB
        input[0] = 0f
        input[1] = 0f
        input[2] = boundsSize.width
        input[3] = 0f
        input[4] = boundsSize.width
        input[5] = boundsSize.height
        input[6] = 0f
        input[7] = boundsSize.height
        var count = 4
        for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
            count = clipPolygonByHalfPlane(input, count, output, normals[i * 2], normals[i * 2 + 1], limits[i])
            val swap = input
            input = output
            output = swap
        }
        if (count < 3) return false
        outPath.reset()
        for (i in 0 until count) {
            if (i == 0) outPath.moveTo(input[0], input[1]) else outPath.lineTo(input[i * 2], input[i * 2 + 1])
        }
        outPath.close()
        return true
    }

    private fun smoothstep(start: Float, end: Float, value: Float): Float = sharedSmoothstep((value - start) / (end - start))

    private companion object {
        const val CONCAVE_FILL_END = 0.45f
    }
}

internal const val MORPH_ENDPOINT_EPSILON = 1e-3f
