// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition.internal

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedOutlinePlanes
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedSourceOutline
import top.yukonga.miuix.kmp.sharedtransition.internal.clipPolygonByHalfPlane
import top.yukonga.miuix.kmp.sharedtransition.internal.exceedsHalfMinDimension
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.hasSquircleExtension
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import kotlin.math.max
import kotlin.math.min

/** Adapts standard rounded shapes to squircle outlines when enabled; passes other shapes through. */
@OptIn(InternalSharedTransitionApi::class)
@Stable
internal data class NavSquircleShape(val shape: Shape, val squircleEnabled: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val ext = resolveCornerExtension(shape, squircleEnabled)
        if (hasSquircleExtension(ext)) {
            val radii = FloatArray(4)
            if (extractInterpolatableCornerRadiiPx(shape, size, layoutDirection, density, radii) &&
                !exceedsHalfMinDimension(radii[0], radii[1], radii[2], radii[3], size.width, size.height)
            ) {
                return Outline.Generic(
                    Path().apply {
                        addSquircleRect(
                            width = size.width,
                            height = size.height,
                            topLeft = radii[0],
                            topRight = radii[1],
                            bottomRight = radii[2],
                            bottomLeft = radii[3],
                            extension = ext,
                            squircleEnabled = true,
                        )
                    },
                )
            }
        }
        return shape.createOutline(size, layoutDirection, density)
    }
}

internal data class NavExpandShape(
    val morph: NavOutlineMorph,
    val frame: NavExpandFrame,
    val sourceShape: Shape?,
    val sourceSize: Size,
    val sourceBounds: Rect?,
    val squircleEnabled: Boolean,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = morph.outline(
        sourceShape,
        sourceSize,
        sourceBounds,
        frame,
        squircleEnabled,
        layoutDirection,
        density,
    )
}

