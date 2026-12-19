// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.DRAW_PARTICIPATION_RECORD
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionSession

private val TEST_DEFAULT_SESSION_ID: Any = Any()
private val TestDefaultProgressProvider: () -> Float = { 0f }

/** Test-only single-session boundary helper migrated from production [SharedTransitionCoordinator]. */
@OptIn(InternalSharedTransitionApi::class)
internal fun <L : Any> SharedTransitionCoordinator<L>.updateActiveBoundary(
    boundary: SharedTransitionBoundary?,
    progressProvider: (() -> Float)? = null,
    allowFrozenFallback: Boolean = true,
) {
    if (boundary == null) {
        removeSession(TEST_DEFAULT_SESSION_ID)
        return
    }
    val existing = activeSessions.firstOrNull { it.sessionId == TEST_DEFAULT_SESSION_ID }
    val resolvedProvider = progressProvider ?: existing?.progressProvider ?: TestDefaultProgressProvider
    upsertSession(
        SharedTransitionSession(
            sessionId = TEST_DEFAULT_SESSION_ID,
            boundary = boundary,
            progressProvider = resolvedProvider,
            allowFrozenFallback = allowFrozenFallback,
        ),
    )
}

/** Test-only query checking whether [handle] requests offscreen layer recording. */
@OptIn(InternalSharedTransitionApi::class)
internal fun <L : Any> SharedTransitionCoordinator<L>.shouldRecordLayer(
    handle: SharedElementHandle<L>,
    hostSize: IntSize,
): Boolean = (resolveDrawParticipation(handle, hostSize) and DRAW_PARTICIPATION_RECORD) != 0

/** Test-only allocating wrapper around the zero-allocation [SharedOverlayPinTransition.evaluateInto]. */
internal fun SharedOverlayPinTransition.evaluate(
    visibility: Float,
    size: IntSize,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
): SharedOverlayPinTransform {
    if (isNone) return SharedOverlayPinTransform.Identity
    val scratch = SharedOverlayPinTransformScratch()
    evaluateInto(visibility, size, layoutDirection, scratch)
    return SharedOverlayPinTransform(
        alpha = if (scratch.hasAlpha) scratch.alpha else null,
        offsetX = scratch.offsetX,
        offsetY = scratch.offsetY,
        scaleX = scratch.scaleX,
        scaleY = scratch.scaleY,
        transformOrigin = scratch.transformOrigin,
    )
}
