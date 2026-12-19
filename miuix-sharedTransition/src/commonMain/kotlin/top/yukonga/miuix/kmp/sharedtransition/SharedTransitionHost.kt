// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionOverlay
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionSession
import top.yukonga.miuix.kmp.sharedtransition.internal.rememberOwnedSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedTransitionPressModifier

/**
 * Controller for a standalone [SharedTransitionHost], letting any non-navigation overlay or state
 * switch (such as in-page popups, modal sheets, or custom containers) drive 1:1 reversible shared
 * element flights without `LookaheadScope`.
 */
@OptIn(InternalSharedTransitionApi::class)
@Stable
class SharedTransitionHostState internal constructor(
    internal val coordinator: SharedTransitionCoordinator<GraphicsLayer>,
) {
    /** Freezes live source snapshots from [fromScopeKey] before [toScopeKey] enters. */
    fun prepareTransition(fromScopeKey: Any, toScopeKey: Any) {
        coordinator.prepareTransition(fromScopeKey, toScopeKey)
    }

    /** Releases frozen snapshots associated with [scopeKey] once it finishes exiting. */
    fun onScopeRemoved(scopeKey: Any) {
        coordinator.onScopeRemoved(scopeKey)
    }

    /** Activates or updates a continuous shared-transition session between two scopes. */
    fun setActiveTransition(
        sessionId: Any,
        lowerScopeKey: Any,
        upperScopeKey: Any,
        progressProvider: () -> Float,
        allowFrozenFallback: Boolean = true,
    ) {
        coordinator.upsertSession(
            SharedTransitionSession(
                sessionId = sessionId,
                boundary = SharedTransitionBoundary(lowerScopeKey, upperScopeKey),
                progressProvider = progressProvider,
                allowFrozenFallback = allowFrozenFallback,
            ),
        )
        // Clear any settled held boundary when starting an active transition to match BindSharedTransition.
        coordinator.removeHeldBoundary(sessionId)
    }

    /**
     * Ends the active transition while keeping matching [lowerScopeKey] endpoints hidden until the
     * next [setActiveTransition] or [clearTransition] call (for persistent translucent overlays).
     */
    fun holdLowerScope(
        sessionId: Any,
        lowerScopeKey: Any,
        upperScopeKey: Any,
    ) {
        coordinator.upsertHeldBoundary(
            sessionId = sessionId,
            boundary = SharedTransitionBoundary(lowerScopeKey, upperScopeKey),
        )
        coordinator.removeSession(sessionId)
    }

    /** Ends a previously activated transition session and reclaims idle recording layers. */
    fun clearTransition(sessionId: Any) {
        coordinator.removeSession(sessionId)
        coordinator.removeHeldBoundary(sessionId)
    }
}

/** Remembers a [SharedTransitionHostState] scoped to the current composition. */
@OptIn(InternalSharedTransitionApi::class)
@Composable
fun rememberSharedTransitionHostState(): SharedTransitionHostState {
    val coordinator = rememberOwnedSharedTransitionCoordinator()
    return remember(coordinator) { SharedTransitionHostState(coordinator) }
}

/**
 * General-purpose shared-element host container that renders an on-demand overlay above [content]
 * without `LookaheadScope`.
 *
 * When no descendant attaches `Modifier.sharedElement` or `Modifier.sharedBounds`, the host
 * short-circuits its press observer and overlay with zero idle allocations or recompositions.
 */
@Composable
fun SharedTransitionHost(
    modifier: Modifier = Modifier,
    state: SharedTransitionHostState = rememberSharedTransitionHostState(),
    content: @Composable BoxScope.() -> Unit,
) {
    SharedTransitionHostImpl(
        modifier = modifier,
        state = state,
        propagateMinConstraints = false,
        content = content,
    )
}

@OptIn(InternalSharedTransitionApi::class)
@Composable
internal fun SharedTransitionHostImpl(
    modifier: Modifier = Modifier,
    state: SharedTransitionHostState = rememberSharedTransitionHostState(),
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val coordinator = state.coordinator
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    val hostSizeProvider = remember { { hostSize } }
    val hostCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val hostCoordinatesProvider = remember { { hostCoordinates.value } }
    val defaultScope = remember(coordinator) {
        SharedTransitionScope(
            scopeKey = DEFAULT_HOST_BASE_SCOPE_KEY,
            readHostSize = hostSizeProvider,
            readHostCoordinates = hostCoordinatesProvider,
        )
    }
    val hasParticipants by remember(coordinator) {
        derivedStateOf { coordinator.hasAnyParticipants() }
    }
    val pressModifier = sharedTransitionPressModifier(
        enabled = hasParticipants,
        coordinator = coordinator,
        activeScopeKeysProvider = { coordinator.registeredScopeKeys() },
    )
    CompositionLocalProvider(
        LocalSharedTransitionCoordinator provides coordinator,
    ) {
        Box(
            modifier = modifier
                .onSizeChanged { hostSize = it }
                // Populate host coords during placement so descendant onPlaced (e.g. sharedClipBounds)
                // sees valid origin on Frame 0, while keeping onGloballyPositioned for non-relayout shifts.
                .onPlaced { coords ->
                    hostCoordinates.value = coords
                    defaultScope.contentRootCoords = coords
                }
                .onGloballyPositioned { coords ->
                    hostCoordinates.value = coords
                    defaultScope.contentRootCoords = coords
                }
                .then(pressModifier),
            propagateMinConstraints = propagateMinConstraints,
        ) {
            CompositionLocalProvider(LocalSharedTransitionScope provides defaultScope) {
                content()
            }
            if (hasParticipants) {
                SharedTransitionOverlay(
                    coordinator = coordinator,
                    hostSizeProvider = hostSizeProvider,
                    modifier = Modifier.matchParentSize(),
                    forceMount = true,
                )
            }
        }
    }
}

