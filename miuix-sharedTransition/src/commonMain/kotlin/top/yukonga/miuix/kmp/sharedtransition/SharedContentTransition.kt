// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.util.lerp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition.RotateDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi

/**
 * Local-space drawing helper passed to [SharedContentScope.withCompositeLayer], operating in
 * `(0, 0)..(destRect.width, destRect.height)` of the offscreen composite layer.
 */
interface SharedCompositeScope {
    fun drawSource(
        alpha: Float = 1f,
        offset: Offset = Offset.Zero,
        scale: Float = 1f,
    )

    fun drawTarget(
        alpha: Float = 1f,
        offset: Offset = Offset.Zero,
        scale: Float = 1f,
    )
}

/** Per-frame flight drawing context exposed to [SharedContentTransition]. */
interface SharedContentScope {
    /** Interpolated flying rect in host-local pixels. */
    val destRect: Rect

    /** Static lower (source) resting bounds. */
    val startBounds: Rect

    /** Static upper (target) resting bounds. */
    val endBounds: Rect

    /** Interpolated silhouette path translated to [destRect]. */
    val silhouettePath: Path

    /** Normalized flight progress (`sizeFraction`) in `[0, 1]`. */
    val progress: Float

    val scaleMode: SharedElementScaleMode

    val hasSource: Boolean

    val hasTarget: Boolean

    fun drawSource(
        alpha: Float = 1f,
        offset: Offset = Offset.Zero,
        scale: Float = 1f,
    )

    fun drawTarget(
        alpha: Float = 1f,
        offset: Offset = Offset.Zero,
        scale: Float = 1f,
    )

    /**
     * Records [recordContent] into an offscreen composite layer sized to [destRect] expanded by
     * [outsetPx] on all four sides, applies [configure] (such as 3D rotation or [RenderEffect]),
     * and draws it back aligned with [destRect].
     *
     * Both [recordContent] and any explicit `pivotOffset` set in [configure] use [destRect]'s local
     * coordinates `(0, 0)..(destRect.width, destRect.height)`; positive [outsetPx] prevents
     * clipping of overflowing shaders, glow, or rotated geometry.
     */
    fun withCompositeLayer(
        clipToSilhouette: Boolean = false,
        outsetPx: Float = 0f,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    )
}

/**
 * Pluggable strategy controlling how source (lower) and target (upper) layers hand off during a
 * shared-element or shared-bounds flight.
 *
 * All built-in strategies are pure functions of [SharedContentScope.progress] for 1:1 reversibility.
 */
