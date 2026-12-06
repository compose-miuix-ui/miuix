// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import top.yukonga.miuix.kmp.anim.DecelerateEasing
import top.yukonga.miuix.kmp.anim.folmeSpring
import kotlin.math.max

/**
 * How a dialog moves when it opens and closes.
 *
 * The bottom-attached presentation slides the panel up from below its resting place. The
 * centered (large-screen) presentation scales and fades it. A preset sets the springs, curves
 * and scrim timing for both presentations.
 */
@Immutable
class DialogMotion private constructor(
    private val name: String,
) {
    internal val isGlass: Boolean get() = this === Glass

    override fun toString(): String = "DialogMotion.$name"

    companion object {
        /**
         * The motion of the HyperOS system dialog (miuix `AlertDialog`).
         *
         * Bottom-attached: slides up on a 0.82 / 0.3 s spring and leaves in 200 ms.
         * Centered: scales up from slightly smaller and fades in on a 0.8 / 0.3 s spring, then
         * reverses in 200 ms. The scrim fades in over 300 ms and out over 350 ms.
         */
        val Default: DialogMotion = DialogMotion("Default")

        /**
         * The motion of the HyperOS launcher's glass dialog for bottom-attached presentation.
         * It slides up on a 0.84 / 0.3 s spring and drops back on a softer 0.97 / 0.33 s spring.
         * The centered panel shares the scale and fade of [Default].
         * The scrim fades in and out linearly over 100 ms.
         */
        val Glass: DialogMotion = DialogMotion("Glass")
    }
}

/** Visibility threshold for the 0..1 progress values the dialog animates. */
internal const val DIALOG_PROGRESS_THRESHOLD = 0.001f

private val ClassicDecelerate = DecelerateEasing(1.5f)

internal fun DialogMotion.dimEnterSpec(): AnimationSpec<Float> = if (isGlass) {
    tween(durationMillis = 100, easing = LinearEasing)
} else {
    tween(durationMillis = 300, easing = ClassicDecelerate)
}

internal fun DialogMotion.dimExitSpec(durationMillis: Int? = null): AnimationSpec<Float> {
    val resolvedDuration = when {
        durationMillis == null -> if (isGlass) 100 else 350
        isGlass -> minOf(100, durationMillis)
        else -> durationMillis
    }
    return if (isGlass) {
        tween(durationMillis = resolvedDuration, easing = LinearEasing)
    } else {
        tween(durationMillis = resolvedDuration, easing = ClassicDecelerate)
    }
}

/** Spring that carries the panel's slide (bottom-attached) or scale (centered) in. */
internal fun DialogMotion.enterSpec(largeScreen: Boolean): AnimationSpec<Float> = when {
    largeScreen -> folmeSpring(damping = 0.8f, response = 0.3f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD)
    isGlass -> folmeSpring(damping = 0.84f, response = 0.3f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD)
    else -> folmeSpring(damping = 0.82f, response = 0.3f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD)
}

/**
 * Spec that carries the panel's slide or scale out.
 *
 * @param interrupted Whether the panel is still opening. The glass sheet then drops back on a
 *   slower spring.
 */
internal fun DialogMotion.exitSpec(largeScreen: Boolean, interrupted: Boolean): AnimationSpec<Float> = when {
    largeScreen || !isGlass -> tween(durationMillis = 200, easing = ClassicDecelerate)
    interrupted -> folmeSpring(damping = 0.97f, response = 0.45f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD)
    else -> folmeSpring(damping = 0.97f, response = 0.33f, visibilityThreshold = DIALOG_PROGRESS_THRESHOLD)
}

/**
 * Scale the centered panel starts from and returns to.
 *
 * Shrinks the panel by 60 px on its longer side, but never below 0.8.
 */
internal fun centeredDialogStartScale(panelWidthPx: Int, panelHeightPx: Int): Float {
    val longerSide = max(panelWidthPx, panelHeightPx)
    if (longerSide <= 0) return 0.8f
    return max(0.8f, 1f - 60f / longerSide)
}

/**
 * Computes the earliest duration in milliseconds at which [animationSpec] moving from [initialValue]
 * (with [initialVelocity]) to 0f reaches `<= targetThreshold`.
 */
internal fun findExitThresholdMillis(
    animationSpec: AnimationSpec<Float>,
    initialValue: Float,
    targetThreshold: Float,
    initialVelocity: Float = 0f,
): Int {
    if (initialValue <= targetThreshold) return 0
    val anim = TargetBasedAnimation(
        animationSpec = animationSpec,
        typeConverter = Float.VectorConverter,
        initialValue = initialValue,
        targetValue = 0f,
        initialVelocity = initialVelocity,
    )
    val totalNanos = anim.durationNanos
    if (totalNanos <= 0L) return 0
    var hi = totalNanos
    if (anim.getValueFromNanos(hi) > targetThreshold) {
        return (totalNanos / 1_000_000L).toInt().coerceAtLeast(1)
    }
    var lo = 0L
    repeat(16) {
        val mid = (lo + hi) ushr 1
        if (anim.getValueFromNanos(mid) <= targetThreshold) {
            hi = mid
        } else {
            lo = mid
        }
    }
    return ((hi + 999_999L) / 1_000_000L).toInt().coerceAtLeast(1)
}
