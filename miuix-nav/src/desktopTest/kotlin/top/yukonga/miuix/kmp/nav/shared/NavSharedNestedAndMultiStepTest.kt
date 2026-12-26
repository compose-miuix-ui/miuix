// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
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
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.LocalSharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import top.yukonga.miuix.kmp.sharedtransition.sharedElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private data object OuterShell : NavKey

private data object OuterFullScreen : NavKey

private data object InnerTabFeed : NavKey

private data object InnerTabAlbum : NavKey

private data object MultiHome : NavKey

private data object MultiMiddle1 : NavKey

private data object MultiMiddle2 : NavKey

private data object MultiDetail : NavKey

@OptIn(ExperimentalTestApi::class, InternalSharedTransitionApi::class)
class NavSharedNestedAndMultiStepTest {

    @Test
    fun nestedNavDisplayTopEntryPairsWithOuterNavDisplayPushAndPop() = runComposeUiTest {
        val outerStack = navBackStackOf(OuterShell)
        val innerStack = navBackStackOf(InnerTabFeed)
        var outerCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null
        var innerCoordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = outerStack,
                    modifier = Modifier.size(320.dp, 400.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<OuterShell> {
                        outerCoordinator = LocalSharedTransitionCoordinator.current
                        Column(Modifier.fillMaxSize().background(Color.White)) {
                            // 60dp outer header above the nested NavDisplay.
                            Box(Modifier.fillMaxWidth().height(60.dp).background(Color.Gray))
                            NavDisplay(
                                backStack = innerStack,
                                modifier = Modifier.fillMaxSize(),
                                effects = NavDisplayEffects.None,
                            ) {
                                entry<InnerTabFeed> {
                                    innerCoordinator = LocalSharedTransitionCoordinator.current
                                    Box(Modifier.fillMaxSize().background(Color.LightGray)) {
                                        Box(
                                            Modifier
                                                .offset(x = 20.dp, y = 20.dp)
                                                .size(64.dp)
                                                .sharedElement(key = "feed-cover")
                                                .background(Color.Red),
                                        )
                                    }
                                }
                                entry<InnerTabAlbum> {
                                    Box(Modifier.fillMaxSize().background(Color.DarkGray)) {
                                        Box(
                                            Modifier
                                                .offset(x = 40.dp, y = 40.dp)
                                                .size(80.dp)
                                                .sharedElement(key = "album-cover")
                                                .background(Color.Green),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    entry<OuterFullScreen> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 60.dp, y = 120.dp)
                                    .size(200.dp)
                                    .sharedElement(key = "feed-cover")
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        val state = assertNotNull(outerCoordinator)
        // Inner NavDisplay must reuse the outer coordinator rather than shadowing it.
        assertTrue(state === innerCoordinator, "Expected nested NavDisplay to reuse outer coordinator")

        mainClock.autoAdvance = false
        runOnIdle { outerStack.add(OuterFullScreen) }
        mainClock.advanceTimeBy(80)
        waitForIdle()

        val boundary = assertNotNull(state.activeBoundary)
        assertEquals(OuterShell, boundary.lowerScopeKey)
        assertEquals(OuterFullScreen, boundary.upperScopeKey)

        val flights = state.resolveFlights(IntSize(320, 400), boundary)
        assertEquals(1, flights.size)
        val startBounds = assertNotNull(flights.single().resolveStartBounds())
        // 60dp outer header + 20dp inner offset = 80px top in outer host coordinates.
        assertEquals(20f, startBounds.left, 1f)
        assertEquals(80f, startBounds.top, 1f)
        onRoot().captureToImage()

        // Settle outer push.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)

        // Pop back to OuterShell -> inner feed card pairs in reverse.
        runOnIdle { outerStack.removeLastOrNull() }
        mainClock.advanceTimeBy(80)
        waitForIdle()
        assertNotNull(state.activeBoundary)
        assertEquals(1, state.resolveFlights(IntSize(320, 400)).size)
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertNull(state.activeBoundary)

        // Navigate inner stack to InnerTabAlbum; buried InnerTabFeed must NOT pair with OuterFullScreen.
        runOnIdle { innerStack.add(InnerTabAlbum) }
        mainClock.advanceTimeBy(1000)
        waitForIdle()

        runOnIdle { outerStack.add(OuterFullScreen) }
        mainClock.advanceTimeBy(80)
        waitForIdle()
        assertEquals(0, state.resolveFlights(IntSize(320, 400)).size)

        mainClock.advanceTimeBy(1000)
        waitForIdle()
        mainClock.autoAdvance = true
    }

    @Test
    fun multiPopAndMultiPushPairEndpointsDirectlyAcrossSkippedMiddleEntries() = runComposeUiTest {
        val stack = navBackStackOf(MultiHome)
        var coordinator: SharedTransitionCoordinator<GraphicsLayer>? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp, 320.dp),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<MultiHome> {
                        coordinator = LocalSharedTransitionCoordinator.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(x = 16.dp, y = 16.dp)
                                    .size(64.dp)
                                    .sharedElement(key = "multi-hero")
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<MultiMiddle1> {
                        Box(Modifier.fillMaxSize().background(Color.Gray))
                    }
                    entry<MultiMiddle2> {
                        Box(Modifier.fillMaxSize().background(Color.DarkGray))
                    }
                    entry<MultiDetail> {
                        Box(Modifier.fillMaxSize().background(Color.Black)) {
                            Box(
                                Modifier
                                    .offset(x = 80.dp, y = 100.dp)
                                    .size(160.dp)
                                    .sharedElement(key = "multi-hero")
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()
        val state = assertNotNull(coordinator)

        // MultiPush across 3 steps: [MultiHome] -> [MultiHome, MultiMiddle1, MultiMiddle2, MultiDetail]
        mainClock.autoAdvance = false
        runOnIdle {
            stack.addAll(listOf(MultiMiddle1, MultiMiddle2, MultiDetail))
        }
        mainClock.advanceTimeBy(96)
        waitForIdle()

        val pushBoundary = assertNotNull(state.activeBoundary, "Expected active shared boundary during MultiPush")
        assertEquals(MultiHome, pushBoundary.lowerScopeKey)
        assertEquals(MultiDetail, pushBoundary.upperScopeKey)
        assertEquals(1, state.resolveFlights(IntSize(320, 320), pushBoundary).size)
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1500)
        waitForIdle()
        assertNull(state.activeBoundary)

        // MultiPop across 3 steps: [MultiHome, MultiMiddle1, MultiMiddle2, MultiDetail] -> [MultiHome]
        // Sample across the entire animation including after top drops below upperIndex - 1 (where
        // MultiDetail slid past its own single-step exit threshold) to ensure the flight survives all
        // the way back to MultiHome.
        runOnIdle {
            stack.removeRange(1, stack.size)
        }
        val popProgressSamples = mutableListOf<Float>()
        repeat(45) {
            mainClock.advanceTimeBy(16)
            waitForIdle()
            val session = state.activeSession ?: return@repeat
            val flights = state.resolveFlights(IntSize(320, 320), session.boundary, session.allowFrozenFallback)
            if (flights.size == 1 && flights.single().resolveStartBounds() != null) {
                popProgressSamples.add(session.progressProvider())
            }
        }
        assertTrue(
            popProgressSamples.size >= 5 &&
                popProgressSamples.first() > 0.6f &&
                popProgressSamples.last() < 0.25f,
            "Expected MultiPop shared flight to survive the full 3-step return span, got $popProgressSamples",
        )
        onRoot().captureToImage()

        mainClock.advanceTimeBy(1500)
        waitForIdle()
        assertNull(state.activeBoundary)
        mainClock.autoAdvance = true
    }
}
