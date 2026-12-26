// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.nav.shared.internal.ShapeOverlayClip
import kotlin.math.abs

/**
 * Trajectory mode for curved shared-element bounds interpolation.
 */
enum class NavArcMode {
    /** Straight-line center interpolation between initial and target bounds. */
    Linear,

    /** Curved trajectory bowing toward the upper screen edge (smaller Y). */
    ArcAbove,

    /** Curved trajectory bowing toward the lower screen edge (larger Y). */
    ArcBelow,
}

/**
 * Maps the continuous depth-derived transition [progress] (`0f` at the lower entry, `1f` at the
 * upper entry) onto the intermediate [Rect] between [initialBounds] and [targetBounds].
 *
 * Because `miuix-nav` drives both programmatic settles and predictive-back gestures through the
 * single continuous `animatedTop` float, a [NavBoundsTransform] is evaluated as a pure geometric
 * function of [progress], ensuring 1:1 finger tracking, velocity-continuous release settles, and
 * reversible mid-flight interruptions.
 */
@Stable
fun interface NavBoundsTransform {
    /**
     * Computes the intermediate bounds in the [NavSharedTransitionScope] coordinate space for
     * [progress] in `[0f, 1f]`, where [initialBounds] is the lower entry's settled bounds (`0f`)
     * and [targetBounds] is the upper entry's settled bounds (`1f`).
     */
    fun transform(initialBounds: Rect, targetBounds: Rect, progress: Float): Rect

    companion object {
        /**
         * Curved bounds trajectory following a monotonic quadratic arc toward [arcMode], with
         * [arcBias] controlling how strongly the path bows toward the arc corner (`0f` = straight,
         * `0.65f` = default curve) and an optional [easing] remapping over [progress].
         */
        fun arc(
            arcMode: NavArcMode = NavArcMode.ArcBelow,
            arcBias: Float = 0.65f,
            easing: Easing = LinearEasing,
        ): NavBoundsTransform {
            require(arcBias.isFinite()) { "arcBias must be finite, got $arcBias" }
            return NavBoundsTransform { initialBounds, targetBounds, progress ->
                val t = easing.transform(progress.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                if (arcMode == NavArcMode.Linear || arcBias == 0f) {
                    return@NavBoundsTransform lerp(initialBounds, targetBounds, t)
                }
                val startCenter = initialBounds.center
                val endCenter = targetBounds.center
                val dx = endCenter.x - startCenter.x
                val dy = endCenter.y - startCenter.y
                val center = if (abs(dx) < 0.5f || abs(dy) < 0.5f) {
                    lerp(startCenter, endCenter, t)
                } else {
                    val cornerA = Offset(startCenter.x, endCenter.y)
                    val cornerB = Offset(endCenter.x, startCenter.y)
                    val corner = when (arcMode) {
                        NavArcMode.ArcBelow -> if (cornerA.y >= cornerB.y) cornerA else cornerB
                        NavArcMode.ArcAbove -> if (cornerA.y <= cornerB.y) cornerA else cornerB
                        NavArcMode.Linear -> lerp(startCenter, endCenter, 0.5f)
                    }
                    val mid = lerp(startCenter, endCenter, 0.5f)
                    val control = lerp(mid, corner, arcBias)
                    val inv = 1f - t
                    Offset(
                        x = inv * inv * startCenter.x + 2f * inv * t * control.x + t * t * endCenter.x,
                        y = inv * inv * startCenter.y + 2f * inv * t * control.y + t * t * endCenter.y,
                    )
                }
                val halfWidth = lerp(initialBounds.width, targetBounds.width, t) * 0.5f
                val halfHeight = lerp(initialBounds.height, targetBounds.height, t) * 0.5f
                Rect(
                    left = center.x - halfWidth,
                    top = center.y - halfHeight,
                    right = center.x + halfWidth,
                    bottom = center.y + halfHeight,
                )
            }
        }
    }
}

/**
 * Alpha curve applied to the upper (entering) content inside
 * [NavSharedTransitionScope.sharedBounds] as transition progress moves between `0f` and `1f`.
 */
@Stable
class NavSharedEnterTransition private constructor(
    internal val startProgress: Float,
    internal val endProgress: Float,
    internal val initialAlpha: Float,
    internal val easing: Easing,
) {
    init {
        require(startProgress in 0f..1f && endProgress in 0f..1f && startProgress <= endProgress) {
            "startProgress ($startProgress) and endProgress ($endProgress) must satisfy 0 <= start <= end <= 1"
        }
        require(initialAlpha in 0f..1f) { "initialAlpha must be in [0, 1]" }
    }

    internal fun alphaAt(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        if (p <= startProgress) return initialAlpha
        if (p >= endProgress || endProgress == startProgress) return 1f
        val fraction = ((p - startProgress) / (endProgress - startProgress)).coerceIn(0f, 1f)
        return lerp(initialAlpha, 1f, easing.transform(fraction).coerceIn(0f, 1f))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NavSharedEnterTransition) return false
        return startProgress == other.startProgress &&
            endProgress == other.endProgress &&
            initialAlpha == other.initialAlpha &&
            easing == other.easing
    }

    override fun hashCode(): Int {
        var result = startProgress.hashCode()
        result = 31 * result + endProgress.hashCode()
        result = 31 * result + initialAlpha.hashCode()
        result = 31 * result + easing.hashCode()
        return result
    }

    companion object {
        /** Keeps the entering content fully opaque throughout the shared bounds transition. */
        val None: NavSharedEnterTransition = NavSharedEnterTransition(0f, 0f, 1f, LinearEasing)

        /**
         * Fades the entering content from [initialAlpha] to `1f` across
         * `[startProgress, endProgress]`.
         */
        fun fadeIn(
            startProgress: Float = 0f,
            endProgress: Float = 1f,
            initialAlpha: Float = 0f,
            easing: Easing = LinearEasing,
        ): NavSharedEnterTransition = NavSharedEnterTransition(startProgress, endProgress, initialAlpha, easing)
    }
}

