// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastForEach
import top.yukonga.miuix.kmp.sharedtransition.SharedTransitionHostImpl

/**
 * Progress threshold used to determine whether a `[0f, 1f]` transition is actively in motion.
 */
internal const val SHARED_CONTAINER_PROGRESS_EPSILON = 1e-3f

/**
 * Minimal non-zero alpha used during Frame 0 of an active transition so Compose still runs the
 * draw pass and records the entering shared element's offscreen layer without visible pixels.
 */
internal const val SHARED_CONTAINER_RECORDING_MIN_ALPHA = 1e-3f

/**
 * Bridges a high-level declarative shared container to either an existing ancestor
 * [SharedTransitionCoordinator] (preserving cross-layer flights with `NavDisplay` / `Scaffold`)
 * or a locally owned [SharedTransitionHost] when standalone or explicitly isolated.
 */
@OptIn(InternalSharedTransitionApi::class)
@Composable
internal fun SharedContainerHost(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    isolateHost: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val parentCoordinator = LocalSharedTransitionCoordinator.current
    if (parentCoordinator != null && !isolateHost) {
        Box(
            modifier = modifier,
            contentAlignment = contentAlignment,
            propagateMinConstraints = true,
            content = content,
        )
    } else {
        SharedTransitionHostImpl(
            modifier = modifier,
            propagateMinConstraints = true,
        ) {
            if (contentAlignment == Alignment.TopStart) {
                content()
            } else {
                Box(
                    contentAlignment = contentAlignment,
                    propagateMinConstraints = true,
                    content = content,
                )
            }
        }
    }
}

/**
 * Forwards [activeScopeKey] as an active child scope of the enclosing [LocalSharedTransitionScope]
 * so outer transitions (such as `NavDisplay` or `OverlayDialog`) can pair directly with elements
 * inside the currently visible child state.
 */
@OptIn(InternalSharedTransitionApi::class)
@Composable
internal fun BindActiveChildScope(
    activeScopeKey: Any?,
) {
    val coordinator = LocalSharedTransitionCoordinator.current ?: return
    val parentScope = LocalSharedTransitionScope.current ?: return
    val slotId = remember { Any() }
    SideEffect {
        coordinator.registerActiveChildScope(
            parentScopeKey = parentScope.scopeKey,
            slotId = slotId,
            childScopeKey = activeScopeKey,
        )
    }
    DisposableEffect(coordinator, parentScope.scopeKey, slotId) {
        onDispose {
            coordinator.unregisterActiveChildScope(parentScope.scopeKey, slotId)
        }
    }
}

/**
 * Consumes pointer events at [PointerEventPass.Initial] while [enabled] is `true` so exiting
 * layers cannot receive accidental clicks during a transition.
 */
internal fun Modifier.blockSharedExitInput(enabled: Boolean): Modifier = if (enabled) this then BlockExitInputModifier else this

private const val BLOCK_EXIT_INPUT_KEY = "top.yukonga.miuix.kmp.sharedtransition.blockExitInput"

private val BlockExitInputModifier = Modifier.pointerInput(BLOCK_EXIT_INPUT_KEY) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
            event.changes.fastForEach { it.consume() }
        }
    }
}
