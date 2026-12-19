// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt

/** How [Modifier.sharedBounds] adapts inner content while container bounds morph. */
@Stable
sealed interface SharedBoundsResizeMode {
    companion object {
        /** Remeasures content at the live animated size each frame while keeping the outer slot stable to avoid sibling jitter. */
        val RemeasureToBounds: SharedBoundsResizeMode = RemeasureToBoundsImpl

        /**
         * Center-preserving radial UV warp (Android API 33+ / Skiko); falls back to centered
         * `Crop` scaling on platforms without runtime shaders.
         */
        val WarpToBounds: SharedBoundsResizeMode = WarpToBoundsImpl

        /** Scales recorded endpoint layers by [contentScale] and [alignment] with zero per-frame remeasurement. */
        fun scaleToBounds(
            contentScale: ContentScale = ContentScale.FillWidth,
            alignment: Alignment = Alignment.Center,
        ): SharedBoundsResizeMode = scaleToBoundsCached(contentScale, alignment)
    }
}

@Stable
internal data class ScaleToBoundsImpl(
    val contentScale: ContentScale,
    val alignment: Alignment,
) : SharedBoundsResizeMode

@Immutable
internal data object WarpToBoundsImpl : SharedBoundsResizeMode

@Immutable
internal data object RemeasureToBoundsImpl : SharedBoundsResizeMode

private val DefaultScaleToBounds = ScaleToBoundsImpl(ContentScale.FillWidth, Alignment.Center)

/** Reuses the default singleton; custom scale/alignment pairs construct a lightweight value directly. */
private fun scaleToBoundsCached(
    contentScale: ContentScale,
    alignment: Alignment,
): ScaleToBoundsImpl = if (contentScale === ContentScale.FillWidth && alignment === Alignment.Center) {
    DefaultScaleToBounds
} else {
    ScaleToBoundsImpl(contentScale, alignment)
}

/**
 * Flight, content-handoff, and resize specification for [Modifier.sharedBounds].
 *
 * Evaluated as a pure function of normalized progress `[0, 1]` for 1:1 reversibility.
 *
 * @property resizeMode Content scaling or remeasurement strategy during bounds morphing.
 * @property contentTransition Source/target layer handoff strategy; defaults to [SharedContentTransition.Fade].
 *   Passing [SharedContentTransition.Skip] (including decorated chains) falls back to [SharedContentTransition.Fade].
 * @property boundsTransform Flight arc and progress-window curve.
 */
@Stable
class SharedBoundsSpec(
    val resizeMode: SharedBoundsResizeMode = SharedBoundsResizeMode.scaleToBounds(),
    contentTransition: SharedContentTransition = SharedContentTransition.Fade,
    val boundsTransform: SharedBoundsTransform = SharedBoundsTransform.Default,
) {
    val contentTransition: SharedContentTransition = contentTransition.replaceSkipWithFade()
    fun copy(
        resizeMode: SharedBoundsResizeMode = this.resizeMode,
        contentTransition: SharedContentTransition = this.contentTransition,
        boundsTransform: SharedBoundsTransform = this.boundsTransform,
    ): SharedBoundsSpec = SharedBoundsSpec(
        resizeMode = resizeMode,
        contentTransition = contentTransition,
        boundsTransform = boundsTransform,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SharedBoundsSpec) return false
        return resizeMode == other.resizeMode &&
            contentTransition == other.contentTransition &&
            boundsTransform == other.boundsTransform
    }

    override fun hashCode(): Int {
        var result = resizeMode.hashCode()
        result = 31 * result + contentTransition.hashCode()
        result = 31 * result + boundsTransform.hashCode()
        return result
    }

    override fun toString(): String = "SharedBoundsSpec(resizeMode=$resizeMode, contentTransition=$contentTransition, boundsTransform=$boundsTransform)"

    companion object {
        /** Overlapping fade with centered `FillWidth` scaling. */
        val Default: SharedBoundsSpec = SharedBoundsSpec()

        /** Staggered fade-out then fade-in while the container surface and silhouette stay continuous. */
        val ContainerTransform: SharedBoundsSpec = SharedBoundsSpec(
            contentTransition = SharedContentTransition.fade(
                exitStart = CONTAINER_TRANSFORM_EXIT_START,
                exitEnd = CONTAINER_TRANSFORM_EXIT_END,
                enterStart = CONTAINER_TRANSFORM_ENTER_START,
                enterEnd = CONTAINER_TRANSFORM_ENTER_END,
            ),
        )

        /** Per-frame remeasurement with the default overlapping fade. */
        val Remeasure: SharedBoundsSpec = SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.RemeasureToBounds,
        )
    }
}

/** Shared staggered fade window constants reused by [SharedBoundsSpec.ContainerTransform] and [SharedAnimatedContentFade.Sequential]. */
internal const val CONTAINER_TRANSFORM_EXIT_START: Float = 0f
internal const val CONTAINER_TRANSFORM_EXIT_END: Float = 0.35f
internal const val CONTAINER_TRANSFORM_ENTER_START: Float = 0.35f
internal const val CONTAINER_TRANSFORM_ENTER_END: Float = 0.85f

/** Interpolates container colors; when only one end is specified, fades between transparent and that color. */
internal fun evaluateSharedBoundsContainerColor(
    startColor: Color,
    endColor: Color,
    sizeFraction: Float,
): Color {
    val t = sizeFraction.coerceIn(0f, 1f)
    val startSpecified = startColor.isSpecified
    val endSpecified = endColor.isSpecified
    return when {
        startSpecified && endSpecified -> lerp(startColor, endColor, t)
        startSpecified -> startColor.copy(alpha = startColor.alpha * (1f - t))
        endSpecified -> endColor.copy(alpha = endColor.alpha * t)
        else -> Color.Unspecified
    }
}

@Immutable
internal data class AlignedLayerPlacement(
    val topLeft: Offset,
    val scaleX: Float,
    val scaleY: Float,
)

internal fun computeAlignedScaledLayerPlacement(
    destRect: Rect,
    layerSize: Size,
    contentScale: ContentScale,
    alignment: Alignment,
    layoutDirection: LayoutDirection,
    extraScale: Float = 1f,
): AlignedLayerPlacement {
    val baseFactor = if (layerSize.width <= 0f || layerSize.height <= 0f || destRect.width <= 0f || destRect.height <= 0f) {
        ScaleFactor(1f, 1f)
    } else {
        contentScale.computeScaleFactor(srcSize = layerSize, dstSize = destRect.size)
    }
    val scaleX = sanitizeScaleFactor(baseFactor.scaleX) * extraScale
    val scaleY = sanitizeScaleFactor(baseFactor.scaleY) * extraScale
    val scaledSize = IntSize(
        width = (layerSize.width * scaleX).roundToInt().coerceAtLeast(0),
        height = (layerSize.height * scaleY).roundToInt().coerceAtLeast(0),
    )
    val space = IntSize(
        width = destRect.width.roundToInt().coerceAtLeast(0),
        height = destRect.height.roundToInt().coerceAtLeast(0),
    )
    val aligned = alignment.align(scaledSize, space, layoutDirection)
    return AlignedLayerPlacement(
        topLeft = Offset(
            x = destRect.left + aligned.x.toFloat(),
            y = destRect.top + aligned.y.toFloat(),
        ),
        scaleX = scaleX,
        scaleY = scaleY,
    )
}

private fun sanitizeScaleFactor(value: Float): Float = if (value.isFinite() && value >= 0f) value else 1f
