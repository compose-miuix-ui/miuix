// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.CornerRadiiResolution
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedBoundsConfig
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedClipRegion
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedLayerAllocator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedOverlayPinHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionSession
import top.yukonga.miuix.kmp.sharedtransition.internal.evaluateInterpolatedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveInterpolatedCornerRadiiPx
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(InternalSharedTransitionApi::class)
class SharedTransitionCoordinatorTest {

    private class FakeLayer(val id: Int) {
        var released: Boolean = false
    }

    private class FakeAllocator : SharedLayerAllocator<FakeLayer> {
        private var nextId = 1
        var createdCount = 0
        var releasedCount = 0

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

    private val hostSize = IntSize(400, 800)

    @Test
    fun mergesNonDefaultLowerConfigWhenUpperUsesDefault() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val lowerSpec = SharedElementSpec(
            contentTransition = SharedContentTransition.crossfade(0.6f),
            boundsTransform = SharedBoundsTransform(arcBias = 0.4f),
        )
        val lower = SharedElementHandle<FakeLayer>(
            token = "lower",
            scopeKey = "pageA",
            sharedKey = "hero",
            zIndex = 3f,
            spec = lowerSpec,
        ).apply { boundsInHost = Rect(10f, 10f, 110f, 110f) }

        val upper = SharedElementHandle<FakeLayer>(
            token = "upper",
            scopeKey = "pageB",
            sharedKey = "hero",
            zIndex = 0f,
            spec = SharedElementSpec.Default,
        ).apply { boundsInHost = Rect(20f, 20f, 220f, 220f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("pageA", "pageB"))

        val flight = coordinator.resolveFlights(hostSize).single()
        assertEquals(3f, flight.zIndex)
        assertEquals(lowerSpec, flight.spec)

        // Explicit upper config overrides lower config.
        val upperSpec = SharedElementSpec(boundsTransform = SharedBoundsTransform(arcBias = -0.3f))
        upper.zIndex = 5f
        upper.spec = upperSpec
        coordinator.updateConfig(upper)

        val updated = coordinator.resolveFlights(hostSize).single()
        assertEquals(5f, updated.zIndex)
        assertEquals(upperSpec, updated.spec)
    }

    @Test
    fun nullContentTransitionSkipsUpperLayerRecording() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val lower = SharedElementHandle<FakeLayer>(
            token = "lower",
            scopeKey = "pageA",
            sharedKey = "hero",
            spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip),
        ).apply { boundsInHost = Rect(10f, 10f, 110f, 110f) }

        val upper = SharedElementHandle<FakeLayer>(
            token = "upper",
            scopeKey = "pageB",
            sharedKey = "hero",
            spec = SharedElementSpec.Default,
        ).apply { boundsInHost = Rect(20f, 20f, 220f, 220f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("pageA", "pageB"))

        val flight = coordinator.resolveFlights(hostSize).single()
        assertTrue(flight.skipsUpperCapture)
        assertTrue(coordinator.shouldRecordLayer(lower, hostSize))
        assertFalse(coordinator.shouldRecordLayer(upper, hostSize))
        assertTrue(coordinator.shouldHideInPlace(upper, hostSize))
    }

    @Test
    fun mergesLowerSharedBoundsSpecWhenUpperUsesDefault() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val lower = SharedElementHandle<FakeLayer>(
            token = "lower",
            scopeKey = "pageA",
            sharedKey = "card",
            boundsConfig = SharedBoundsConfig(
                containerColor = Color.Red,
                spec = SharedBoundsSpec.ContainerTransform,
            ),
        ).apply { boundsInHost = Rect(10f, 10f, 150f, 150f) }

