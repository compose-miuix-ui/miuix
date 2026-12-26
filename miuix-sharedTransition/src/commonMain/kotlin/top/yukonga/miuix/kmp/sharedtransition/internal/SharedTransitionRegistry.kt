// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect

/**
 * Domain store for live shared-element handles, overlay pins, frozen source snapshots, and
 * structural mutation versions.
 *
 * Isolates storage and reference-safe layer cleanup from flight matching and press arbitration.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedTransitionRegistry<L : Any>(
    private val allocator: SharedLayerAllocator<L>,
    private val layerPool: SharedTransitionLayerPool<L>,
) {
    /** Live handles grouped by `scopeKey` (preserves duplicate shared keys within a scope). */
    val handlesByScope = LinkedHashMap<Any, MutableList<SharedElementHandle<L>>>()

    /**
     * Live `Modifier.renderInSharedOverlay` handles grouped by `scopeKey`.
     * Excluded from [hasAnyParticipants] so screens without shared elements pay zero overlay cost.
     */
    val overlayPinsByScope = LinkedHashMap<Any, MutableList<SharedOverlayPinHandle<L>>>()

    /** Frozen source snapshots keyed by destination `upperScopeKey` -> (`sharedKey` -> snapshot). */
    val frozenByDestination = LinkedHashMap<Any, LinkedHashMap<Any, FrozenSharedElement<L>>>()

    /**
     * Active child scope links for nested hosts (e.g. an inner `NavDisplay`'s current top entry
     * exposed under its enclosing parent entry's `scopeKey`): `parentScopeKey -> (slotId -> childScopeKey)`.
     */
    private val activeChildScopesByParent = LinkedHashMap<Any, LinkedHashMap<Any, Any>>()

    /**
     * Plain (non-snapshot) revision bumped on every structural, bounds, config, press, or frozen
     * snapshot mutation so flight caches stay coherent without snapshot read overhead.
     */
    var mutationVersion: Int = 0
        private set

    /** Plain revision bumped whenever overlay pins are registered, updated, or removed. */
    var pinVersion: Int = 0
        private set

    /**
     * Snapshot counter incremented ONLY when a scope transitions between 0 and >0 live handles or
     * when frozen snapshots are added/removed. Idle scrolling never increments this counter.
     */
    var entryPresenceVersion: Int by mutableIntStateOf(0)
        private set

    fun hasAnyParticipants(): Boolean {
        val _ = entryPresenceVersion
        return handlesByScope.isNotEmpty() || frozenByDestination.isNotEmpty()
    }

    fun hasParticipantsForBoundary(
        lowerScopeKey: Any,
        upperScopeKey: Any,
    ): Boolean {
        val _ = entryPresenceVersion
        return hasLiveHandlesInTree(lowerScopeKey) ||
            hasLiveHandlesInTree(upperScopeKey) ||
            frozenByDestination[upperScopeKey]?.isNotEmpty() == true
    }

    /** Registers or updates an active child scope forwarded under [parentScopeKey]. */
    fun setActiveChildScope(
        parentScopeKey: Any,
        slotId: Any,
        childScopeKey: Any?,
    ) {
        if (childScopeKey == null || childScopeKey == parentScopeKey) {
            removeActiveChildScope(parentScopeKey, slotId)
            return
        }
        val slots = activeChildScopesByParent.getOrPut(parentScopeKey) { LinkedHashMap() }
        if (slots[slotId] == childScopeKey) return
        slots[slotId] = childScopeKey
        mutationVersion++
        pinVersion++
        entryPresenceVersion++
    }

    /** Removes a previously registered active child scope link. */
    fun removeActiveChildScope(parentScopeKey: Any, slotId: Any) {
        val slots = activeChildScopesByParent[parentScopeKey] ?: return
        if (slots.remove(slotId) != null) {
            if (slots.isEmpty()) {
                activeChildScopesByParent.remove(parentScopeKey)
            }
            mutationVersion++
            pinVersion++
            entryPresenceVersion++
        }
    }

    /** Returns true when [candidateScopeKey] equals [rootScopeKey] or is an active descendant scope. */
    fun matchesScopeOrActiveChild(candidateScopeKey: Any, rootScopeKey: Any, depth: Int = 0): Boolean {
        if (candidateScopeKey == rootScopeKey) return true
        if (depth >= MAX_CHILD_SCOPE_DEPTH) return false
        val slots = activeChildScopesByParent[rootScopeKey] ?: return false
        for (childKey in slots.values) {
            if (matchesScopeOrActiveChild(candidateScopeKey, childKey, depth + 1)) return true
        }
        return false
    }

    /** Collects live handles belonging to [rootScopeKey] and any active nested child scopes. */
    fun collectHandlesInTree(rootScopeKey: Any): List<SharedElementHandle<L>> {
        val slots = activeChildScopesByParent[rootScopeKey]
        if (slots.isNullOrEmpty()) return handlesByScope[rootScopeKey].orEmpty()
        val result = ArrayList<SharedElementHandle<L>>()
        collectHandlesInto(rootScopeKey, result, depth = 0)
        return result
    }

    /** Collects overlay pins belonging to [rootScopeKey] and any active nested child scopes. */
    fun collectPinsInTree(rootScopeKey: Any): List<SharedOverlayPinHandle<L>> {
        val slots = activeChildScopesByParent[rootScopeKey]
        if (slots.isNullOrEmpty()) return overlayPinsByScope[rootScopeKey].orEmpty()
        val result = ArrayList<SharedOverlayPinHandle<L>>()
        collectPinsInto(rootScopeKey, result, depth = 0)
        return result
    }

    private fun hasLiveHandlesInTree(rootScopeKey: Any, depth: Int = 0): Boolean {
        if (handlesByScope[rootScopeKey]?.isNotEmpty() == true) return true
        if (depth >= MAX_CHILD_SCOPE_DEPTH) return false
        val slots = activeChildScopesByParent[rootScopeKey] ?: return false
        for (childKey in slots.values) {
            if (hasLiveHandlesInTree(childKey, depth + 1)) return true
        }
        return false
    }

    private fun collectHandlesInto(
        scopeKey: Any,
        out: MutableList<SharedElementHandle<L>>,
        depth: Int,
    ) {
        handlesByScope[scopeKey]?.let { out.addAll(it) }
        if (depth >= MAX_CHILD_SCOPE_DEPTH) return
        val slots = activeChildScopesByParent[scopeKey] ?: return
        for (childKey in slots.values) {
            collectHandlesInto(childKey, out, depth + 1)
        }
    }

    private fun collectPinsInto(
        scopeKey: Any,
        out: MutableList<SharedOverlayPinHandle<L>>,
        depth: Int,
    ) {
        overlayPinsByScope[scopeKey]?.let { out.addAll(it) }
        if (depth >= MAX_CHILD_SCOPE_DEPTH) return
        val slots = activeChildScopesByParent[scopeKey] ?: return
        for (childKey in slots.values) {
            collectPinsInto(childKey, out, depth + 1)
        }
    }

    fun register(handle: SharedElementHandle<L>) {
        val existing = handlesByScope[handle.scopeKey]
        val becameNonEmpty = existing.isNullOrEmpty()
        val list = existing ?: mutableListOf<SharedElementHandle<L>>().also {
            handlesByScope[handle.scopeKey] = it
        }
        if (list.none { it === handle }) {
            list.add(handle)
            mutationVersion++
        }
        if (becameNonEmpty) {
            entryPresenceVersion++
        }
    }

    fun updateBounds(handle: SharedElementHandle<L>, boundsInHost: Rect?): Boolean {
        val previous = handle.boundsInHost
        handle.boundsInHost = boundsInHost
        if (previous != boundsInHost) {
            mutationVersion++
            return true
        }
        return false
    }

    fun bumpMutation() {
        mutationVersion++
    }

    fun registerPin(handle: SharedOverlayPinHandle<L>) {
        val list = overlayPinsByScope.getOrPut(handle.scopeKey) { mutableListOf() }
        if (list.none { it === handle }) {
            list.add(handle)
            pinVersion++
        }
    }

    fun updatePinConfig(handle: SharedOverlayPinHandle<L>) {
        if (!handle.enabled) {
            layerPool.releasePinLayer(handle)
        }
        pinVersion++
    }

    fun unregisterPin(handle: SharedOverlayPinHandle<L>) {
        val list = overlayPinsByScope[handle.scopeKey]
        list?.removeAll { it === handle }
        if (list != null && list.isEmpty()) {
            overlayPinsByScope.remove(handle.scopeKey)
        }
        handle.pressed = false
        layerPool.releasePinLayer(handle)
        pinVersion++
    }

    fun unregister(handle: SharedElementHandle<L>) {
        val list = handlesByScope[handle.scopeKey]
        list?.removeAll { it === handle }
        var becameEmpty = false
        if (list != null && list.isEmpty()) {
            handlesByScope.remove(handle.scopeKey)
            becameEmpty = true
        }
        handle.pressed = false
        val layer = handle.layer
        handle.layer = null
        handle.hasRecorded = false
        if (layer != null) {
            layerPool.releaseUnreferenced(listOf(layer), allLiveHandles(), allFrozenSnapshots())
        }
        if (becameEmpty) {
            entryPresenceVersion++
        }
        mutationVersion++
    }

    fun freezeSources(
        lowerScopeKey: Any,
        upperScopeKey: Any,
        pickPreferred: (List<SharedElementHandle<L>>) -> SharedElementHandle<L>?,
    ) {
        val lowerHandles = collectHandlesInTree(lowerScopeKey)
        if (lowerHandles.isEmpty()) return

        val bySharedKey = LinkedHashMap<Any, MutableList<SharedElementHandle<L>>>()
        for (i in lowerHandles.indices) {
            val handle = lowerHandles[i]
            handle.refreshBounds?.invoke()
            val bounds = handle.boundsInHost
            if (handle.enabled && isValidRect(bounds)) {
                val clip = handle.resolveClipRegion()
                val visibleInClip = clip == null || (isValidRect(clip.bounds) && bounds!!.overlaps(clip.bounds))
                if (visibleInClip) {
                    bySharedKey.getOrPut(handle.sharedKey) { mutableListOf() }.add(handle)
                }
            }
        }
        if (bySharedKey.isEmpty()) return

        val hadFrozen = frozenByDestination.containsKey(upperScopeKey)
        val oldFrozen = frozenByDestination.remove(upperScopeKey)?.values?.mapNotNull { it.layer }.orEmpty()
        val frozenMap = LinkedHashMap<Any, FrozenSharedElement<L>>(bySharedKey.size)
        bySharedKey.forEach { (sharedKey, candidates) ->
            val winner = pickPreferred(candidates) ?: return@forEach
            val bounds = winner.boundsInHost ?: return@forEach
            frozenMap[sharedKey] = FrozenSharedElement(
                scopeKey = lowerScopeKey,
                sharedKey = sharedKey,
                sourceToken = winner.token,
                boundsInHost = bounds,
                shape = winner.shape,
                squircleEnabled = winner.squircleEnabled,
                zIndex = winner.zIndex,
                spec = winner.spec,
                boundsConfig = winner.boundsConfig,
                clipRegion = winner.resolveClipRegion(),
                clipToParentBounds = winner.clipToParentBounds,
                parentBoundsSharedKey = winner.parentBoundsSharedKey,
                layer = winner.usableLayer(allocator),
            )
        }
        val hasFrozen = frozenMap.isNotEmpty()
        if (hasFrozen) {
            frozenByDestination[upperScopeKey] = frozenMap
        }
        if (hadFrozen != hasFrozen) {
            entryPresenceVersion++
        }
        mutationVersion++
        if (oldFrozen.isNotEmpty()) {
            layerPool.releaseUnreferenced(oldFrozen, allLiveHandles(), allFrozenSnapshots())
        }
    }

    fun removeFrozenForScope(scopeKey: Any) {
        val removed = frozenByDestination.remove(scopeKey) ?: return
        entryPresenceVersion++
        mutationVersion++
        val layers = removed.values.mapNotNull { it.layer }
        if (layers.isNotEmpty()) {
            layerPool.releaseUnreferenced(layers, allLiveHandles(), allFrozenSnapshots())
        }
    }

    /**
     * Releases offscreen layers retained in frozen snapshots for [scopeKey] while preserving
     * lightweight metadata (such as `sourceToken`) needed for reverse duplicate-key matching.
     */
    fun releaseFrozenLayers(scopeKey: Any) {
        val frozenMap = frozenByDestination[scopeKey] ?: return
        var candidates: MutableList<L>? = null
        val iterator = frozenMap.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val layer = entry.value.layer
            if (layer != null) {
                (candidates ?: ArrayList<L>(frozenMap.size).also { candidates = it }).add(layer)
                entry.setValue(entry.value.copy(layer = null))
            }
        }
        val toRelease = candidates ?: return
        mutationVersion++
        layerPool.releaseUnreferenced(toRelease, allLiveHandles(), allFrozenSnapshots())
    }

    fun releaseHandleLayer(handle: SharedElementHandle<L>) {
        val layer = handle.layer ?: return
        handle.layer = null
        handle.hasRecorded = false
        layerPool.releaseUnreferenced(listOf(layer), allLiveHandles(), allFrozenSnapshots())
    }

    fun reclaimIdleLiveLayers(isScopeActive: (Any) -> Boolean) {
        val candidates = mutableListOf<L>()
        handlesByScope.forEach { (scopeKey, list) ->
            if (isScopeActive(scopeKey)) return@forEach
            for (i in list.indices) {
                val handle = list[i]
                if (!handle.pressed && handle.layer != null) {
                    candidates.add(handle.layer!!)
                    handle.layer = null
                    handle.hasRecorded = false
                }
            }
        }
        if (candidates.isNotEmpty()) {
            layerPool.releaseUnreferenced(candidates, allLiveHandles(), allFrozenSnapshots())
        }
    }

    fun reclaimIdlePinLayers(isScopeActive: (Any) -> Boolean, force: Boolean = false) {
        overlayPinsByScope.forEach { (scopeKey, list) ->
            if (!force && isScopeActive(scopeKey)) return@forEach
            for (i in list.indices) {
                val pin = list[i]
                if (force) {
                    pin.pressed = false
                    layerPool.releasePinLayer(pin)
                } else if (!pin.pressed) {
                    layerPool.releasePinLayer(pin)
                }
            }
        }
    }

    fun dispose() {
        val hadParticipants = handlesByScope.isNotEmpty() || frozenByDestination.isNotEmpty()
        layerPool.releaseAll(allLiveHandles(), allFrozenSnapshots())
        reclaimIdlePinLayers(isScopeActive = { false }, force = true)
        handlesByScope.clear()
        overlayPinsByScope.clear()
        frozenByDestination.clear()
        activeChildScopesByParent.clear()
        mutationVersion++
        pinVersion++
        if (hadParticipants) {
            entryPresenceVersion++
        }
    }

    fun allLiveHandles(): List<SharedElementHandle<L>> = handlesByScope.values.flatten()

    /** Iterates live handles without allocating a copy for debug-overlay rendering. */
    inline fun forEachLiveHandle(action: (SharedElementHandle<L>) -> Unit) {
        for (list in handlesByScope.values) {
            for (i in list.indices) {
                action(list[i])
            }
        }
    }

    fun allFrozenSnapshots(): List<FrozenSharedElement<L>> = frozenByDestination.values.flatMap { it.values }

    private companion object {
        const val MAX_CHILD_SCOPE_DEPTH = 8
    }
}
