// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

/**
 * Reference-safe lazy pool for shared-element and overlay-pin recording layers.
 *
 * Layers are never created for idle nodes. Once lazily allocated for a press or active flight, a
 * layer stays alive while referenced by any live handle or frozen snapshot and is released promptly
 * once unreferenced.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedTransitionLayerPool<L : Any>(
    private val allocator: SharedLayerAllocator<L>,
) {
    fun ensureLayer(handle: SharedElementHandle<L>): L? {
        if (!handle.captureLayer) return null
        val existing = handle.layer
        if (existing != null && allocator.isAlive(existing)) return existing
        val created = allocator.createLayer() ?: return null
        handle.layer = created
        handle.hasRecorded = false
        return created
    }

    fun ensurePinLayer(handle: SharedOverlayPinHandle<L>): L? {
        if (!handle.enabled) return null
        val existing = handle.layer
        if (existing != null && allocator.isAlive(existing)) return existing
        val created = allocator.createLayer() ?: return null
        handle.layer = created
        handle.hasRecorded = false
        return created
    }

    fun releasePinLayer(handle: SharedOverlayPinHandle<L>) {
        val layer = handle.layer ?: return
        handle.layer = null
        handle.hasRecorded = false
        allocator.releaseLayer(layer)
    }

    fun releaseUnreferenced(
        candidates: Iterable<L>,
        activeHandles: Iterable<SharedElementHandle<L>>,
        frozenSnapshots: Iterable<FrozenSharedElement<L>>,
    ) {
        val iterator = candidates.iterator()
        if (!iterator.hasNext()) return
        val live = HashSet<L>()
        activeHandles.forEach { it.layer?.let(live::add) }
        frozenSnapshots.forEach { it.layer?.let(live::add) }
        while (iterator.hasNext()) {
            val layer = iterator.next()
            if (layer !in live) {
                allocator.releaseLayer(layer)
            }
        }
    }

    fun releaseAll(
        activeHandles: Iterable<SharedElementHandle<L>>,
        frozenSnapshots: Iterable<FrozenSharedElement<L>>,
    ) {
        val all = HashSet<L>()
        activeHandles.forEach { handle ->
            handle.layer?.let(all::add)
            handle.layer = null
            handle.hasRecorded = false
        }
        frozenSnapshots.forEach { it.layer?.let(all::add) }
        all.forEach(allocator::releaseLayer)
    }
}

/**
 * Frame-scoped layer pool keyed by `(sessionId, key, occurrence)`.
 *
 * Isolates concurrent sessions and repeated draws of the same key within a single frame so
 * deferred RenderNode playback never observes properties overwritten by a later draw, while
 * reusing allocated slots across frames with zero hot-path allocations.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class FrameScopedLayerPool<L : Any>(
    private val isAlive: (L) -> Boolean,
) {
    private open class SlotKey(
        open val sessionId: Any,
        open val key: Any,
        open val occurrence: Int,
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SlotKey) return false
            return occurrence == other.occurrence && sessionId == other.sessionId && key == other.key
        }

        override fun hashCode(): Int {
            var result = sessionId.hashCode()
            result = 31 * result + key.hashCode()
            result = 31 * result + occurrence
            return result
        }
    }

    private class MutableProbeKey : SlotKey(EmptySentinel, EmptySentinel, 0) {
        override var sessionId: Any = EmptySentinel
        override var key: Any = EmptySentinel
        override var occurrence: Int = 0

        fun set(sessionId: Any, key: Any, occurrence: Int) {
            this.sessionId = sessionId
            this.key = key
            this.occurrence = occurrence
        }

        fun clear() {
            sessionId = EmptySentinel
            key = EmptySentinel
            occurrence = 0
        }
    }

    private class SlotEntry<L : Any>(
        var layer: L,
        var usedInFrame: Boolean,
    )

    private val slots = LinkedHashMap<SlotKey, SlotEntry<L>>()
    private val probe = MutableProbeKey()

    fun acquire(
        sessionId: Any,
        key: Any,
        allocator: SharedLayerAllocator<L>,
    ): L? {
        var occurrence = 0
        while (true) {
            probe.set(sessionId, key, occurrence)
            val existing = slots[probe]
            if (existing == null) {
                val created = allocator.createLayer() ?: return null
                slots[SlotKey(sessionId, key, occurrence)] = SlotEntry(created, usedInFrame = true)
                return created
            }
            if (existing.usedInFrame) {
                occurrence++
                continue
            }
            if (!isAlive(existing.layer)) {
                val recreated = allocator.createLayer()
                if (recreated == null) {
                    slots.remove(probe)
                    return null
                }
                existing.layer = recreated
            }
            existing.usedInFrame = true
            return existing.layer
        }
    }

    fun pruneUnused(allocator: SharedLayerAllocator<L>) {
        if (slots.isNotEmpty()) {
            val iterator = slots.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next().value
                if (entry.usedInFrame) {
                    entry.usedInFrame = false
                } else {
                    allocator.releaseLayer(entry.layer)
                    iterator.remove()
                }
            }
        }
        probe.clear()
    }

    fun releaseAll(allocator: SharedLayerAllocator<L>) {
        slots.values.forEach { allocator.releaseLayer(it.layer) }
        slots.clear()
        probe.clear()
    }

    private companion object {
        val EmptySentinel: Any = Any()
    }
}
