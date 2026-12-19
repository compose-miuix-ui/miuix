// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionScope
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class SharedTransitionHostTest {

    @Test
    fun idleHostWithoutParticipantsShortCircuits() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        setContent {
            hostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                modifier = Modifier.size(300.dp, 400.dp),
                state = hostState,
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color.White))
            }
        }
        waitForIdle()
        assertFalse(hostState.coordinator.hasAnyParticipants())
        assertTrue(hostState.coordinator.activeSessions.isEmpty())
    }

    @Test
    fun dualCoordinateScopeResolvesRestingBoundsAcrossOffsetPanel() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showPopup by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            hostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                modifier = Modifier.size(300.dp, 400.dp),
                state = hostState,
            ) {
                val baseScope = LocalSharedTransitionScope.current!!
                val popupScopeKey = remember { "popup" }
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(60.dp)
                            .sharedElement(key = "badge")
                            .background(Color.Red),
                    )

                    if (showPopup) {
                        val popupScope = remember(baseScope) {
                            SharedTransitionScope(
                                scopeKey = popupScopeKey,
                                readHostSize = { baseScope.hostSize },
                                readHostCoordinates = { baseScope.hostCoordinates },
                                parentScope = baseScope,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .onPlaced { popupScope.outerRestingCoords = it }
                                .onPlaced { popupScope.contentRootCoords = it },
                        ) {
                            CompositionLocalProvider(LocalSharedTransitionScope provides popupScope) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .sharedElement(key = "badge")
                                        .background(Color.Blue),
                                )
                            }
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "popupSession",
                            lowerScopeKey = baseScope.scopeKey,
                            upperScopeKey = popupScopeKey,
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        assertTrue(hostState.coordinator.hasAnyParticipants())

        showPopup = true
        progress = 0.5f
        waitForIdle()

        val flights = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(300, 400),
            boundary = hostState.coordinator.activeBoundary,
        )
        assertEquals(1, flights.size)
        val endBounds = flights.single().upperHandle.boundsInHost
        assertNotNull(endBounds)
        // Centered 120dp box inside 300x400 host must not collapse to (0, 0).
        assertTrue(endBounds.left > 0f && endBounds.top > 0f, "Expected centered host bounds, got $endBounds")
    }

    @Test
    fun publicScopeBoxResolvesRestingBoundsAcrossTransformedContent() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            hostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                modifier = Modifier.size(300.dp, 400.dp),
                state = hostState,
            ) {
                SharedTransitionScopeBox(
                    scopeKey = "base",
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(60.dp)
                            .sharedElement(key = "card")
                            .background(Color.Red),
                    )
                }

                if (showOverlay) {
                    SharedTransitionScopeBox(
                        scopeKey = "overlay",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(140.dp),
                        contentModifier = Modifier.fillMaxSize(),
                        entryAlpha = { progress },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedElement(key = "card")
                                .background(Color.Blue),
                        )
                    }
                    BindSharedTransition(
                        active = progress in 0.01f..0.99f,
                        sessionId = "publicSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { progress },
                    )
                }
            }
        }

        waitForIdle()
        showOverlay = true
        progress = 0.5f
        waitForIdle()

        val flights = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(300, 400),
            boundary = hostState.coordinator.activeBoundary,
        )
        assertEquals(1, flights.size)
        val endBounds = flights.single().upperHandle.boundsInHost
        assertNotNull(endBounds)
        assertTrue(endBounds.left > 0f && endBounds.top > 0f, "Expected centered bounds, got $endBounds")
    }

    @Test
    fun scopeBoxPropagatesMinConstraintsSoChildAlignmentWorks() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            hostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                modifier = Modifier.size(300.dp, 400.dp),
                state = hostState,
            ) {
                SharedTransitionScopeBox(
                    scopeKey = "base",
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(60.dp)
                            .sharedElement(key = "bottom-card")
                            .background(Color.Red),
                    )
                }

                if (showOverlay) {
                    SharedTransitionScopeBox(
                        scopeKey = "overlay",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(100.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedElement(key = "bottom-card")
                                .background(Color.Blue),
                        )
                    }
                    BindSharedTransition(
                        active = progress in 0.01f..0.99f,
                        sessionId = "alignSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { progress },
                    )
                }
            }
        }

        waitForIdle()
        showOverlay = true
        progress = 0.5f
        waitForIdle()

        val flights = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(300, 400),
            boundary = hostState.coordinator.activeBoundary,
        )
        assertEquals(1, flights.size)
        val startBounds = assertNotNull(flights.single().lowerHandle?.boundsInHost)
        // BottomStart 60dp box inside 400dp tall host must stay anchored near the bottom, not collapse to top-start.
        assertTrue(startBounds.top > 250f, "Expected BottomStart alignment near bottom, got $startBounds")
    }

    @Test
    fun standaloneHostFrameZeroNeverFlashesDestinationAtRest() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var overlayMounted by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .size(60.dp)
                                .sharedBounds(key = "card", containerColor = Color.Red)
                                .background(Color.Red),
                        )
                    }

                    if (overlayMounted) {
                        SharedTransitionScopeBox(
                            scopeKey = "overlay",
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(120.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedBounds(key = "card", containerColor = Color.Blue)
                                    .background(Color.Blue),
                            )
                        }
                        BindSharedTransition(
                            active = progress < 0.999f,
                            sessionId = "frameZeroSession",
                            lowerScopeKey = "base",
                            upperScopeKey = "overlay",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        mainClock.autoAdvance = false
        runOnIdle {
            hostState.prepareTransition("base", "overlay")
            overlayMounted = true
            progress = 0f
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        // Top-end destination (around x=240, y=60) must remain white background on Frame 0, not flash blue.
        val destCenter = pixels[240, 60]
        assertTrue(
            destCenter.blue < 0.2f || (destCenter.red > 0.8f && destCenter.green > 0.8f),
            "Destination card flashed at TopEnd on Frame 0: $destCenter",
        )
        mainClock.autoAdvance = true
    }

    @Test
    fun nullContentTransitionFliesSourceLayerOnlyWithoutCapturingUpper() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(100.dp)
                                .sharedElement(
                                    key = "same-card",
                                    spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip),
                                )
                                .background(Color.Red),
                        )
                    }

                    if (showOverlay) {
                        SharedTransitionScopeBox(
                            scopeKey = "overlay",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(140.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedElement(
                                        key = "same-card",
                                        spec = SharedElementSpec(contentTransition = SharedContentTransition.Skip),
                                    )
                                    .background(Color.Blue),
                            )
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "nullTransitionSession",
                            lowerScopeKey = "base",
                            upperScopeKey = "overlay",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        showOverlay = true
        progress = 0.9f
        waitForIdle()

        val flight = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(300, 300),
            boundary = hostState.coordinator.activeBoundary,
        ).single()
        assertTrue(flight.skipsUpperCapture)
        assertFalse(flight.upperHandle.hasRecorded, "Upper handle must not record a layer when contentTransition == SharedContentTransition.Skip")

        val pixels = onRoot().captureToImage().toPixelMap()
        // At progress = 0.9f the flying rect is near BottomEnd (around x=220, y=220) and must show pure red source.
        val sample = pixels[220, 220]
        assertTrue(
            sample.red > 0.8f && sample.blue < 0.2f,
            "Expected pure red source layer at progress=0.9f when contentTransition == SharedContentTransition.Skip, got $sample",
        )
    }

    @Test
    fun viewportClipFollowsSpecSubRangeWithoutClippingEarlyArrival() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)
        val earlyArrivalSpec = SharedElementSpec(
            boundsTransform = SharedBoundsTransform(
                startFraction = 0f,
                endFraction = 0.5f,
            ),
        )

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Source list clipped below a 120dp top bar; source element starts near bottom.
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedClipBounds(clipPadding = PaddingValues(top = 120.dp)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 20.dp, y = 200.dp)
                                    .size(60.dp)
                                    .sharedElement(key = "hero", spec = earlyArrivalSpec)
                                    .background(Color.Red),
                            )
                        }
                    }

                    if (showOverlay) {
                        SharedTransitionScopeBox(
                            scopeKey = "overlay",
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            // Unclipped destination lands inside the top 120dp band (y = 20..80).
                            Box(
                                modifier = Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(60.dp)
                                    .sharedElement(key = "hero", spec = earlyArrivalSpec)
                                    .background(Color.Blue),
                            )
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "earlyClipSession",
                            lowerScopeKey = "base",
                            upperScopeKey = "overlay",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        showOverlay = true
        // At progress = 0.5f the element has already reached sizeFraction = 1f (y = 20..80).
        // Viewport clip must also have expanded to top = 0 so the upper half (y = 35) is not clipped.
        progress = 0.5f
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        val upperHalfSample = pixels[50, 35]
        assertTrue(
            upperHalfSample.blue > 0.8f && upperHalfSample.red < 0.2f,
            "Expected unclipped blue destination at (50, 35) when boundsTransform.endFraction=0.5f at progress=0.5f, got $upperHalfSample",
        )
    }

    @Test
    fun circleShapeToRectangleShapeMorphsCornersContinuouslyAcrossMidpoint() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = 100.dp, y = 100.dp)
                                .size(100.dp)
                                .sharedElement(key = "avatar", shape = CircleShape)
                                .background(Color.Red),
                        )
                    }

                    if (showOverlay) {
                        SharedTransitionScopeBox(
                            scopeKey = "overlay",
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 100.dp, y = 100.dp)
                                    .size(100.dp)
                                    .sharedElement(key = "avatar", shape = RectangleShape)
                                    .background(Color.Blue),
                            )
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "shapeMorphSession",
                            lowerScopeKey = "base",
                            upperScopeKey = "overlay",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        showOverlay = true

        // At progress = 0.25f, interpolated radius is 37.5px (not 50px):
        // (112, 112) is outside a 50px circle (dist 53.7px) but inside a 37.5px rounded corner (dist 36.1px).
        progress = 0.25f
        waitForIdle()
        val earlyPixels = onRoot().captureToImage().toPixelMap()
        val earlyInnerCorner = earlyPixels[112, 112]
        assertTrue(
            earlyInnerCorner.green < 0.3f,
            "Expected morphed fill at (112, 112) at progress=0.25f instead of discrete CircleShape snap, got $earlyInnerCorner",
        )

        // At progress = 0.75f, interpolated radius is 12.5px (not 0px):
        // (102, 102) is outside a 12.5px rounded corner (dist 14.85px) and must stay white background.
        progress = 0.75f
        waitForIdle()
        val latePixels = onRoot().captureToImage().toPixelMap()
        val lateOuterCorner = latePixels[102, 102]
        assertTrue(
            lateOuterCorner.red > 0.8f && lateOuterCorner.green > 0.8f && lateOuterCorner.blue > 0.8f,
            "Expected rounded corner background at (102, 102) at progress=0.75f instead of discrete RectangleShape snap, got $lateOuterCorner",
        )
    }

    @Test
    fun dynamicallyInsertedAndRemovedSharedClipBoundsTakesEffectWithoutChildRelayout() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var attachClip by mutableStateOf(false)
        var showOverlay by mutableStateOf(false)
        var progress by mutableFloatStateOf(0f)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(300.dp, 300.dp).background(Color.White),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (attachClip) {
                                        Modifier.sharedClipBounds(clipPadding = PaddingValues(top = 120.dp))
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(width = 80.dp, height = 160.dp)
                                    .sharedElement(key = "dynamic-clip")
                                    .background(Color.Red),
                            )
                        }
                    }

                    if (showOverlay) {
                        SharedTransitionScopeBox(
                            scopeKey = "overlay",
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (attachClip) {
                                            Modifier.sharedClipBounds(clipPadding = PaddingValues(top = 120.dp))
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 20.dp, y = 20.dp)
                                        .size(width = 80.dp, height = 160.dp)
                                        .sharedElement(key = "dynamic-clip")
                                        .background(Color.Blue),
                                )
                            }
                        }
                        BindSharedTransition(
                            active = progress in 0.01f..0.99f,
                            sessionId = "dynamicClipSession",
                            lowerScopeKey = "base",
                            upperScopeKey = "overlay",
                            progressProvider = { progress },
                        )
                    }
                }
            }
        }

        waitForIdle()
        showOverlay = true
        progress = 0.5f
        waitForIdle()

        // Without sharedClipBounds attached, (60, 60) draws the blue flying destination.
        val unclippedTop = onRoot().captureToImage().toPixelMap()[60, 60]
        assertTrue(unclippedTop.blue > 0.8f, "Expected unclipped blue at (60, 60), got $unclippedTop")

        // Dynamically insert sharedClipBounds above already-mounted children without moving children.
        attachClip = true
        waitForIdle()
        val clippedPixels = onRoot().captureToImage().toPixelMap()
        val clippedTop = clippedPixels[60, 60]
        val clippedBottom = clippedPixels[60, 150]
        assertTrue(
            clippedTop.red > 0.8f && clippedTop.green > 0.8f && clippedTop.blue > 0.8f,
            "Expected white clipped region at (60, 60) immediately after inserting sharedClipBounds, got $clippedTop",
        )
        assertTrue(
            clippedBottom.blue > 0.8f && clippedBottom.red < 0.2f,
            "Expected unclipped blue below 120dp at (60, 150), got $clippedBottom",
        )

        // Dynamically remove sharedClipBounds and verify ancestors clear immediately.
        attachClip = false
        waitForIdle()
        val restoredTop = onRoot().captureToImage().toPixelMap()[60, 60]
        assertTrue(
            restoredTop.blue > 0.8f && restoredTop.red < 0.2f,
            "Expected blue restored at (60, 60) immediately after removing sharedClipBounds, got $restoredTop",
        )
        val flight = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(300, 300),
            boundary = hostState.coordinator.activeBoundary,
        ).single()
        assertTrue(flight.upperHandle.clipAncestors.isEmpty(), "Expected clipAncestors cleared after detachment")
    }

    @Test
    fun pressModifierHoldsPreRecordedLayerAcrossTwoTapFramesAndCancelsImmediatelyOnScroll() = runComposeUiTest {
        mainClock.autoAdvance = false
        lateinit var hostState: SharedTransitionHostState

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp, 200.dp),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "list",
                        modifier = Modifier
                            .fillMaxSize()
                            .scrollable(
                                state = rememberScrollableState { delta -> delta },
                                orientation = Orientation.Vertical,
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .testTag("press-card")
                                .sharedElement(key = "press-key")
                                .background(Color.Red),
                        )
                    }
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val handle = hostState.coordinator.run {
            var captured: top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle<*>? = null
            forEachLiveHandle { captured = it }
            assertNotNull(captured)
        }

        // 1. Tap down -> up: pre-recorded layer stays alive across the first post-up frame, then releases after 2 frames.
        onNodeWithTag("press-card").performTouchInput { down(Offset(40f, 40f)) }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertTrue(handle.pressed)
        assertNotNull(handle.layer)

        onNodeWithTag("press-card").performTouchInput { up() }
        mainClock.advanceTimeByFrame()
        assertTrue(handle.pressed, "Expected pressed layer kept alive on frame 1 after tap up")
        repeat(3) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }
        assertFalse(handle.pressed)
        assertNull(handle.layer, "Expected idle pre-recorded layer reclaimed after 2-frame hold")

        // 2. Press down then drag past touch slop in scrollable container: cancels pre-recording immediately before up().
        onNodeWithTag("press-card").performTouchInput { down(Offset(40f, 80f)) }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertTrue(handle.pressed)

        onNodeWithTag("press-card").performTouchInput {
            moveBy(Offset(0f, -40f))
            moveBy(Offset(0f, -40f))
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertFalse(handle.pressed, "Expected scroll consumption to cancel press pre-recording before pointer up")
        assertNull(handle.layer)
        onNodeWithTag("press-card").performTouchInput { up() }
        mainClock.advanceTimeByFrame()
        waitForIdle()
    }

    @Test
    fun sharedBoundsPreservesContainerColorInUnclippedCompositeAndRunsDecoratorsOnSingleEndpoint() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var mountSource by mutableStateOf(true)
        var decoratorInvocations = 0
        val unclippedCustom = object : SharedContentTransition {
            override val clipExternally: Boolean get() = false

            override fun androidx.compose.ui.graphics.drawscope.DrawScope.drawContent(scope: SharedContentScope) {
                scope.withCompositeLayer(clipToSilhouette = false, configure = {}) {
                    // Draw nothing over the background so containerColor must show through.
                }
            }
        }
        var activeSpec by mutableStateOf(SharedBoundsSpec(contentTransition = unclippedCustom))

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp, 200.dp).background(Color.Black),
                    state = hostState,
                ) {
                    if (mountSource) {
                        SharedTransitionScopeBox(scopeKey = "base", modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .sharedBounds(key = "box", containerColor = Color.Green, spec = activeSpec),
                            )
                        }
                    }
                    SharedTransitionScopeBox(scopeKey = "overlay", modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .sharedBounds(key = "box", containerColor = Color.Green, spec = activeSpec),
                        )
                    }
                    BindSharedTransition(
                        active = true,
                        sessionId = "boundsCompositeSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { 0.5f },
                    )
                }
            }
        }
        waitForIdle()

        // 1. Dual-endpoint custom !clipExternally with clipToSilhouette = false still paints containerColor (Green).
        val centerPixel = onRoot().captureToImage().toPixelMap()[40, 40]
        assertTrue(centerPixel.green > 0.8f && centerPixel.red < 0.2f, "Expected Green containerColor preserved, got $centerPixel")

        // 2. Single-endpoint (frozen snapshot + unmounted live source cleared) still executes outer .withRenderEffect decorator.
        runOnIdle {
            hostState.prepareTransition("base", "overlay")
            mountSource = false
            activeSpec = SharedBoundsSpec(
                contentTransition = SharedContentTransition.flip().withRenderEffect {
                    decoratorInvocations++
                    null
                },
            )
        }
        waitForIdle()
        onRoot().captureToImage()
        assertTrue(decoratorInvocations > 0, "Expected outer decorator to execute even when only one endpoint layer is live")
    }

    @Test
    fun sharedElementRotateQuarterTurnLandsPixelExactOnTransposedTarget() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var progress by mutableFloatStateOf(0.5f)
        val rotateSpec = SharedElementSpec(
            contentTransition = SharedContentTransition.crossfade(0.15f, 0.85f).withRotate(
                direction = SharedContentTransition.RotateDirection.Clockwise,
                quarterTurns = 1,
            ),
        )

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp).background(Color.Black),
                    state = hostState,
                ) {
                    // Portrait 60x120 centered at (100, 100): occupies x=[70,130], y=[40,160].
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 60.dp, height = 120.dp)
                                .sharedElement(key = "card", spec = rotateSpec)
                                .background(Color.Red),
                        )
                    }
                    // Landscape 120x60 centered at (100, 100): occupies x=[40,160], y=[70,130], top=Green bottom=Blue.
                    SharedTransitionScopeBox(
                        scopeKey = "overlay",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 120.dp, height = 60.dp)
                                .sharedElement(key = "card", spec = rotateSpec),
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .size(width = 120.dp, height = 30.dp)
                                    .background(Color.Green),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(width = 120.dp, height = 30.dp)
                                    .background(Color.Blue),
                            )
                        }
                    }
                    BindSharedTransition(
                        active = true,
                        sessionId = "rotateQuarterTurnSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { progress },
                    )
                }
            }
        }

        waitForIdle()
        // At progress=0.5, the 60x120 card is rotated +45° around (100, 100): its long axis reaches
        // (100 + 42, 100 - 42) = (142, 58), outside both the axis-aligned 60x120 and 120x60 rects.
        val midPixels = onRoot().captureToImage().toPixelMap()
        val rotatedCorner = midPixels[135, 65]
        assertTrue(
            rotatedCorner.red > 0.1f || rotatedCorner.green > 0.1f || rotatedCorner.blue > 0.1f,
            "Expected +45° rotated card to paint diagonal point (135, 65) without axis-aligned clipping, got $rotatedCorner",
        )

        // Near settle (progress=0.99), +90° rotation + -90° pre-rotated target must align upright:
        // top half (x=100, y=80) = Green, bottom half (x=100, y=120) = Blue, outside landscape (x=100, y=50) = Black.
        runOnIdle { progress = 0.99f }
        waitForIdle()
        val endPixels = onRoot().captureToImage().toPixelMap()
        val topHalf = endPixels[100, 80]
        val bottomHalf = endPixels[100, 120]
        val outsideTop = endPixels[100, 50]
        assertTrue(topHalf.green > 0.8f && topHalf.blue < 0.2f && topHalf.red < 0.2f, "Expected upright Green top half, got $topHalf")
        assertTrue(bottomHalf.blue > 0.8f && bottomHalf.green < 0.2f && bottomHalf.red < 0.2f, "Expected upright Blue bottom half, got $bottomHalf")
        assertTrue(outsideTop.red < 0.1f && outsideTop.green < 0.1f && outsideTop.blue < 0.1f, "Expected Black outside settled 120x60 bounds, got $outsideTop")
    }

    @Test
    fun obliqueFlipWithPivotComposedWithRotateAndEasingLandsUpright() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var progress by mutableFloatStateOf(0.99f)
        val combinedSpec = SharedElementSpec(
            contentTransition = SharedContentTransition.flip(
                axisAngleDegrees = 45f,
                direction = SharedContentTransition.FlipDirection.Reverse,
                pivot = TransformOrigin(0f, 0.5f),
                halfTurns = 1,
            ).withRotate(
                direction = SharedContentTransition.RotateDirection.CounterClockwise,
                quarterTurns = 1,
            ).withEasing(FastOutSlowInEasing),
        )

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp).background(Color.Black),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 60.dp, height = 120.dp)
                                .sharedElement(key = "combo-card", spec = combinedSpec)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox(
                        scopeKey = "overlay",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 120.dp, height = 60.dp)
                                .sharedElement(key = "combo-card", spec = combinedSpec),
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .size(width = 120.dp, height = 30.dp)
                                    .background(Color.Green),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(width = 120.dp, height = 30.dp)
                                    .background(Color.Blue),
                            )
                        }
                    }
                    BindSharedTransition(
                        active = true,
                        sessionId = "obliqueFlipRotateSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { progress },
                    )
                }
            }
        }

        waitForIdle()
        val endPixels = onRoot().captureToImage().toPixelMap()
        val topHalf = endPixels[100, 80]
        val bottomHalf = endPixels[100, 120]
        val outsideTop = endPixels[100, 50]
        assertTrue(topHalf.green > 0.8f && topHalf.blue < 0.2f && topHalf.red < 0.2f, "Expected upright Green top half, got $topHalf")
        assertTrue(bottomHalf.blue > 0.8f && bottomHalf.green < 0.2f && bottomHalf.red < 0.2f, "Expected upright Blue bottom half, got $bottomHalf")
        assertTrue(outsideTop.red < 0.1f && outsideTop.green < 0.1f && outsideTop.blue < 0.1f, "Expected Black outside 120x60 bounds, got $outsideTop")

        // At start (progress=0.01), source card (Red, 60x120) must be upright at (100, 50).
        runOnIdle { progress = 0.01f }
        waitForIdle()
        val startPixels = onRoot().captureToImage().toPixelMap()
        val sourceTop = startPixels[100, 55]
        assertTrue(sourceTop.red > 0.8f && sourceTop.green < 0.2f && sourceTop.blue < 0.2f, "Expected upright Red source near start, got $sourceTop")
    }

    @Test
    fun skipWithRotateSkipsTargetCaptureAndRotatesSourceLayer() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var progress by mutableFloatStateOf(0.5f)
        val noneRotateSpec = SharedElementSpec(
            contentTransition = SharedContentTransition.Skip.withRotate(
                direction = SharedContentTransition.RotateDirection.Clockwise,
                quarterTurns = 1,
            ),
        )

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp).background(Color.Black),
                    state = hostState,
                ) {
                    SharedTransitionScopeBox(
                        scopeKey = "base",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 60.dp, height = 120.dp)
                                .sharedElement(key = "none-rot", spec = noneRotateSpec)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox(
                        scopeKey = "overlay",
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 120.dp, height = 60.dp)
                                .sharedElement(key = "none-rot", spec = noneRotateSpec)
                                .background(Color.Blue),
                        )
                    }
                    BindSharedTransition(
                        active = true,
                        sessionId = "noneRotateSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { progress },
                    )
                }
            }
        }

        waitForIdle()
        val flight = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(200, 200),
            boundary = hostState.coordinator.activeBoundary,
        ).single()
        assertTrue(flight.skipsUpperCapture)
        assertFalse(flight.upperHandle.hasRecorded, "Upper handle must not record a layer for Skip.withRotate()")

        // At progress=0.5, the +45° rotated Red source must reach diagonal (135, 65) without clipping.
        val midPixels = onRoot().captureToImage().toPixelMap()
        val diagonal = midPixels[135, 65]
        assertTrue(diagonal.red > 0.8f && diagonal.blue < 0.2f, "Expected +45° rotated Red source at (135, 65), got $diagonal")

        // Near settle (progress=0.99), transposed Red source fills 120x60 landscape bounds cleanly.
        runOnIdle { progress = 0.99f }
        waitForIdle()
        val endPixels = onRoot().captureToImage().toPixelMap()
        val landscapeLeft = endPixels[55, 100]
        val outsideTop = endPixels[100, 50]
        assertTrue(landscapeLeft.red > 0.8f && landscapeLeft.blue < 0.2f, "Expected Red rotated source inside 120x60 bounds, got $landscapeLeft")
        assertTrue(outsideTop.red < 0.1f && outsideTop.green < 0.1f && outsideTop.blue < 0.1f, "Expected Black outside 120x60 bounds, got $outsideTop")
    }

    @Test
    fun customTransitionSupportsRequiresTargetLayerFalseAndCompositeOutsetPx() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var scaleFromLeftEdge by mutableStateOf(false)
        val customTransition = object : SharedContentTransition {
            override val clipExternally: Boolean get() = false
            override val requiresTargetLayer: Boolean get() = false
            override val compositesAllContent: Boolean get() = true

            override fun androidx.compose.ui.graphics.drawscope.DrawScope.drawContent(scope: SharedContentScope) {
                scope.withCompositeLayer(
                    clipToSilhouette = false,
                    outsetPx = 24f,
                    configure = {
                        if (scaleFromLeftEdge) {
                            // Local coordinates (0, height/2): must align to destRect's left edge even with outsetPx > 0.
                            pivotOffset = androidx.compose.ui.geometry.Offset(0f, scope.destRect.height / 2f)
                            scaleX = 2f
                        }
                    },
                ) { layer ->
                    if (!scaleFromLeftEdge) {
                        // Draw overflow strip outside destRect's left edge (-20..-4) to prove outsetPx prevents clipping.
                        drawRect(
                            color = Color.Green,
                            topLeft = androidx.compose.ui.geometry.Offset(-20f, 10f),
                            size = androidx.compose.ui.geometry.Size(16f, 40f),
                        )
                    }
                    layer.drawSource()
                }
            }
        }
        val customSpec = SharedElementSpec(contentTransition = customTransition)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                hostState = rememberSharedTransitionHostState()
                SharedTransitionHost(
                    modifier = Modifier.size(200.dp).background(Color.Black),
                    state = hostState,
                ) {
                    // Centered 60x60 card at x=[70, 130], y=[70, 130].
                    SharedTransitionScopeBox(scopeKey = "base", modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(60.dp)
                                .sharedElement(key = "ext", spec = customSpec)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox(scopeKey = "overlay", modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(60.dp)
                                .sharedElement(key = "ext", spec = customSpec)
                                .background(Color.Blue),
                        )
                    }
                    BindSharedTransition(
                        active = true,
                        sessionId = "customExtSession",
                        lowerScopeKey = "base",
                        upperScopeKey = "overlay",
                        progressProvider = { 0.5f },
                    )
                }
            }
        }

        waitForIdle()
        val flight = hostState.coordinator.resolveFlights(
            hostSize = androidx.compose.ui.unit.IntSize(200, 200),
            boundary = hostState.coordinator.activeBoundary,
        ).single()
        assertTrue(flight.skipsUpperCapture, "Custom requiresTargetLayer=false must skip target recording")
        assertFalse(flight.upperHandle.hasRecorded)

        // 1. Overflow strip at local x=[-20, -4] maps to canvas x=[50, 66] without being clipped.
        val overflowPixels = onRoot().captureToImage().toPixelMap()
        val cardCenter = overflowPixels[100, 100]
        val leftOverflow = overflowPixels[58, 100]
        val farLeft = overflowPixels[30, 100]
        assertTrue(cardCenter.red > 0.8f && cardCenter.green < 0.2f, "Expected Red card center, got $cardCenter")
        assertTrue(leftOverflow.green > 0.8f && leftOverflow.red < 0.2f, "Expected Green overflow strip at (58, 100), got $leftOverflow")
        assertTrue(farLeft.red < 0.1f && farLeft.green < 0.1f && farLeft.blue < 0.1f, "Expected Black outside outset at (30, 100), got $farLeft")

        // 2. Explicit pivotOffset=(0, 30) + scaleX=2f expands card from x=[70, 130] to x=[70, 190], keeping left edge anchored at x=70.
        runOnIdle { scaleFromLeftEdge = true }
        waitForIdle()
        val pivotPixels = onRoot().captureToImage().toPixelMap()
        val beforeLeftEdge = pivotPixels[60, 100]
        val scaledRightHalf = pivotPixels[160, 100]
        assertTrue(beforeLeftEdge.red < 0.1f && beforeLeftEdge.green < 0.1f && beforeLeftEdge.blue < 0.1f, "Expected Black left of anchor x=70, got $beforeLeftEdge")
        assertTrue(scaledRightHalf.red > 0.8f && scaledRightHalf.blue < 0.2f, "Expected Red scaled card at (160, 100), got $scaledRightHalf")
    }

    @Test
    fun bindSharedTransitionActivatesSessionWhenParticipantsMountAfterActive() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState
        var mountParticipants by mutableStateOf(false)
        val stableProgress = { 0.5f }

        setContent {
            hostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                modifier = Modifier.size(200.dp),
                state = hostState,
            ) {
                SharedTransitionScopeBox(scopeKey = "base", modifier = Modifier.fillMaxSize()) {
                    if (mountParticipants) {
                        Box(Modifier.size(40.dp).sharedElement(key = "late-key"))
                    }
                }
                SharedTransitionScopeBox(scopeKey = "overlay", modifier = Modifier.fillMaxSize()) {
                    if (mountParticipants) {
                        Box(Modifier.size(80.dp).sharedElement(key = "late-key"))
                    }
                }
                BindSharedTransition(
                    active = true,
                    sessionId = "lateParticipantSession",
                    lowerScopeKey = "base",
                    upperScopeKey = "overlay",
                    progressProvider = stableProgress,
                )
            }
        }

        waitForIdle()
        assertNull(hostState.coordinator.activeSession)

        // Mount shared elements later without changing any BindSharedTransition parameter.
        runOnIdle { mountParticipants = true }
        waitForIdle()
        val activeSession = assertNotNull(
            hostState.coordinator.activeSession,
            "BindSharedTransition must subscribe to participant presence and activate once handles register",
        )
        assertEquals(1, hostState.coordinator.resolveFlights(androidx.compose.ui.unit.IntSize(200, 200), activeSession.boundary).size)
    }
}
