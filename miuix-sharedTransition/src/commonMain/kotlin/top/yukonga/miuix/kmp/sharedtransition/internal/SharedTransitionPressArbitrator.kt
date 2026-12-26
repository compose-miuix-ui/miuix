// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * Handles host-level press hit-testing, container-to-child press propagation, duplicate-key
 * activation recency arbitration, and Frame-0 overlay-pin pre-recording.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedTransitionPressArbitrator<L : Any>(
    private val registry: SharedTransitionRegistry<L>,
    private val layerPool: SharedTransitionLayerPool<L>,
    private val isScopeActive: (Any) -> Boolean,
    private val notifyIfActiveScope: (Any) -> Unit,
) {
    private var activationSeq: Long = 0L

    /** Active pins keyed by `pin.token` while held pressed by one or more hit element handles. */
    private val heldPinsByToken = LinkedHashMap<Any, SharedOverlayPinHandle<L>>()

    /** Maps `pin.token` -> set of `handle.token`s keeping that pin pressed across nested scopes. */
    private val pinHoldersByPinToken = LinkedHashMap<Any, MutableSet<Any>>()

    fun pickPreferredSource(candidates: List<SharedElementHandle<L>>): SharedElementHandle<L>? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates[0]
        var best = candidates[0]
        for (i in 1 until candidates.size) {
            val candidate = candidates[i]
            val candidateWins = when {
                candidate.pressed && !best.pressed -> true
                !candidate.pressed && best.pressed -> false
                else -> candidate.lastActivatedSeq > best.lastActivatedSeq
            }
            if (candidateWins) best = candidate
        }
        return best
    }

    fun setPressed(handle: SharedElementHandle<L>, pressed: Boolean) {
        if (!pressed) {
            releasePinHolder(handle.token)
        }
        if (handle.pressed == pressed) return
        handle.pressed = pressed
        if (pressed) {
            handle.lastActivatedSeq = ++activationSeq
        } else if (!isScopeActive(handle.scopeKey)) {
            registry.releaseHandleLayer(handle)
        }
        registry.bumpMutation()
        notifyIfActiveScope(handle.scopeKey)
    }

    /**
     * Marks any enabled handle under [scopeKey] whose static host bounds contain [hostPosition] as
     * pressed, propagating to nested children inside any hit `sharedBounds` container and
     * pre-recording enabled overlay pins in the same scope.
     */
    fun onHostPressDown(
        scopeKey: Any,
        hostPosition: Offset,
    ): List<SharedElementHandle<L>> {
        val handles = registry.collectHandlesInTree(scopeKey)
        if (handles.isEmpty()) return emptyList()

        val hitHandles = mutableListOf<SharedElementHandle<L>>()
        var hitContainers: MutableList<Rect>? = null
        for (i in handles.indices) {
            val handle = handles[i]
            if (!handle.enabled) continue
            handle.refreshBounds?.invoke()
            val bounds = handle.boundsInHost ?: continue
            val clip = handle.resolveClipRegion()
            if (clip != null && (!isValidRect(clip.bounds) || !clip.bounds.contains(hostPosition))) continue
            if (bounds.contains(hostPosition)) {
                hitHandles.add(handle)
                if (handle.boundsConfig != null) {
                    (hitContainers ?: mutableListOf<Rect>().also { hitContainers = it }).add(bounds)
                }
            }
        }

        val containers = hitContainers
        if (containers != null) {
            for (i in handles.indices) {
                val handle = handles[i]
                if (!handle.enabled || handle in hitHandles) continue
                val bounds = handle.boundsInHost ?: continue
                val clip = handle.resolveClipRegion()
                if (clip != null && (!isValidRect(clip.bounds) || !bounds.overlaps(clip.bounds))) continue
                if (containers.any { container -> container.containsRect(bounds) }) {
                    hitHandles.add(handle)
                }
            }
        }

        for (i in hitHandles.indices) {
            val handle = hitHandles[i]
            val wasPressed = handle.pressed
            setPressed(handle, pressed = true)
            if (!wasPressed) {
                handle.invalidateDraw?.invoke()
            }
        }
        if (hitHandles.isNotEmpty()) {
            val scopePins = registry.collectPinsInTree(scopeKey)
            for (i in scopePins.indices) {
                val pin = scopePins[i]
                if (!pin.enabled) continue
                val holders = pinHoldersByPinToken.getOrPut(pin.token) { HashSet(hitHandles.size) }
                for (j in hitHandles.indices) {
                    holders.add(hitHandles[j].token)
                }
                heldPinsByToken[pin.token] = pin
                setPinPressed(pin, pressed = true)
                pin.invalidateDraw?.invoke()
            }
        }
        return hitHandles
    }

    /**
     * Broadcast variant used when the host has multiple visible scopes (e.g. root `Scaffold`
     * hosting nested displays or dialogs) and wants to pre-record whichever enabled handle sits
     * under [hostPosition].
     */
    fun onHostPressDownAnyScope(
        scopeKeys: Iterable<Any>,
        hostPosition: Offset,
    ): List<SharedElementHandle<L>> {
        var collected: MutableList<SharedElementHandle<L>>? = null
        var seenTokens: HashSet<Any>? = null
        for (key in scopeKeys) {
            val hits = onHostPressDown(key, hostPosition)
            if (hits.isNotEmpty()) {
                val list = collected ?: ArrayList<SharedElementHandle<L>>(hits.size).also { collected = it }
                val seen = seenTokens ?: HashSet<Any>(hits.size * 2).also { seenTokens = it }
                for (i in hits.indices) {
                    val hit = hits[i]
                    if (seen.add(hit.token)) {
                        list.add(hit)
                    }
                }
            }
        }
        return collected ?: emptyList()
    }

    fun clearPressed(handles: List<SharedElementHandle<L>>) {
        for (i in handles.indices) {
            setPressed(handles[i], pressed = false)
        }
    }

    /** Releases held overlay-pin references if a shared handle unregisters before pointer-up. */
    fun onHandleUnregistered(handleToken: Any) {
        releasePinHolder(handleToken)
    }

    /** Drops press-holder tracking when a pin detaches before the pointer releases. */
    fun onPinUnregistered(pinToken: Any) {
        heldPinsByToken.remove(pinToken)
        pinHoldersByPinToken.remove(pinToken)
    }

    /** Clears all tracked pin presses on host disposal. */
    fun clearAllPinPresses() {
        heldPinsByToken.clear()
        pinHoldersByPinToken.clear()
    }

    private fun setPinPressed(handle: SharedOverlayPinHandle<L>, pressed: Boolean) {
        if (handle.pressed == pressed) return
        handle.pressed = pressed
        if (!pressed && !isScopeActive(handle.scopeKey)) {
            layerPool.releasePinLayer(handle)
        }
    }

    /**
     * Releases [handleToken] from every pin it activated during `onHostPressDown`, clearing any
     * pin (including parent-scope pins activated by a nested child hit) once no holders remain.
     */
    private fun releasePinHolder(handleToken: Any) {
        if (pinHoldersByPinToken.isEmpty()) return
        val iterator = pinHoldersByPinToken.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val holders = entry.value
            if (holders.remove(handleToken) && holders.isEmpty()) {
                val pin = heldPinsByToken.remove(entry.key)
                iterator.remove()
                if (pin != null) {
                    setPinPressed(pin, pressed = false)
                }
            }
        }
    }

    private companion object {
        fun Rect.containsRect(other: Rect): Boolean = other.left >= left - 1f &&
            other.top >= top - 1f &&
            other.right <= right + 1f &&
            other.bottom <= bottom + 1f
    }
}
