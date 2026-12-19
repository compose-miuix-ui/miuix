// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class SharedContainersTest {

    @Test
    fun sharedAnimatedContentDrivesSharedFlightAndSettlesCleanly() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        var capturedCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var expandedAllocations = 0
        var settledCounterInExpanded = -1

        mainClock.autoAdvance = false

        setContent {
            SharedAnimatedContent(
                targetState = expanded,
                modifier = Modifier.size(300.dp, 240.dp),
                animationSpec = tween(durationMillis = 200),
            ) { isExpanded ->
                capturedCoordinator = LocalSharedTransitionCoordinator.current
                if (!isExpanded) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(60.dp)
                            .sharedElement(key = "hero")
                            .background(Color.Red),
                    )
                } else {
                    // Increment an external allocation counter inside remember so settling onto the
                    // single-slot layout fails immediately if Compose recreates this child subtree.
                    val rememberedId = remember { ++expandedAllocations }
                    settledCounterInExpanded = rememberedId
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(120.dp)
                            .sharedElement(key = "hero")
                            .background(Color.Blue),
                    )
                }
            }
        }

        mainClock.advanceTimeByFrame()
        waitForIdle()
        val coordinator = assertNotNull(capturedCoordinator)
        assertTrue(coordinator.activeSessions.isEmpty())

        expanded = true
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(80L)
        waitForIdle()

        assertEquals(1, coordinator.activeSessions.size)
        val flights = coordinator.resolveFlights(
            hostSize = IntSize(300, 240),
            boundary = coordinator.activeBoundary,
        )
        assertEquals(1, flights.size)
        assertEquals("hero", flights.single().sharedKey)
        assertEquals(1, expandedAllocations)

        // Advance past completion and confirm session cleanup + preserved child state.
        mainClock.advanceTimeBy(300L)
        waitForIdle()
        assertTrue(coordinator.activeSessions.isEmpty())
        assertEquals(1, expandedAllocations)
        assertEquals(1, settledCounterInExpanded)
    }

    @Test
    fun sharedAnimatedContentInterpolatesSizeWhileKeepingRestingSharedBoundsStable() = runComposeUiTest {
        lateinit var state: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope
        var measuredContainerSize by mutableStateOf(IntSize.Zero)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            state = rememberSharedAnimatedContentState(initialState = false)
            scope = rememberCoroutineScope()
            Column(modifier = Modifier.size(300.dp, 400.dp)) {
                SharedAnimatedContent(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { measuredContainerSize = it },
                    animateSize = true,
                ) { isExpanded ->
                    coordinator = LocalSharedTransitionCoordinator.current
                    val h = if (isExpanded) 200.dp else 80.dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(h)
                            .sharedBounds(key = "panel", containerColor = Color.Gray),
                    )
                }
            }
        }

        waitForIdle()
        val compactHeight = measuredContainerSize.height
        assertTrue(compactHeight > 0, "Expected non-zero wrapContent compact height, got $compactHeight")

        runOnIdle {
            scope.launch { state.seekTo(0.5f, true) }
        }
        waitForIdle()

        val midHeight = measuredContainerSize.height
        assertTrue(midHeight > compactHeight, "Expected interpolated height > $compactHeight, got $midHeight")

        val activeCoordinator = assertNotNull(coordinator)
        val flight = activeCoordinator.resolveFlights(
            hostSize = IntSize(300, 400),
            boundary = activeCoordinator.activeBoundary,
        ).single()
        val startBounds = assertNotNull(flight.resolveStartBounds())
        val endBounds = assertNotNull(flight.upperHandle.boundsInHost)
        assertTrue(
            endBounds.height > startBounds.height * 2f,
            "Expected resting upper bounds (~200dp) vs lower (~80dp), got start=$startBounds end=$endBounds",
        )
    }

    @Test
    fun sharedAnimatedContentReusesAncestorCoordinatorByDefaultAndIsolatesWhenRequested() = runComposeUiTest {
        lateinit var outerHostState: SharedTransitionHostState
        var reusedCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var isolatedCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            outerHostState = rememberSharedTransitionHostState()
            SharedTransitionHost(
                state = outerHostState,
                modifier = Modifier.size(300.dp, 300.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SharedAnimatedContent(
                        targetState = "A",
                        modifier = Modifier.size(100.dp),
                    ) {
                        reusedCoordinator = LocalSharedTransitionCoordinator.current
                        Box(modifier = Modifier.size(40.dp).sharedElement(key = "reused"))
                    }
                    SharedAnimatedContent(
                        targetState = "B",
                        modifier = Modifier.size(100.dp),
                        isolateHost = true,
                    ) {
                        isolatedCoordinator = LocalSharedTransitionCoordinator.current
                        Box(modifier = Modifier.size(40.dp).sharedElement(key = "isolated"))
                    }
                }
            }
        }

        waitForIdle()
        assertSame(outerHostState.coordinator, reusedCoordinator)
        assertNotNull(isolatedCoordinator)
        assertNotSame(outerHostState.coordinator, isolatedCoordinator)
    }

    @Test
    fun sharedAnimatedContentBlocksExitingLayerClicksDuringFlight() = runComposeUiTest {
        lateinit var state: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope
        var lowerClicks by mutableIntStateOf(0)
        var upperClicks by mutableIntStateOf(0)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                state = rememberSharedAnimatedContentState(initialState = false)
                scope = rememberCoroutineScope()
                SharedAnimatedContent(
                    state = state,
                    modifier = Modifier.size(200.dp),
                ) { isExpanded ->
                    // Place lower and upper targets in disjoint quadrants so clicks on the exiting
                    // layer genuinely test input interception rather than upper-layer hit occlusion.
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!isExpanded) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .size(80.dp)
                                    .testTag("lower-btn")
                                    .clickable { lowerClicks++ },
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(80.dp)
                                    .testTag("upper-btn")
                                    .clickable { upperClicks++ },
                            )
                        }
                    }
                }
            }
        }

        waitForIdle()
        // At 0.75f upper is dominant; lower's disjoint TopStart area must block clicks.
        runOnIdle {
            scope.launch { state.seekTo(0.75f, true) }
        }
        waitForIdle()

        onRoot().performTouchInput { click(Offset(40f, 40f)) }
        onRoot().performTouchInput { click(Offset(160f, 160f)) }
        waitForIdle()
        assertEquals(0, lowerClicks)
        assertEquals(1, upperClicks)

        // At 0.25f upper is exiting; clicking upper's BottomEnd area must be blocked.
        runOnIdle {
            scope.launch { state.seekTo(0.25f, true) }
        }
        waitForIdle()

        onRoot().performTouchInput { click(Offset(160f, 160f)) }
        waitForIdle()
        assertEquals(0, lowerClicks)
        assertEquals(1, upperClicks)

        // Once settled back onto lower (0f), the exact same TopStart coordinate delivers clicks to lower-btn.
        runOnIdle {
            scope.launch { state.seekTo(0f, true) }
        }
        waitForIdle()

        onRoot().performTouchInput { click(Offset(40f, 40f)) }
        waitForIdle()
        assertEquals(1, lowerClicks)
        assertEquals(1, upperClicks)
    }

    @Test
    fun sharedOverlayBoxHidesLowerWhenSettledAndDismissesOnScrimClick() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        var dismissCount by mutableIntStateOf(0)
        var capturedCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        mainClock.autoAdvance = false

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedOverlayBox(
                    expanded = expanded,
                    modifier = Modifier.size(300.dp, 240.dp),
                    onDismissRequest = {
                        dismissCount++
                        expanded = false
                    },
                    animationSpec = tween(durationMillis = 200),
                    overlay = {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .sharedBounds(key = "card", containerColor = Color.Blue)
                                .background(Color.Blue),
                        )
                    },
                ) {
                    capturedCoordinator = LocalSharedTransitionCoordinator.current
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .size(60.dp)
                            .sharedBounds(key = "card", containerColor = Color.Red)
                            .background(Color.Red),
                    )
                }
            }
        }

        mainClock.advanceTimeByFrame()
        waitForIdle()
        val coordinator = assertNotNull(capturedCoordinator)
        assertTrue(coordinator.activeSessions.isEmpty())
        assertFalse(coordinator.isKeyFlying("card", IntSize(300, 240)))

        // Trigger expansion and verify mid-flight session.
        expanded = true
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(80L)
        waitForIdle()
        assertEquals(1, coordinator.activeSessions.size)
        assertTrue(coordinator.isKeyFlying("card", IntSize(300, 240)))

        // Advance to settled expanded state: active session clears, held boundary keeps base hidden.
        mainClock.advanceTimeBy(300L)
        waitForIdle()
        assertTrue(coordinator.activeSessions.isEmpty())
        val baseScopeKey = coordinator.registeredScopeKeys().first()
        assertTrue(
            coordinator.registeredScopeKeys().any { key ->
                coordinator.isKeyHiddenInScope("card", key, IntSize(300, 240))
            },
            "Expected base endpoint hidden in place while overlay is settled open (scopes=${coordinator.registeredScopeKeys()}, sample=$baseScopeKey)",
        )

        // Tap the exposed scrim corner outside the centered 120x120 overlay to trigger dismissal.
        onRoot().performTouchInput { click(Offset(10f, 10f)) }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(300L)
        waitForIdle()
        assertEquals(1, dismissCount)
        assertTrue(coordinator.activeSessions.isEmpty())
        assertEquals(1, coordinator.registeredScopeKeys().size)
        assertFalse(coordinator.isKeyHiddenInScope("card", coordinator.registeredScopeKeys().single(), IntSize(300, 240)))
    }

    @Test
    fun sharedOverlayBoxSupportsStateScrubbing() = runComposeUiTest {
        lateinit var overlayState: SharedOverlayBoxState
        lateinit var scope: CoroutineScope
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            overlayState = rememberSharedOverlayBoxState()
            scope = rememberCoroutineScope()
            SharedOverlayBox(
                state = overlayState,
                modifier = Modifier.size(300.dp, 240.dp),
                overlay = {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(140.dp)
                            .sharedElement(key = "scrub-hero")
                            .background(Color.Blue),
                    )
                },
            ) {
                coordinator = LocalSharedTransitionCoordinator.current
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(50.dp)
                        .sharedElement(key = "scrub-hero")
                        .background(Color.Red),
                )
            }
        }

        waitForIdle()
        val activeCoordinator = assertNotNull(coordinator)
        assertTrue(activeCoordinator.activeSessions.isEmpty())

        runOnIdle { scope.launch { overlayState.seekTo(0.5f) } }
        waitForIdle()
        assertEquals(1, activeCoordinator.activeSessions.size)
        assertTrue(activeCoordinator.isKeyFlying("scrub-hero", IntSize(300, 240)))

        runOnIdle { scope.launch { overlayState.seekTo(0f) } }
        waitForIdle()
        assertTrue(activeCoordinator.activeSessions.isEmpty())
        assertEquals(1, activeCoordinator.registeredScopeKeys().size)
    }

    @Test
    fun sharedOverlayBoxTwoCardsBottomAlignedBothExpandProperly() = runComposeUiTest {
        lateinit var overlayState: SharedOverlayBoxState
        lateinit var scope: CoroutineScope
        var selectedIndex by mutableIntStateOf(0)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        mainClock.autoAdvance = false

        setContent {
            overlayState = rememberSharedOverlayBoxState()
            scope = rememberCoroutineScope()
            val items = remember { listOf(2 to Color.Green, 3 to Color.Magenta) }
            val selectedItem = items[selectedIndex]
            SharedOverlayBox(
                state = overlayState,
                onDismissRequest = { scope.launch { overlayState.collapse() } },
                isolateHost = true,
                modifier = Modifier
                    .size(360.dp, 220.dp)
                    .background(Color.White),
                overlay = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(150.dp)
                            .sharedBounds(
                                key = "card-${selectedItem.first}",
                                containerColor = Color.LightGray,
                                shape = RoundedCornerShape(18.dp),
                                spec = SharedBoundsSpec.ContainerTransform,
                            )
                            .background(Color.LightGray)
                            .clickable { scope.launch { overlayState.collapse() } },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .sharedElement(
                                    key = "cover-${selectedItem.first}",
                                    shape = RoundedCornerShape(14.dp),
                                    clipToParentBounds = true,
                                )
                                .background(selectedItem.second),
                        )
                    }
                },
            ) {
                coordinator = LocalSharedTransitionCoordinator.current
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(70.dp),
                ) {
                    items.forEachIndexed { idx, (id, color) ->
                        val isSelected = idx == selectedIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(70.dp)
                                .testTag("mini-$idx")
                                .sharedBounds(
                                    key = "card-$id",
                                    containerColor = Color.DarkGray,
                                    shape = RoundedCornerShape(14.dp),
                                    spec = SharedBoundsSpec.ContainerTransform,
                                )
                                .background(Color.DarkGray)
                                .clickable {
                                    selectedIndex = idx
                                    scope.launch {
                                        overlayState.animateTo(expanded = !(isSelected && overlayState.progress > 0.5f))
                                    }
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .sharedElement(
                                        key = "cover-$id",
                                        shape = RoundedCornerShape(10.dp),
                                        clipToParentBounds = true,
                                    )
                                    .background(color),
                            )
                        }
                    }
                }
            }
        }

        mainClock.advanceTimeByFrame()
        waitForIdle()

        val activeCoordinator = assertNotNull(coordinator)

        // 1. Click Green (index 0) -> expand -> settle -> collapse -> settle.
        onNodeWithTag("mini-0").performClick()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(80L)
        waitForIdle()
        val greenFlights = activeCoordinator.resolveFlights(
            hostSize = IntSize(360, 220),
            boundary = activeCoordinator.activeBoundary,
        )
        assertEquals(2, greenFlights.size, "Expected 2 flights for green, got $greenFlights")
        val greenCardStart = assertNotNull(greenFlights.first { it.sharedKey == "card-2" }.resolveStartBounds())
        val greenCardEnd = assertNotNull(greenFlights.first { it.sharedKey == "card-2" }.upperHandle.boundsInHost)
        val greenCoverStart = assertNotNull(greenFlights.first { it.sharedKey == "cover-2" }.resolveStartBounds())
        val greenCoverEnd = assertNotNull(greenFlights.first { it.sharedKey == "cover-2" }.upperHandle.boundsInHost)

        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(1f, overlayState.progress)
        runOnIdle { scope.launch { overlayState.collapse() } }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(600L)
        waitForIdle()
        assertEquals(0f, overlayState.progress)

        // 2. Real press+release on Purple (index 1) -> inspect mid-flight & settled frames.
        onNodeWithTag("mini-1").performTouchInput {
            down(center)
            advanceEventTime(60L)
            up()
        }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(160L)
        waitForIdle()

        val flights = activeCoordinator.resolveFlights(
            hostSize = IntSize(360, 220),
            boundary = activeCoordinator.activeBoundary,
        )
        assertEquals(2, flights.size, "Expected card+cover flights for purple card, got $flights")
        val cardFlight = flights.first { it.sharedKey == "card-3" }
        val coverFlight = flights.first { it.sharedKey == "cover-3" }
        val startBounds = assertNotNull(cardFlight.resolveStartBounds())
        val endBounds = assertNotNull(cardFlight.upperHandle.boundsInHost)
        val coverStart = assertNotNull(coverFlight.resolveStartBounds())
        val coverEnd = assertNotNull(coverFlight.upperHandle.boundsInHost)
        val midImg = onRoot().captureToImage().toPixelMap()
        // Mid-flight (~40%): interpolated cover center should show Magenta (purple), not Green or White!
        val midCoverCenterX = ((coverStart.center.x + coverEnd.center.x) / 2f).toInt().coerceIn(0, 359)
        val midCoverCenterY = ((coverStart.center.y + coverEnd.center.y) / 2f).toInt().coerceIn(0, 219)
        val midPixel = midImg[midCoverCenterX, midCoverCenterY]

        // Advance purple to settled expanded state and check pixels + hidden state.
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        val purpleSettledProgress = overlayState.progress
        val purpleBaseHidden = activeCoordinator.isKeyHiddenInScope("card-3", overlayState.baseScopeKey, IntSize(360, 220))
        val greenBaseHidden = activeCoordinator.isKeyHiddenInScope("card-2", overlayState.baseScopeKey, IntSize(360, 220))
        val img = onRoot().captureToImage().toPixelMap()
        val centerPixel = img[180, 90]
        assertEquals(1f, purpleSettledProgress)
        assertTrue(
            startBounds.top > 100f && greenCardStart.top > 100f,
            "Expected bottom-aligned mini cards startBounds.top > 100, got green=$greenCardStart purple=$startBounds end=$endBounds",
        )
        assertTrue(
            midPixel == Color.Magenta,
            "Expected mid-flight purple cover pixel at ($midCoverCenterX,$midCoverCenterY), got $midPixel",
        )
        assertTrue(purpleBaseHidden, "Expected purple base card hidden when settled open")
        assertFalse(greenBaseHidden, "Expected green base card still visible when purple is open")
        assertEquals(Color.Magenta, centerPixel, "Expected expanded purple cover at center")
    }

    @Test
    fun isolatedHostIgnoresOuterSharedClipBoundsAndSharedAncestry() = runComposeUiTest {
        lateinit var contentState: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope
        var outerCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var innerCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            contentState = rememberSharedAnimatedContentState(initialState = false)
            scope = rememberCoroutineScope()
            SharedTransitionHost(modifier = Modifier.size(320.dp, 260.dp)) {
                SharedTransitionScopeBox(scopeKey = "outer-page", modifier = Modifier.fillMaxSize()) {
                    outerCoordinator = LocalSharedTransitionCoordinator.current
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .sharedClipBounds(clipPadding = PaddingValues(top = 120.dp))
                            .sharedBounds(key = "outer-card", containerColor = Color.DarkGray),
                    ) {
                        SharedAnimatedContent(
                            state = contentState,
                            isolateHost = true,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(320.dp, 160.dp)
                                .background(Color.Black),
                        ) { expanded ->
                            innerCoordinator = LocalSharedTransitionCoordinator.current
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .size(if (expanded) 240.dp else 120.dp, 100.dp)
                                    .sharedElement(key = "inner-hero")
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }

        waitForIdle()
        val outer = assertNotNull(outerCoordinator)
        val inner = assertNotNull(innerCoordinator)
        assertNotSame(outer, inner, "isolateHost = true must create an independent coordinator")

        runOnIdle {
            scope.launch { contentState.seekBetween(false, true, 0.5f) }
        }
        waitForIdle()

        val flight = inner.resolveFlights(
            hostSize = IntSize(320, 160),
            boundary = inner.activeBoundary,
        ).single()
        assertEquals(0, flight.nestingDepth, "Isolated child must not inherit outer sharedBounds nestingDepth")
        assertEquals(null, flight.parentBoundsSharedKey, "Isolated child must not inherit outer parentBoundsSharedKey")
        assertTrue(flight.upperHandle.clipAncestors.isEmpty(), "Isolated child must not inherit outer sharedClipBounds")
        assertTrue(flight.lowerHandle?.clipAncestors.orEmpty().isEmpty(), "Isolated lower handle must not inherit outer sharedClipBounds")

        // Pixel at y = 20 is well above the outer 120.dp clip top; it must remain unclipped Blue.
        val img = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, img[60, 20], "Expected isolated flight upper region not clipped by outer sharedClipBounds")
    }

    @Test
    fun sharedAnimatedContentAlignsSmallerChildCorrectlyInRtl() = runComposeUiTest {
        lateinit var state: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                state = rememberSharedAnimatedContentState(initialState = false)
                scope = rememberCoroutineScope()
                Box(
                    modifier = Modifier
                        .size(200.dp, 100.dp)
                        .background(Color.Black),
                ) {
                    SharedAnimatedContent(
                        state = state,
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart,
                        contentFade = SharedAnimatedContentFade.None,
                    ) { isSecond ->
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(if (isSecond) Color.Blue else Color.Red),
                        )
                    }
                }
            }
        }

        waitForIdle()
        // In RTL, Alignment.TopStart must place the 60px child at the top-right [140..200], not [0..60].
        val settledImg = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, settledImg[170, 30], "RTL TopStart must place settled child on the right edge")
        assertEquals(Color.Black, settledImg[30, 30], "RTL TopStart must not double-mirror child back to left edge")

        // Verify the dual-slot transitioning placement branch as well.
        runOnIdle {
            scope.launch { state.seekTo(0.5f, true) }
        }
        waitForIdle()
        val midImg = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, midImg[170, 30], "RTL TopStart must place transitioning child on the right edge")
        assertEquals(Color.Black, midImg[30, 30], "RTL TopStart must not double-mirror transitioning child to left edge")
    }

    @Test
    fun sharedClipBoundsResolvesHostBoundsOnFirstFrameInDefaultHostScope() = runComposeUiTest {
        lateinit var hostState: SharedTransitionHostState

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Row(modifier = Modifier.size(260.dp, 200.dp)) {
                    Spacer(modifier = Modifier.width(40.dp))
                    hostState = rememberSharedTransitionHostState()
                    SharedTransitionHost(
                        state = hostState,
                        modifier = Modifier.size(220.dp, 200.dp),
                    ) {
                        // Clip modifier attached directly under the default host scope (no ScopeBox).
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(120.dp, 140.dp)
                                .sharedClipBounds(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .sharedElement(key = "clipped-hero")
                                    .background(Color.Red),
                            )
                        }
                    }
                }
            }
        }

        waitForIdle()
        val handles = mutableListOf<top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle<GraphicsLayer>>()
        hostState.coordinator.forEachLiveHandle { handles.add(it) }
        val handle = handles.single()
        val clipRegion = assertNotNull(
            handle.resolveClipRegion(),
            "Expected sharedClipBounds under default host scope to resolve non-null bounds on Frame 0",
        )
        assertEquals(Rect(0f, 0f, 120f, 140f), clipRegion.bounds)
    }

    @Test
    fun sharedOverlayBoxDismissesOnTransparentScrimTapAndBlocksBaseClick() = runComposeUiTest {
        var expanded by mutableStateOf(true)
        var dismissCount by mutableIntStateOf(0)
        var baseClicks by mutableIntStateOf(0)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedOverlayBox(
                    expanded = expanded,
                    modifier = Modifier.size(300.dp, 240.dp),
                    scrimColor = Color.Transparent,
                    onDismissRequest = {
                        dismissCount++
                        expanded = false
                    },
                    overlay = {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .background(Color.Blue),
                        )
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(60.dp)
                            .clickable { baseClicks++ }
                            .background(Color.Red),
                    )
                }
            }
        }

        waitForIdle()
        // Tapping outside the centered overlay with Color.Transparent scrim must still invoke
        // onDismissRequest and intercept the tap before it reaches the base clickable underneath.
        onRoot().performTouchInput { click(Offset(20f, 20f)) }
        waitForIdle()
        assertEquals(1, dismissCount)
        assertEquals(0, baseClicks)
        assertFalse(expanded)
    }
}