        val upper = SharedElementHandle<FakeLayer>(
            token = "upper",
            scopeKey = "pageB",
            sharedKey = "card",
            boundsConfig = SharedBoundsConfig(
                containerColor = Color.Blue,
                spec = SharedBoundsSpec.Default,
            ),
        ).apply { boundsInHost = Rect(0f, 0f, 400f, 400f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("pageA", "pageB"))

        val flight = coordinator.resolveFlights(hostSize).single()
        assertEquals(SharedBoundsSpec.ContainerTransform, flight.boundsConfig?.spec)
        assertEquals(Color.Red, flight.resolveStartContainerColor())
        assertEquals(Color.Blue, flight.resolveEndContainerColor())
    }

    @Test
    fun singleEndedRoundedViewportClipInterpolatesBoundsAndCornerRadiiSmoothlyAcrossMidpoint() {
        val startClip = SharedClipRegion(
            bounds = Rect(0f, 80f, 400f, 800f),
            shape = RoundedCornerShape(16.dp),
        )
        val midBounds = assertNotNull(evaluateInterpolatedClipBounds(startClip, null, hostSize, 0.5f))
        assertEquals(Rect(0f, 40f, 400f, 800f), midBounds)

        val startOut = FloatArray(4)
        val endOut = FloatArray(4)
        val out = FloatArray(4)
        val resolution = resolveInterpolatedCornerRadiiPx(
            startShape = startClip.shape,
            endShape = RectangleShape,
            startSize = startClip.bounds.size,
            endSize = midBounds.size,
            boundsSize = midBounds.size,
            sizeFraction = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = Density(1f),
            startOut = startOut,
            endOut = endOut,
            out = out,
        )
        assertEquals(CornerRadiiResolution.Both, resolution)
        for (i in 0..3) {
            assertEquals(8f, out[i], absoluteTolerance = 1e-3f)
        }
    }

    @Test
    fun concurrentSessionsIsolateScopesAndReclaimOnlyIdleLayers() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val hA = SharedElementHandle<FakeLayer>("a", "pageA", "k1").apply { boundsInHost = Rect(0f, 0f, 100f, 100f) }
        val hB = SharedElementHandle<FakeLayer>("b", "pageB", "k1").apply { boundsInHost = Rect(10f, 10f, 200f, 200f) }
        val hDlg = SharedElementHandle<FakeLayer>("d", "dialog", "k2").apply { boundsInHost = Rect(20f, 20f, 180f, 180f) }
        val hB2 = SharedElementHandle<FakeLayer>("b2", "pageB", "k2").apply { boundsInHost = Rect(0f, 0f, 80f, 80f) }
        listOf(hA, hB, hB2, hDlg).forEach(coordinator::register)

        coordinator.upsertSession(
            SharedTransitionSession("nav", SharedTransitionBoundary("pageA", "pageB"), { 0.5f }),
        )
        coordinator.upsertSession(
            SharedTransitionSession("dlg", SharedTransitionBoundary("pageB", "dialog"), { 0.3f }),
        )

        assertTrue(coordinator.shouldRecordLayer(hA, hostSize))
        assertTrue(coordinator.shouldRecordLayer(hDlg, hostSize))
        coordinator.acquireRecordingLayer(hA)
        coordinator.acquireRecordingLayer(hDlg)
        coordinator.markLayerRecorded(hA)
        coordinator.markLayerRecorded(hDlg)

        // Ending dialog session reclaims dialog layer but keeps active nav session's layer alive.
        coordinator.removeSession("dlg")
        assertNull(hDlg.layer)
        assertNotNull(hA.layer)
        assertEquals(1, allocator.releasedCount)

