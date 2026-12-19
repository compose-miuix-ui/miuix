// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.sharedtransition.internal.requireFractionRange

/**
 * Evaluated per-frame transform applied to an elevated [Modifier.renderInSharedOverlay] pin in its
 * own local coordinate space.
 *
 * When [alpha] is `null`, the pin keeps following its owning scope's real-time `entryAlpha`.
 * When [alpha] is non-null, it drives the pin's overlay opacity directly so explicit fade curves
 * are not double-attenuated by container crossfades.
 */
@Immutable
data class SharedOverlayPinTransform(
    val alpha: Float? = null,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val transformOrigin: TransformOrigin = TransformOrigin.Center,
) {
    companion object {
        val Identity: SharedOverlayPinTransform = SharedOverlayPinTransform()
    }
}

/**
 * Pure, 1:1 reversible enter/exit transition applied to a non-shared composable elevated via
 * [Modifier.renderInSharedOverlay] while a shared transition is actively running.
 *
 * All built-in factories are pure functions of the scope's continuous `visibility` in `[0f, 1f]`
 * (`0f` = fully hidden / off-stage, `1f` = fully visible / resting in place):
 * - For pins inside the `lower` scope, `visibility = 1f - progress` (exits on forward, re-enters
 *   identically on pop or predictive back).
 * - For pins inside the `upper` scope, `visibility = progress` (enters on forward, exits
 *   identically on pop or predictive back).
 *
 * Combine multiple effects with `+`, for example:
 * ```kotlin
 * Modifier.renderInSharedOverlay(
 *     zIndex = 1f,
 *     transition = SharedOverlayPinTransition.fade() + SharedOverlayPinTransition.slideVertically { it },
 * )
 * ```
 */