@Stable
fun interface SharedContentTransition {
    fun DrawScope.drawContent(scope: SharedContentScope)

    /**
     * When `true` (default), the overlay clips to [SharedContentScope.silhouettePath] before
     * calling [drawContent]. Effects whose 3D perspective extends past the flat silhouette (such as
     * [flip]) override this to `false` and clip inside their composite layer instead.
     */
    val clipExternally: Boolean
        get() = true

    /**
     * When `false`, `sharedElement` skips capturing the target layer and flies only the source
     * layer. Built-in [Skip] overrides this to `false`; custom single-layer transitions may also
     * return `false` to avoid target-layer recording overhead.
     */
    val requiresTargetLayer: Boolean
        get() = true

    /**
     * When `true`, declares that all output of [drawContent] is drawn through
     * [SharedContentScope.withCompositeLayer], allowing outer effect decorators ([withBlur],
     * [withRenderEffect]) to attach their [RenderEffect] directly to that composite layer without
     * opening a second offscreen pass.
     */
    val compositesAllContent: Boolean
        get() = false

    enum class FlipAxis {
        /** Flips around the Y axis (`axisAngleDegrees = 0f`). */
        Horizontal,

        /** Flips around the X axis (`axisAngleDegrees = 90f`). */
        Vertical,
    }

    enum class FlipDirection {
        /** Default flip direction (positive angle). */
        Forward,

        /** Reversed flip direction (negative angle). */
        Reverse,
    }

    enum class RotateDirection {
        /** Rotates clockwise (`+90° * quarterTurns`). */
        Clockwise,

        /** Rotates counter-clockwise (`-90° * quarterTurns`). */
        CounterClockwise,
    }

    enum class WipeDirection {
        StartToEnd,
        EndToStart,
        TopToBottom,
        BottomToTop,
        CircularReveal,
    }

    enum class SlideDirection {
        EndToStart,
        StartToEnd,
        BottomToTop,
        TopToBottom,
    }

    companion object {
        /**
         * Flies only the source (lower) layer and skips target recording on `sharedElement`.
         * Intended for visually identical endpoints.
         */
        val Skip: SharedContentTransition = SourceOnlyTransition

        /** Keeps source opaque underneath while target fades in over `0..0.25`. */
        val Crossfade: SharedContentTransition = CrossfadeTransition(startFraction = 0f, endFraction = 0.25f)

        /** Fades source out over `0..0.5` and fades target in over `0.25..1`. */
        val Fade: SharedContentTransition = FadeTransition(
            exitStart = 0f,
            exitEnd = 0.5f,
            enterStart = 0.25f,
            enterEnd = 1f,
        )

        /** Keeps source opaque underneath while target fades in over `0..endFraction`. */
        fun crossfade(endFraction: Float = 0.25f): SharedContentTransition = if (endFraction == 0.25f) {
            Crossfade
        } else {
            CrossfadeTransition(startFraction = 0f, endFraction = endFraction)
        }

        /**
         * Keeps source opaque underneath while target fades in over `[startFraction, endFraction]`.
         * Pairs well with [withBlur] (e.g. `0.25f..0.75f`) to swap layers near peak blur without bleed-through.
         */
        fun crossfade(
            startFraction: Float,
            endFraction: Float,
        ): SharedContentTransition = if (startFraction == 0f && endFraction == 0.25f) {
            Crossfade
        } else {
            CrossfadeTransition(
                startFraction = startFraction,
                endFraction = endFraction,
            )
        }

        /** Linearly fades source out over `[exitStart, exitEnd]` and target in over `[enterStart, enterEnd]`. */
        fun fade(
            exitStart: Float = 0f,
            exitEnd: Float = 0.5f,
            enterStart: Float = 0.25f,
            enterEnd: Float = 1f,
        ): SharedContentTransition = if (exitStart == 0f && exitEnd == 0.5f && enterStart == 0.25f && enterEnd == 1f) {
            Fade
        } else {
            FadeTransition(exitStart, exitEnd, enterStart, enterEnd)
        }

        /** Subtle zoom-dissolve over `[startFraction, endFraction]`: source scales up as it exits while target settles from [scale] to `1f`. */
        fun scaleDissolve(
            scale: Float = 1.05f,
            startFraction: Float = 0f,
            endFraction: Float = 0.85f,
        ): SharedContentTransition = ScaleDissolveTransition(scale, startFraction, endFraction)

        /** Soft-edged directional dissolve sweeping a feathered `BlendMode.DstIn` gradient over the target layer. */
        fun dissolve(
            featherFraction: Float = 0.45f,
            followTravelDirection: Boolean = true,
        ): SharedContentTransition = DissolveTransition(featherFraction, followTravelDirection)

        /** Crossfades over `[startFraction, endFraction]` while dipping through [dipColor] peaking at [dipAlpha] at the midpoint. */
        fun dipThrough(
            dipColor: Color = Color.Black,
            dipAlpha: Float = 0.42f,
            startFraction: Float = 0.1f,
            endFraction: Float = 0.9f,
        ): SharedContentTransition = DipThroughTransition(dipColor, dipAlpha, startFraction, endFraction)

        /**
         * 3D card flip around [axis] (`halfTurns * 180°`), swapping from source to target edge-on
         * near the midpoint without mirroring. Customize [direction], [pivot] (e.g.
         * `TransformOrigin(0f, 0.5f)` for book-page flipping), or [halfTurns] (`>= 1`).
         */
        fun flip(
            axis: FlipAxis = FlipAxis.Horizontal,
            cameraDistance: Float = 12f,
            direction: FlipDirection = FlipDirection.Forward,
            pivot: TransformOrigin = TransformOrigin.Center,
            halfTurns: Int = 1,
        ): SharedContentTransition = FlipTransition(
            axisAngleDegrees = if (axis == FlipAxis.Horizontal) 0f else 90f,
            cameraDistance = cameraDistance,
            direction = direction,
            pivot = pivot,
            halfTurns = halfTurns,
        )

        /**
         * 3D card flip around an arbitrary axis passing through [pivot] tilted by
         * [axisAngleDegrees] clockwise from the vertical axis (`0°` = vertical Y axis,
         * `90°` = horizontal X axis, `±45°` = diagonals), rotating `halfTurns * 180°`.
         */
        fun flip(
            axisAngleDegrees: Float,
            cameraDistance: Float = 12f,
            direction: FlipDirection = FlipDirection.Forward,
            pivot: TransformOrigin = TransformOrigin.Center,
            halfTurns: Int = 1,
        ): SharedContentTransition = FlipTransition(
            axisAngleDegrees = axisAngleDegrees,
            cameraDistance = cameraDistance,
            direction = direction,
            pivot = pivot,
            halfTurns = halfTurns,
        )

        /** Hard-edged clip wipe revealing target over an opaque source. */
        fun wipe(
            direction: WipeDirection = WipeDirection.StartToEnd,
        ): SharedContentTransition = WipeTransition(direction)

        /** Parallax push-over with an edge scrim and no alpha blending between layers. */
        fun slide(
            direction: SlideDirection = SlideDirection.EndToStart,
            parallaxFraction: Float = 0.28f,
            scrimAlpha: Float = 0.22f,
        ): SharedContentTransition = SlideTransition(direction, parallaxFraction, scrimAlpha)
    }
}

