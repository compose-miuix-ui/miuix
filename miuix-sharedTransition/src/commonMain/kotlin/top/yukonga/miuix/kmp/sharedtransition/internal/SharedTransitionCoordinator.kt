// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize

/**
 * Thin host-scoped facade coordinating [SharedTransitionRegistry],
 * [SharedTransitionFlightResolver], [SharedTransitionPressArbitrator], and
 * [SharedTransitionLayerPool] across one or more concurrent [SharedTransitionSession]s.
 *
 * Completely agnostic of navigation stacks (`NavBackStack` / `NavKey`): any host (such as
 * `NavDisplay`, `Scaffold`, `OverlayDialog`, `OverlayBottomSheet`, or `SharedTransitionHost`) can
 * drive flights by publishing `(lowerScopeKey, upperScopeKey, progressProvider)` sessions.
 */
@Stable
@InternalSharedTransitionApi
class SharedTransitionCoordinator<L : Any>(
    val allocator: SharedLayerAllocator<L>,
    private val requireMountedOverlayForHide: Boolean = false,
) {
    private val layerPool = SharedTransitionLayerPool(allocator)
    private val registry = SharedTransitionRegistry(allocator, layerPool)
    private val pressArbitrator = SharedTransitionPressArbitrator(
        registry = registry,
        layerPool = layerPool,
        isScopeActive = ::isScopeInAnySession,
        notifyIfActiveScope = ::notifyIfActiveScope,
    )
    private val flightResolver = SharedTransitionFlightResolver(
        registry = registry,
        pickPreferredSource = pressArbitrator::pickPreferredSource,
    )

    private val _activeSessions = mutableStateListOf<SharedTransitionSession>()

    /**
     * Boundaries whose upper overlay is settled on top of a still-visible lower scope (e.g.
     * `OverlayDialog`, `OverlayBottomSheet`, or in-page modal panels). Matching lower handles stay
     * hidden in place without allocating recording layers until the overlay dismisses.
     */
    private val heldBoundaries = LinkedHashMap<Any, SharedTransitionBoundary>()

    /** Snapshot revision bumped only when [heldBoundaries] changes so idle screens never redraw. */
    private var heldBoundaryVersion: Int by mutableIntStateOf(0)

    /** Currently active transition sessions ordered oldest-to-newest. */
    val activeSessions: List<SharedTransitionSession>
        get() = _activeSessions

    /** Most recently active session, or `null` when idle. */
    val activeSession: SharedTransitionSession?
        get() = _activeSessions.lastOrNull()

    /** Boundary of [activeSession], or `null` when idle. */
    val activeBoundary: SharedTransitionBoundary?
        get() = _activeSessions.lastOrNull()?.boundary

    /** Handle tokens whose active flight could not draw in the latest overlay frame (kept visible in place). */
    private val missedOverlayHandleTokens = HashSet<Any>()

    /** Pin tokens whose layer was not yet recorded in the latest overlay frame. */
    private val missedOverlayPinTokens = HashSet<Any>()

    /**
     * True while at least one [SharedTransitionOverlay] draw node is attached in composition.
     * Prevents in-place hiding on a frame where a session was published in `SideEffect` before the
     * overlay composable has mounted, guaranteeing zero blank-card flashes.
     */
    private var mountedOverlayCount: Int = 0

    /** Active debug-overlay subscriber count; while 0, debug version bumps are skipped to avoid idle Snapshot writes. */
    private var debugObserverCount: Int = 0

    internal val isDebugActive: Boolean
        get() = debugObserverCount > 0

    /** Bumped only while debug subscribers are attached so idle scrolling never invalidates the overlay. */
    internal var debugOverlayVersion: Int by mutableIntStateOf(0)
        private set

    internal fun onOverlayMounted() {
        mountedOverlayCount++
        if (_activeSessions.isNotEmpty()) {
            activeFlightVersion++
        }
    }

    internal fun onOverlayDisposed() {
        if (mountedOverlayCount > 0) mountedOverlayCount--
    }

    internal fun onDebugOverlayMounted() {
        debugObserverCount++
        debugOverlayVersion++
    }

    internal fun onDebugOverlayDisposed() {
        if (debugObserverCount > 0) debugObserverCount--
    }

    /**
     * Incremented only when geometry, membership, or recording readiness changes for a scope
     * participating in any active session, waking active drawers without invalidating idle screens.
     */
    var activeFlightVersion: Int by mutableIntStateOf(0)
        private set

    /** Returns true when at least one live handle or frozen snapshot exists in this host. */
    fun hasAnyParticipants(): Boolean = registry.hasAnyParticipants()

    /** Returns true when either side of a boundary has live handles or frozen push snapshots. */
    fun hasParticipantsForBoundary(
        lowerScopeKey: Any,
        upperScopeKey: Any,
    ): Boolean = registry.hasParticipantsForBoundary(lowerScopeKey, upperScopeKey)

    /** Returns all scope keys that currently own at least one live shared handle. */
    fun registeredScopeKeys(): Set<Any> = registry.handlesByScope.keys

    /**
     * Exposes an active nested child scope (such as an inner `NavDisplay`'s current top entry)
     * under [parentScopeKey] so outer transitions can pair directly with elements inside the child.
     */
    fun registerActiveChildScope(
        parentScopeKey: Any,
        slotId: Any,
        childScopeKey: Any?,
    ) {
        registry.setActiveChildScope(parentScopeKey, slotId, childScopeKey)
        notifyIfActiveScope(parentScopeKey)
        notifyDebugObservers()
    }

    /** Removes a previously registered nested child scope link. */
    fun unregisterActiveChildScope(
        parentScopeKey: Any,
        slotId: Any,
    ) {
        registry.removeActiveChildScope(parentScopeKey, slotId)
        notifyIfActiveScope(parentScopeKey)
        notifyDebugObservers()
    }

    fun register(handle: SharedElementHandle<L>) {
        registry.register(handle)
        notifyIfActiveScope(handle.scopeKey)
        notifyDebugObservers()
    }

    fun updateBounds(handle: SharedElementHandle<L>, boundsInHost: Rect?) {
        if (registry.updateBounds(handle, boundsInHost)) {
            notifyIfActiveScope(handle.scopeKey)
            notifyDebugObservers()
        }
    }

    fun updateConfig(handle: SharedElementHandle<L>) {
        if (!handle.captureLayer && !handle.pressed && !isScopeInAnySession(handle.scopeKey)) {
            registry.releaseHandleLayer(handle)
        }
        registry.bumpMutation()
        notifyIfActiveScope(handle.scopeKey)
        notifyDebugObservers()
    }

    fun notifyClipBoundsChanged(scopeKey: Any) {
        registry.bumpMutation()
        notifyIfActiveScope(scopeKey)
        notifyDebugObservers()
    }

    fun registerPin(handle: SharedOverlayPinHandle<L>) {
        registry.registerPin(handle)
        notifyIfActiveScope(handle.scopeKey)
    }

    fun updatePinConfig(handle: SharedOverlayPinHandle<L>) {
        if (!handle.enabled) {
            missedOverlayPinTokens.remove(handle.token)
        }
        registry.updatePinConfig(handle)
        notifyIfActiveScope(handle.scopeKey)
    }

    fun unregisterPin(handle: SharedOverlayPinHandle<L>) {
        missedOverlayPinTokens.remove(handle.token)
        pressArbitrator.onPinUnregistered(handle.token)
        registry.unregisterPin(handle)
        notifyIfActiveScope(handle.scopeKey)
    }

    fun setPressed(handle: SharedElementHandle<L>, pressed: Boolean) {
        pressArbitrator.setPressed(handle, pressed)
    }

    fun onHostPressDown(
        scopeKey: Any,
        hostPosition: Offset,
    ): List<SharedElementHandle<L>> = pressArbitrator.onHostPressDown(scopeKey, hostPosition)

    fun onHostPressDownAnyScope(
        scopeKeys: Iterable<Any>,
        hostPosition: Offset,
    ): List<SharedElementHandle<L>> = pressArbitrator.onHostPressDownAnyScope(scopeKeys, hostPosition)

    fun clearPressed(handles: List<SharedElementHandle<L>>) {
        pressArbitrator.clearPressed(handles)
    }

    fun unregister(handle: SharedElementHandle<L>) {
        missedOverlayHandleTokens.remove(handle.token)
        pressArbitrator.onHandleUnregistered(handle.token)
        registry.unregister(handle)
        notifyIfActiveScope(handle.scopeKey)
        notifyDebugObservers()
    }

    /**
     * Freezes source snapshots from [lowerScopeKey] for a newly entering [upperScopeKey].
     * Call before the lower scope can dispose ephemeral source nodes.
     */
    fun prepareTransition(lowerScopeKey: Any, upperScopeKey: Any) {
        registry.freezeSources(lowerScopeKey, upperScopeKey, pressArbitrator::pickPreferredSource)
        notifyDebugObservers()
    }

    /** Registers or updates an active [SharedTransitionSession] by [SharedTransitionSession.sessionId]. */
    fun upsertSession(session: SharedTransitionSession) {
        val existingIndex = _activeSessions.indexOfFirst { it.sessionId == session.sessionId }
        if (existingIndex >= 0) {
            val previous = _activeSessions[existingIndex]
            if (previous.boundary == session.boundary &&
                previous.allowFrozenFallback == session.allowFrozenFallback &&
                previous.progressProvider === session.progressProvider
            ) {
                return
            }
            val flightSetChanged = previous.boundary != session.boundary ||
                previous.allowFrozenFallback != session.allowFrozenFallback
            _activeSessions[existingIndex] = session
            if (flightSetChanged) {
                missedOverlayHandleTokens.clear()
                missedOverlayPinTokens.clear()
                activeFlightVersion++
            }
            notifyDebugObservers()
        } else {
            _activeSessions.add(session)
            missedOverlayHandleTokens.clear()
            missedOverlayPinTokens.clear()
            activeFlightVersion++
            notifyDebugObservers()
        }
    }

    /** Marks [boundary] as settled on top of a visible lower scope so lower endpoints stay hidden. */
    fun upsertHeldBoundary(sessionId: Any, boundary: SharedTransitionBoundary) {
        if (heldBoundaries[sessionId] == boundary) return
        heldBoundaries[sessionId] = boundary
        heldBoundaryVersion++
        notifyDebugObservers()
    }

    /** Clears a previously registered settled overlay hold, restoring lower endpoints. */
    fun removeHeldBoundary(sessionId: Any) {
        if (heldBoundaries.remove(sessionId) != null) {
            if (_activeSessions.isEmpty() && heldBoundaries.isEmpty()) {
                flightResolver.clearCaches()
            }
            heldBoundaryVersion++
            notifyDebugObservers()
        }
    }

    /** Removes a previously registered session and reclaims layers for now-idle scopes. */
    fun removeSession(sessionId: Any) {
        val index = _activeSessions.indexOfFirst { it.sessionId == sessionId }
        if (index < 0) return
        _activeSessions.removeAt(index)
        missedOverlayHandleTokens.clear()
        missedOverlayPinTokens.clear()
        if (_activeSessions.isEmpty()) {
            flightResolver.clearCaches()
        }
        registry.reclaimIdleLiveLayers(::isScopeInAnySession)
        registry.reclaimIdlePinLayers(::isScopeInAnySession)
        activeFlightVersion++
        notifyDebugObservers()
    }

    /** Releases frozen snapshots owned by [scopeKey] after the scope finishes unloading. */
    fun onScopeRemoved(scopeKey: Any) {
        registry.removeFrozenForScope(scopeKey)
        notifyDebugObservers()
    }

    /** Releases offscreen layers held by frozen snapshots for [scopeKey] once a forward transition settles. */
    fun releaseFrozenLayers(scopeKey: Any) {
        registry.releaseFrozenLayers(scopeKey)
        notifyDebugObservers()
    }

    /** Disposes all managed layers and state when the host leaves composition. */
    fun dispose() {
        pressArbitrator.clearAllPinPresses()
        registry.dispose()
        missedOverlayHandleTokens.clear()
        missedOverlayPinTokens.clear()
        flightResolver.clearCaches()
        _activeSessions.clear()
        heldBoundaries.clear()
        notifyDebugObservers()
    }

    internal fun forEachLiveHandle(action: (SharedElementHandle<L>) -> Unit) {
        registry.forEachLiveHandle(action)
    }

    internal fun forEachHeldBoundary(action: (SharedTransitionBoundary) -> Unit) {
        val _ = heldBoundaryVersion
        for (boundary in heldBoundaries.values) {
            action(boundary)
        }
    }

    internal fun resolveHeldBoundaryFlights(
        boundary: SharedTransitionBoundary,
        hostSize: IntSize,
    ): List<SharedElementFlight<L>> = flightResolver.resolveFlights(
        boundary = boundary,
        hostSize = hostSize,
        allowFrozenFallback = false,
    )

    fun resolveFlights(
        hostSize: IntSize,
        boundary: SharedTransitionBoundary? = activeBoundary,
        allowFrozenFallback: Boolean = activeSession?.allowFrozenFallback ?: true,
    ): List<SharedElementFlight<L>> {
        val _ = activeFlightVersion
        val active = boundary ?: return emptyList()
        return flightResolver.resolveFlights(active, hostSize, allowFrozenFallback)
    }

    fun evaluateActiveRemeasureSize(
        handle: SharedElementHandle<L>,
        hostSize: IntSize,
    ): IntSize? {
        // Short-circuit when no session is active so idle layouts never scan flights.
        if (_activeSessions.isEmpty()) return null
        val _ = activeFlightVersion
        for (i in _activeSessions.lastIndex downTo 0) {
            val session = _activeSessions[i]
            if (!matchesSessionScope(handle.scopeKey, session)) continue
            flightResolver.evaluateRemeasureSize(handle, session, hostSize)?.let { return it }
        }
        return null
    }

    fun markOverlayMissedFlight(flight: SharedElementFlight<L>) {
        missedOverlayHandleTokens.add(flight.upperHandle.token)
        flight.lowerHandle?.let { missedOverlayHandleTokens.add(it.token) }
        flight.upperHandle.invalidateDraw?.invoke()
        flight.lowerHandle?.invalidateDraw?.invoke()
    }

    fun markOverlayDrewFlight(flight: SharedElementFlight<L>) {
        var cleared = missedOverlayHandleTokens.remove(flight.upperHandle.token)
        flight.lowerHandle?.let {
            if (missedOverlayHandleTokens.remove(it.token)) cleared = true
        }
        if (cleared) {
            flight.upperHandle.invalidateDraw?.invoke()
            flight.lowerHandle?.invalidateDraw?.invoke()
        }
    }

    /**
     * Resolves both recording and in-place hiding flags for [handle] in a single flight lookup to
     * avoid duplicate per-draw scans.
     */
    internal fun resolveDrawParticipation(
        handle: SharedElementHandle<L>,
        hostSize: IntSize,
    ): Int {
        var flags = 0
        if (handle.captureLayer && handle.enabled && handle.pressed) {
            flags = flags or DRAW_PARTICIPATION_RECORD
        }
        val hasSessions = _activeSessions.isNotEmpty()
        if (hasSessions) {
            val _ = activeFlightVersion
            var matched = false
            var skipRecordForUpper = false
            for (s in _activeSessions.lastIndex downTo 0) {
                val session = _activeSessions[s]
                if (!matchesSessionScope(handle.scopeKey, session)) continue
                val flights = flightResolver.resolveFlights(session.boundary, hostSize, allowFrozenFallback = session.allowFrozenFallback)
                for (i in flights.indices) {
                    val flight = flights[i]
                    if (flight.upperHandle === handle || flight.lowerHandle === handle) {
                        matched = true
                        if (flight.upperHandle === handle && flight.skipsUpperCapture) {
                            skipRecordForUpper = true
                        }
                        break
                    }
                }
                if (matched) break
            }
            if (matched) {
                if (handle.captureLayer && handle.enabled && !skipRecordForUpper) {
                    flags = flags or DRAW_PARTICIPATION_RECORD
                }
                if ((!requireMountedOverlayForHide || mountedOverlayCount > 0) && handle.token !in missedOverlayHandleTokens) {
                    flags = flags or DRAW_PARTICIPATION_HIDE
                }
                return flags
            }
        }
        val _ = heldBoundaryVersion
        if (isLowerHandleHeld(handle, hostSize)) {
            flags = flags or DRAW_PARTICIPATION_HIDE
        }
        return flags
    }

    private fun isLowerHandleHeld(
        handle: SharedElementHandle<L>,
        hostSize: IntSize,
    ): Boolean {
        if (heldBoundaries.isEmpty()) return false
        for (boundary in heldBoundaries.values) {
            if (!registry.matchesScopeOrActiveChild(handle.scopeKey, boundary.lowerScopeKey)) continue
            val flights = flightResolver.resolveFlights(boundary, hostSize, allowFrozenFallback = false)
            for (i in flights.indices) {
                if (flights[i].lowerHandle === handle) return true
            }
        }
        return false
    }

    fun shouldHideInPlace(
        handle: SharedElementHandle<L>,
        hostSize: IntSize,
    ): Boolean = (resolveDrawParticipation(handle, hostSize) and DRAW_PARTICIPATION_HIDE) != 0

    fun isKeyFlying(sharedKey: Any, hostSize: IntSize): Boolean {
        if (_activeSessions.isEmpty()) return false
        val _ = activeFlightVersion
        for (s in _activeSessions.lastIndex downTo 0) {
            val session = _activeSessions[s]
            val flights = flightResolver.resolveFlights(session.boundary, hostSize, allowFrozenFallback = session.allowFrozenFallback)
            for (i in flights.indices) {
                if (flights[i].sharedKey == sharedKey) return true
            }
        }
        return false
    }

    /** Returns true when [sharedKey] is actively flying or held by a settled upper overlay above [scopeKey]. */
    fun isKeyHiddenInScope(sharedKey: Any, scopeKey: Any, hostSize: IntSize): Boolean {
        if (_activeSessions.isNotEmpty()) {
            val _ = activeFlightVersion
            for (s in _activeSessions.lastIndex downTo 0) {
                val session = _activeSessions[s]
                if (!matchesSessionScope(scopeKey, session)) continue
                val flights = flightResolver.resolveFlights(
                    boundary = session.boundary,
                    hostSize = hostSize,
                    allowFrozenFallback = session.allowFrozenFallback,
                )
                for (i in flights.indices) {
                    if (flights[i].sharedKey == sharedKey) return true
                }
            }
        }
        val _ = heldBoundaryVersion
        if (heldBoundaries.isEmpty()) return false
        for (boundary in heldBoundaries.values) {
            if (!registry.matchesScopeOrActiveChild(scopeKey, boundary.lowerScopeKey)) continue
            val flights = flightResolver.resolveFlights(boundary, hostSize, allowFrozenFallback = false)
            for (i in flights.indices) {
                if (flights[i].sharedKey == sharedKey) return true
            }
        }
        return false
    }

    fun acquireRecordingLayer(handle: SharedElementHandle<L>): L? = layerPool.ensureLayer(handle)

    fun markLayerRecorded(handle: SharedElementHandle<L>) {
        if (!handle.hasRecorded) {
            handle.hasRecorded = true
            notifyIfActiveScope(handle.scopeKey)
        }
    }

    fun resolveActivePins(
        hostSize: IntSize,
        boundary: SharedTransitionBoundary? = activeBoundary,
        allowFrozenFallback: Boolean = activeSession?.allowFrozenFallback ?: true,
    ): List<SharedOverlayPinHandle<L>> {
        val _ = activeFlightVersion
        val active = boundary ?: return emptyList()
        return flightResolver.resolveActivePins(active, hostSize, allowFrozenFallback)
    }

    /** Returns true when [handle] belongs to the `upper` scope tree of [boundary]. */
    internal fun isPinInUpperScope(
        handle: SharedOverlayPinHandle<L>,
        boundary: SharedTransitionBoundary,
    ): Boolean = registry.matchesScopeOrActiveChild(handle.scopeKey, boundary.upperScopeKey)

    fun shouldRecordPinLayer(
        handle: SharedOverlayPinHandle<L>,
        hostSize: IntSize,
    ): Boolean {
        if (!handle.enabled) return false
        if (handle.pressed) return true
        return shouldRenderPinInOverlay(handle, hostSize)
    }

    fun shouldRenderPinInOverlay(
        handle: SharedOverlayPinHandle<L>,
        hostSize: IntSize,
    ): Boolean {
        if (!handle.enabled || _activeSessions.isEmpty()) return false
        val _ = activeFlightVersion
        for (s in _activeSessions.lastIndex downTo 0) {
            val session = _activeSessions[s]
            if (!matchesSessionScope(handle.scopeKey, session)) continue
            if (flightResolver.resolveFlights(session.boundary, hostSize, allowFrozenFallback = session.allowFrozenFallback).isNotEmpty()) {
                return true
            }
        }
        return false
    }

    fun shouldHidePinInPlace(
        handle: SharedOverlayPinHandle<L>,
        hostSize: IntSize,
    ): Boolean {
        if ((requireMountedOverlayForHide && mountedOverlayCount <= 0) || handle.token in missedOverlayPinTokens) return false
        return shouldRenderPinInOverlay(handle, hostSize)
    }

    fun acquirePinLayer(handle: SharedOverlayPinHandle<L>): L? = layerPool.ensurePinLayer(handle)

    fun markPinLayerRecorded(handle: SharedOverlayPinHandle<L>) {
        if (!handle.hasRecorded) {
            handle.hasRecorded = true
            notifyIfActiveScope(handle.scopeKey)
        }
    }

    fun markOverlayMissedPin(handle: SharedOverlayPinHandle<L>) {
        missedOverlayPinTokens.add(handle.token)
        handle.invalidateDraw?.invoke()
    }

    fun markOverlayDrewPin(handle: SharedOverlayPinHandle<L>) {
        if (missedOverlayPinTokens.remove(handle.token)) {
            handle.invalidateDraw?.invoke()
        }
    }

    fun activeCutoutsForSession(
        session: SharedTransitionSession,
        scopeKey: Any,
        containerBoundsInHost: Rect,
        hostSize: IntSize,
        excludeKey: Any? = null,
        minNestingDepth: Int = 0,
    ): List<SharedElementCutout> {
        val matchedRoot = when {
            registry.matchesScopeOrActiveChild(scopeKey, session.lowerScopeKey) -> session.lowerScopeKey
            registry.matchesScopeOrActiveChild(scopeKey, session.upperScopeKey) -> session.upperScopeKey
            else -> return emptyList()
        }
        return flightResolver.activeCutoutsForContainer(
            boundary = session.boundary,
            scopeKey = matchedRoot,
            containerBoundsInHost = containerBoundsInHost,
            hostSize = hostSize,
            excludeKey = excludeKey,
            minNestingDepth = minNestingDepth,
            allowFrozenFallback = session.allowFrozenFallback,
        )
    }

    fun activeCutoutsForContainer(
        scopeKey: Any,
        containerBoundsInHost: Rect,
        hostSize: IntSize,
        excludeKey: Any? = null,
        minNestingDepth: Int = 0,
    ): List<SharedElementCutout> {
        if (_activeSessions.isEmpty()) return emptyList()
        val _ = activeFlightVersion
        for (s in _activeSessions.lastIndex downTo 0) {
            val session = _activeSessions[s]
            val matchedRoot = when {
                registry.matchesScopeOrActiveChild(scopeKey, session.lowerScopeKey) -> session.lowerScopeKey
                registry.matchesScopeOrActiveChild(scopeKey, session.upperScopeKey) -> session.upperScopeKey
                else -> null
            }
            if (matchedRoot != null) {
                return flightResolver.activeCutoutsForContainer(
                    boundary = session.boundary,
                    scopeKey = matchedRoot,
                    containerBoundsInHost = containerBoundsInHost,
                    hostSize = hostSize,
                    excludeKey = excludeKey,
                    minNestingDepth = minNestingDepth,
                    allowFrozenFallback = session.allowFrozenFallback,
                )
            }
        }
        return emptyList()
    }

    private fun matchesSessionScope(
        scopeKey: Any,
        session: SharedTransitionSession,
    ): Boolean = registry.matchesScopeOrActiveChild(scopeKey, session.lowerScopeKey) ||
        registry.matchesScopeOrActiveChild(scopeKey, session.upperScopeKey)

    private fun isScopeInAnySession(scopeKey: Any): Boolean {
        for (i in _activeSessions.indices) {
            if (matchesSessionScope(scopeKey, _activeSessions[i])) return true
        }
        return false
    }

    private fun isScopeInHeldBoundary(scopeKey: Any): Boolean {
        for (boundary in heldBoundaries.values) {
            if (registry.matchesScopeOrActiveChild(scopeKey, boundary.lowerScopeKey) ||
                registry.matchesScopeOrActiveChild(scopeKey, boundary.upperScopeKey)
            ) {
                return true
            }
        }
        return false
    }

    private fun notifyIfActiveScope(scopeKey: Any) {
        if (isScopeInAnySession(scopeKey)) {
            activeFlightVersion++
        }
        if (isScopeInHeldBoundary(scopeKey)) {
            heldBoundaryVersion++
        }
    }

    private fun notifyDebugObservers() {
        if (debugObserverCount > 0) {
            debugOverlayVersion++
        }
    }
}
