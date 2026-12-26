// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedExpandBounds
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedExpandProgress

/** How a shared element scales its recorded layers within the flying bounds. */
enum class SharedElementScaleMode {
    /** Uniformly scales to fill the flying rect, cropping overflow. */
    Crop,

    /** Uniformly scales to fit entirely inside the flying rect without cropping. */
    Fit,

    /**
     * Center-preserving radial UV warp (Android API 33+ / Skiko); falls back to [Crop] on
     * platforms without runtime shaders.
     */
    Warp,
}

/**
 * Flight specification for [Modifier.sharedElement], driven by a single `[0, 1]` progress value
 * for 1:1 reversibility.
 *
 * @property scaleMode Layer scaling strategy inside the flying rect.
 * @property contentTransition Source/target layer handoff; defaults to [SharedContentTransition.Crossfade].
 *   Pass [SharedContentTransition.Skip] to skip target recording and fly only the source layer.
 * @property boundsTransform Flight arc and progress-window curve.
 */
@Stable
class SharedElementSpec(
    val scaleMode: SharedElementScaleMode = SharedElementScaleMode.Crop,
    val contentTransition: SharedContentTransition = SharedContentTransition.Crossfade,
    val boundsTransform: SharedBoundsTransform = SharedBoundsTransform.Default,
) {
    fun copy(
        scaleMode: SharedElementScaleMode = this.scaleMode,
        contentTransition: SharedContentTransition = this.contentTransition,
        boundsTransform: SharedBoundsTransform = this.boundsTransform,
    ): SharedElementSpec = SharedElementSpec(
        scaleMode = scaleMode,
        contentTransition = contentTransition,
        boundsTransform = boundsTransform,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SharedElementSpec) return false
        return scaleMode == other.scaleMode &&
            contentTransition == other.contentTransition &&
            boundsTransform == other.boundsTransform
    }

    override fun hashCode(): Int {
        var result = scaleMode.hashCode()
        result = 31 * result + contentTransition.hashCode()
        result = 31 * result + boundsTransform.hashCode()
        return result
    }

    override fun toString(): String = "SharedElementSpec(scaleMode=$scaleMode, contentTransition=$contentTransition, boundsTransform=$boundsTransform)"

    companion object {
        /** `Crop` scaling, 25% crossfade, and the default path curve. */
        val Default: SharedElementSpec = SharedElementSpec()
    }
}

@Immutable
internal data class SharedElementFrame(
    val bounds: Rect,
    val sizeFraction: Float,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateSharedElementFraction(
    progress: Float,
    transform: SharedBoundsTransform,
): Float {
    val rawFraction = sharedExpandProgress(progress)
    val rangedFraction = if (transform.startFraction == 0f && transform.endFraction == 1f) {
        rawFraction
    } else if (transform.endFraction <= transform.startFraction) {
        if (rawFraction >= transform.endFraction) 1f else 0f
    } else {
        ((rawFraction - transform.startFraction) / (transform.endFraction - transform.startFraction)).coerceIn(0f, 1f)
    }
    val eased = transform.easing?.transform(rangedFraction) ?: rangedFraction
    return if (eased.isFinite()) eased.coerceIn(0f, 1f) else rangedFraction.coerceIn(0f, 1f)
}

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateSharedElementFrame(
    startBounds: Rect,
    endBounds: Rect,
    progress: Float,
    transform: SharedBoundsTransform,
): SharedElementFrame {
    val sizeFraction = evaluateSharedElementFraction(progress, transform)
    val parabola = sizeFraction * (1f - sizeFraction)

    val baseBounds = sharedExpandBounds(start = startBounds, end = endBounds, p = sizeFraction)
    val bounds = if (transform.arcBias != 0f && parabola > 0f) {
        val dx = endBounds.center.x - startBounds.center.x
        val dy = endBounds.center.y - startBounds.center.y
        val sign = if (dx >= 0f) 1f else -1f
        val arcWeight = 2f * transform.arcBias * parabola
        baseBounds.translate(
            translateX = -dy * sign * arcWeight,
            translateY = dx * sign * arcWeight,
        )
    } else {
        baseBounds
    }

    return SharedElementFrame(
        bounds = bounds,
        sizeFraction = sizeFraction,
    )
}