internal val SharedContentTransition.skipsTargetCapture: Boolean
    get() = !requiresTargetLayer

/** Returns `true` when this transition is [SharedContentTransition.Skip] or a decorator chain wrapping it. */
@InternalSharedTransitionApi
fun SharedContentTransition.containsSkip(): Boolean = when (this) {
    SourceOnlyTransition -> true
    is SharedBlurDecorator -> inner.containsSkip()
    is SharedRenderEffectDecorator -> inner.containsSkip()
    is SharedRotateDecorator -> inner.containsSkip()
    is SharedEasingDecorator -> inner.containsSkip()
    else -> false
}

/** Replaces [SharedContentTransition.Skip] (including inside decorator chains) with [SharedContentTransition.Fade]. */
internal fun SharedContentTransition.replaceSkipWithFade(): SharedContentTransition = when (this) {
    SourceOnlyTransition -> SharedContentTransition.Fade

    is SharedBlurDecorator -> {
        val resolved = inner.replaceSkipWithFade()
        if (resolved === inner) this else copy(inner = resolved)
    }

    is SharedRenderEffectDecorator -> {
        val resolved = inner.replaceSkipWithFade()
        if (resolved === inner) this else SharedRenderEffectDecorator(resolved, effectProvider)
    }

    is SharedRotateDecorator -> {
        val resolved = inner.replaceSkipWithFade()
        if (resolved === inner) this else copy(inner = resolved)
    }

    is SharedEasingDecorator -> {
        val resolved = inner.replaceSkipWithFade()
        if (resolved === inner) this else copy(inner = resolved)
    }

    else -> this
}

/**
 * Net signed 90° quarter turns accumulated across all [withRotate] decorators in the chain.
 * Odd values require transposing target dimensions in the host renderer so `±90°` lands pixel-exact.
 */
@InternalSharedTransitionApi
fun SharedContentTransition.quarterTurnNetTurns(): Int = when (this) {
    is SharedRotateDecorator -> {
        val delta = if (direction == RotateDirection.Clockwise) quarterTurns else -quarterTurns
        inner.quarterTurnNetTurns() + delta
    }

    is SharedBlurDecorator -> inner.quarterTurnNetTurns()

    is SharedRenderEffectDecorator -> inner.quarterTurnNetTurns()

    is SharedEasingDecorator -> inner.quarterTurnNetTurns()

    else -> 0
}

/** Returns `true` when the net in-plane rotation is an odd multiple of 90° (`90°`, `270°`, …). */
@InternalSharedTransitionApi
fun SharedContentTransition.requiresTransposedBounds(): Boolean = (quarterTurnNetTurns() and 1) != 0

/**
 * Computes the unrotated card rect centered at [destRect]'s center whose dimensions morph from
 * [startSize] to transposed [endSize] (`(endSize.height, endSize.width)`), so applying an odd
 * multiple of `±90°` lands pixel-exact on [endSize] at `progress == 1f`.
 */
@InternalSharedTransitionApi
fun computeQuarterTurnCardRect(
    destRect: Rect,
    startSize: Size,
    endSize: Size,
    progress: Float,
): Rect {
    val t = progress.coerceIn(0f, 1f)
    val width = lerp(startSize.width, endSize.height, t)
    val height = lerp(startSize.height, endSize.width, t)
    val cx = destRect.center.x
    val cy = destRect.center.y
    return Rect(
        left = cx - width / 2f,
        top = cy - height / 2f,
        right = cx + width / 2f,
        bottom = cy + height / 2f,
    )
}
