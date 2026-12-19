// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Stable
import top.yukonga.miuix.kmp.sharedtransition.internal.requireFractionRange

/**
 * Flight path and progress-window curve shared by `sharedElement` and `sharedBounds`.
 *
 * Evaluated as a pure function of progress `[0, 1]` for 1:1 reversibility.
 *
 * @property arcBias Quadratic Bezier lateral arc bias in `[-1, 1]`; `0f` is straight.
 * @property easing Optional easing applied over the normalized `[startFraction, endFraction]` span.
 * @property startFraction Normalized progress where bounds morphing starts (`[0, 1]`).
 * @property endFraction Normalized progress where bounds morphing completes (`[startFraction, 1]`).
 */
@Stable
class SharedBoundsTransform(
    val arcBias: Float = 0f,
    val easing: Easing? = null,
    val startFraction: Float = 0f,
    val endFraction: Float = 1f,
) {
    init {
        require(arcBias.isFinite() && arcBias in -1f..1f) {
            "arcBias must be finite and in [-1, 1], got $arcBias"
        }
        requireFractionRange(startFraction, endFraction, "bounds fraction")
    }

    fun copy(
        arcBias: Float = this.arcBias,
        easing: Easing? = this.easing,
        startFraction: Float = this.startFraction,
        endFraction: Float = this.endFraction,
    ): SharedBoundsTransform = SharedBoundsTransform(
        arcBias = arcBias,
        easing = easing,
        startFraction = startFraction,
        endFraction = endFraction,
    )

    // Fields are validated finite in init, so raw bit equality matches data-class semantics.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SharedBoundsTransform) return false
        return arcBias.toBits() == other.arcBias.toBits() &&
            easing == other.easing &&
            startFraction.toBits() == other.startFraction.toBits() &&
            endFraction.toBits() == other.endFraction.toBits()
    }

    override fun hashCode(): Int {
        var result = arcBias.toBits()
        result = 31 * result + (easing?.hashCode() ?: 0)
        result = 31 * result + startFraction.toBits()
        result = 31 * result + endFraction.toBits()
        return result
    }

    override fun toString(): String = "SharedBoundsTransform(arcBias=$arcBias, easing=$easing, startFraction=$startFraction, endFraction=$endFraction)"

    companion object {
        /** Straight path driven linearly across `[0, 1]`. */
        val Default: SharedBoundsTransform = SharedBoundsTransform()
    }
}
