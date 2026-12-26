// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntSize
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.evaluateSharedElementFrame
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Resolves, caches, and orders active shared-element flights, overlay pins, container cutouts,
 * and `RemeasureToBounds` sizes for a transition boundary.
 *
 * Dual-endpoint config merging policy:
 * - For `zIndex`, `SharedElementSpec`, and `SharedBoundsSpec`, an explicit (non-default) value on
 *   the upper (destination) endpoint wins; if the upper endpoint keeps the default while the lower
 *   (source) endpoint configures a non-default value, the lower endpoint's configuration is used.
 */
@OptIn(InternalSharedTransitionApi::class)
internal class SharedTransitionFlightResolver<L : Any>(
    private val registry: SharedTransitionRegistry<L>,
    private val pickPreferredSource: (List<SharedElementHandle<L>>) -> SharedElementHandle<L>?,
) {
    // Separate per-boundary cache tables by `allowFrozenFallback` so concurrent sessions,
    // `heldBoundaries`, and per-node queries never thrash each other within the same frame.
    private val cachedFlightsWithFrozen = FlightCacheTable<L>()
    private val cachedFlightsLiveOnly = FlightCacheTable<L>()
    private val cachedPinsWithFrozen = PinCacheTable<L>()
    private val cachedPinsLiveOnly = PinCacheTable<L>()

    fun clearCaches() {
        cachedFlightsWithFrozen.clear()
        cachedFlightsLiveOnly.clear()
        cachedPinsWithFrozen.clear()
        cachedPinsLiveOnly.clear()
    }

    fun resolveFlights(
        boundary: SharedTransitionBoundary,
        hostSize: IntSize,
        allowFrozenFallback: Boolean,
    ): List<SharedElementFlight<L>> {
        val version = registry.mutationVersion
        val cacheSlot = if (allowFrozenFallback) cachedFlightsWithFrozen else cachedFlightsLiveOnly
        cacheSlot.getIfMatches(version, boundary, hostSize)?.let { return it }

        val computed = computeFlights(boundary, hostSize, allowFrozenFallback)
        cacheSlot.store(version, boundary, hostSize, computed)
        return computed
    }

    fun resolveActivePins(
        boundary: SharedTransitionBoundary,
        hostSize: IntSize,
        allowFrozenFallback: Boolean,
    ): List<SharedOverlayPinHandle<L>> {
        if (resolveFlights(boundary, hostSize, allowFrozenFallback).isEmpty()) return emptyList()
        val pinVer = registry.pinVersion
        val slot = if (allowFrozenFallback) cachedPinsWithFrozen else cachedPinsLiveOnly
        slot.getIfMatches(pinVer, boundary)?.let { return it }

        val lowerPins = registry.collectPinsInTree(boundary.lowerScopeKey)
        val upperPins = registry.collectPinsInTree(boundary.upperScopeKey)
        val computed = if (lowerPins.isEmpty() && upperPins.isEmpty()) {
            emptyList()
        } else {
            val result = ArrayList<SharedOverlayPinHandle<L>>(lowerPins.size + upperPins.size)
            for (i in lowerPins.indices) {
                val pin = lowerPins[i]
                if (pin.enabled) result.add(pin)
            }
            for (i in upperPins.indices) {
                val pin = upperPins[i]
                if (pin.enabled) result.add(pin)
            }
            if (result.size > 1) {
                result.sortWith(PinOrderComparator)
            }
            result
        }
        slot.store(pinVer, boundary, computed)
        return computed
    }

    fun evaluateRemeasureSize(
        handle: SharedElementHandle<L>,
        session: SharedTransitionSession,
        hostSize: IntSize,
    ): IntSize? {
        val flights = resolveFlights(session.boundary, hostSize, session.allowFrozenFallback)
        var matched: SharedElementFlight<L>? = null
        for (i in flights.indices) {
            val flight = flights[i]
            if (flight.upperHandle === handle || flight.lowerHandle === handle) {
                matched = flight
                break
            }
        }
        val flight = matched ?: return null
        if (!flight.isRemeasureToBounds) return null
        val startBounds = flight.resolveStartBounds() ?: return null
        val endBounds = flight.upperHandle.boundsInHost?.takeIf(::isValidRect) ?: return null
        val rawProgress = session.progressProvider()
        val progress = if (rawProgress.isNaN()) 0f else rawProgress.coerceIn(0f, 1f)
        val frame = evaluateSharedElementFrame(
            startBounds = startBounds,
            endBounds = endBounds,
            progress = progress,
            transform = flight.spec.boundsTransform,
        )
        return IntSize(
            width = frame.bounds.width.roundToInt().coerceAtLeast(1),
            height = frame.bounds.height.roundToInt().coerceAtLeast(1),
        )
    }

    fun activeCutoutsForContainer(
        boundary: SharedTransitionBoundary,
        scopeKey: Any,
        containerBoundsInHost: Rect,
        hostSize: IntSize,
        excludeKey: Any? = null,
        minNestingDepth: Int = 0,
        allowFrozenFallback: Boolean = true,
    ): List<SharedElementCutout> {
        if (scopeKey != boundary.lowerScopeKey && scopeKey != boundary.upperScopeKey) return emptyList()
        if (!isValidRect(containerBoundsInHost)) return emptyList()
        val flights = resolveFlights(boundary, hostSize, allowFrozenFallback = allowFrozenFallback)
        if (flights.isEmpty()) return emptyList()

        var cutouts: MutableList<SharedElementCutout>? = null
        for (i in flights.indices) {
            val flight = flights[i]
            if (excludeKey != null && flight.sharedKey == excludeKey) continue
            if (flight.nestingDepth < minNestingDepth) continue
            val bounds: Rect?
            val shape: Shape
            val squircle: Boolean
            if (scopeKey == boundary.lowerScopeKey) {
                bounds = flight.resolveStartBounds()
                shape = flight.resolveStartShape()
                squircle = flight.resolveStartSquircleEnabled()
            } else {
                bounds = flight.upperHandle.boundsInHost
                shape = flight.upperHandle.shape
                squircle = flight.upperHandle.squircleEnabled
            }
            if (bounds == null || !isValidRect(bounds)) continue
            if (!containerBoundsInHost.overlaps(bounds)) continue
            val sameAsContainer =
                abs(bounds.left - containerBoundsInHost.left) <= 1f &&
                    abs(bounds.top - containerBoundsInHost.top) <= 1f &&
                    abs(bounds.right - containerBoundsInHost.right) <= 1f &&
                    abs(bounds.bottom - containerBoundsInHost.bottom) <= 1f
            if (sameAsContainer) continue
            val list = cutouts ?: ArrayList<SharedElementCutout>(2).also { cutouts = it }
            list.add(
                SharedElementCutout(
                    boundsInHost = bounds,
                    shape = shape,
                    squircleEnabled = squircle,
                ),
            )
        }
        return cutouts ?: emptyList()
    }

    private fun computeFlights(
        boundary: SharedTransitionBoundary,
        hostSize: IntSize,
        allowFrozenFallback: Boolean,
    ): List<SharedElementFlight<L>> {
        val upperHandles = registry.collectHandlesInTree(boundary.upperScopeKey)
        if (upperHandles.isEmpty()) return emptyList()

        val lowerHandles = registry.collectHandlesInTree(boundary.lowerScopeKey)
        val frozenMap = registry.frozenByDestination[boundary.upperScopeKey]

        val upperByKey = LinkedHashMap<Any, SharedElementHandle<L>>()
        for (i in upperHandles.indices) {
            val candidate = upperHandles[i]
            if (!candidate.enabled) continue
            val bounds = candidate.boundsInHost ?: continue
            if (!isRectVisibleInClip(bounds, candidate.resolveClipRegion(), hostSize)) continue
            val existing = upperByKey[candidate.sharedKey]
            if (existing == null || candidate.lastActivatedSeq > existing.lastActivatedSeq) {
                upperByKey[candidate.sharedKey] = candidate
            }
        }
        if (upperByKey.isEmpty()) return emptyList()

        val flights = ArrayList<SharedElementFlight<L>>(upperByKey.size)
        upperByKey.forEach { (sharedKey, upperHandle) ->
            val frozen = frozenMap?.get(sharedKey)
            val liveLower = resolveLowerHandle(lowerHandles, sharedKey, frozen?.sourceToken, hostSize)
            val usableFrozen = frozen?.takeIf {
                allowFrozenFallback && isRectVisibleInClip(it.boundsInHost, it.clipRegion, hostSize)
            }
            if (liveLower == null && usableFrozen == null) return@forEach

            val effectiveBoundsConfig = mergeBoundsConfig(upperHandle, liveLower, usableFrozen)
            val effectiveSpec = if (effectiveBoundsConfig != null) {
                val transform = effectiveBoundsConfig.spec.boundsTransform
                if (transform == SharedBoundsTransform.Default) {
                    SharedElementSpec.Default
                } else {
                    SharedElementSpec(boundsTransform = transform)
                }
            } else {
                mergeElementSpec(upperHandle, liveLower, usableFrozen)
            }
            val effectiveZIndex = mergeZIndex(upperHandle, liveLower, usableFrozen)
            val effectiveDepth = maxOf(upperHandle.nestingDepth, liveLower?.nestingDepth ?: 0)
            val effectiveClipToParent = upperHandle.clipToParentBounds ||
                liveLower?.clipToParentBounds == true ||
                usableFrozen?.clipToParentBounds == true
            val effectiveParentBoundsKey = upperHandle.parentBoundsSharedKey
                ?: liveLower?.parentBoundsSharedKey
                ?: usableFrozen?.parentBoundsSharedKey
            flights.add(
                SharedElementFlight(
                    sharedKey = sharedKey,
                    lowerScopeKey = boundary.lowerScopeKey,
                    upperScopeKey = boundary.upperScopeKey,
                    lowerHandle = liveLower,
                    frozenLower = usableFrozen,
                    upperHandle = upperHandle,
                    zIndex = effectiveZIndex,
                    nestingDepth = effectiveDepth,
                    spec = effectiveSpec,
                    boundsConfig = effectiveBoundsConfig,
                    clipToParentBounds = effectiveClipToParent,
                    parentBoundsSharedKey = effectiveParentBoundsKey,
                ),
            )
        }
        if (flights.size > 1) {
            flights.sortWith(FlightOrderComparator)
        }
        return flights
    }

    private fun mergeZIndex(
        upper: SharedElementHandle<L>,
        lower: SharedElementHandle<L>?,
        frozen: FrozenSharedElement<L>?,
    ): Float {
        if (upper.zIndex != 0f) return upper.zIndex
        val lowerZ = lower?.zIndex ?: frozen?.zIndex ?: 0f
        return lowerZ
    }

    private fun mergeElementSpec(
        upper: SharedElementHandle<L>,
        lower: SharedElementHandle<L>?,
        frozen: FrozenSharedElement<L>?,
    ): SharedElementSpec {
        if (upper.spec != SharedElementSpec.Default) return upper.spec
        val lowerSpec = lower?.spec ?: frozen?.spec
        return if (lowerSpec != null && lowerSpec != SharedElementSpec.Default) lowerSpec else upper.spec
    }

    private fun mergeBoundsConfig(
        upper: SharedElementHandle<L>,
        lower: SharedElementHandle<L>?,
        frozen: FrozenSharedElement<L>?,
    ): SharedBoundsConfig? {
        val upperConfig = upper.boundsConfig
        val lowerConfig = lower?.boundsConfig ?: frozen?.boundsConfig
        if (upperConfig == null && lowerConfig == null) return null
        val upperSpec = upperConfig?.spec
        val lowerSpec = lowerConfig?.spec
        val mergedSpec = when {
            upperSpec != null && upperSpec != SharedBoundsSpec.Default -> upperSpec
            lowerSpec != null && lowerSpec != SharedBoundsSpec.Default -> lowerSpec
            else -> upperSpec ?: lowerSpec ?: SharedBoundsSpec.Default
        }
        val color = upperConfig?.containerColor ?: lowerConfig?.containerColor ?: Color.Unspecified
        return SharedBoundsConfig(containerColor = color, spec = mergedSpec)
    }

    private fun resolveLowerHandle(
        lowerHandles: List<SharedElementHandle<L>>,
        sharedKey: Any,
        preferredToken: Any?,
        hostSize: IntSize,
    ): SharedElementHandle<L>? {
        var matched: MutableList<SharedElementHandle<L>>? = null
        for (i in lowerHandles.indices) {
            val handle = lowerHandles[i]
            if (!handle.enabled || handle.sharedKey != sharedKey) continue
            val bounds = handle.boundsInHost ?: continue
            if (!isRectVisibleInClip(bounds, handle.resolveClipRegion(), hostSize)) continue
            if (preferredToken != null && handle.token === preferredToken) {
                return handle
            }
            (matched ?: mutableListOf<SharedElementHandle<L>>().also { matched = it }).add(handle)
        }
        return matched?.let(pickPreferredSource)
    }

    /**
     * Multi-boundary flight cache invalidated whenever `mutationVersion` or `hostSize` changes.
     * Keying directly by [SharedTransitionBoundary] avoids per-lookup key allocation on the hot path.
     */
    private class FlightCacheTable<L : Any> {
        private var version: Int = -1
        private var hostSize: IntSize = IntSize.Zero
        private val entries = LinkedHashMap<SharedTransitionBoundary, List<SharedElementFlight<L>>>(4)

        fun getIfMatches(
            version: Int,
            boundary: SharedTransitionBoundary,
            hostSize: IntSize,
        ): List<SharedElementFlight<L>>? {
            if (this.version != version || this.hostSize != hostSize) return null
            return entries[boundary]
        }

        fun store(
            version: Int,
            boundary: SharedTransitionBoundary,
            hostSize: IntSize,
            flights: List<SharedElementFlight<L>>,
        ) {
            if (this.version != version || this.hostSize != hostSize) {
                entries.clear()
                this.version = version
                this.hostSize = hostSize
            }
            entries[boundary] = flights
        }

        fun clear() {
            version = -1
            hostSize = IntSize.Zero
            entries.clear()
        }
    }

    /** Multi-boundary overlay pin cache invalidated whenever `pinVersion` changes. */
    private class PinCacheTable<L : Any> {
        private var pinVersion: Int = -1
        private val entries = LinkedHashMap<SharedTransitionBoundary, List<SharedOverlayPinHandle<L>>>(4)

        fun getIfMatches(
            pinVersion: Int,
            boundary: SharedTransitionBoundary,
        ): List<SharedOverlayPinHandle<L>>? {
            if (this.pinVersion != pinVersion) return null
            return entries[boundary]
        }

        fun store(
            pinVersion: Int,
            boundary: SharedTransitionBoundary,
            pins: List<SharedOverlayPinHandle<L>>,
        ) {
            if (this.pinVersion != pinVersion) {
                entries.clear()
                this.pinVersion = pinVersion
            }
            entries[boundary] = pins
        }

        fun clear() {
            pinVersion = -1
            entries.clear()
        }
    }

    private companion object {
        val FlightOrderComparator: Comparator<SharedElementFlight<*>> =
            compareBy<SharedElementFlight<*>> { it.zIndex }.thenBy { it.nestingDepth }

        val PinOrderComparator: Comparator<SharedOverlayPinHandle<*>> =
            compareBy { it.zIndex }
    }
}