@Stable
class SharedOverlayPinTransition internal constructor(
    internal val fade: SharedOverlayPinFadeSpec? = null,
    internal val slideX: SharedOverlayPinSlideSpec? = null,
    internal val slideY: SharedOverlayPinSlideSpec? = null,
    internal val scale: SharedOverlayPinScaleSpec? = null,
    internal val custom: SharedOverlayPinCustomEvaluator? = null,
    internal val next: SharedOverlayPinTransition? = null,
) {
    /** True when this transition applies no transform and delegates completely to host transform/alpha. */
    val isNone: Boolean
        get() = fade == null && slideX == null && slideY == null && scale == null && custom == null && next == null

    private val hasBuiltInChannel: Boolean
        get() = fade != null || slideX != null || slideY != null || scale != null

    /**
     * Combines this transition with [other]. Effects on different channels compose additively,
     * while effects on the same built-in channel or overlapping custom alpha/origin take [other]'s
     * configuration in strict left-to-right `+` order.
     */
    operator fun plus(other: SharedOverlayPinTransition): SharedOverlayPinTransition {
        if (this.isNone) return other
        if (other.isNone) return this
        if (this.next == null && this.custom == null && other.next == null) {
            return SharedOverlayPinTransition(
                fade = other.fade ?: this.fade,
                slideX = other.slideX ?: this.slideX,
                slideY = other.slideY ?: this.slideY,
                scale = other.scale ?: this.scale,
                custom = other.custom,
            )
        }
        if (this.next == null && !other.hasBuiltInChannel && other.next == null) {
            val otherCustom = other.custom ?: return this
            val combinedCustom = if (this.custom == null) {
                otherCustom
            } else {
                ChainedOverlayPinCustomEvaluator(this.custom, otherCustom)
            }
            return SharedOverlayPinTransition(
                fade = this.fade,
                slideX = this.slideX,
                slideY = this.slideY,
                scale = this.scale,
                custom = combinedCustom,
            )
        }
        // Strip overridden built-in channels from the left chain before appending so right-hand
        // built-in channels win while preserving intermediate custom evaluators in order.
        val mask = other.collectBuiltInMask()
        val prunedLeft = this.stripBuiltInChannels(mask) ?: return other
        return prunedLeft.appendNext(other)
    }

    private fun collectBuiltInMask(): Int {
        var mask = 0
        var node: SharedOverlayPinTransition? = this
        while (node != null) {
            if (node.fade != null) mask = mask or CHANNEL_FADE
            if (node.slideX != null) mask = mask or CHANNEL_SLIDE_X
            if (node.slideY != null) mask = mask or CHANNEL_SLIDE_Y
            if (node.scale != null) mask = mask or CHANNEL_SCALE
            node = node.next
        }
        return mask
    }

    private fun stripBuiltInChannels(mask: Int): SharedOverlayPinTransition? {
        val nextStripped = next?.stripBuiltInChannels(mask)
        val keptFade = if ((mask and CHANNEL_FADE) != 0) null else fade
        val keptSlideX = if ((mask and CHANNEL_SLIDE_X) != 0) null else slideX
        val keptSlideY = if ((mask and CHANNEL_SLIDE_Y) != 0) null else slideY
        val keptScale = if ((mask and CHANNEL_SCALE) != 0) null else scale
        if (keptFade == null && keptSlideX == null && keptSlideY == null && keptScale == null && custom == null) {
            return nextStripped
        }
        return SharedOverlayPinTransition(
            fade = keptFade,
            slideX = keptSlideX,
            slideY = keptSlideY,
            scale = keptScale,
            custom = custom,
            next = nextStripped,
        )
    }

    private fun appendNext(tail: SharedOverlayPinTransition): SharedOverlayPinTransition = SharedOverlayPinTransition(
        fade = fade,
        slideX = slideX,
        slideY = slideY,
        scale = scale,
        custom = custom,
        next = next?.appendNext(tail) ?: tail,
    )

    /**
     * Zero-allocation hot-path evaluator used by `SharedTransitionOverlay.drawOverlayPin`.
     * Callers pass finite [visibility] derived from sanitized progress; only clamped here.
     */
    internal fun evaluateInto(
        visibility: Float,
        size: IntSize,
        layoutDirection: LayoutDirection,
        out: SharedOverlayPinTransformScratch,
    ) {
        out.reset()
        if (isNone) return
        val v = visibility.coerceIn(0f, 1f)
        var node: SharedOverlayPinTransition? = this
        while (node != null) {
            node.applySegmentInto(v, size, layoutDirection, out)
            node = node.next
        }
    }

    private fun applySegmentInto(
        v: Float,
        size: IntSize,
        layoutDirection: LayoutDirection,
        out: SharedOverlayPinTransformScratch,
    ) {
        fade?.let { spec ->
            val t = evaluateChannelFraction(v, spec.startFraction, spec.endFraction, spec.easing)
            out.hasAlpha = true
            out.alpha = lerp(spec.hiddenAlpha, 1f, t).coerceIn(0f, 1f)
        }
        slideX?.let { spec ->
            val t = evaluateChannelFraction(v, spec.startFraction, spec.endFraction, spec.easing)
            val hiddenPx = spec.hiddenOffset(size.width).toFloat()
            if (hiddenPx.isFinite()) {
                out.offsetX += hiddenPx * (1f - t)
            }
        }
        slideY?.let { spec ->
            val t = evaluateChannelFraction(v, spec.startFraction, spec.endFraction, spec.easing)
            val hiddenPx = spec.hiddenOffset(size.height).toFloat()
            if (hiddenPx.isFinite()) {
                out.offsetY += hiddenPx * (1f - t)
            }
        }
        scale?.let { spec ->
            val t = evaluateChannelFraction(v, spec.startFraction, spec.endFraction, spec.easing)
            val s = lerp(spec.hiddenScale, 1f, t).coerceAtLeast(0f)
            out.scaleX *= s
            out.scaleY *= s
            out.transformOrigin = spec.transformOrigin
            out.hasTransformOrigin = true
        }
        custom?.applyInto(v, size, layoutDirection, out)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SharedOverlayPinTransition) return false
        return fade == other.fade &&
            slideX == other.slideX &&
            slideY == other.slideY &&
            scale == other.scale &&
            custom == other.custom &&
            next == other.next
    }

    override fun hashCode(): Int {
        var result = fade?.hashCode() ?: 0
        result = 31 * result + (slideX?.hashCode() ?: 0)
        result = 31 * result + (slideY?.hashCode() ?: 0)
        result = 31 * result + (scale?.hashCode() ?: 0)
        result = 31 * result + (custom?.hashCode() ?: 0)
        result = 31 * result + (next?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String = "SharedOverlayPinTransition(" +
        "fade=$fade, slideX=$slideX, slideY=$slideY, scale=$scale, custom=$custom, next=$next)"

    companion object {
        /** No extra overlay transform; the elevated pin follows its owning scope's matrix and alpha. */
        val None: SharedOverlayPinTransition = SharedOverlayPinTransition()

        /**
         * Fades the elevated pin between [hiddenAlpha] (at `visibility <= startFraction`) and `1f`
         * (at `visibility >= endFraction`).
         *
         * Using an explicit `fade` takes direct ownership of the pin's overlay opacity instead of
         * multiplying by the owning container's crossfade alpha.
         */
        fun fade(
            hiddenAlpha: Float = 0f,
            startFraction: Float = 0f,
            endFraction: Float = 1f,
            easing: Easing? = null,
        ): SharedOverlayPinTransition {
            require(hiddenAlpha.isFinite() && hiddenAlpha in 0f..1f) {
                "hiddenAlpha must be finite and in [0, 1], got $hiddenAlpha"
            }
            validateFractionRange(startFraction, endFraction)
            return SharedOverlayPinTransition(
                fade = SharedOverlayPinFadeSpec(
                    hiddenAlpha = hiddenAlpha,
                    startFraction = startFraction,
                    endFraction = endFraction,
                    easing = easing,
                ),
            )
        }

        /**
         * Slides the elevated pin vertically between [hiddenOffsetY] pixels (at
         * `visibility <= startFraction`) and `0` (at `visibility >= endFraction`).
         *
         * Defaults to `{ it }` (slides down by its full height when exiting and up from below when
         * entering — ideal for bottom bars). Pass `{ -it }` for top bars.
         */
        fun slideVertically(
            startFraction: Float = 0f,
            endFraction: Float = 1f,
            easing: Easing? = null,
            hiddenOffsetY: (fullHeight: Int) -> Int = { it },
        ): SharedOverlayPinTransition {
            validateFractionRange(startFraction, endFraction)
            return SharedOverlayPinTransition(
                slideY = SharedOverlayPinSlideSpec(
                    startFraction = startFraction,
                    endFraction = endFraction,
                    easing = easing,
                    hiddenOffset = hiddenOffsetY,
                ),
            )
        }

        /**
         * Slides the elevated pin horizontally between [hiddenOffsetX] pixels (at
         * `visibility <= startFraction`) and `0` (at `visibility >= endFraction`).
         *
         * Positive values move right; negative values move left.
         */
        fun slideHorizontally(
            startFraction: Float = 0f,
            endFraction: Float = 1f,
            easing: Easing? = null,
            hiddenOffsetX: (fullWidth: Int) -> Int = { -it },
        ): SharedOverlayPinTransition {
            validateFractionRange(startFraction, endFraction)
            return SharedOverlayPinTransition(
                slideX = SharedOverlayPinSlideSpec(
                    startFraction = startFraction,
                    endFraction = endFraction,
                    easing = easing,
                    hiddenOffset = hiddenOffsetX,
                ),
            )
        }

        /**
         * Scales the elevated pin uniformly between [hiddenScale] (at
         * `visibility <= startFraction`) and `1f` (at `visibility >= endFraction`) around
         * [transformOrigin].
         */
        fun scale(
            hiddenScale: Float = 0.85f,
            transformOrigin: TransformOrigin = TransformOrigin.Center,
            startFraction: Float = 0f,
            endFraction: Float = 1f,
            easing: Easing? = null,
        ): SharedOverlayPinTransition {
            require(hiddenScale.isFinite() && hiddenScale >= 0f) {
                "hiddenScale must be finite and >= 0, got $hiddenScale"
            }
            validateFractionRange(startFraction, endFraction)
            return SharedOverlayPinTransition(
                scale = SharedOverlayPinScaleSpec(
                    hiddenScale = hiddenScale,
                    transformOrigin = transformOrigin,
                    startFraction = startFraction,
                    endFraction = endFraction,
                    easing = easing,
                ),
            )
        }

        /**
         * Creates a custom pure progress-driven overlay transition evaluated from `visibility` in
         * `[0f, 1f]` (`0f` = hidden, `1f` = resting in place), pin [IntSize], and [LayoutDirection].
         */
        fun custom(
            evaluator: (visibility: Float, size: IntSize, layoutDirection: LayoutDirection) -> SharedOverlayPinTransform,
        ): SharedOverlayPinTransition = SharedOverlayPinTransition(
            custom = LambdaOverlayPinCustomEvaluator(evaluator),
        )
    }
}

@Stable
internal data class SharedOverlayPinFadeSpec(
    val hiddenAlpha: Float,
    val startFraction: Float,
    val endFraction: Float,
    val easing: Easing?,
)

@Stable
internal data class SharedOverlayPinSlideSpec(
    val startFraction: Float,
    val endFraction: Float,
    val easing: Easing?,
    val hiddenOffset: (fullExtent: Int) -> Int,
)

@Stable
internal data class SharedOverlayPinScaleSpec(
    val hiddenScale: Float,
    val transformOrigin: TransformOrigin,
    val startFraction: Float,
    val endFraction: Float,
    val easing: Easing?,
)

internal interface SharedOverlayPinCustomEvaluator {
    /** Sanitizes each segment's output into [out] so invalid values or double-negative scales cannot corrupt a chain. */
    fun applyInto(
        visibility: Float,
        size: IntSize,
        layoutDirection: LayoutDirection,
        out: SharedOverlayPinTransformScratch,
    )
}

private data class LambdaOverlayPinCustomEvaluator(
    val block: (visibility: Float, size: IntSize, layoutDirection: LayoutDirection) -> SharedOverlayPinTransform,
) : SharedOverlayPinCustomEvaluator {
    override fun applyInto(
        visibility: Float,
        size: IntSize,
        layoutDirection: LayoutDirection,
        out: SharedOverlayPinTransformScratch,
    ) {
        val extra = block(visibility, size, layoutDirection)
        extra.alpha?.let { customAlpha ->
            if (customAlpha.isFinite()) {
                out.hasAlpha = true
                out.alpha = customAlpha.coerceIn(0f, 1f)
            }
        }
        if (extra.offsetX.isFinite()) out.offsetX += extra.offsetX
        if (extra.offsetY.isFinite()) out.offsetY += extra.offsetY
        if (extra.scaleX.isFinite() && extra.scaleX >= 0f) out.scaleX *= extra.scaleX
        if (extra.scaleY.isFinite() && extra.scaleY >= 0f) out.scaleY *= extra.scaleY
        if (extra.transformOrigin != TransformOrigin.Center || !out.hasTransformOrigin) {
            out.transformOrigin = extra.transformOrigin
            if (extra.transformOrigin != TransformOrigin.Center) {
                out.hasTransformOrigin = true
            }
        }
    }
}

private data class ChainedOverlayPinCustomEvaluator(
    val first: SharedOverlayPinCustomEvaluator,
    val second: SharedOverlayPinCustomEvaluator,
) : SharedOverlayPinCustomEvaluator {
    override fun applyInto(
        visibility: Float,
        size: IntSize,
        layoutDirection: LayoutDirection,
        out: SharedOverlayPinTransformScratch,
    ) {
        first.applyInto(visibility, size, layoutDirection, out)
        second.applyInto(visibility, size, layoutDirection, out)
    }
}

/** Mutable scratch holder reused across frames in `SharedTransitionOverlay` to avoid allocations. */
internal class SharedOverlayPinTransformScratch {
    var hasAlpha: Boolean = false
    var alpha: Float = 1f
    var offsetX: Float = 0f
    var offsetY: Float = 0f
    var scaleX: Float = 1f
    var scaleY: Float = 1f
    var transformOrigin: TransformOrigin = TransformOrigin.Center
    var hasTransformOrigin: Boolean = false

    fun reset() {
        hasAlpha = false
        alpha = 1f
        offsetX = 0f
        offsetY = 0f
        scaleX = 1f
        scaleY = 1f
        transformOrigin = TransformOrigin.Center
        hasTransformOrigin = false
    }
}

private const val CHANNEL_FADE = 1
private const val CHANNEL_SLIDE_X = 2
private const val CHANNEL_SLIDE_Y = 4
private const val CHANNEL_SCALE = 8

private fun validateFractionRange(startFraction: Float, endFraction: Float) {
    requireFractionRange(startFraction, endFraction, "SharedOverlayPinTransition fraction")
}

private fun evaluateChannelFraction(
    visibility: Float,
    startFraction: Float,
    endFraction: Float,
    easing: Easing?,
): Float {
    val ranged = if (startFraction == 0f && endFraction == 1f) {
        visibility
    } else if (endFraction <= startFraction) {
        if (visibility >= endFraction) 1f else 0f
    } else {
        ((visibility - startFraction) / (endFraction - startFraction)).coerceIn(0f, 1f)
    }
    val eased = easing?.transform(ranged) ?: ranged
    return if (eased.isFinite()) eased.coerceIn(0f, 1f) else ranged.coerceIn(0f, 1f)
}
