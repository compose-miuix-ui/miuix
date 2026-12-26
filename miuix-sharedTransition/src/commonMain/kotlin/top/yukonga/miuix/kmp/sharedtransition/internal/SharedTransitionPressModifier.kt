// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangedIgnoreConsumed
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/**
 * Host-level press pre-recorder that captures pressed shared/pin nodes before Frame 0; returns [Modifier] when disabled.
 */
@InternalSharedTransitionApi
fun sharedTransitionPressModifier(
    enabled: Boolean,
    coordinator: SharedTransitionCoordinator<GraphicsLayer>?,
    activeScopeKeyProvider: (() -> Any?)? = null,
    activeScopeKeysProvider: (() -> Iterable<Any>)? = null,
): Modifier {
    if (!enabled || coordinator == null) return Modifier
    return Modifier.pointerInput(SHARED_PRESS_KEY, coordinator) {
        while (currentCoroutineContext().isActive) {
            var pressed: List<SharedElementHandle<GraphicsLayer>> = emptyList()
            var completedUp = false
            try {
                awaitPointerEventScope {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val singleKey = activeScopeKeyProvider?.invoke()
                    pressed = when {
                        singleKey != null -> coordinator.onHostPressDown(singleKey, down.position)

                        activeScopeKeysProvider != null -> coordinator.onHostPressDownAnyScope(
                            activeScopeKeysProvider(),
                            down.position,
                        )

                        else -> emptyList()
                    }
                    if (pressed.isNotEmpty()) {
                        completedUp = awaitTapUpOrScrollCancel(down.id)
                    }
                }
                if (completedUp) {
                    // Wait two frames: frame 1 clears the current input frame's animation pass;
                    // frame 2 clears onClick recomposition and session activation so pre-recorded
                    // layers stay alive until Frame 0 consumes them.
                    withFrameNanos { }
                    withFrameNanos { }
                }
            } finally {
                if (pressed.isNotEmpty()) {
                    coordinator.clearPressed(pressed)
                }
            }
        }
    }
}

/**
 * Tracks only the primary [pointerId] on [PointerEventPass.Final] until pointer-up or cancellation:
 * - Must use `positionChangedIgnoreConsumed()` because `positionChanged()` is always `false` on consumed events.
 * - Returns `false` immediately once a child scrollable consumes movement on `Main`, aborting pre-recording.
 */
private suspend fun AwaitPointerEventScope.awaitTapUpOrScrollCancel(pointerId: PointerId): Boolean {
    while (true) {
        val event = awaitPointerEvent(PointerEventPass.Final)
        val primary = event.changes.firstOrNull { it.id == pointerId } ?: return false
        if (primary.changedToUpIgnoreConsumed()) {
            return true
        }
        if (primary.isConsumed && primary.positionChangedIgnoreConsumed()) {
            return false
        }
        if (!primary.pressed) {
            return false
        }
    }
}

private const val SHARED_PRESS_KEY = "top.yukonga.miuix.kmp.sharedtransition.press"
