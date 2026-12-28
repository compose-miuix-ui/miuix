// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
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
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.SquircleGeometry
import top.yukonga.miuix.kmp.material.internal.sanitizeSquircleExtension

/**
 * Defines the silhouette of a glass surface.
 *
 * @param topStart Corner size at the top-start corner.
 * @param topEnd Corner size at the top-end corner.
 * @param bottomEnd Corner size at the bottom-end corner.
 * @param bottomStart Corner size at the bottom-start corner.
 * @param extension Maximum corner span relative to its radius. Clamped to 1–2.
 *   1 uses circular arcs and 1.1 gives the default continuous profile. NaN uses the default.
 */
@Stable
class GlassShape internal constructor(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    extension: Float,
    internal val absolute: Boolean,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    constructor(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize, extension: Float = GlassDefaults.Extension) :
        this(topStart, topEnd, bottomEnd, bottomStart, extension, false)

    internal fun cornerDirection(direction: LayoutDirection): LayoutDirection = if (absolute) LayoutDirection.Ltr else direction

    @InternalGraphicsResourceApi
    fun withAbsoluteCorners(): GlassShape = GlassShape(topStart, topEnd, bottomEnd, bottomStart, extension, true)

    @InternalGraphicsResourceApi
    fun withCircularCorners(): GlassShape = GlassShape(topStart, topEnd, bottomEnd, bottomStart, 1f, absolute)

    /** Resolved corner extension. */
    @OptIn(InternalGraphicsResourceApi::class)
    val extension: Float = sanitizeSquircleExtension(extension)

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
        val isLtr = cornerDirection(layoutDirection) == LayoutDirection.Ltr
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

    /** Whether the resolved outline has extended corners at [size]. The outline handles clipping. */
    fun requiresContinuousMask(size: Size, density: Density): Boolean {
        if (extension <= 1f || !(size.width > 0f && size.height > 0f)) return false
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
    ): GlassShape = GlassShape(topStart, topEnd, bottomEnd, bottomStart, extension, absolute)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            extension == other.extension && absolute == other.absolute
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + extension.hashCode()
        return 31 * result + absolute.hashCode()
    }

    override fun toString(): String = "GlassShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, " +
        "bottomStart=$bottomStart, extension=$extension)"
}

internal fun CornerBasedShape.effectiveCornerDirection(layoutDirection: LayoutDirection): LayoutDirection = when (this) {
    is GlassShape -> cornerDirection(layoutDirection)
    is AbsoluteRoundedCornerShape -> LayoutDirection.Ltr
    else -> layoutDirection
}

// Match CornerBasedShape's logical pair scaling before applying the glass radius limit.
internal inline fun <T> withNormalizedGlassRadii(
    size: Size,
    start: Float,
    end: Float,
    bottomEnd: Float,
    bottomStart: Float,
    block: (Float, Float, Float, Float) -> T,
): T {
    val minDimension = if (size.width > 0f && size.height > 0f) size.minDimension else 0f
    val halfMin = minDimension * 0.5f
    return normalizeGlassCornerPair(start, bottomStart, minDimension, halfMin) { resolvedStart, resolvedBottomStart ->
        normalizeGlassCornerPair(end, bottomEnd, minDimension, halfMin) { resolvedEnd, resolvedBottomEnd ->
            block(resolvedStart, resolvedEnd, resolvedBottomEnd, resolvedBottomStart)
        }
    }
}

internal inline fun <T> withPhysicalGlassRadii(
    size: Size,
    layoutDirection: LayoutDirection,
    start: Float,
    end: Float,
    bottomEnd: Float,
    bottomStart: Float,
    block: (topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float) -> T,
): T = withNormalizedGlassRadii(size, start, end, bottomEnd, bottomStart) { ts, te, be, bs ->
    if (layoutDirection == LayoutDirection.Ltr) {
        block(ts, te, be, bs)
    } else {
        block(te, ts, bs, be)
    }
}

internal inline fun <T> normalizeGlassCornerPair(
    first: Float,
    second: Float,
    minDimension: Float,
    halfMin: Float,
    block: (Float, Float) -> T,
): T {
    val a = if (first > 0f) first else 0f
    val b = if (second > 0f) second else 0f
    if (a.isInfinite() || b.isInfinite()) {
        return block(
            if (a.isInfinite()) halfMin else 0f,
            if (b.isInfinite()) halfMin else 0f,
        )
    }
    val sum = a.toDouble() + b.toDouble()
    return if (sum > minDimension.toDouble()) {
        val scale = minDimension.toDouble() / sum
        block(
            (a * scale).toFloat().coerceIn(0f, halfMin),
            (b * scale).toFloat().coerceIn(0f, halfMin),
        )
    } else {
        block(a.coerceIn(0f, halfMin), b.coerceIn(0f, halfMin))
    }
}

internal fun hasExtendedGlassCorners(size: Size, r0: Float, r1: Float, r2: Float, r3: Float): Boolean {
    val halfMax = maxOf(size.width, size.height) * 0.5f
    return hasRoomToExtend(r0, halfMax) || hasRoomToExtend(r1, halfMax) ||
        hasRoomToExtend(r2, halfMax) || hasRoomToExtend(r3, halfMax)
}

private fun hasRoomToExtend(radius: Float, halfMax: Float): Boolean = radius > 0f && radius < halfMax

/** A capsule with [GlassDefaults.Extension]. */
val GlassCapsule: GlassShape = GlassCapsule(GlassDefaults.Extension)

/**
 * Creates a capsule with half the shorter side as its radius.
 *
 * @param extension Maximum corner span relative to the radius. Use 1 for circular ends.
 */
@Suppress("ktlint:standard:function-naming")
fun GlassCapsule(extension: Float): GlassShape = CornerSize(50).let { GlassShape(it, it, it, it, extension) }

/**
 * Creates a [GlassShape] with the same radius at all four corners.
 *
 * @param cornerRadius Radius applied to every corner.
 * @param extension Maximum corner span relative to the radius.
 */
fun GlassShape(cornerRadius: Dp, extension: Float = GlassDefaults.Extension): GlassShape = GlassShape(
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    CornerSize(cornerRadius),
    extension,
)

/**
 * Creates a [GlassShape] with an individual radius for each corner, in the order used by
 * `RoundedCornerShape`.
 *
 * @param topStart Radius of the top-start corner.
 * @param topEnd Radius of the top-end corner.
 * @param bottomEnd Radius of the bottom-end corner.
 * @param bottomStart Radius of the bottom-start corner.
 * @param extension Maximum corner span relative to each radius.
 */
fun GlassShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = GlassDefaults.Extension,
): GlassShape = GlassShape(
    CornerSize(topStart),
    CornerSize(topEnd),
    CornerSize(bottomEnd),
    CornerSize(bottomStart),
    extension,
)