        coordinator.removeSession("nav")
        assertNull(hA.layer)
        assertEquals(2, allocator.releasedCount)
    }

    @Test
    fun pressArbitrationPropagatesIntoBoundsContainerAndPins() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val container = SharedElementHandle<FakeLayer>(
            token = "card",
            scopeKey = "list",
            sharedKey = "cardKey",
            boundsConfig = SharedBoundsConfig(),
        ).apply { boundsInHost = Rect(0f, 0f, 200f, 200f) }
        val child = SharedElementHandle<FakeLayer>(
            token = "cover",
            scopeKey = "list",
            sharedKey = "coverKey",
        ).apply { boundsInHost = Rect(10f, 10f, 90f, 90f) }
        val pin = SharedOverlayPinHandle<FakeLayer>(
            token = "bar",
            scopeKey = "list",
            zIndex = 2f,
        )
        coordinator.register(container)
        coordinator.register(child)
        coordinator.registerPin(pin)

        assertTrue(coordinator.hasAnyParticipants())
        val hits = coordinator.onHostPressDown("list", Offset(150f, 150f))
        assertEquals(2, hits.size)
        assertTrue(container.pressed)
        assertTrue(child.pressed)
        assertTrue(pin.pressed)

        coordinator.clearPressed(hits)
        assertFalse(container.pressed)
        assertFalse(child.pressed)
        assertFalse(pin.pressed)
    }

    @Test
    fun boundsEasingAndSubRangeStayReversibleWithExactEndpoints() {
        val start = Rect(0f, 0f, 100f, 100f)
        val end = Rect(200f, 300f, 400f, 500f)
        val transform = SharedBoundsTransform(
            easing = androidx.compose.animation.core.Easing { t -> t * t },
            startFraction = 0.2f,
            endFraction = 0.8f,
        )

        val beforeWindow = evaluateSharedElementFrame(start, end, 0.1f, transform)
        val midWindow = evaluateSharedElementFrame(start, end, 0.5f, transform)
        val afterWindow = evaluateSharedElementFrame(start, end, 0.9f, transform)

        assertEquals(start, beforeWindow.bounds)
        assertEquals(0f, beforeWindow.sizeFraction)
        assertEquals(0.25f, midWindow.sizeFraction, 1e-4f)
        assertEquals(end, afterWindow.bounds)
        assertEquals(1f, afterWindow.sizeFraction)
    }

    @Test
    fun nestedChildPressReleasesParentScopePinAndLayerOnClear() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val parentPin = SharedOverlayPinHandle<FakeLayer>(
            token = "shellBar",
            scopeKey = "shell",
            zIndex = 2f,
        )
        val childHandle = SharedElementHandle<FakeLayer>(
            token = "tabCard",
            scopeKey = "tabChild",
            sharedKey = "hero",
        ).apply { boundsInHost = Rect(20f, 100f, 180f, 260f) }

        coordinator.registerPin(parentPin)
        coordinator.register(childHandle)
        coordinator.registerActiveChildScope(parentScopeKey = "shell", slotId = "innerNav", childScopeKey = "tabChild")

        val hits = coordinator.onHostPressDown("shell", Offset(100f, 180f))
        assertEquals(1, hits.size)
        assertTrue(childHandle.pressed)
        assertTrue(parentPin.pressed)
        assertNotNull(coordinator.acquirePinLayer(parentPin))

        // Even if the child detaches before pointer release, clearing hits must still release the parent pin.
        coordinator.unregister(childHandle)
        coordinator.clearPressed(hits)

        assertFalse(parentPin.pressed)
        assertNull(parentPin.layer)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun concurrentBoundariesDoNotThrashFlightAndPinCaches() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val hA = SharedElementHandle<FakeLayer>("a", "pageA", "k1").apply { boundsInHost = Rect(0f, 0f, 100f, 100f) }
        val hB = SharedElementHandle<FakeLayer>("b", "pageB", "k1").apply { boundsInHost = Rect(10f, 10f, 200f, 200f) }
        val hB2 = SharedElementHandle<FakeLayer>("b2", "pageB", "k2").apply { boundsInHost = Rect(0f, 0f, 80f, 80f) }
        val hDlg = SharedElementHandle<FakeLayer>("d", "dialog", "k2").apply { boundsInHost = Rect(20f, 20f, 180f, 180f) }
        val pinA = SharedOverlayPinHandle<FakeLayer>("pinA", "pageA", zIndex = 1f)
        val pinB = SharedOverlayPinHandle<FakeLayer>("pinB", "pageB", zIndex = 2f)
        listOf(hA, hB, hB2, hDlg).forEach(coordinator::register)
        coordinator.registerPin(pinA)
        coordinator.registerPin(pinB)

        val navBoundary = SharedTransitionBoundary("pageA", "pageB")
        val dlgBoundary = SharedTransitionBoundary("pageB", "dialog")

        val navFlights1 = coordinator.resolveFlights(hostSize, boundary = navBoundary, allowFrozenFallback = true)
        val dlgFlights1 = coordinator.resolveFlights(hostSize, boundary = dlgBoundary, allowFrozenFallback = true)
        val navFlights2 = coordinator.resolveFlights(hostSize, boundary = navBoundary, allowFrozenFallback = true)
        val dlgFlights2 = coordinator.resolveFlights(hostSize, boundary = dlgBoundary, allowFrozenFallback = true)

        assertSame(navFlights1, navFlights2)
        assertSame(dlgFlights1, dlgFlights2)

        val navPins1 = coordinator.resolveActivePins(hostSize, boundary = navBoundary, allowFrozenFallback = true)
        val dlgPins1 = coordinator.resolveActivePins(hostSize, boundary = dlgBoundary, allowFrozenFallback = true)
        val navPins2 = coordinator.resolveActivePins(hostSize, boundary = navBoundary, allowFrozenFallback = true)
        val dlgPins2 = coordinator.resolveActivePins(hostSize, boundary = dlgBoundary, allowFrozenFallback = true)

        assertSame(navPins1, navPins2)
        assertSame(dlgPins1, dlgPins2)

        // Mutating config invalidates cached lists across boundaries.
        hA.zIndex = 4f
        coordinator.updateConfig(hA)
        val navFlights3 = coordinator.resolveFlights(hostSize, boundary = navBoundary, allowFrozenFallback = true)
        assertNotSame(navFlights1, navFlights3)
        assertEquals(4f, navFlights3.single().zIndex)
    }

    @Test
    fun sharedBoundsProjectsFullMotionFieldsFromBoundsSpec() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val easing = androidx.compose.animation.core.Easing { t -> t * t }
        val customBoundsSpec = SharedBoundsSpec(
            boundsTransform = SharedBoundsTransform(
                arcBias = 0.35f,
                easing = easing,
                startFraction = 0.1f,
                endFraction = 0.7f,
            ),
        )

        val lower = SharedElementHandle<FakeLayer>(
            token = "lower",
            scopeKey = "pageA",
            sharedKey = "card",
            boundsConfig = SharedBoundsConfig(containerColor = Color.Red, spec = customBoundsSpec),
        ).apply { boundsInHost = Rect(0f, 0f, 100f, 100f) }

        val upper = SharedElementHandle<FakeLayer>(
            token = "upper",
            scopeKey = "pageB",
            sharedKey = "card",
            boundsConfig = SharedBoundsConfig(containerColor = Color.Blue, spec = SharedBoundsSpec.Default),
        ).apply { boundsInHost = Rect(50f, 50f, 300f, 300f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("pageA", "pageB"))

        val flight = coordinator.resolveFlights(hostSize).single()
        assertEquals(0.35f, flight.spec.boundsTransform.arcBias)
        assertSame(easing, flight.spec.boundsTransform.easing)
        assertEquals(0.1f, flight.spec.boundsTransform.startFraction)
        assertEquals(0.7f, flight.spec.boundsTransform.endFraction)
        assertEquals(1f, evaluateSharedElementFraction(0.75f, flight.spec.boundsTransform))
    }

    @Test
    fun extractsStandardCornerShapesRespectingRtlAndRejectsCutCornerShape() {
        val density = Density(1f)
        val size = Size(100f, 100f)
        val out = FloatArray(4)

        // CircleShape resolves to 50px on all four corners.
        assertTrue(extractInterpolatableCornerRadiiPx(CircleShape, size, LayoutDirection.Ltr, density, out))
        assertEquals(listOf(50f, 50f, 50f, 50f), out.toList())

        // RectangleShape resolves to 0px on all four corners.
        assertTrue(extractInterpolatableCornerRadiiPx(RectangleShape, size, LayoutDirection.Ltr, density, out))
        assertEquals(listOf(0f, 0f, 0f, 0f), out.toList())

        // RoundedCornerShape mirrors logical corners under RTL while AbsoluteRoundedCornerShape stays physical.
        val asymmetricLogical = RoundedCornerShape(topStart = 10.dp, topEnd = 20.dp, bottomEnd = 30.dp, bottomStart = 40.dp)
        assertTrue(extractInterpolatableCornerRadiiPx(asymmetricLogical, size, LayoutDirection.Rtl, density, out))
        assertEquals(listOf(20f, 10f, 40f, 30f), out.toList())

        val asymmetricAbsolute = AbsoluteRoundedCornerShape(topLeft = 10.dp, topRight = 20.dp, bottomRight = 30.dp, bottomLeft = 40.dp)
        assertTrue(extractInterpolatableCornerRadiiPx(asymmetricAbsolute, size, LayoutDirection.Rtl, density, out))
        assertEquals(listOf(10f, 20f, 30f, 40f), out.toList())

        // CutCornerShape is not rounded and must fall back to outline clipping.
        assertFalse(extractInterpolatableCornerRadiiPx(CutCornerShape(16.dp), size, LayoutDirection.Ltr, density, out))

        // RoundedCornerShape follows squircleEnabled while CircleShape and RectangleShape stay circular/square.
        assertEquals(SquircleDefaults.Extension, resolveCornerExtension(shape = RoundedCornerShape(16.dp), squircleEnabled = true))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(shape = RoundedCornerShape(16.dp), squircleEnabled = false))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(shape = CircleShape, squircleEnabled = true))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(shape = RectangleShape, squircleEnabled = true))
    }

    @Test
    fun debugOverlayVersionStaysSilentWithoutObserversAndTracksChangesWhenMounted() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val initialVersion = coordinator.debugOverlayVersion

        val handle = SharedElementHandle<FakeLayer>(
            token = "idle",
            scopeKey = "pageA",
            sharedKey = "hero",
        ).apply { boundsInHost = Rect(0f, 0f, 80f, 80f) }

        // Idle mutations must not bump debugOverlayVersion when no debug observer is attached.
        coordinator.register(handle)
        coordinator.updateBounds(handle, Rect(10f, 10f, 90f, 90f))
        coordinator.updateConfig(handle)
        coordinator.notifyClipBoundsChanged("pageA")
        assertFalse(coordinator.isDebugActive)
        assertEquals(initialVersion, coordinator.debugOverlayVersion)

        // With a debug observer attached, any structural, geometry, clip, or session change bumps the version.
        coordinator.onDebugOverlayMounted()
        assertTrue(coordinator.isDebugActive)
        var version = coordinator.debugOverlayVersion
        assertTrue(version > initialVersion)

        coordinator.updateBounds(handle, Rect(20f, 20f, 100f, 100f))
        assertTrue(coordinator.debugOverlayVersion > version)
        version = coordinator.debugOverlayVersion

        coordinator.notifyClipBoundsChanged("pageA")
        assertTrue(coordinator.debugOverlayVersion > version)
        version = coordinator.debugOverlayVersion

        coordinator.upsertHeldBoundary("hold", SharedTransitionBoundary("pageA", "pageB"))
        assertTrue(coordinator.debugOverlayVersion > version)
        version = coordinator.debugOverlayVersion

        coordinator.onDebugOverlayDisposed()
        assertFalse(coordinator.isDebugActive)
        coordinator.updateBounds(handle, Rect(30f, 30f, 110f, 110f))
        assertEquals(version, coordinator.debugOverlayVersion)
    }

    @Test
    fun allowFrozenFallbackFalsePreventsInPlaceHidingPinElevationAndCutouts() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val hostSize = IntSize(400, 800)

        val lower = SharedElementHandle<FakeLayer>("l", "pageA", "hero").apply {
            boundsInHost = Rect(20f, 20f, 120f, 120f)
        }
        val upper = SharedElementHandle<FakeLayer>("u", "pageB", "hero").apply {
            boundsInHost = Rect(60f, 160f, 260f, 360f)
        }
        val pin = SharedOverlayPinHandle<FakeLayer>("pin", "pageB")

        coordinator.register(lower)
        coordinator.prepareTransition("pageA", "pageB")
        coordinator.unregister(lower) // Only the frozen snapshot remains.
        coordinator.register(upper)
        coordinator.registerPin(pin)

        coordinator.upsertSession(
            SharedTransitionSession(
                sessionId = "no-frozen",
                boundary = SharedTransitionBoundary("pageA", "pageB"),
                progressProvider = { 0.5f },
                allowFrozenFallback = false,
            ),
        )

        assertTrue(coordinator.resolveFlights(hostSize).isEmpty())
        assertTrue(coordinator.resolveActivePins(hostSize).isEmpty())
        assertFalse(coordinator.shouldHideInPlace(upper, hostSize))
        assertFalse(coordinator.isKeyFlying("hero", hostSize))
        assertFalse(coordinator.shouldRenderPinInOverlay(pin, hostSize))
        assertTrue(coordinator.activeCutoutsForContainer("pageB", Rect(0f, 0f, 400f, 800f), hostSize).isEmpty())
    }

    @Test
    fun layerPoolReusesUnrecordedAliveLayerWithoutLeaking() {
        class ZeroSizeUnrecordedLayer {
            var released = false
            var recorded = false
        }
        var createdCount = 0
        val allocator = object : SharedLayerAllocator<ZeroSizeUnrecordedLayer> {
            override fun createLayer(): ZeroSizeUnrecordedLayer {
                createdCount++
                return ZeroSizeUnrecordedLayer()
            }

            override fun releaseLayer(layer: ZeroSizeUnrecordedLayer) {
                layer.released = true
            }

            override fun isUsable(layer: ZeroSizeUnrecordedLayer): Boolean = !layer.released && layer.recorded

            override fun isAlive(layer: ZeroSizeUnrecordedLayer): Boolean = !layer.released
        }
        val coordinator = SharedTransitionCoordinator(allocator)
        val handle = SharedElementHandle<ZeroSizeUnrecordedLayer>("h", "pageA", "hero")
        val pin = SharedOverlayPinHandle<ZeroSizeUnrecordedLayer>("p", "pageA")

        val first = coordinator.acquireRecordingLayer(handle)
        val second = coordinator.acquireRecordingLayer(handle)
        assertTrue(first === second)
        assertEquals(1, createdCount)

        val pinFirst = coordinator.acquirePinLayer(pin)
        val pinSecond = coordinator.acquirePinLayer(pin)
        assertTrue(pinFirst === pinSecond)
        assertEquals(2, createdCount)
    }

    @Test
    fun skipContentTransitionDoesNotSkipUpperCaptureWhenLowerCannotCapture() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val hostSize = IntSize(400, 800)

        val lower = SharedElementHandle<FakeLayer>(
            token = "l",
            scopeKey = "pageA",
            sharedKey = "hero",
            captureLayer = false,
            spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip),
        ).apply { boundsInHost = Rect(10f, 10f, 90f, 90f) }
        val upper = SharedElementHandle<FakeLayer>(
            token = "u",
            scopeKey = "pageB",
            sharedKey = "hero",
            captureLayer = true,
            spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip),
        ).apply { boundsInHost = Rect(20f, 120f, 220f, 320f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("pageA", "pageB"), progressProvider = { 0.5f })

        val flight = coordinator.resolveFlights(hostSize).single()
        assertFalse(flight.skipsUpperCapture)
        assertTrue(coordinator.shouldRecordLayer(upper, hostSize))
    }

    @Test
    fun concurrentSessionsIsolateScopeHidingCutoutsAndAllowFrozenFallbackUpdates() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val hostSize = IntSize(400, 800)

        val containerA = SharedElementHandle<FakeLayer>(
            token = "cA",
            scopeKey = "pageA",
            sharedKey = "card",
            nestingDepth = 0,
            boundsConfig = SharedBoundsConfig(),
        ).apply { boundsInHost = Rect(0f, 0f, 300f, 300f) }
        val containerB = SharedElementHandle<FakeLayer>(
            token = "cB",
            scopeKey = "pageB",
            sharedKey = "card",
            nestingDepth = 0,
            boundsConfig = SharedBoundsConfig(),
        ).apply { boundsInHost = Rect(0f, 0f, 300f, 300f) }
        val childA = SharedElementHandle<FakeLayer>(
            token = "kA",
            scopeKey = "pageA",
            sharedKey = "hero",
            nestingDepth = 1,
        ).apply { boundsInHost = Rect(20f, 20f, 100f, 100f) }
        val childB = SharedElementHandle<FakeLayer>(
            token = "kB",
            scopeKey = "pageB",
            sharedKey = "hero",
            nestingDepth = 1,
        ).apply { boundsInHost = Rect(20f, 20f, 100f, 100f) }
        val unrelatedC = SharedElementHandle<FakeLayer>(
            token = "kC",
            scopeKey = "pageC",
            sharedKey = "hero",
        ).apply { boundsInHost = Rect(20f, 20f, 100f, 100f) }

        coordinator.register(containerA)
        coordinator.register(containerB)
        coordinator.register(childA)
        coordinator.register(childB)
        coordinator.register(unrelatedC)

        val navSession = SharedTransitionSession(
            sessionId = "nav",
            boundary = SharedTransitionBoundary("pageA", "pageB"),
            progressProvider = { 0.5f },
            allowFrozenFallback = true,
        )
        val overlaySession = SharedTransitionSession(
            sessionId = "dialog",
            boundary = SharedTransitionBoundary("pageA", "dialog"),
            progressProvider = { 0.5f },
            allowFrozenFallback = true,
        )
        coordinator.upsertSession(navSession)
        coordinator.upsertSession(overlaySession)

        // Unrelated scope pageC with the same key must not be hidden by the pageA -> pageB flight.
        assertTrue(coordinator.isKeyHiddenInScope("hero", "pageA", hostSize))
        assertFalse(coordinator.isKeyHiddenInScope("hero", "pageC", hostSize))

        // Per-session cutout lookup prevents a concurrent dialog session from consuming nav cutouts.
        val navCutouts = coordinator.activeCutoutsForSession(
            session = navSession,
            scopeKey = "pageA",
            containerBoundsInHost = containerA.boundsInHost!!,
            hostSize = hostSize,
            excludeKey = "card",
            minNestingDepth = 1,
        )
        assertEquals(1, navCutouts.size)

        val beforeVersion = coordinator.activeFlightVersion
        coordinator.upsertSession(navSession.copy(allowFrozenFallback = false))
        assertTrue(coordinator.activeFlightVersion > beforeVersion)
    }

    @Test
    fun missedOverlayTokensIsolateSameKeyAcrossConcurrentSessions() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)
        val hostSize = IntSize(400, 800)

        val l1 = SharedElementHandle<FakeLayer>("l1", "s1L", "sameKey").apply { boundsInHost = Rect(0f, 0f, 80f, 80f) }
        val u1 = SharedElementHandle<FakeLayer>("u1", "s1U", "sameKey").apply { boundsInHost = Rect(10f, 10f, 90f, 90f) }
        val l2 = SharedElementHandle<FakeLayer>("l2", "s2L", "sameKey").apply { boundsInHost = Rect(0f, 0f, 80f, 80f) }
        val u2 = SharedElementHandle<FakeLayer>("u2", "s2U", "sameKey").apply { boundsInHost = Rect(10f, 10f, 90f, 90f) }
        coordinator.register(l1)
        coordinator.register(u1)
        coordinator.register(l2)
        coordinator.register(u2)
        coordinator.onOverlayMounted()

        val s1 = SharedTransitionSession("s1", SharedTransitionBoundary("s1L", "s1U"), { 0.5f })
        val s2 = SharedTransitionSession("s2", SharedTransitionBoundary("s2L", "s2U"), { 0.5f })
        coordinator.upsertSession(s1)
        coordinator.upsertSession(s2)

        val f1 = coordinator.resolveFlights(hostSize, boundary = s1.boundary).single()
        val f2 = coordinator.resolveFlights(hostSize, boundary = s2.boundary).single()

        // A miss in session 2 must not unhide session 1, nor may session 1 drawing clear session 2's miss.
        coordinator.markOverlayMissedFlight(f2)
        assertFalse(coordinator.shouldHideInPlace(u2, hostSize))
        assertTrue(coordinator.shouldHideInPlace(u1, hostSize))

        coordinator.markOverlayDrewFlight(f1)
        assertFalse(coordinator.shouldHideInPlace(u2, hostSize))
        assertTrue(coordinator.shouldHideInPlace(u1, hostSize))
    }

    @Test
    fun releaseFrozenLayersFreesLayersWhilePreservingSourceToken() {
        val allocator = FakeAllocator()
        val coordinator = SharedTransitionCoordinator(allocator)

        val item1 = SharedElementHandle<FakeLayer>("item1", "pageA", "card").apply {
            boundsInHost = Rect(0f, 0f, 100f, 100f)
        }
        val item2 = SharedElementHandle<FakeLayer>("item2", "pageA", "card").apply {
            boundsInHost = Rect(0f, 120f, 100f, 220f)
        }
        val detail = SharedElementHandle<FakeLayer>("detail", "pageB", "card").apply {
            boundsInHost = Rect(20f, 20f, 220f, 220f)
        }
        coordinator.register(item1)
        coordinator.register(item2)
        coordinator.register(detail)

        // Press item2 so it records a pre-captured layer and wins duplicate-key arbitration.
        coordinator.setPressed(item2, true)
        val sourceLayer = assertNotNull(coordinator.acquireRecordingLayer(item2))
        coordinator.markLayerRecorded(item2)
        coordinator.prepareTransition("pageA", "pageB")
        coordinator.setPressed(item2, false)

        // Start and then settle a forward push session.
        val pushSession = SharedTransitionSession("nav", SharedTransitionBoundary("pageA", "pageB"), { 0.5f }, allowFrozenFallback = true)
        coordinator.upsertSession(pushSession)
        coordinator.removeSession("nav")
        // Before releaseFrozenLayers, the frozen snapshot still retains sourceLayer.
        assertFalse(sourceLayer.released)

        // Releasing frozen layers frees sourceLayer immediately while keeping sourceToken for pop matching.
        coordinator.releaseFrozenLayers("pageB")
        assertTrue(sourceLayer.released)
        assertEquals(1, allocator.releasedCount)

        // Even if item1 later receives a newer activation timestamp, pop with allowFrozenFallback = false
        // still routes back to item2 via the retained frozen sourceToken.
        coordinator.setPressed(item1, true)
        coordinator.setPressed(item1, false)
        val popFlight = coordinator.resolveFlights(
            hostSize = hostSize,
            boundary = SharedTransitionBoundary("pageA", "pageB"),
            allowFrozenFallback = false,
        ).single()
        assertSame(item2, popFlight.lowerHandle)
    }
}
