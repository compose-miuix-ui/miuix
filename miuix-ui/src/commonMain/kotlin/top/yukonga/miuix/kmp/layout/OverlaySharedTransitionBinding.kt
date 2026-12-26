// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.onPlaced
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionSession
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled

/**
 * Connects an in-window overlay (`OverlayDialog` or `OverlayBottomSheet`) to the nearest
 * [SharedTransitionCoordinator] without `LookaheadScope`.
 *
 * Short-circuits completely when neither the caller scope nor the overlay contains shared-element
 * participants.
 */
@OptIn(InternalSharedTransitionApi::class)
@Stable
internal class OverlaySharedTransitionBinding(
    val coordinator: SharedTransitionCoordinator<GraphicsLayer>,
    val callerScopeKey: Any,
    val overlayScope: SharedTransitionScope,
    val sessionId: Any,
) {
    /** Place OUTSIDE the overlay panel's slide or scale transform to capture resting host origin. */
    val outerRestingModifier: Modifier = Modifier.onPlaced { overlayScope.outerRestingCoords = it }

    /** Place INSIDE the overlay panel's slide or scale transform to establish local content origin. */
    val innerContentModifier: Modifier = Modifier.onPlaced { overlayScope.contentRootCoords = it }
}

/**
 * Remembers and binds an [OverlaySharedTransitionBinding] for an overlay panel driven by a
 * continuous [progressProvider] in `[0f, 1f]`.
 *
 * Must be called at the overlay's call site (inside the originating page's composition) so
 * [LocalSharedTransitionScope] resolves to the caller page as the `lowerScopeKey`.
 */
@OptIn(InternalSharedTransitionApi::class)
@Composable
internal fun rememberOverlaySharedTransitionBinding(
    enabled: Boolean,
    show: Boolean,
    internalVisible: Boolean,
    enterSettled: Boolean,
    progressProvider: () -> Float,
    entryAlphaProvider: () -> Float = { 1f },
): OverlaySharedTransitionBinding? {
    if (!enabled) return null
    val coordinator = LocalSharedTransitionCoordinator.current ?: return null
    val callerScope = LocalSharedTransitionScope.current ?: return null
    val squircleEnabledState = rememberUpdatedState(isSquircleEnabled())
    val currentAlphaProvider = rememberUpdatedState(entryAlphaProvider)

    val overlayScopeKey = remember { Any() }
    val sessionId = remember { Any() }
    val overlayScope = remember(coordinator, callerScope, overlayScopeKey) {
        SharedTransitionScope(
            scopeKey = overlayScopeKey,
            readHostSize = { callerScope.hostSize },
            readSquircleEnabled = { squircleEnabledState.value },
            readHostCoordinates = { callerScope.hostCoordinates },
            readEntryAlpha = { currentAlphaProvider.value() },
        )
    }
    val binding = remember(coordinator, callerScope.scopeKey, overlayScope, sessionId) {
        OverlaySharedTransitionBinding(
            coordinator = coordinator,
            callerScopeKey = callerScope.scopeKey,
            overlayScope = overlayScope,
            sessionId = sessionId,
        )
    }

    // Freeze source snapshots synchronously when `show` flips false -> true so sources that hide
    // or detach immediately upon opening remain renderable from Frame 0.
    val previousShow = remember { mutableStateOf(false) }
    remember(show, coordinator, callerScope.scopeKey, overlayScopeKey) {
        if (show && !previousShow.value) {
            Snapshot.withoutReadObservation {
                coordinator.prepareTransition(callerScope.scopeKey, overlayScopeKey)
            }
        }
        previousShow.value = show
    }

    val currentShow = rememberUpdatedState(show)
    val currentVisible = rememberUpdatedState(internalVisible)
    val currentSettled = rememberUpdatedState(enterSettled)
    val currentProgress = rememberUpdatedState(progressProvider)

    val isSessionActiveState = remember(coordinator, callerScope.scopeKey, overlayScopeKey) {
        derivedStateOf {
            if (!currentVisible.value) return@derivedStateOf false
            if (!coordinator.hasParticipantsForBoundary(callerScope.scopeKey, overlayScopeKey)) {
                return@derivedStateOf false
            }
            val p = currentProgress.value().coerceIn(0f, 1f)
            val moving = p > OVERLAY_SHARED_EPSILON && p < 1f - OVERLAY_SHARED_EPSILON
            val entering = currentShow.value && !currentSettled.value
            val exiting = !currentShow.value && currentVisible.value
            moving || entering || exiting
        }
    }

    val isSettledOverlayState = remember(coordinator, callerScope.scopeKey, overlayScopeKey) {
        derivedStateOf {
            currentShow.value &&
                currentVisible.value &&
                currentSettled.value &&
                !isSessionActiveState.value &&
                coordinator.hasParticipantsForBoundary(callerScope.scopeKey, overlayScopeKey)
        }
    }

    // Read during composition so snapshot observation subscribes to active/settled flips;
    // reads inside SideEffect alone are not tracked by Compose.
    val isSessionActive = isSessionActiveState.value
    val isSettledOverlay = isSettledOverlayState.value

    SideEffect {
        val boundary = SharedTransitionBoundary(
            lowerScopeKey = callerScope.scopeKey,
            upperScopeKey = overlayScopeKey,
        )
        if (isSessionActive) {
            coordinator.upsertSession(
                SharedTransitionSession(
                    sessionId = sessionId,
                    boundary = boundary,
                    progressProvider = progressProvider,
                    allowFrozenFallback = show,
                ),
            )
            coordinator.removeHeldBoundary(sessionId)
        } else {
            if (isSettledOverlay) {
                coordinator.upsertHeldBoundary(sessionId, boundary)
            } else {
                coordinator.removeHeldBoundary(sessionId)
            }
            coordinator.removeSession(sessionId)
            if (!internalVisible) {
                coordinator.onScopeRemoved(overlayScopeKey)
            }
        }
    }

    DisposableEffect(coordinator, sessionId, overlayScopeKey) {
        onDispose {
            coordinator.removeSession(sessionId)
            coordinator.removeHeldBoundary(sessionId)
            coordinator.onScopeRemoved(overlayScopeKey)
        }
    }

    return binding
}

private const val OVERLAY_SHARED_EPSILON = 1e-3f