/**
 * Alpha curve applied to the lower (exiting/covered) content inside
 * [NavSharedTransitionScope.sharedBounds] as transition progress moves between `0f` and `1f`.
 */
@Stable
class NavSharedExitTransition private constructor(
    internal val startProgress: Float,
    internal val endProgress: Float,
    internal val targetAlpha: Float,
    internal val easing: Easing,
) {
    init {
        require(startProgress in 0f..1f && endProgress in 0f..1f && startProgress <= endProgress) {
            "startProgress ($startProgress) and endProgress ($endProgress) must satisfy 0 <= start <= end <= 1"
        }
        require(targetAlpha in 0f..1f) { "targetAlpha must be in [0, 1]" }
    }

    internal fun alphaAt(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        if (p <= startProgress) return 1f
        if (p >= endProgress || endProgress == startProgress) return targetAlpha
        val fraction = ((p - startProgress) / (endProgress - startProgress)).coerceIn(0f, 1f)
        return lerp(1f, targetAlpha, easing.transform(fraction).coerceIn(0f, 1f))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NavSharedExitTransition) return false
        return startProgress == other.startProgress &&
            endProgress == other.endProgress &&
            targetAlpha == other.targetAlpha &&
            easing == other.easing
    }

    override fun hashCode(): Int {
        var result = startProgress.hashCode()
        result = 31 * result + endProgress.hashCode()
        result = 31 * result + targetAlpha.hashCode()
        result = 31 * result + easing.hashCode()
        return result
    }

    companion object {
        /**
         * Holds the lower content fully opaque underneath the entering content throughout the
         * shared bounds transition — useful when two opaque surfaces dissolve without exposing the
         * backdrop behind them.
         */
        val None: NavSharedExitTransition = NavSharedExitTransition(1f, 1f, 1f, LinearEasing)

        /**
         * Fades the lower content from `1f` to [targetAlpha] across
         * `[startProgress, endProgress]`.
         */
        fun fadeOut(
            startProgress: Float = 0f,
            endProgress: Float = 1f,
            targetAlpha: Float = 0f,
            easing: Easing = LinearEasing,
        ): NavSharedExitTransition = NavSharedExitTransition(startProgress, endProgress, targetAlpha, easing)
    }
}

/**
 * Default specifications for [NavSharedTransitionScope] modifiers.
 */
@Immutable
object NavSharedDefaults {
    /** Linear 1:1 depth-tracking bounds interpolation. */
    val BoundsTransform: NavBoundsTransform = NavBoundsTransform { initialBounds, targetBounds, progress ->
        lerp(initialBounds, targetBounds, progress.coerceIn(0f, 1f))
    }

    /** Default [NavSharedTransitionScope.ResizeMode] for [NavSharedTransitionScope.sharedBounds]. */
    val ScaleToBounds: NavSharedTransitionScope.ResizeMode =
        NavSharedTransitionScope.ResizeMode.scaleToBounds(
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.Center,
        )

    /** Default crossfade enter transition for [NavSharedTransitionScope.sharedBounds]. */
    val EnterTransition: NavSharedEnterTransition = NavSharedEnterTransition.fadeIn()

    /** Default crossfade exit transition for [NavSharedTransitionScope.sharedBounds]. */
    val ExitTransition: NavSharedExitTransition = NavSharedExitTransition.fadeOut()

    /**
     * Sequential fade-through enter transition: begins revealing the incoming content at 30%
     * progress after the outgoing content has faded out.
     */
    val FadeThroughEnter: NavSharedEnterTransition =
        NavSharedEnterTransition.fadeIn(startProgress = 0.3f, endProgress = 1f)

    /**
     * Sequential fade-through exit transition: fades out the outgoing content across the first
     * 30% of progress before the incoming content fades in.
     */
    val FadeThroughExit: NavSharedExitTransition =
        NavSharedExitTransition.fadeOut(startProgress = 0f, endProgress = 0.3f)

    /**
     * Default [NavSharedTransitionScope.OverlayClip] that inherits the active overlay clip path of
     * the nearest ancestor `sharedBounds` / `sharedElement` so nested shared elements stay clipped
     * within an expanding parent container.
     */
    val ParentClip: NavSharedTransitionScope.OverlayClip = ParentOverlayClip

    /**
     * Creates a shape-backed [NavSharedTransitionScope.OverlayClip] for use with top-level
     * [navSharedElement] and [navSharedBounds] modifiers.
     */
    fun overlayClip(clipShape: Shape): NavSharedTransitionScope.OverlayClip = ShapeOverlayClip(clipShape)
}

internal data object ParentOverlayClip : NavSharedTransitionScope.OverlayClip {
    override fun getClipPath(
        userState: NavSharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path? = userState.parentSharedContentState?.clipPathInOverlay
}
