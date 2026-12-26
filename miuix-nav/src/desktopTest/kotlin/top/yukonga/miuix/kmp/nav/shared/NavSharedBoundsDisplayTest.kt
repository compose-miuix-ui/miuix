// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsResizeMode
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private data object BoundsHome : NavKey

private data class BoundsDetail(val id: Int) : NavKey

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class NavSharedBoundsDisplayTest {

    @Test
    fun scaleToBoundsPushAndPopMorphsAndReclaimsLayers() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(1)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(120.dp, 48.dp)
                                    .sharedBounds(
                                        key = "search-bar",
                                        containerColor = Color.Red,
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(280.dp, 120.dp)
                                    .sharedBounds(
                                        key = "search-bar",
                                        containerColor = Color.Blue,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertNull(state.activeBoundary)
        assertTrue(state.resolveFlights(IntSize(320, 320)).isEmpty())

        // Push mid-flight: active shared-bounds flight with ScaleToBounds.
        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, flights.size)
        val flight = flights[0]
        assertTrue(flight.isSharedBounds)
        assertFalse(flight.isRemeasureToBounds)
        assertEquals(Color.Red, flight.resolveStartContainerColor())
        assertEquals(Color.Blue, flight.resolveEndContainerColor())
        onRoot().captureToImage()

        // Settle push: layers reclaimed and destination renders in place.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertNull(flight.upperHandle.layer)
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[160, 80])

        // Pop back and settle.
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        assertEquals(1, state.resolveFlights(IntSize(320, 320)).size)
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[80, 44])
        mainClock.autoAdvance = true
    }

    @Test
    fun nestedSharedElementInsideSharedBoundsOrdersParentBehindChildAtEqualZIndex() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(2)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(140.dp, 80.dp)
                                    .sharedBounds(
                                        key = "card",
                                        containerColor = Color.Gray,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .background(Color.Gray)
                                    .padding(12.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .sharedElement(key = "cover", shape = RoundedCornerShape(8.dp))
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(280.dp, 200.dp)
                                    .sharedBounds(
                                        key = "card",
                                        containerColor = Color.LightGray,
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                    .background(Color.LightGray)
                                    .padding(16.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(96.dp)
                                        .sharedElement(key = "cover", shape = RoundedCornerShape(16.dp))
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(2, flights.size)
        // Both default to zIndex = 0f; nestingDepth guarantees parent container draws before child cover.
        assertEquals(0f, flights[0].zIndex)
        assertEquals(0f, flights[1].zIndex)
        assertEquals("card", flights[0].sharedKey)
        assertEquals("cover", flights[1].sharedKey)
        assertTrue(flights[0].nestingDepth < flights[1].nestingDepth)
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }

    @Test
    fun remeasureToBoundsRemeasuresChildLiveWithoutShiftingSiblings() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(3)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        val observedDetailWidths = mutableListOf<Int>()
        val observedSiblingTops = mutableListOf<Float>()
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(100.dp, 60.dp)
                                    .sharedBounds(
                                        key = "reflow-card",
                                        containerColor = Color.Red,
                                        shape = RoundedCornerShape(12.dp),
                                        spec = SharedBoundsSpec.Remeasure,
                                    )
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<BoundsDetail> {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .background(Color.DarkGray)
                                .padding(20.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(280.dp, 140.dp)
                                    .sharedBounds(
                                        key = "reflow-card",
                                        containerColor = Color.Blue,
                                        shape = RoundedCornerShape(20.dp),
                                        spec = SharedBoundsSpec.Remeasure,
                                    )
                                    .background(Color.Blue),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .onSizeChanged { observedDetailWidths.add(it.width) },
                                )
                            }
                            Box(
                                Modifier
                                    .size(280.dp, 40.dp)
                                    .onGloballyPositioned { coords ->
                                        observedSiblingTops.add(coords.boundsInRoot().top)
                                    }
                                    .background(Color.Yellow),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        // Advance through multiple mid-flight frames so live remeasurement samples intermediate widths.
        repeat(8) {
            mainClock.advanceTimeBy(32)
            waitForIdle()
            onRoot().captureToImage()
        }
        val flights = state.resolveFlights(IntSize(320, 320))
        if (flights.isNotEmpty()) {
            assertTrue(flights[0].isRemeasureToBounds)
        }
        assertTrue(
            observedDetailWidths.any { it in 105..275 },
            "Expected live remeasured widths strictly between 100 and 280, got $observedDetailWidths",
        )
        // Outer slot remains locked to resting height (140dp + 20dp padding = 160f) so sibling never shifts.
        assertTrue(observedSiblingTops.isNotEmpty())
        assertTrue(
            observedSiblingTops.all { it == 160f },
            "Expected sibling top to stay fixed at 160f during live remeasure, got $observedSiblingTops",
        )

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(280, observedDetailWidths.last())
        mainClock.autoAdvance = true
    }

    @Test
    fun midFlightRemeasureInterruptedByPopReversesCleanly() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(4)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(100.dp, 60.dp)
                                    .sharedBounds(
                                        key = "interrupt-bounds",
                                        containerColor = Color.Green,
                                        spec = SharedBoundsSpec.Remeasure,
                                    )
                                    .background(Color.Green),
                            )
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(260.dp, 180.dp)
                                    .sharedBounds(
                                        key = "interrupt-bounds",
                                        containerColor = Color.Cyan,
                                        spec = SharedBoundsSpec.Remeasure,
                                    )
                                    .background(Color.Cyan),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(80)
        waitForIdle()
        assertNotNull(state.activeBoundary)
        onRoot().captureToImage()

        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(48)
        waitForIdle()
        assertNotNull(state.activeBoundary)
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(listOf<NavKey>(BoundsHome), stack.toList())
        assertEquals(Color.Green, onRoot().captureToImage().toPixelMap()[60, 45])
        mainClock.autoAdvance = true
    }

    @Test
    fun sharedBoundsSupportsContentTransitionsInScaleAndRemeasureModes() = runComposeUiTest {
        val configs = listOf(
            SharedBoundsSpec(
                resizeMode = SharedBoundsResizeMode.scaleToBounds(),
                contentTransition = SharedContentTransition.scaleDissolve(),
            ),
            SharedBoundsSpec(
                resizeMode = SharedBoundsResizeMode.scaleToBounds(),
                contentTransition = SharedContentTransition.dissolve().withBlur(10.dp),
            ),
            SharedBoundsSpec(
                resizeMode = SharedBoundsResizeMode.scaleToBounds(),
                contentTransition = SharedContentTransition.slide(),
            ),
            SharedBoundsSpec(
                resizeMode = SharedBoundsResizeMode.scaleToBounds(),
                contentTransition = SharedContentTransition.flip().withBlur(10.dp),
            ),
            SharedBoundsSpec(
                resizeMode = SharedBoundsResizeMode.RemeasureToBounds,
                contentTransition = SharedContentTransition.dipThrough().withBlur(8.dp),
            ),
        )
        val activeSpec = mutableStateOf(configs.first())
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(5)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(100.dp, 70.dp)
                                    .sharedBounds(
                                        key = "bounds-ct",
                                        containerColor = Color.Red,
                                        shape = RoundedCornerShape(12.dp),
                                        spec = activeSpec.value,
                                    )
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 40.dp, y = 60.dp)
                                    .size(240.dp, 180.dp)
                                    .sharedBounds(
                                        key = "bounds-ct",
                                        containerColor = Color.Blue,
                                        shape = RoundedCornerShape(24.dp),
                                        spec = activeSpec.value,
                                    )
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        for (spec in configs) {
            runOnIdle { activeSpec.value = spec }
            waitForIdle()

            mainClock.autoAdvance = false
            runOnIdle { stack.add(detail) }
            mainClock.advanceTimeBy(80)
            waitForIdle()
            val midFrame = onRoot().captureToImage().toPixelMap()
            var paintedCount = 0
            for (y in 20 until 240 step 4) {
                for (x in 20 until 280 step 4) {
                    val c = midFrame[x, y]
                    // Compare against green to exclude neutral Color.DarkGray / Color.Black backgrounds.
                    if ((c.red - c.green) > 0.15f || (c.blue - c.green) > 0.15f) paintedCount++
                }
            }
            assertTrue(paintedCount > 20, "SharedBounds with $spec must paint visible chromatic pixels mid-flight")

            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[160, 150])

            runOnIdle { stack.removeLastOrNull() }
            mainClock.advanceTimeBy(80)
            waitForIdle()
            onRoot().captureToImage()
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[60, 50])
            mainClock.autoAdvance = true
        }
    }

    @Test
    fun nestedSharedElementIsCutOutFromSharedBoundsSourceLayer() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(6)
        val holdSourceSpec = SharedBoundsSpec(
            contentTransition = SharedContentTransition.fade(
                exitStart = 0.85f,
                exitEnd = 1f,
                enterStart = 0.85f,
                enterEnd = 1f,
            ),
        )
        val linearElementSpec = SharedElementSpec.Default
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(200.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(160.dp)
                                    .testTag("parent-card")
                                    .sharedBounds(
                                        key = "cutout-card",
                                        containerColor = Color.Green,
                                        spec = holdSourceSpec,
                                    )
                                    .background(Color.Green)
                                    .clickable { stack.add(detail) },
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 10.dp, y = 10.dp)
                                        .size(40.dp)
                                        .sharedElement(
                                            key = "cutout-badge",
                                            spec = linearElementSpec,
                                        )
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(160.dp)
                                    .sharedBounds(
                                        key = "cutout-card",
                                        containerColor = Color.Green,
                                        spec = holdSourceSpec,
                                    )
                                    .background(Color.Green),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 110.dp, y = 110.dp)
                                        .size(40.dp)
                                        .sharedElement(
                                            key = "cutout-badge",
                                            spec = linearElementSpec,
                                        )
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        // Click via touch so host press-down pre-records the parent card layer while the red child
        // is still visible inside it, then push and advance until the child has flown away.
        onNodeWithTag("parent-card").performTouchInput { click() }
        mainClock.advanceTimeBy(128)
        waitForIdle()

        val midPixels = onRoot().captureToImage().toPixelMap()
        // The child's original spot (40, 40) must show the green container backdrop, not a ghosted
        // red copy baked into the pre-recorded parent sharedBounds layer.
        val oldSpot = midPixels[40, 40]
        assertTrue(
            oldSpot.green > 0.8f && oldSpot.red < 0.2f,
            "Expected parent sharedBounds layer to cut out nested sharedElement at old spot (40,40), got $oldSpot",
        )
        mainClock.autoAdvance = true
    }

    @Test
    fun popAfterSettledNeverFlashesBlankOrSourceCardOnEarlyFrames() = runComposeUiTest {
        val stack = navBackStackOf(BoundsHome)
        val detail = BoundsDetail(7)
        val spec = SharedBoundsSpec.ContainerTransform
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<BoundsHome> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 160.dp)
                                    .size(120.dp)
                                    .testTag("pop-source-card")
                                    .sharedBounds(
                                        key = "pop-flash-card",
                                        containerColor = Color.White,
                                        shape = RoundedCornerShape(16.dp),
                                        spec = spec,
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Red)
                                    .clickable { stack.add(detail) },
                            )
                        }
                    }
                    entry<BoundsDetail> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(260.dp, 200.dp)
                                    .sharedBounds(
                                        key = "pop-flash-card",
                                        containerColor = Color.White,
                                        shape = RoundedCornerShape(16.dp),
                                        spec = spec,
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        // Touch-push so frozenLower captures the red source layer, then settle completely so live
        // recording layers are reclaimed before pop begins.
        onNodeWithTag("pop-source-card").performTouchInput { click() }
        waitForIdle()
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[150, 120])

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        repeat(4) { frameIndex ->
            mainClock.advanceTimeBy(16L)
            waitForIdle()
            val pixel = onRoot().captureToImage().toPixelMap()[150, 120]
            val flashedBlankContainer = pixel.red > 0.8f && pixel.green > 0.8f && pixel.blue > 0.8f
            val flashedSourceCard = pixel.red > 0.7f && pixel.blue < 0.2f
            assertFalse(
                flashedBlankContainer,
                "Frame $frameIndex flashed blank white containerColor backdrop: $pixel",
            )
            assertFalse(
                flashedSourceCard,
                "Frame $frameIndex flashed lower red source card in place of detail card: $pixel",
            )
            assertTrue(
                pixel.blue > 0.5f,
                "Frame $frameIndex should retain blue detail card content, got $pixel",
            )
        }
        mainClock.advanceTimeBy(1000L)
        waitForIdle()
        assertEquals(listOf<NavKey>(BoundsHome), stack.toList())
        mainClock.autoAdvance = true
    }
}
