// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedBoundsConfig
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedClipBoundsHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedClipRegion
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedLayerAllocator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedOverlayPinHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.evaluateInterpolatedClipBounds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(InternalSharedTransitionApi::class)
class SharedElementCoordinatorTest {
    private val hostSize = IntSize(400, 900)

    private class FakeLayer(val id: Int) {
        var released: Boolean = false
    }

    private class TrackingAllocator : SharedLayerAllocator<FakeLayer> {
        var createdCount = 0
        var releasedCount = 0
        private var nextId = 1

        override fun createLayer(): FakeLayer {
            createdCount++
            return FakeLayer(nextId++)
        }

        override fun releaseLayer(layer: FakeLayer) {
            if (!layer.released) {
                layer.released = true
                releasedCount++
            }
        }

        override fun isUsable(layer: FakeLayer): Boolean = !layer.released
    }

    private fun registerHandle(
        coordinator: SharedTransitionCoordinator<FakeLayer>,
        entryKey: Any,
        sharedKey: Any,
        bounds: Rect,
        captureLayer: Boolean = true,
        zIndex: Float = 0f,
    ): SharedElementHandle<FakeLayer> {
        val handle = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = entryKey,
            sharedKey = sharedKey,
            captureLayer = captureLayer,
            zIndex = zIndex,
            shape = RoundedCornerShape(12.dp),
        )
        coordinator.register(handle)
        coordinator.updateBounds(handle, bounds)
        return handle
    }

    @Test
    fun idleNodesAllocateZeroLayersAndReclaimPromptlyAfterPressOrFlight() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val source = registerHandle(coordinator, "list", "cover:1", Rect(16f, 200f, 136f, 380f))

        // Idle browsing allocates nothing.
        assertFalse(coordinator.shouldRecordLayer(source, hostSize))
        assertEquals(0, allocator.createdCount)

        // Pressing lazily activates recording, releasing on unpress when no flight starts.
        coordinator.setPressed(source, true)
        assertTrue(coordinator.shouldRecordLayer(source, hostSize))
        val layer = coordinator.acquireRecordingLayer(source)
        assertNotNull(layer)
        coordinator.markLayerRecorded(source)
        assertEquals(1, allocator.createdCount)
        assertEquals(0, allocator.releasedCount)

        coordinator.setPressed(source, false)
        assertNull(source.layer)
        assertTrue(layer.released)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun duplicateKeysInSameEntryArbitrateByPressAndHideOnlyWinningInstance() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val writerAvatar = registerHandle(coordinator, "episode", "person:p1", Rect(20f, 400f, 84f, 464f))
        val directorAvatar = registerHandle(coordinator, "episode", "person:p1", Rect(104f, 400f, 168f, 464f))
        val detailAvatar = registerHandle(coordinator, "person", "person:p1", Rect(24f, 120f, 110f, 206f))

        coordinator.setPressed(directorAvatar, true)
        coordinator.prepareTransition("episode", "person")
        coordinator.setPressed(directorAvatar, false)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("episode", "person"))

        val flights = coordinator.resolveFlights(hostSize)
        assertEquals(1, flights.size)
        assertSame(directorAvatar, flights[0].lowerHandle)
        assertSame(detailAvatar, flights[0].upperHandle)

        // Only the tapped duplicate hides; the sibling with the same sharedKey remains visible.
        assertTrue(coordinator.shouldHideInPlace(directorAvatar, hostSize))
        assertFalse(coordinator.shouldHideInPlace(writerAvatar, hostSize))
        assertTrue(coordinator.shouldHideInPlace(detailAvatar, hostSize))
    }

    @Test
    fun frozenSnapshotOutlivesDisposedSourceUntilDestinationUnloads() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val miniBarCover = registerHandle(coordinator, "home", "audio:cover", Rect(16f, 760f, 72f, 816f))

        coordinator.setPressed(miniBarCover, true)
        val recordedLayer = coordinator.acquireRecordingLayer(miniBarCover)!!
        coordinator.markLayerRecorded(miniBarCover)

        coordinator.prepareTransition("home", "player")
        coordinator.setPressed(miniBarCover, false)
        // MiniBar collapses immediately when pushing full-screen player.
        coordinator.unregister(miniBarCover)

        // Layer stays alive because the destination holds the frozen snapshot.
        assertFalse(recordedLayer.released)

        val playerCover = registerHandle(coordinator, "player", "audio:cover", Rect(40f, 140f, 360f, 460f))
        coordinator.updateActiveBoundary(SharedTransitionBoundary("home", "player"))

        val flights = coordinator.resolveFlights(hostSize)
        assertEquals(1, flights.size)
        assertNull(flights[0].lowerHandle)
        assertNotNull(flights[0].frozenLower)
        assertSame(recordedLayer, flights[0].resolveSourceLayer(allocator))
        assertSame(playerCover, flights[0].upperHandle)

        // Settling reclaims live layers, but frozen push layer stays until destination exits.
        coordinator.updateActiveBoundary(null)
        assertFalse(recordedLayer.released)

        coordinator.onScopeRemoved("player")
        assertTrue(recordedLayer.released)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun pagerSwipeRedirectsReturnFlightDeclarativelyWithoutImperativeRebinding() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val thumb0 = registerHandle(coordinator, "detail", "art:0", Rect(16f, 500f, 180f, 620f))
        val thumb2 = registerHandle(coordinator, "detail", "art:2", Rect(200f, 500f, 364f, 620f))
        val page0 = registerHandle(coordinator, "gallery", "art:0", Rect(0f, 200f, 400f, 500f))
        val page2 = registerHandle(coordinator, "gallery", "art:2", Rect(0f, 200f, 400f, 500f))
        page2.enabled = false

        // Push flies from art:0.
        coordinator.setPressed(thumb0, true)
        coordinator.prepareTransition("detail", "gallery")
        coordinator.setPressed(thumb0, false)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("detail", "gallery"))
        assertEquals("art:0", coordinator.resolveFlights(hostSize).single().sharedKey)
        coordinator.updateActiveBoundary(null)

        // User swipes pager to art:2 -> art:0 disabled, art:2 enabled.
        page0.enabled = false
        page2.enabled = true
        coordinator.updateConfig(page0)
        coordinator.updateConfig(page2)

        // On pop, art:2 automatically pairs with thumb2.
        coordinator.updateActiveBoundary(SharedTransitionBoundary("detail", "gallery"))
        val popFlight = coordinator.resolveFlights(hostSize).single()
        assertEquals("art:2", popFlight.sharedKey)
        assertSame(thumb2, popFlight.lowerHandle)
        assertSame(page2, popFlight.upperHandle)
    }

    @Test
    fun offscreenTargetAndSkeletonCaptureLayerBehaveCorrectly() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        registerHandle(coordinator, "list", "poster:1", Rect(16f, 200f, 140f, 380f))
        val skeletonTarget = registerHandle(
            coordinator,
            "detail",
            "poster:1",
            bounds = Rect(0f, 80f, 400f, 320f),
            captureLayer = false,
        )

        coordinator.updateActiveBoundary(SharedTransitionBoundary("list", "detail"))
        val flight = coordinator.resolveFlights(hostSize).single()
        assertFalse(coordinator.shouldRecordLayer(skeletonTarget, hostSize))
        assertNull(flight.resolveTargetLayer(allocator))

        // Scrolling the target off the viewport disables the flight cleanly.
        coordinator.updateBounds(skeletonTarget, Rect(0f, -400f, 400f, -100f))
        assertTrue(coordinator.resolveFlights(hostSize).isEmpty())
    }

    @Test
    fun flightsSortByZIndexAndCutoutsExcludeFullContainerSelfMatch() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val cardBounds = Rect(16f, 200f, 384f, 300f)
        val coverBounds = Rect(24f, 212f, 88f, 276f)

        registerHandle(coordinator, "home", "card", cardBounds)
        registerHandle(coordinator, "home", "cover", coverBounds)
        registerHandle(coordinator, "detail", "card", Rect(0f, 0f, 400f, 900f), zIndex = 2f)
        registerHandle(coordinator, "detail", "cover", Rect(40f, 120f, 360f, 440f), zIndex = 1f)

        coordinator.updateActiveBoundary(SharedTransitionBoundary("home", "detail"))
        val flights = coordinator.resolveFlights(hostSize)
        assertEquals(listOf<Any>("cover", "card"), flights.map { it.sharedKey })

        // Container cutout for the card includes the nested cover, excluding the card itself.
        val cutouts = coordinator.activeCutoutsForContainer("home", cardBounds, hostSize)
        assertEquals(1, cutouts.size)
        assertEquals(coverBounds, cutouts[0].boundsInHost)
    }

    @Test
    fun presenceGateTracksLiveEntriesAndFrozenSnapshots() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        assertFalse(coordinator.hasAnyParticipants())
        assertFalse(coordinator.hasParticipantsForBoundary("home", "detail"))

        val source = registerHandle(coordinator, "home", "hero", Rect(16f, 16f, 116f, 116f))
        assertTrue(coordinator.hasAnyParticipants())
        assertTrue(coordinator.hasParticipantsForBoundary("home", "detail"))
        assertFalse(coordinator.hasParticipantsForBoundary("otherA", "otherB"))

        coordinator.prepareTransition("home", "detail")
        coordinator.unregister(source)
        // Frozen snapshot still keeps destination boundary eligible until destination unloads.
        assertTrue(coordinator.hasAnyParticipants())
        assertTrue(coordinator.hasParticipantsForBoundary("home", "detail"))

        coordinator.onScopeRemoved("detail")
        assertFalse(coordinator.hasAnyParticipants())
        assertFalse(coordinator.hasParticipantsForBoundary("home", "detail"))
    }

    @Test
    fun hostPressDownPropagatesFromSharedBoundsContainerToNestedChildren() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val cardBounds = Rect(16f, 100f, 384f, 220f)
        val coverBounds = Rect(24f, 112f, 88f, 176f)
        val siblingBounds = Rect(16f, 240f, 384f, 360f)

        var cardInvalidated = 0
        var coverInvalidated = 0
        var siblingInvalidated = 0

        val card = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = "home",
            sharedKey = "card-1",
            boundsConfig = SharedBoundsConfig(),
            shape = RoundedCornerShape(16.dp),
        ).also {
            it.invalidateDraw = { cardInvalidated++ }
            coordinator.register(it)
            coordinator.updateBounds(it, cardBounds)
        }
        val cover = registerHandle(coordinator, "home", "cover-1", coverBounds).also {
            it.invalidateDraw = { coverInvalidated++ }
        }
        val sibling = registerHandle(coordinator, "home", "cover-2", siblingBounds).also {
            it.invalidateDraw = { siblingInvalidated++ }
        }

        // Pressing empty whitespace outside all nodes hits nothing.
        assertTrue(coordinator.onHostPressDown("home", Offset(10f, 10f)).isEmpty())
        assertEquals(0, cardInvalidated)
        assertEquals(0, coverInvalidated)

        // Pressing card whitespace outside the cover still activates both card and nested cover.
        val pressed = coordinator.onHostPressDown("home", Offset(300f, 160f))
        assertEquals(listOf(card, cover), pressed)
        assertTrue(card.pressed)
        assertTrue(cover.pressed)
        assertFalse(sibling.pressed)
        assertEquals(1, cardInvalidated)
        assertEquals(1, coverInvalidated)
        assertEquals(0, siblingInvalidated)

        coordinator.acquireRecordingLayer(card)
        coordinator.acquireRecordingLayer(cover)
        coordinator.clearPressed(pressed)
        assertFalse(card.pressed)
        assertFalse(cover.pressed)
        assertNull(card.layer)
        assertNull(cover.layer)
        assertEquals(2, allocator.releasedCount)
    }

    @Test
    fun missedOverlayFlightKeepsNodeVisibleUntilOverlayDraws() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        var lowerInvalidations = 0
        var upperInvalidations = 0
        val lower = registerHandle(coordinator, "home", "hero", Rect(16f, 100f, 160f, 240f)).also {
            it.invalidateDraw = { lowerInvalidations++ }
        }
        val upper = registerHandle(coordinator, "detail", "hero", Rect(20f, 80f, 380f, 360f)).also {
            it.invalidateDraw = { upperInvalidations++ }
        }

        coordinator.updateActiveBoundary(SharedTransitionBoundary("home", "detail"))
        val flight = coordinator.resolveFlights(hostSize).single()

        // Frame 0: overlay runs before cached child layers flush -> both layers null -> marks missed.
        coordinator.markOverlayMissedFlight(flight)
        assertEquals(1, lowerInvalidations)
        assertEquals(1, upperInvalidations)
        // Endpoints must stay visible in place for Frame 0 instead of flashing blank.
        assertFalse(coordinator.shouldHideInPlace(upper, hostSize))
        assertFalse(coordinator.shouldHideInPlace(lower, hostSize))

        // Frame 1: overlay draws with recorded layers -> clears missed gate and re-invalidates endpoints to hide.
        coordinator.markOverlayDrewFlight(flight)
        assertEquals(2, lowerInvalidations)
        assertEquals(2, upperInvalidations)
        assertTrue(coordinator.shouldHideInPlace(upper, hostSize))
        assertTrue(coordinator.shouldHideInPlace(lower, hostSize))
    }

    @Test
    fun resolveFlightsCachesPerFrozenFlagAndInvalidatesOnMutations() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val lower = registerHandle(coordinator, "home", "hero", Rect(16f, 100f, 160f, 240f))
        val upper = registerHandle(coordinator, "detail", "hero", Rect(20f, 80f, 380f, 360f))
        val boundary = SharedTransitionBoundary("home", "detail")

        coordinator.updateActiveBoundary(boundary)

        // Same inputs return the exact cached list instance.
        val firstWithFrozen = coordinator.resolveFlights(hostSize, allowFrozenFallback = true)
        val secondWithFrozen = coordinator.resolveFlights(hostSize, allowFrozenFallback = true)
        assertSame(firstWithFrozen, secondWithFrozen)

        // Interleaving live-only queries (overlay during pop/gesture) must not thrash the other slot.
        val firstLiveOnly = coordinator.resolveFlights(hostSize, allowFrozenFallback = false)
        assertSame(firstWithFrozen, coordinator.resolveFlights(hostSize, allowFrozenFallback = true))
        assertSame(firstLiveOnly, coordinator.resolveFlights(hostSize, allowFrozenFallback = false))

        // Host size change recomputes.
        val resized = coordinator.resolveFlights(IntSize(500, 900), allowFrozenFallback = true)
        assertTrue(resized !== firstWithFrozen)

        // Bounds mutation invalidates cache.
        val beforeBoundsUpdate = coordinator.resolveFlights(hostSize, allowFrozenFallback = true)
        coordinator.updateBounds(upper, Rect(24f, 84f, 376f, 356f))
        val afterBoundsUpdate = coordinator.resolveFlights(hostSize, allowFrozenFallback = true)
        assertTrue(afterBoundsUpdate !== beforeBoundsUpdate)
        assertSame(afterBoundsUpdate, coordinator.resolveFlights(hostSize, allowFrozenFallback = true))

        // Config mutation invalidates cache.
        lower.enabled = false
        coordinator.updateConfig(lower)
        assertTrue(coordinator.resolveFlights(hostSize, allowFrozenFallback = true).isEmpty())

        // Settling clears cached flight references; re-enabling + reactivating recomputes cleanly.
        coordinator.updateActiveBoundary(null)
        lower.enabled = true
        coordinator.updateConfig(lower)
        coordinator.updateActiveBoundary(boundary)
        assertEquals(1, coordinator.resolveFlights(hostSize, allowFrozenFallback = true).size)
    }

    @Test
    fun clipBoundsFiltersScrolledOffItemsPressHitsAndFreezesClipRegion() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val viewportClip = SharedClipBoundsHandle(
            scopeKey = "list",
            shape = RectangleShape,
        ).apply {
            boundsInHost = Rect(0f, 88f, 400f, 900f)
        }
        val nestedRowClip = SharedClipBoundsHandle(
            scopeKey = "list",
            shape = RoundedCornerShape(12.dp),
        ).apply {
            boundsInHost = Rect(16f, 88f, 384f, 300f)
        }

        // Completely behind top bar (y = 20..80 < 88): must be excluded from flights & press hits.
        val scrolledOff = registerHandle(coordinator, "list", "hidden", Rect(20f, 20f, 140f, 80f)).apply {
            clipAncestors = listOf(viewportClip)
        }
        registerHandle(coordinator, "detail", "hidden", Rect(20f, 100f, 380f, 320f))

        // Partially under top bar (y = 60..160 overlaps y >= 88): eligible for flight; only exposed portion is hittable.
        val partial = registerHandle(coordinator, "list", "partial", Rect(20f, 60f, 160f, 160f)).apply {
            clipAncestors = listOf(nestedRowClip, viewportClip)
        }
        registerHandle(coordinator, "detail", "partial", Rect(20f, 100f, 380f, 320f))

        // Clicking inside top bar over scrolled-off or occluded area must not activate either card.
        assertTrue(coordinator.onHostPressDown("list", Offset(60f, 50f)).isEmpty())
        assertTrue(coordinator.onHostPressDown("list", Offset(60f, 70f)).isEmpty())

        // Clicking exposed area below top bar activates the partial card.
        val hit = coordinator.onHostPressDown("list", Offset(60f, 120f))
        assertEquals(listOf(partial), hit)
        coordinator.prepareTransition("list", "detail")
        coordinator.clearPressed(hit)
        coordinator.unregister(partial)

        coordinator.updateActiveBoundary(SharedTransitionBoundary("list", "detail"))
        val flights = coordinator.resolveFlights(hostSize)
        assertEquals(listOf<Any>("partial"), flights.map { it.sharedKey })
        // Nested clip intersection is preserved on the frozen snapshot.
        assertEquals(Rect(16f, 88f, 384f, 300f), flights.single().resolveStartClipRegion()?.bounds)
        assertEquals(RoundedCornerShape(12.dp), flights.single().resolveStartClipRegion()?.shape)
        assertFalse(coordinator.shouldHideInPlace(scrolledOff, hostSize))
    }

    @Test
    fun overlayPinsStayExcludedFromPresenceGateAndReclaimLayersAtRest() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        var upperPinInvalidations = 0
        val lowerPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "home", zIndex = 1f)
        val upperPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "detail", zIndex = 1f).apply {
            invalidateDraw = { upperPinInvalidations++ }
        }
        val lowZPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "detail", zIndex = 0.5f)
        coordinator.registerPin(lowerPin)
        coordinator.registerPin(upperPin)
        coordinator.registerPin(lowZPin)

        // Pins alone must never turn on host presence gates or allocate layers.
        assertFalse(coordinator.hasAnyParticipants())
        assertFalse(coordinator.hasParticipantsForBoundary("home", "detail"))

        val boundary = SharedTransitionBoundary("home", "detail")
        coordinator.updateActiveBoundary(boundary)
        assertTrue(coordinator.resolveActivePins(hostSize, boundary).isEmpty())
        assertFalse(coordinator.shouldRenderPinInOverlay(upperPin, hostSize))
        assertEquals(0, allocator.createdCount)

        // Once a real shared flight exists, pins activate sorted by zIndex (lower before upper on ties).
        registerHandle(coordinator, "home", "hero", Rect(16f, 100f, 160f, 240f))
        registerHandle(coordinator, "detail", "hero", Rect(20f, 80f, 380f, 360f))
        val activePins = coordinator.resolveActivePins(hostSize, boundary)
        assertEquals(listOf(lowZPin, lowerPin, upperPin), activePins)
        assertTrue(coordinator.shouldRenderPinInOverlay(upperPin, hostSize))

        val pinLayer = coordinator.acquirePinLayer(upperPin)
        assertNotNull(pinLayer)
        coordinator.markPinLayerRecorded(upperPin)
        assertEquals(1, allocator.createdCount)

        // Missed overlay frame keeps pin drawing in place until overlay draws it.
        coordinator.markOverlayMissedPin(upperPin)
        assertFalse(coordinator.shouldHidePinInPlace(upperPin, hostSize))
        assertEquals(1, upperPinInvalidations)
        coordinator.markOverlayDrewPin(upperPin)
        assertTrue(coordinator.shouldHidePinInPlace(upperPin, hostSize))
        assertEquals(2, upperPinInvalidations)

        // Settling immediately reclaims all pin layers.
        coordinator.updateActiveBoundary(null)
        assertNull(upperPin.layer)
        assertTrue(pinLayer.released)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun interpolatedClipBoundsExpandsSingleSidedViewportToFullHost() {
        val topBarClip = SharedClipRegion(
            bounds = Rect(0f, 88f, 400f, 900f),
            shape = RoundedCornerShape(16.dp),
        )
        assertNull(evaluateInterpolatedClipBounds(null, null, hostSize, 0.5f))

        assertEquals(Rect(0f, 88f, 400f, 900f), evaluateInterpolatedClipBounds(topBarClip, null, hostSize, 0f))
        assertEquals(Rect(0f, 44f, 400f, 900f), evaluateInterpolatedClipBounds(topBarClip, null, hostSize, 0.5f))
        assertEquals(Rect(0f, 0f, 400f, 900f), evaluateInterpolatedClipBounds(topBarClip, null, hostSize, 1f))

        // Matching clips on both sides stay locked throughout the flight.
        assertEquals(topBarClip.bounds, evaluateInterpolatedClipBounds(topBarClip, topBarClip, hostSize, 0.5f))
    }

    @Test
    fun hostPressDownPreRecordsSameEntryOverlayPinsAndReclaimsWhenIdle() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        var pinInvalidations = 0
        val card = registerHandle(coordinator, "home", "card", Rect(20f, 120f, 180f, 260f))
        val topBarPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "home", zIndex = 2f).apply {
            invalidateDraw = { pinInvalidations++ }
        }
        val otherEntryPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "detail", zIndex = 2f)
        coordinator.registerPin(topBarPin)
        coordinator.registerPin(otherEntryPin)

        // Pressing whitespace outside any shared element must not pre-record pins.
        assertTrue(coordinator.onHostPressDown("home", Offset(5f, 5f)).isEmpty())
        assertFalse(topBarPin.pressed)
        assertFalse(coordinator.shouldRecordPinLayer(topBarPin, hostSize))
        assertEquals(0, pinInvalidations)

        // Pressing a shared card pre-records same-entry pins while keeping them visible in place.
        val pressed = coordinator.onHostPressDown("home", Offset(60f, 160f))
        assertEquals(listOf(card), pressed)
        assertTrue(topBarPin.pressed)
        assertFalse(otherEntryPin.pressed)
        assertEquals(1, pinInvalidations)
        assertTrue(coordinator.shouldRecordPinLayer(topBarPin, hostSize))
        assertFalse(coordinator.shouldHidePinInPlace(topBarPin, hostSize))

        val preRecordedLayer = coordinator.acquirePinLayer(topBarPin)
        assertNotNull(preRecordedLayer)
        coordinator.markPinLayerRecorded(topBarPin)
        assertEquals(1, allocator.createdCount)

        // Releasing while idle (no navigation triggered) immediately reclaims the pre-recorded pin layer.
        coordinator.clearPressed(pressed)
        assertFalse(topBarPin.pressed)
        assertNull(topBarPin.layer)
        assertTrue(preRecordedLayer.released)
        assertEquals(1, allocator.releasedCount)

        // Releasing after activeBoundary is already installed keeps the pre-recorded pin layer alive.
        val pressedForPush = coordinator.onHostPressDown("home", Offset(60f, 160f))
        val pushPinLayer = coordinator.acquirePinLayer(topBarPin)!!
        coordinator.markPinLayerRecorded(topBarPin)
        registerHandle(coordinator, "detail", "card", Rect(20f, 80f, 380f, 360f))
        coordinator.updateActiveBoundary(SharedTransitionBoundary("home", "detail"))
        coordinator.clearPressed(pressedForPush)
        assertFalse(topBarPin.pressed)
        assertFalse(pushPinLayer.released)
        assertSame(pushPinLayer, topBarPin.usableLayer(allocator))

        coordinator.updateActiveBoundary(null)
        assertTrue(pushPinLayer.released)
    }

    @Test
    fun nestedPressDeduplicatesHandlesAndUnregisteringPressedHandleReleasesHeldPin() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        coordinator.registerActiveChildScope(parentScopeKey = "parent", slotId = "childSlot", childScopeKey = "child")

        var childInvalidations = 0
        val childCard = registerHandle(coordinator, "child", "card", Rect(20f, 120f, 180f, 260f)).apply {
            invalidateDraw = { childInvalidations++ }
        }
        val parentPin = SharedOverlayPinHandle<FakeLayer>(token = Any(), scopeKey = "parent", zIndex = 2f)
        coordinator.registerPin(parentPin)

        // Broadcasting across both parent and child scopes must deduplicate the nested child handle.
        val hits = coordinator.onHostPressDownAnyScope(listOf("parent", "child"), Offset(60f, 160f))
        assertEquals(listOf(childCard), hits)
        assertEquals(1, childInvalidations)
        assertTrue(parentPin.pressed)
        val pinLayer = assertNotNull(coordinator.acquirePinLayer(parentPin))
        coordinator.markPinLayerRecorded(parentPin)

        // Unregistering the pressed handle before clearPressed must immediately drop its pin hold.
        coordinator.unregister(childCard)
        assertFalse(parentPin.pressed)
        assertNull(parentPin.layer)
        assertTrue(pinLayer.released)
    }

    @Test
    fun perKeyRemeasureTrackingIncludesFrozenSnapshotsAndIsolatesUnrelatedBounds() {
        val allocator = TrackingAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val lowerElementNone = registerHandle(coordinator, "list", "element-none", Rect(0f, 0f, 80f, 80f))
            .apply { spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip) }
        val upperElementNone = registerHandle(coordinator, "detail", "element-none", Rect(0f, 0f, 200f, 200f))
            .apply { spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip) }

        val lowerScale = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = "list",
            sharedKey = "scale-card",
            boundsConfig = SharedBoundsConfig(
                spec = SharedBoundsSpec(contentTransition = SharedContentTransition.Skip),
            ),
        ).apply { boundsInHost = Rect(0f, 0f, 100f, 80f) }
        val upperScale = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = "detail",
            sharedKey = "scale-card",
            boundsConfig = SharedBoundsConfig(
                spec = SharedBoundsSpec(contentTransition = SharedContentTransition.Skip),
            ),
        ).apply { boundsInHost = Rect(0f, 0f, 300f, 240f) }

        val lowerRemeasure = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = "list",
            sharedKey = "remeasure-card",
            boundsConfig = SharedBoundsConfig(spec = SharedBoundsSpec.Remeasure),
        ).apply { boundsInHost = Rect(0f, 100f, 100f, 180f) }
        val upperRemeasure = SharedElementHandle<FakeLayer>(
            token = Any(),
            scopeKey = "detail",
            sharedKey = "remeasure-card",
            boundsConfig = SharedBoundsConfig(spec = SharedBoundsSpec.Default),
        ).apply { boundsInHost = Rect(0f, 260f, 300f, 460f) }

        coordinator.register(lowerScale)
        coordinator.register(upperScale)
        coordinator.register(lowerRemeasure)
        coordinator.register(upperRemeasure)
        coordinator.updateConfig(lowerElementNone)
        coordinator.updateConfig(upperElementNone)
        coordinator.prepareTransition("list", "detail")
        coordinator.updateActiveBoundary(SharedTransitionBoundary("list", "detail"), progressProvider = { 0.5f })

        // sharedElement + Skip skips upper capture, while SharedBoundsSpec(Skip) falls back to Fade and still records upper.
        assertTrue(coordinator.shouldRecordLayer(lowerElementNone, hostSize))
        assertFalse(coordinator.shouldRecordLayer(upperElementNone, hostSize))
        assertTrue(coordinator.shouldRecordLayer(lowerScale, hostSize))
        assertTrue(coordinator.shouldRecordLayer(upperScale, hostSize))
        assertNull(coordinator.evaluateActiveRemeasureSize(lowerScale, hostSize))

        // Unregistering live lowerRemeasure keeps remeasure active via its frozen snapshot until onScopeRemoved.
        coordinator.unregister(lowerRemeasure)
        assertNotNull(coordinator.evaluateActiveRemeasureSize(upperRemeasure, hostSize))

        // Removing the destination's frozen snapshot drops the frozen remeasure reference count to zero.
        coordinator.onScopeRemoved("detail")
        assertNull(coordinator.evaluateActiveRemeasureSize(upperRemeasure, hostSize))
    }
}