/**
 * Declares a named shared-transition scope inside a [SharedTransitionHost], [Scaffold], or
 * [NavDisplay] using dual-coordinate static projection.
 *
 * Attach positioning/size modifiers to [modifier] (the untransformed resting slot) and animated
 * visuals such as `graphicsLayer` or `offset` to [contentModifier] so shared elements resolve
 * exact host-space resting bounds from Frame 0 even while the container is animating.
 */
@OptIn(InternalSharedTransitionApi::class)
@Composable
fun SharedTransitionScopeBox(
    scopeKey: Any,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    entryAlpha: () -> Float = { 1f },
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val parentScope = LocalSharedTransitionScope.current
    if (parentScope == null) {
        Box(modifier = modifier, propagateMinConstraints = true) {
            Box(modifier = contentModifier, contentAlignment = contentAlignment, content = content)
        }
        return
    }
    val currentEntryAlpha by rememberUpdatedState(entryAlpha)
    val scope = remember(parentScope, scopeKey) {
        SharedTransitionScope(
            scopeKey = scopeKey,
            readHostSize = { parentScope.hostSize },
            readSquircleEnabled = { parentScope.squircleEnabled },
            readHostCoordinates = { parentScope.hostCoordinates },
            readEntryAlpha = { currentEntryAlpha() },
            parentScope = parentScope,
        )
    }
    Box(
        modifier = modifier.onPlaced { scope.outerRestingCoords = it },
        propagateMinConstraints = true,
    ) {
        Box(
            modifier = contentModifier.onPlaced { scope.contentRootCoords = it },
            contentAlignment = contentAlignment,
        ) {
            CompositionLocalProvider(LocalSharedTransitionScope provides scope) {
                content()
            }
        }
    }
}

/**
 * Binds a declarative shared-transition session into the nearest [SharedTransitionHost] while
 * [active] is `true`, automatically clearing the session on settle or disposal.
 *
 * When [hideLowerWhenSettled] is `true` and [active] becomes `false` while this composable stays
 * mounted (for example an open modal panel over a still-visible lower scope), matching lower-scope
 * endpoints remain hidden in place without allocating offscreen layers until disposed.
 */
@OptIn(InternalSharedTransitionApi::class)
@Composable
fun BindSharedTransition(
    active: Boolean,
    sessionId: Any,
    lowerScopeKey: Any,
    upperScopeKey: Any,
    progressProvider: () -> Float,
    allowFrozenFallback: Boolean = true,
    hideLowerWhenSettled: Boolean = false,
) {
    val coordinator = LocalSharedTransitionCoordinator.current ?: return
    val hasParticipantsState = remember(coordinator, lowerScopeKey, upperScopeKey) {
        derivedStateOf { coordinator.hasParticipantsForBoundary(lowerScopeKey, upperScopeKey) }
    }
    // Read during composition so late-registering participants re-run SideEffect.
    val hasParticipants = hasParticipantsState.value
    SideEffect {
        val boundary = SharedTransitionBoundary(lowerScopeKey, upperScopeKey)
        if (active && hasParticipants) {
            coordinator.upsertSession(
                SharedTransitionSession(
                    sessionId = sessionId,
                    boundary = boundary,
                    progressProvider = progressProvider,
                    allowFrozenFallback = allowFrozenFallback,
                ),
            )
            coordinator.removeHeldBoundary(sessionId)
        } else {
            if (hideLowerWhenSettled && hasParticipants) {
                coordinator.upsertHeldBoundary(sessionId, boundary)
            } else {
                coordinator.removeHeldBoundary(sessionId)
            }
            coordinator.removeSession(sessionId)
        }
    }
    DisposableEffect(coordinator, sessionId) {
        onDispose {
            coordinator.removeSession(sessionId)
            coordinator.removeHeldBoundary(sessionId)
        }
    }
}

private val DEFAULT_HOST_BASE_SCOPE_KEY: Any = Any()
