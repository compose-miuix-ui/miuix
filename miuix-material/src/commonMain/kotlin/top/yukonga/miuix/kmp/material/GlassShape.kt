// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.material.internal.DEFAULT_SQUIRCLE_EXTENSION
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.SquircleGeometry

/**
 * Defines the silhouette of a glass surface.
 *
 * @param topStart Corner size at the top-start corner.
 * @param topEnd Corner size at the top-end corner.
 * @param bottomEnd Corner size at the bottom-end corner.
 * @param bottomStart Corner size at the bottom-start corner.
 * @property smoothing 0 uses circular corners and 1 uses the default continuous corner profile.
 *   Intermediate values scale the extension of the curve along each edge.
 */
@Stable
class GlassShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    val smoothing: Float = 1f,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    @OptIn(InternalGraphicsResourceApi::class)
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        val rect = Rect(0f, 0f, size.width, size.height)
        if (topStart + topEnd + bottomEnd + bottomStart == 0f) return Outline.Rectangle(rect)
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val extension = glassCornerExtension(smoothing)
        val halfMin = size.minDimension * 0.5f
        val topLeft = minOf(if (isLtr) topStart else topEnd, halfMin)
        val topRight = minOf(if (isLtr) topEnd else topStart, halfMin)
        val bottomRight = minOf(if (isLtr) bottomEnd else bottomStart, halfMin)
        val bottomLeft = minOf(if (isLtr) bottomStart else bottomEnd, halfMin)
        if (extension > 1f && hasExtendedGlassCorners(size, topLeft, topRight, bottomRight, bottomLeft)) {
            val geometry = SquircleGeometry(size.width, size.height, topLeft, topRight, bottomRight, bottomLeft, extension)
            return Outline.Generic(Path().also(geometry::addPath))
        }
        return Outline.Rounded(
            RoundRect(
                rect = rect,
                topLeft = CornerRadius(topLeft),
                topRight = CornerRadius(topRight),
                bottomRight = CornerRadius(bottomRight),
                bottomLeft = CornerRadius(bottomLeft),
            ),
        )
    }

    /** Whether the resolved outline uses extended corners and needs continuous-corner blend isolation. */
    fun requiresContinuousMask(size: Size, density: Density): Boolean {
        if (glassCornerExtension(smoothing) <= 1f || size.minDimension <= 0f) return false
        return withNormalizedGlassRadii(
            size,
            topStart.toPx(size, density),
            topEnd.toPx(size, density),
            bottomEnd.toPx(size, density),
            bottomStart.toPx(size, density),
        ) { start, end, bottomEnd, bottomStart ->
            hasExtendedGlassCorners(size, start, end, bottomEnd, bottomStart)
        }
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): GlassShape = GlassShape(topStart, topEnd, bottomEnd, bottomStart, smoothing)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }

    override fun toString(): String = "GlassShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, " +
        "bottomStart=$bottomStart, smoothing=$smoothing)"
}

@OptIn(InternalGraphicsResourceApi::class)
internal fun glassCornerExtension(smoothing: Float): Float = 1f +
    (DEFAULT_SQUIRCLE_EXTENSION - 1f) * (if (smoothing.isNaN()) 0f else smoothing.coerceIn(0f, 1f))

// Match CornerBasedShape's logical pair scaling before applying the glass radius limit.
internal inline fun <T> withNormalizedGlassRadii(
    size: Size,
    start: Float,
    end: Float,
    bottomEnd: Float,
    bottomStart: Float,
    block: (Float, Float, Float, Float) -> T,
): T {
    val minDimension = size.minDimension
    val halfMin = minDimension * 0.5f
    val startSum = start + bottomStart
    val endSum = end + bottomEnd
    val startScale = if (startSum > minDimension) minDimension / startSum else 1f
    val endScale = if (endSum > minDimension) minDimension / endSum else 1f
    return block(
        (start * startScale).coerceIn(0f, halfMin),
        (end * endScale).coerceIn(0f, halfMin),
        (bottomEnd * endScale).coerceIn(0f, halfMin),
        (bottomStart * startScale).coerceIn(0f, halfMin),
    )
}

internal fun hasExtendedGlassCorners(size: Size, r0: Float, r1: Float, r2: Float, r3: Float): Boolean {
    val halfMax = maxOf(size.width, size.height) * 0.5f
    return hasRoomToExtend(r0, halfMax) || hasRoomToExtend(r1, halfMax) ||
        hasRoomToExtend(r2, halfMax) || hasRoomToExtend(r3, halfMax)
}

private fun hasRoomToExtend(radius: Float, halfMax: Float): Boolean = radius > 0f && radius < halfMax

/** A glass capsule whose corner radius is half of its smaller dimension. */
val GlassCapsule: GlassShape = CornerSize(50).let { GlassShape(it, it, it, it) }

/**
 * Creates a [GlassShape] with the same radius at all four corners.
 *
 * @param cornerRadius Radius applied to every corner.
 * @param smoothing 0 uses a circular corner and 1 uses the continuous corner profile.
 */
fun GlassShape(cornerRadius: Dp, smoothing: Float = GlassDefaults.Smoothing): GlassShape = GlassShape(
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    smoothing,
)

/**
 * Creates a [GlassShape] with an individual radius for each corner, in the order used by
 * `RoundedCornerShape`.
 *
 * @param topStart Radius of the top-start corner.
 * @param topEnd Radius of the top-end corner.
 * @param bottomEnd Radius of the bottom-end corner.
 * @param bottomStart Radius of the bottom-start corner.
 * @param smoothing 0 uses a circular corner and 1 uses the continuous corner profile.
 */
fun GlassShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    smoothing: Float = GlassDefaults.Smoothing,
): GlassShape = GlassShape(
    CornerSize(topStart),
    CornerSize(topEnd),
    CornerSize(bottomEnd),
    CornerSize(bottomStart),
    smoothing,
)