/**
 * Morph the source into one rounded rectangle. A single corner scale keeps the whole outline
 * outside the source; fitting each direction separately would flatten and stretch individual
 * corners. Curves supply exact extrema instead of sampled chords that can miss square corners.
 * Reuses [SharedSourceOutline] and [SharedOutlinePlanes] from `miuix-sharedTransition` so expansion
 * and shared-transition morphing share one geometry engine.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class NavOutlineMorph {
    private val sourceOutline = SharedSourceOutline()
    private val sourceCurves get() = sourceOutline.curves
    private var cachedSquircle: Boolean? = null
    private var cachedProjection = Size.Zero
    private var cachedSourceClip = Rect.Zero
    private var sourceClipped = false
    private var coverageCount = 0
    private val pageGaps = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val outlineGaps = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val outlineLimits = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val sourceSupports = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val coverageSupports = FloatArray(SharedOutlinePlanes.PLANE_COUNT)
    private val coveragePoints = FloatArray((SharedOutlinePlanes.PLANE_COUNT + 4) * 2)
    private val pointsA = FloatArray((SharedOutlinePlanes.PLANE_COUNT + 4) * 2)
    private val pointsB = FloatArray((SharedOutlinePlanes.PLANE_COUNT + 4) * 2)
    private val matrix = Matrix()

    fun outline(
        source: Shape?,
        sourceSize: Size,
        sourceBounds: Rect?,
        frame: NavExpandFrame,
        squircleEnabled: Boolean,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        // Work in host pixels so a changing page scale does not invalidate source geometry.
        val revealSize = frame.bounds.size
        val fraction = frame.sourceFraction
        val radius = if (fraction < 1f) frame.movingRadius else frame.cornerRadius
        if (source == null || sourceBounds == null || sourceSize.width <= 0f || sourceSize.height <= 0f) {
            return roundOutline(frame, radius, squircleEnabled)
        }
        val previousVersion = sourceOutline.version
        if (!sourceOutline.update(source, sourceSize, layoutDirection, density)) {
            return roundOutline(frame, radius, squircleEnabled)
        }
        if (sourceOutline.version != previousVersion) cachedProjection = Size.Zero
        if (fraction <= 0f) {
            matrix.reset()
            matrix.translate(sourceBounds.left - frame.bounds.left, sourceBounds.top - frame.bounds.top)
            matrix.scale(sourceBounds.width / sourceSize.width, sourceBounds.height / sourceSize.height)
            val path = Path().apply {
                addPath(sourceOutline.path)
                transform(matrix)
            }
            return scaleOutline(path, frame.scale)
        }
        if (cachedSquircle != squircleEnabled) {
            SharedOutlinePlanes.fillUnitCornerGaps(pageGaps, squircleEnabled)
            cachedSquircle = squircleEnabled
        }
        val sourceClip = Rect(
            frame.origin.left - sourceBounds.left,
            frame.origin.top - sourceBounds.top,
            frame.origin.right - sourceBounds.left,
            frame.origin.bottom - sourceBounds.top,
        )
        updateCoverage(sourceSize, sourceBounds.size, sourceClip)
        if (sourceClipped && coverageCount == 0) {
            return roundOutline(frame, radius, squircleEnabled)
        }
        val normals = SharedOutlinePlanes.NORMALS
        val revealScaleX = revealSize.width / sourceSize.width
        val revealScaleY = revealSize.height / sourceSize.height
        val extension = if (squircleEnabled) SquircleDefaults.Extension else 1f
        val targetRadius = min(radius, min(revealSize.width, revealSize.height) / (2f * extension))
        var cornerScale = 1f
        for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
            val x = normals[i * 2]
            val y = normals[i * 2 + 1]
            val pageBox = max(x, 0f) * revealSize.width + max(y, 0f) * revealSize.height
            val sourceLimit = x * (sourceBounds.left - frame.bounds.left) + y * (sourceBounds.top - frame.bounds.top) + coverageSupports[i]
            val sourceGap = if (fraction < 1f) {
                val sourceSupport = if (sourceClipped) {
                    val projectedX = x * revealSize.width / sourceClip.width
                    val projectedY = y * revealSize.height / sourceClip.height
                    support(coveragePoints, coverageCount, projectedX, projectedY) - projectedX * sourceClip.left - projectedY * sourceClip.top
                } else {
                    SharedOutlinePlanes.curveSupport(sourceCurves, x * revealScaleX, y * revealScaleY)
                }
                max(0f, pageBox - sourceSupport)
            } else {
                0f
            }
            val gap = lerp(sourceGap, pageGaps[i] * targetRadius, fraction)
            outlineGaps[i] = gap
            if (gap > 0f) {
                // One host pixel protects the source's antialiased edge.
                val clearance = max(0f, pageBox - sourceLimit - fraction)
                cornerScale = min(cornerScale, clearance / gap)
            }
        }
        val fillFraction = navExpandFraction(frame.progress, 0f, 0.18f)
        val fillingPolygon = sourceOutline.concavePolygon?.takeIf { fillFraction < 1f }
        if (fraction >= 1f && fillingPolygon == null) {
            return roundOutline(frame, targetRadius * cornerScale, squircleEnabled)
        }
        for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
            val x = normals[i * 2]
            val y = normals[i * 2 + 1]
            outlineLimits[i] = max(x, 0f) * revealSize.width + max(y, 0f) * revealSize.height - outlineGaps[i] * cornerScale
        }
        if (fillingPolygon != null) {
            val path = Path()
            fillingPolygon.writePath(path, sourceSize, sourceBounds, frame.bounds, normals, outlineLimits, fillFraction)
            return scaleOutline(path, frame.scale)
        }
        var input = pointsA
        var output = pointsB
        rectangle(input, Rect(0f, 0f, revealSize.width, revealSize.height))
        var count = 4
        for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
            count = clipPolygonByHalfPlane(input, count, output, normals[i * 2], normals[i * 2 + 1], outlineLimits[i])
            val swap = input
            input = output
            output = swap
        }
        val path = Path().apply {
            for (i in 0 until count) {
                if (i == 0) moveTo(input[0], input[1]) else lineTo(input[i * 2], input[i * 2 + 1])
            }
            close()
        }
        return scaleOutline(path, frame.scale)
    }

    private fun scaleOutline(path: Path, scale: Float): Outline {
        matrix.reset()
        matrix.scale(1f / scale, 1f / scale)
        path.transform(matrix)
        return Outline.Generic(path)
    }

    private fun roundOutline(frame: NavExpandFrame, radius: Float, squircleEnabled: Boolean): Outline {
        val width = frame.bounds.width / frame.scale
        val height = frame.bounds.height / frame.scale
        val scaledRadius = min(radius / frame.scale, min(width, height) / 2f)
        if (!squircleEnabled) {
            val bounds = Rect(0f, 0f, width, height)
            if (scaledRadius == 0f) return Outline.Rectangle(bounds)
            return Outline.Rounded(RoundRect(bounds, CornerRadius(scaledRadius)))
        }
        return Outline.Generic(Path().apply { addSquircleRect(width, height, scaledRadius, squircleEnabled = true) })
    }

    private fun updateCoverage(sourceSize: Size, projection: Size, clip: Rect) {
        val projectionChanged = cachedProjection != projection
        if (!projectionChanged && cachedSourceClip == clip) return
        val normals = SharedOutlinePlanes.NORMALS
        if (projectionChanged) {
            val scaleX = projection.width / sourceSize.width
            val scaleY = projection.height / sourceSize.height
            for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
                sourceSupports[i] = SharedOutlinePlanes.curveSupport(sourceCurves, normals[i * 2] * scaleX, normals[i * 2 + 1] * scaleY)
            }
        }
        sourceClipped = clip != Rect(0f, 0f, projection.width, projection.height)
        if (sourceClipped) {
            // Intersect supporting planes with the visible rectangle, avoiding native Path ops.
            var input = pointsA
            var output = pointsB
            rectangle(input, clip)
            var count = 4
            for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
                count = clipPolygonByHalfPlane(input, count, output, normals[i * 2], normals[i * 2 + 1], sourceSupports[i])
                val swap = input
                input = output
                output = swap
            }
            input.copyInto(coveragePoints, endIndex = count * 2)
            coverageCount = count
            for (i in 0 until SharedOutlinePlanes.PLANE_COUNT) {
                coverageSupports[i] = support(coveragePoints, count, normals[i * 2], normals[i * 2 + 1])
            }
        } else {
            sourceSupports.copyInto(coverageSupports)
        }
        cachedProjection = projection
        cachedSourceClip = clip
    }

    private fun rectangle(points: FloatArray, bounds: Rect) {
        points[0] = bounds.left
        points[1] = bounds.top
        points[2] = bounds.right
        points[3] = bounds.top
        points[4] = bounds.right
        points[5] = bounds.bottom
        points[6] = bounds.left
        points[7] = bounds.bottom
    }

    private fun support(points: FloatArray, count: Int, x: Float, y: Float): Float {
        var result = Float.NEGATIVE_INFINITY
        for (i in 0 until count) result = max(result, points[i * 2] * x + points[i * 2 + 1] * y)
        return result
    }
}
