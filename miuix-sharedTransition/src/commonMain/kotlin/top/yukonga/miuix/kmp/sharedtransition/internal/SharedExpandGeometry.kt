// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Rect
import kotlin.math.min
import kotlin.math.pow

private const val DEFAULT_REST_THRESHOLD = 0.005f
private const val APPROACH_BAND = 0.08f

/**
 * Absorbs spring-tail sub-pixel jitter near `0f` and `1f` with C2-continuous quintic endpoint holds.
 */
@InternalSharedTransitionApi
fun sharedExpandProgress(
    progress: Float,
    restThreshold: Float = DEFAULT_REST_THRESHOLD,
): Float {
    val p = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val distance = min(p, 1f - p)
    if (distance >= APPROACH_BAND) return p
    if (distance <= restThreshold) return if (p < 0.5f) 0f else 1f
    val t = (distance - restThreshold) / (APPROACH_BAND - restThreshold)
    val slope = (APPROACH_BAND - restThreshold) / APPROACH_BAND
    val eased = APPROACH_BAND * t * t * t * (
        10f - 4f * slope + t * (-15f + 7f * slope + t * (6f - 3f * slope))
        )
    return if (p < 0.5f) eased else 1f - eased
}

/**
 * Width-lead asymmetric edge-convergence interpolation shared by `NavTransitions.Expansion` and
 * shared-element flights. Callers guarantee finite [p]; only clamped here.
 */
@InternalSharedTransitionApi
fun sharedExpandBounds(start: Rect, end: Rect, p: Float): Rect {
    val clamped = p.coerceIn(0f, 1f)
    if (clamped <= 0f) return start
    if (clamped >= 1f) return end

    // Horizontal axis: width leads slightly ahead of height with asymmetric edge convergence.
    val left: Float
    val right: Float
    if (end.width >= start.width) {
        val rem = expandHorizontalRemaining(clamped)
        val asym = expandAsymmetry(rem, 1f - rem)
        val dLeft = start.left - end.left
        val dRight = end.right - start.right
        if (dLeft >= 0f && dRight >= 0f) {
            val inset = min(dLeft, dRight)
            left = end.left + inset * rem + (dLeft - inset) * asym
            right = end.right - inset * rem - (dRight - inset) * asym
        } else if (dLeft < 0f) {
            val shift = -dLeft
            val extra = dRight - shift
            left = end.left + dLeft * rem
            right = end.right - shift * rem - extra * asym
        } else {
            val shift = -dRight
            val extra = dLeft - shift
            left = end.left + shift * rem + extra * asym
            right = end.right - dRight * rem
        }
    } else {
        val rev = 1f - clamped
        val rem = expandHorizontalRemaining(rev)
        val asym = expandAsymmetry(rem, 1f - rem)
        val dLeft = end.left - start.left
        val dRight = start.right - end.right
        if (dLeft >= 0f && dRight >= 0f) {
            val inset = min(dLeft, dRight)
            left = start.left + inset * rem + (dLeft - inset) * asym
            right = start.right - inset * rem - (dRight - inset) * asym
        } else if (dLeft < 0f) {
            val shift = -dLeft
            val extra = dRight - shift
            left = start.left + dLeft * rem
            right = start.right - shift * rem - extra * asym
        } else {
            val shift = -dRight
            val extra = dLeft - shift
            left = start.left + shift * rem + extra * asym
            right = start.right - dRight * rem
        }
    }

    // Vertical axis: base remaining tracks progress linearly with asymmetric imbalance convergence.
    val top: Float
    val bottom: Float
    if (end.height >= start.height) {
        val rem = 1f - clamped
        val asym = expandAsymmetry(rem, clamped)
        val dTop = start.top - end.top
        val dBottom = end.bottom - start.bottom
        if (dTop >= 0f && dBottom >= 0f) {
            val inset = min(dTop, dBottom)
            top = end.top + inset * rem + (dTop - inset) * asym
            bottom = end.bottom - inset * rem - (dBottom - inset) * asym
        } else if (dTop < 0f) {
            val shift = -dTop
            val extra = dBottom - shift
            top = end.top + dTop * rem
            bottom = end.bottom - shift * rem - extra * asym
        } else {
            val shift = -dBottom
            val extra = dTop - shift
            top = end.top + shift * rem + extra * asym
            bottom = end.bottom - dBottom * rem
        }
    } else {
        val rev = 1f - clamped
        val rem = 1f - rev
        val asym = expandAsymmetry(rem, rev)
        val dTop = end.top - start.top
        val dBottom = start.bottom - end.bottom
        if (dTop >= 0f && dBottom >= 0f) {
            val inset = min(dTop, dBottom)
            top = start.top + inset * rem + (dTop - inset) * asym
            bottom = start.bottom - inset * rem - (dBottom - inset) * asym
        } else if (dTop < 0f) {
            val shift = -dTop
            val extra = dBottom - shift
            top = start.top + dTop * rem
            bottom = start.bottom - shift * rem - extra * asym
        } else {
            val shift = -dBottom
            val extra = dTop - shift
            top = start.top + shift * rem + extra * asym
            bottom = start.bottom - dBottom * rem
        }
    }

    return Rect(left = left, top = top, right = right, bottom = bottom)
}

private fun expandHorizontalRemaining(p: Float): Float {
    val remaining = 1f - p
    return remaining * (1f - p * remaining * remaining)
}

/** Cubic Hermite smoothstep (`3t^2 - 2t^3`) clamped to `[0f, 1f]`. */
@InternalSharedTransitionApi
fun sharedSmoothstep(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return clamped * clamped * (3f - 2f * clamped)
}

/** Validates a finite normalized progress interval `0f <= start <= end <= 1f`. */
internal fun requireFractionRange(
    start: Float,
    end: Float,
    label: String,
) {
    require(
        start.isFinite() &&
            end.isFinite() &&
            start in 0f..1f &&
            end in 0f..1f &&
            start <= end,
    ) {
        "$label range must be finite with 0 <= start <= end <= 1, got $start..$end"
    }
}

@OptIn(InternalSharedTransitionApi::class)
private fun expandAsymmetry(remaining: Float, progress: Float): Float = remaining.pow(1f + 2f * sharedSmoothstep(progress))
