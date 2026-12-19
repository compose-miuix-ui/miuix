// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.transition.NavExpansionReturnSource
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.navGraphicsTransition
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.sharedtransition.SharedBoundsTransform
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementSpec
import top.yukonga.miuix.kmp.sharedtransition.SharedOverlayPinTransition
import top.yukonga.miuix.kmp.sharedtransition.hideDuringSharedFlight
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.renderInSharedOverlay
import top.yukonga.miuix.kmp.sharedtransition.sharedBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedClipBounds
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private data object SharedHome : NavKey

private data class SharedDetail(val id: Int) : NavKey

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class NavSharedElementDisplayTest {

    @Test
    fun idleStackHasNoActiveBoundaryAndZeroOverlayFlights() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val unrelated = mutableIntStateOf(0)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = (16 + unrelated.intValue).dp, y = 16.dp)
                                    .size(64.dp)
                                    .sharedElement("item-1", shape = RoundedCornerShape(12.dp))
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray))
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertNull(state.activeBoundary)
        assertTrue(state.resolveFlights(IntSize(320, 320)).isEmpty())

        runOnIdle { unrelated.intValue = 10 }
        waitForIdle()
        assertNull(state.activeBoundary)
        assertTrue(state.resolveFlights(IntSize(320, 320)).isEmpty())
    }

    @Test
    fun pushAndPopFlySharedElementAndReclaimLayersAtRest() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(1)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(60.dp)
                                    .sharedElement("hero", shape = RoundedCornerShape(8.dp))
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 140.dp, y = 140.dp)
                                    .size(120.dp)
                                    .sharedElement("hero", shape = RoundedCornerShape(24.dp))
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

        // Push mid-flight: active boundary + 1 flight with recorded layers.
        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        val boundaryPush = assertNotNull(state.activeBoundary)
        assertEquals(SharedHome, boundaryPush.lowerScopeKey)
        assertEquals(detail, boundaryPush.upperScopeKey)
        val pushFlights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, pushFlights.size)
        val flight = pushFlights[0]
        assertTrue(state.shouldHideInPlace(flight.upperHandle, IntSize(320, 320)))
        assertNotNull(flight.resolveTargetLayer(state.allocator))

        // Settle push: boundary clears and recording layers are reclaimed.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertNull(flight.upperHandle.layer)
        val settledDetailPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, settledDetailPixels[200, 200])

        // Pop mid-flight: active boundary re-engages smoothly.
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        val boundaryPop = assertNotNull(state.activeBoundary)
        assertEquals(SharedHome, boundaryPop.lowerScopeKey)
        assertEquals(detail, boundaryPop.upperScopeKey)
        assertEquals(1, state.resolveFlights(IntSize(320, 320)).size)

        // Settle pop: returns to Home, boundary clears, Home draws in place.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        val settledHomePixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, settledHomePixels[50, 50])
        mainClock.autoAdvance = true
    }

    @Test
    fun midFlightPushInterruptedByPopReversesCleanly() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(2)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 10.dp, y = 10.dp)
                                    .size(60.dp)
                                    .sharedElement("interrupt")
                                    .background(Color.Green),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 160.dp, y = 160.dp)
                                    .size(100.dp)
                                    .sharedElement("interrupt")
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

        // Interrupt mid-push with a pop.
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(48)
        waitForIdle()
        assertNotNull(state.activeBoundary)
        assertEquals(1, state.resolveFlights(IntSize(320, 320)).size)

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(listOf<NavKey>(SharedHome), stack.toList())
        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[40, 40])
        mainClock.autoAdvance = true
    }

    @Test
    fun pagerRedirectMatchesNewlyEnabledKeyOnReturn() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(3)
        val activePage = mutableIntStateOf(0)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 10.dp, y = 10.dp)
                                    .size(60.dp)
                                    .sharedElement("photo-0")
                                    .background(Color.Red),
                            )
                            Box(
                                Modifier
                                    .offset(x = 200.dp, y = 10.dp)
                                    .size(60.dp)
                                    .sharedElement("photo-1")
                                    .background(Color.Green),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 80.dp, y = 80.dp)
                                    .size(160.dp)
                                    .sharedElement("photo-0", enabled = activePage.intValue == 0)
                                    .sharedElement("photo-1", enabled = activePage.intValue == 1)
                                    .background(if (activePage.intValue == 0) Color.Red else Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        runOnIdle { stack.add(detail) }
        waitForIdle()
        assertNull(state.activeBoundary)

        // User swipes to photo-1 on Detail before popping.
        runOnIdle { activePage.intValue = 1 }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(80)
        waitForIdle()
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, flights.size)
        assertEquals("photo-1", flights[0].sharedKey)
        assertEquals(Rect(200f, 10f, 260f, 70f), flights[0].resolveStartBounds())

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }

    @Test
    fun skeletonTargetSkipsTargetLayerAndHideDuringSharedFlightWorks() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(4)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(60.dp)
                                    .sharedElement("cover")
                                    .background(Color.Green),
                            )
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 100.dp)
                                    .size(40.dp)
                                    .hideDuringSharedFlight("cover")
                                    .background(Color.Yellow),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 120.dp, y = 120.dp)
                                    .size(120.dp)
                                    .sharedElement("cover", captureLayer = false)
                                    .background(Color.Magenta),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertFalse(state.isKeyFlying("cover", IntSize(320, 320)))
        assertEquals(Color.Yellow, onRoot().captureToImage().toPixelMap()[40, 120])

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        // Check multiple mid-flight frames while Home is still exposed on the left: the Yellow
        // modifier-tagged box at [40, 120] must be hidden (showing Home's Black background).
        for (stepMs in listOf(40L, 60L, 40L)) {
            mainClock.advanceTimeBy(stepMs)
            waitForIdle()
            val midPixel = onRoot().captureToImage().toPixelMap()[40, 120]
            assertTrue(
                midPixel.red < 0.05f && midPixel.green < 0.05f && midPixel.blue < 0.05f,
                "Expected hideDuringSharedFlight box to stay hidden mid-flight (showing Black Home backdrop), got $midPixel",
            )
        }
        assertTrue(state.isKeyFlying("cover", IntSize(320, 320)))
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, flights.size)
        assertNull(flights[0].resolveTargetLayer(state.allocator))
        assertNotNull(flights[0].resolveSourceLayer(state.allocator))

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertFalse(state.isKeyFlying("cover", IntSize(320, 320)))

        // Pop back to Home and confirm the hidden box becomes visible again once settled.
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(Color.Yellow, onRoot().captureToImage().toPixelMap()[40, 120])
        mainClock.autoAdvance = true
    }

    @Test
    fun splitPaneOffsetHostComputesHostLocalBounds() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(5)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Row(Modifier.size(420.dp, 320.dp)) {
                    Spacer(Modifier.width(100.dp))
                    NavDisplay(
                        backStack = stack,
                        modifier = Modifier.size(320.dp),
                        effects = NavDisplayEffects.None,
                    ) {
                        entry<SharedHome> {
                            coordinator = LocalSharedTransitionCoordinator.current
                            Box(Modifier.fillMaxSize().background(Color.Black)) {
                                Box(
                                    Modifier
                                        .offset(x = 20.dp, y = 30.dp)
                                        .size(80.dp)
                                        .sharedElement("pane-item")
                                        .background(Color.Red),
                                )
                            }
                        }
                        entry<SharedDetail> {
                            Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                                Box(
                                    Modifier
                                        .offset(x = 120.dp, y = 130.dp)
                                        .size(100.dp)
                                        .sharedElement("pane-item")
                                        .background(Color.Blue),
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
        mainClock.advanceTimeBy(100)
        waitForIdle()
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, flights.size)
        assertEquals(Rect(20f, 30f, 100f, 110f), flights[0].resolveStartBounds())
        assertEquals(Rect(120f, 130f, 220f, 230f), flights[0].upperHandle.boundsInHost)
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        mainClock.autoAdvance = true
    }

    @Test
    fun expansionWithNestedSharedChildComputesCutoutAndSettlesCleanly() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(6)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                // Exercise the real default squircle source outline path so convexity regressions fail fast.
                LocalSquircleEnabled provides true,
            ) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.expansion(Color.DarkGray),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(140.dp)
                                    .navTransitionSource(detail, containerColor = Color.Gray, shape = RoundedCornerShape(16.dp))
                                    .background(Color.Gray)
                                    .padding(16.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .sharedElement("nested-cover", shape = RoundedCornerShape(8.dp))
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 160.dp, y = 160.dp)
                                    .size(120.dp)
                                    .sharedElement("nested-cover", shape = RoundedCornerShape(20.dp))
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        val expState = assertNotNull(expansion)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(100)
        waitForIdle()
        assertNotNull(expState.anchorState(detail).value)
        val cutouts = state.activeCutoutsForContainer(
            scopeKey = SharedHome,
            containerBoundsInHost = Rect(20f, 20f, 160f, 160f),
            hostSize = IntSize(320, 320),
        )
        assertEquals(1, cutouts.size)
        assertEquals(Rect(36f, 36f, 84f, 84f), cutouts[0].boundsInHost)
        // Ensure draw pass with ClipOp.Difference + overlay completes without error.
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[220, 220])

        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(100)
        waitForIdle()
        onRoot().captureToImage()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[50, 50])
        mainClock.autoAdvance = true
    }

    @Test
    fun popStartKeepsActiveBoundaryAcrossEarlyFrames() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(7)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(60.dp)
                                    .sharedElement("early-pop")
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 140.dp, y = 140.dp)
                                    .size(120.dp)
                                    .sharedElement("early-pop")
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        runOnIdle { stack.add(detail) }
        waitForIdle()
        assertNull(state.activeBoundary)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertNotNull(state.activeBoundary, "activeBoundary should engage on the first pop frame")

        // Step 1ms at a time across early pop frames where d falls inside [-SHARED_REST_EPSILON, 0f).
        repeat(16) { ms ->
            mainClock.advanceTimeBy(1)
            waitForIdle()
            assertNotNull(
                state.activeBoundary,
                "activeBoundary dropped at pop +${ms + 1}ms",
            )
        }

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }

    @Test
    fun expansionWithNestedSharedChildRedirectsContainerAndCoverOnPageSwitch() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail0 = SharedDetail(8)
        val detail1 = SharedDetail(9)
        val activePage = mutableIntStateOf(0)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSquircleEnabled provides true,
            ) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.expansion(Color.DarkGray),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 16.dp, y = 20.dp)
                                    .size(120.dp)
                                    .navTransitionSource(
                                        route = detail0,
                                        containerColor = Color.Gray,
                                        shape = RoundedCornerShape(16.dp),
                                        sourceKey = "card-0",
                                    )
                                    .background(Color.Gray)
                                    .padding(12.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .sharedElement("cover-0", shape = RoundedCornerShape(8.dp))
                                        .background(Color.Red),
                                )
                            }
                            Box(
                                Modifier
                                    .offset(x = 176.dp, y = 20.dp)
                                    .size(120.dp)
                                    .navTransitionSource(
                                        route = detail1,
                                        containerColor = Color.LightGray,
                                        shape = RoundedCornerShape(16.dp),
                                        sourceKey = "card-1",
                                    )
                                    .background(Color.LightGray)
                                    .padding(12.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .sharedElement("cover-1", shape = RoundedCornerShape(8.dp))
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                    entry<SharedDetail> {
                        NavExpansionReturnSource(sourceKey = "card-${activePage.intValue}")
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 80.dp, y = 80.dp)
                                    .size(160.dp)
                                    .sharedElement("cover-0", enabled = activePage.intValue == 0)
                                    .sharedElement("cover-1", enabled = activePage.intValue == 1)
                                    .background(if (activePage.intValue == 0) Color.Red else Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        val expState = assertNotNull(expansion)

        runOnIdle { stack.add(detail0) }
        waitForIdle()
        val initialAnchor = assertNotNull(expState.anchorState(detail0).value)
        assertEquals("card-0", initialAnchor.sourceKey)

        // Switch active pager item on Detail so both container and cover retarget to card-1.
        runOnIdle { activePage.intValue = 1 }
        waitForIdle()
        val redirectedAnchor = assertNotNull(expState.anchorState(detail0).value)
        assertEquals("card-1", redirectedAnchor.sourceKey)
        assertEquals(Rect(176f, 20f, 296f, 140f), redirectedAnchor.source?.currentBounds)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        val flights = state.resolveFlights(IntSize(320, 320))
        assertEquals(1, flights.size)
        assertEquals("cover-1", flights[0].sharedKey)
        assertEquals(Rect(188f, 32f, 236f, 80f), flights[0].resolveStartBounds())
        val card1Cutouts = state.activeCutoutsForContainer(
            scopeKey = SharedHome,
            containerBoundsInHost = Rect(176f, 20f, 296f, 140f),
            hostSize = IntSize(320, 320),
        )
        assertEquals(1, card1Cutouts.size)
        assertEquals(Rect(188f, 32f, 236f, 80f), card1Cutouts[0].boundsInHost)
        assertTrue(
            state.activeCutoutsForContainer(
                scopeKey = SharedHome,
                containerBoundsInHost = Rect(16f, 20f, 136f, 140f),
                hostSize = IntSize(320, 320),
            ).isEmpty(),
        )
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[40, 44])
        assertEquals(Color.Green, pixels[200, 44])
        mainClock.autoAdvance = true
    }

    @Test
    fun expansionReturnRedirectToMissingSourceDetachesStaleCard() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(10)
        val targetSourceKey = mutableStateOf("card-0")
        var expansion: NavExpansionState? = null
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSquircleEnabled provides true,
            ) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.expansion(Color.DarkGray),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        expansion = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(120.dp)
                                    .navTransitionSource(
                                        route = detail,
                                        containerColor = Color.Gray,
                                        shape = RoundedCornerShape(16.dp),
                                        sourceKey = "card-0",
                                    )
                                    .background(Color.Gray),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        NavExpansionReturnSource(sourceKey = targetSourceKey.value)
                        Box(Modifier.fillMaxSize().background(Color.DarkGray))
                    }
                }
            }
        }
        waitForIdle()
        val expState = assertNotNull(expansion)

        runOnIdle { stack.add(detail) }
        waitForIdle()
        val anchor = assertNotNull(expState.anchorState(detail).value)
        assertNotNull(anchor.source)

        runOnIdle { targetSourceKey.value = "card-offscreen" }
        waitForIdle()
        assertNull(anchor.source, "Redirecting to an unplaced card must detach the stale opening source")
        assertEquals("card-offscreen", anchor.sourceKey)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        onRoot().captureToImage()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(Color.Gray, onRoot().captureToImage().toPixelMap()[60, 60])
        mainClock.autoAdvance = true
    }

    @Test
    fun transitionWithoutSharedElementsNeverActivatesBoundary() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(11)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black))
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray))
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)
        assertFalse(state.hasAnyParticipants())
        assertNull(state.activeBoundary)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        assertFalse(state.hasAnyParticipants())
        assertNull(state.activeBoundary, "Overlay boundary must stay unmounted when no shared nodes exist")

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }

    @Test
    fun builtInAndCustomContentTransitionsRenderCorrectlyAndReleaseCompositeLayers() = runComposeUiTest {
        val strategies = listOf(
            SharedContentTransition.crossfade(0.4f),
            SharedContentTransition.scaleDissolve(),
            SharedContentTransition.dissolve(featherFraction = 0.45f, followTravelDirection = true),
            SharedContentTransition.dipThrough(dipColor = Color.Black, dipAlpha = 0.4f),
            SharedContentTransition.wipe(SharedContentTransition.WipeDirection.StartToEnd),
            SharedContentTransition.wipe(SharedContentTransition.WipeDirection.CircularReveal),
            SharedContentTransition.slide(SharedContentTransition.SlideDirection.EndToStart),
            SharedContentTransition.flip(SharedContentTransition.FlipAxis.Horizontal),
            SharedContentTransition.Crossfade.withBlur(maxRadius = 12.dp, directional = true),
            SharedContentTransition.scaleDissolve().withBlur(maxRadius = 12.dp),
            SharedContentTransition.dissolve().withBlur(maxRadius = 12.dp),
            SharedContentTransition.slide().withBlur(maxRadius = 12.dp),
            SharedContentTransition.flip().withBlur(maxRadius = 10.dp),
            SharedContentTransition.Crossfade.withBlur(maxRadius = 10.dp).withBlur(maxRadius = 10.dp),
            SharedContentTransition { scope ->
                // Custom zero-alpha split: source first, then hard-switch target past 0.2f.
                if (scope.hasSource) scope.drawSource()
                if (scope.hasTarget && scope.progress > 0.2f) scope.drawTarget(alpha = 1f)
            },
        )
        val activeStrategy = mutableStateOf(strategies.first())
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(20)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(80.dp)
                                    .sharedElement("hero-strategy", shape = RoundedCornerShape(12.dp))
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                            Box(
                                Modifier
                                    .offset(x = 120.dp, y = 120.dp)
                                    .size(140.dp)
                                    .sharedElement(
                                        key = "hero-strategy",
                                        shape = RoundedCornerShape(20.dp),
                                        spec = SharedElementSpec(contentTransition = activeStrategy.value),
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

        for (strategy in strategies) {
            runOnIdle { activeStrategy.value = strategy }
            waitForIdle()

            mainClock.autoAdvance = false
            runOnIdle { stack.add(detail) }
            mainClock.advanceTimeBy(80)
            waitForIdle()
            val midFrame = onRoot().captureToImage().toPixelMap()
            var paintedCount = 0
            for (y in 20 until 260 step 4) {
                for (x in 20 until 260 step 4) {
                    val c = midFrame[x, y]
                    // Compare against green to exclude neutral Color.DarkGray / Color.Black backgrounds.
                    if ((c.red - c.green) > 0.15f || (c.blue - c.green) > 0.15f) paintedCount++
                }
            }
            assertTrue(paintedCount > 20, "Strategy $strategy must paint visible chromatic flight pixels mid-flight")

            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[190, 190])

            runOnIdle { stack.removeLastOrNull() }
            mainClock.advanceTimeBy(120)
            waitForIdle()
            onRoot().captureToImage()
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            assertNull(state.activeBoundary)
            assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[60, 60])
            mainClock.autoAdvance = true
        }
    }

    @Test
    fun popFirstFramesNeverFlashBlankCard() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(21)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(90.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .sharedElement("card-pop", shape = RoundedCornerShape(14.dp))
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 40.dp, y = 40.dp)
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .sharedElement("card-pop", shape = RoundedCornerShape(24.dp))
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        runOnIdle { stack.add(detail) }
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[150, 150])

        // Pop from rest (both recording layers were reclaimed) and inspect every early frame.
        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        for (frameIndex in 0..4) {
            if (frameIndex > 0) {
                mainClock.advanceTimeByFrame()
            }
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            var cardPixels = 0
            for (y in 20 until 260 step 4) {
                for (x in 20 until 260 step 4) {
                    val c = pixels[x, y]
                    val isWhiteBackground = c.red > 0.95f && c.green > 0.95f && c.blue > 0.95f
                    if (!isWhiteBackground) cardPixels++
                }
            }
            assertTrue(
                cardPixels > 100,
                "Card flashed blank on pop frame $frameIndex (non-white pixels = $cardPixels)",
            )
        }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[65, 65])
        mainClock.autoAdvance = true
    }

    @Test
    fun sharedClipBoundsClipsFlightBeneathTopBarAndFiltersScrolledOffItem() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(22)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.None,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 0.dp, y = 80.dp)
                                    .size(width = 320.dp, height = 240.dp)
                                    .sharedClipBounds(),
                            ) {
                                // Completely behind top bar (host y = 10..60 < 80): must never fly.
                                Box(
                                    Modifier
                                        .offset(x = 200.dp, y = (-70).dp)
                                        .size(50.dp)
                                        .sharedElement("scrolled-off")
                                        .background(Color.Magenta),
                                )
                                // Partially under top bar (host y = 40..140): flies but stays clipped to y >= 80.
                                Box(
                                    Modifier
                                        .offset(x = 40.dp, y = (-40).dp)
                                        .size(100.dp)
                                        .sharedElement("clipped-card")
                                        .background(Color.Red),
                                )
                            }
                            Box(Modifier.size(width = 320.dp, height = 80.dp).background(Color.Blue))
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 0.dp, y = 80.dp)
                                    .size(width = 320.dp, height = 240.dp)
                                    .sharedClipBounds(),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 200.dp, y = 40.dp)
                                        .size(80.dp)
                                        .sharedElement("scrolled-off")
                                        .background(Color.Magenta),
                                )
                                Box(
                                    Modifier
                                        .offset(x = 40.dp, y = (-40).dp)
                                        .size(width = 240.dp, height = 200.dp)
                                        .sharedElement("clipped-card")
                                        .background(Color.Red),
                                )
                            }
                            Box(Modifier.size(width = 320.dp, height = 80.dp).background(Color.Blue))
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
        assertEquals(listOf<Any>("clipped-card"), flights.map { it.sharedKey })

        val pixels = onRoot().captureToImage().toPixelMap()
        // TopBar region (y = 60, right where the card extends upward) must stay strictly Blue.
        assertEquals(Color.Blue, pixels[90, 60])
        // Exposed viewport below TopBar must render the Red flying card.
        assertEquals(Color.Red, pixels[90, 110])

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        mainClock.autoAdvance = true
    }

    @Test
    fun clipToParentBoundsClipsChildArtworkInsideMorphingParentCard() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(23)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        val wideArcSpec = SharedElementSpec(boundsTransform = SharedBoundsTransform(arcBias = 1f))
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.None,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(width = 100.dp, height = 100.dp)
                                    .sharedBounds("parent-card", containerColor = Color.DarkGray)
                                    .background(Color.DarkGray),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 10.dp, y = 10.dp)
                                        .size(width = 80.dp, height = 80.dp)
                                        .sharedElement(
                                            key = "child-cover",
                                            clipToParentBounds = true,
                                            spec = wideArcSpec,
                                        )
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 180.dp, y = 20.dp)
                                    .size(width = 120.dp, height = 100.dp)
                                    .sharedBounds("parent-card", containerColor = Color.DarkGray)
                                    .background(Color.DarkGray),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 20.dp, y = 10.dp)
                                        .size(width = 80.dp, height = 80.dp)
                                        .sharedElement(
                                            key = "child-cover",
                                            clipToParentBounds = true,
                                            spec = wideArcSpec,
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
        val state = assertNotNull(coordinator)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()

        val flights = state.resolveFlights(IntSize(320, 320))
        val childFlight = flights.first { it.sharedKey == "child-cover" }
        assertTrue(childFlight.clipToParentBounds)
        assertEquals("parent-card", childFlight.parentBoundsSharedKey)

        // Parent card moves purely horizontally along y = 20..120; child has arcBias = 1f bowing
        // far below y = 120. With clipToParentBounds = true, no Red pixels may leak below y = 124.
        val pixels = onRoot().captureToImage().toPixelMap()
        var leakedRed = 0
        for (y in 126 until 260 step 4) {
            for (x in 20 until 300 step 4) {
                val c = pixels[x, y]
                if (c.red > 0.7f && c.green < 0.3f && c.blue < 0.3f) {
                    leakedRed++
                }
            }
        }
        assertEquals(0, leakedRed, "Child arc leaked outside parent sharedBounds silhouette")

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        mainClock.autoAdvance = true
    }

    @Test
    fun renderInSharedOverlayElevatesFloatingControlAboveFlyingElement() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(24)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.None,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(280.dp)
                                    .sharedElement("hero-bg")
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(280.dp)
                                    .sharedElement("hero-bg")
                                    .background(Color.Red),
                            )
                            // Elevated floating badge sitting directly over the flying Red hero.
                            Box(
                                Modifier
                                    .offset(x = 120.dp, y = 120.dp)
                                    .size(80.dp)
                                    .renderInSharedOverlay(zIndex = 2f)
                                    .background(Color.Green),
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
        // Advance a few frames so the elevated pin records and renders in the overlay.
        mainClock.advanceTimeBy(120)
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        // Center of elevated Green badge must stay strictly Green on top of the Red shared flight.
        assertEquals(Color.Green, pixels[160, 160])
        // Outside the badge, the Red flying element draws normally.
        assertEquals(Color.Red, pixels[60, 60])

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)
        assertEquals(Color.Green, onRoot().captureToImage().toPixelMap()[160, 160])
        mainClock.autoAdvance = true
    }

    @Test
    fun sharedClipBoundsWithClipPaddingClipsFullBleedScrollContainerBelowTopBar() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(25)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        val barInsets = PaddingValues(top = 80.dp)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.None,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .sharedClipBounds(clipPadding = barInsets),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 40.dp, y = 40.dp)
                                        .size(100.dp)
                                        .sharedElement("insets-card")
                                        .background(Color.Red),
                                )
                            }
                            Box(Modifier.size(width = 320.dp, height = 80.dp).background(Color.Blue))
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .sharedClipBounds(clipPadding = barInsets),
                            ) {
                                Box(
                                    Modifier
                                        .offset(x = 40.dp, y = 40.dp)
                                        .size(width = 240.dp, height = 200.dp)
                                        .sharedElement("insets-card")
                                        .background(Color.Red),
                                )
                            }
                            Box(Modifier.size(width = 320.dp, height = 80.dp).background(Color.Blue))
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertNotNull(coordinator)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, pixels[90, 60])
        assertEquals(Color.Red, pixels[90, 110])

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        mainClock.autoAdvance = true
    }

    @Test
    fun renderInSharedOverlayFollowsCustomFadeTransitionEntryAlpha() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(26)
        val fadeTransition = navGraphicsTransition(opaqueDepth = 1f) { scope ->
            val d = scope.relativeDepth
            if (d <= 0f) {
                alpha = (1f + d).coerceIn(0f, 1f)
            }
        }
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = fadeTransition,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 20.dp)
                                    .size(80.dp)
                                    .sharedElement("fade-hero")
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 20.dp, y = 140.dp)
                                    .size(120.dp)
                                    .sharedElement("fade-hero")
                                    .background(Color.Blue),
                            )
                            Box(
                                Modifier
                                    .offset(x = 200.dp, y = 20.dp)
                                    .size(60.dp)
                                    .renderInSharedOverlay(zIndex = 2f)
                                    .background(Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        // Advance a short step into the fade so the entering page is still translucent.
        mainClock.advanceTimeBy(48)
        waitForIdle()

        val midPinSample = onRoot().captureToImage().toPixelMap()[230, 50]
        assertTrue(
            midPinSample.green in 0.02f..0.85f,
            "Expected elevated pin to fade with entering page alpha instead of snapping to 1f, got $midPinSample",
        )

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val settledPinSample = onRoot().captureToImage().toPixelMap()[230, 50]
        assertTrue(
            settledPinSample.green > 0.95f,
            "Expected settled elevated pin to reach full opacity, got $settledPinSample",
        )
        mainClock.autoAdvance = true
    }

    @Test
    fun renderInSharedOverlayTransitionSlidesAndFadesBottomBarOutAboveFlight() = runComposeUiTest {
        val stack = navBackStackOf(SharedHome)
        val detail = SharedDetail(27)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp),
                    transition = NavTransitions.None,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedHome> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .sharedElement("bar-hero")
                                    .background(Color.Red),
                            )
                            Box(
                                Modifier
                                    .offset(x = 0.dp, y = 240.dp)
                                    .size(width = 320.dp, height = 80.dp)
                                    .renderInSharedOverlay(
                                        zIndex = 2f,
                                        transition = SharedOverlayPinTransition.fade() +
                                            SharedOverlayPinTransition.slideVertically { it },
                                    )
                                    .background(Color.Green),
                            )
                        }
                    }
                    entry<SharedDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .sharedElement("bar-hero")
                                    .background(Color.Red),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(Color.Green, onRoot().captureToImage().toPixelMap()[160, 260])

        mainClock.autoAdvance = false
        runOnIdle { stack.add(detail) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val midPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, midPixels[160, 245])
        val midBottom = midPixels[160, 315]
        assertTrue(
            midBottom.green in 0.05f..0.95f && midBottom.red in 0.05f..0.95f,
            "Expected sliding bottom bar to remain elevated and translucent over flying hero, got $midBottom",
        )

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[160, 315])

        runOnIdle { stack.removeLast() }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(Color.Green, onRoot().captureToImage().toPixelMap()[160, 260])
        mainClock.autoAdvance = true
    }
}
