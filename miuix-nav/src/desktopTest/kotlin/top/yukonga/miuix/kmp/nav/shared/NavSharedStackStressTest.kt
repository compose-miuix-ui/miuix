// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavSharedStackStressTest {

    @Test
    fun depthCulledOriginRetainsSharedSnapshotAcrossMultiPushAndReconnectsOnReturn() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)

        var homeState: NavSharedTransitionScope.SharedContentState? = null
        var detailState: NavSharedTransitionScope.SharedContentState? = null
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = linearFadeTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        outerScope = sharedScope
                        with(sharedScope) {
                            val state = rememberSharedContentState("retained-hero")
                            homeState = state
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 20.dp)
                                        .sharedElement(state)
                                        .size(60.dp)
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            val state = rememberSharedContentState("retained-hero")
                            detailState = state
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(180.dp, 180.dp)
                                        .sharedElement(state)
                                        .size(100.dp)
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.SubDetail> {
                        Box(Modifier.fillMaxSize().background(Color.LightGray))
                    }
                }
            }
        }
        waitForIdle()

        runOnIdle { stack.add(SharedTestRoute.Detail) }
        waitForIdle()
        assertTrue(detailState!!.isMatchFound)

        runOnIdle { stack.add(SharedTestRoute.SubDetail) }
        waitForIdle()
        assertTrue(
            detailState.isMatchFound,
            "Detail must keep isMatchFound=true via RetainedSharedSnapshot while Home is depth-culled",
        )

        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()
        assertTrue(detailState.isMatchFound)

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(184)
        waitForIdle()

        val midPixels = onRoot().captureToImage().toPixelMap()
        val midCenter = midPixels[140, 140]
        assertTrue(
            midCenter.red > 0.9f && midCenter.green < 0.15f && midCenter.blue < 0.15f,
            "Returning after depth-cull must animate hero smoothly through (140,140), got $midCenter",
        )

        mainClock.advanceTimeBy(400)
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home), stack.toList())
        assertFalse(outerScope!!.isTransitionActive)
        assertFalse(homeState!!.isMatchFound, "Settled lone Home entry must release match state")
    }

    @Test
    fun rapidSiblingMultiPushRetainsSharedOriginBoundsAcrossDepthCull() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        var secondDetailState: NavSharedTransitionScope.SharedContentState? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = linearFadeTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 20.dp)
                                        .sharedElement(rememberSharedContentState("hero-a"))
                                        .size(60.dp)
                                        .background(Color.Red),
                                )
                                Box(
                                    Modifier
                                        .offset(120.dp, 20.dp)
                                        .sharedElement(rememberSharedContentState("hero-b"))
                                        .size(60.dp)
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(160.dp, 160.dp)
                                        .sharedElement(rememberSharedContentState("hero-a"))
                                        .size(80.dp)
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.SubDetail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            val state = rememberSharedContentState("hero-b")
                            secondDetailState = state
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(160.dp, 160.dp)
                                        .sharedElement(state)
                                        .size(80.dp)
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()

        runOnIdle {
            stack.add(SharedTestRoute.Detail)
            stack.add(SharedTestRoute.SubDetail)
        }
        waitForIdle()
        assertTrue(
            assertNotNull(secondDetailState).isMatchFound,
            "Rapidly pushed sibling SubDetail must still match Home's retained shared origin bounds",
        )
    }

    @Test
    fun rapidSingleSharedElementPushPopRevivalPreservesSharedAnimationWithoutCrash() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        var detailState: NavSharedTransitionScope.SharedContentState? = null
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = NavTransitions.Fade,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        outerScope = sharedScope
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 20.dp)
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState("rapid-hero"),
                                            clipInOverlayDuringTransition = OverlayClip(CircleShape),
                                        )
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            val state = rememberSharedContentState("rapid-hero")
                            detailState = state
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(160.dp, 160.dp)
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .sharedElement(
                                            sharedContentState = state,
                                            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp)),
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
        val intervals = listOf(16L, 32L, 48L, 80L, 160L, 32L, 16L, 240L)
        for (step in intervals) {
            runOnIdle { if (stack.lastOrNull() != SharedTestRoute.Detail) stack.add(SharedTestRoute.Detail) }
            mainClock.advanceTimeBy(step)
            waitForIdle()
            runOnIdle { if (stack.size > 1) stack.removeLastOrNull() }
            mainClock.advanceTimeBy(step)
            waitForIdle()
        }

        runOnIdle { if (stack.lastOrNull() != SharedTestRoute.Detail) stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(180)
        waitForIdle()

        assertTrue(assertNotNull(detailState).isMatchFound, "Rapidly revived shared element must keep matchFound=true")
        val pixels = onRoot().captureToImage().toPixelMap()
        var foundHeroInCorridor = false
        for (coord in 90..170 step 10) {
            val c = pixels[coord, coord]
            if (c.red > 0.85f && c.green < 0.25f && c.blue < 0.25f) {
                foundHeroInCorridor = true
                break
            }
        }
        assertTrue(foundHeroInCorridor, "Shared hero must animate through midpoint corridor after rapid push/pop cycles")

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home, SharedTestRoute.Detail), stack.toList())
        assertFalse(assertNotNull(outerScope).isTransitionActive)
    }

    @Test
    fun pushWhilePreviousTransitionIsRunningHandsOffOriginToOverlay() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.SubDetail)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = linearSlideTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.SubDetail> {
                        Box(Modifier.fillMaxSize().background(Color.LightGray))
                    }
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 20.dp)
                                        .size(60.dp)
                                        .sharedElement(rememberSharedContentState("mid-run-hero"))
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail>(
                        transition = linearFadeTransition(),
                    ) {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(180.dp, 180.dp)
                                        .size(100.dp)
                                        .sharedElement(rememberSharedContentState("mid-run-hero"))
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
        runOnIdle { stack.add(SharedTestRoute.Home) }
        mainClock.advanceTimeBy(120)
        waitForIdle()
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(320)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        val originCenter = pixels[50, 50]
        assertTrue(
            originCenter.red > 0.85f && originCenter.green > 0.85f && originCenter.blue > 0.85f,
            "Home origin at (50,50) must hand off to overlay rather than staying drawn in place, got $originCenter",
        )
        var foundHeroInCorridor = false
        for (coord in 90..190 step 10) {
            val c = pixels[coord, coord]
            if (c.red > 0.85f && c.green < 0.25f && c.blue < 0.25f) {
                foundHeroInCorridor = true
                break
            }
        }
        assertTrue(foundHeroInCorridor, "Shared hero must animate in overlay when pushed mid-transition")

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.SubDetail, SharedTestRoute.Home, SharedTestRoute.Detail), stack.toList())
    }

    @Test
    fun continuousMultiPopReengagesOverlayHandoffWhenCrossingLowerSharedBoundary() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = linearFadeTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 20.dp)
                                        .size(60.dp)
                                        .sharedElement(rememberSharedContentState("multipop-hero"))
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(180.dp, 180.dp)
                                        .size(100.dp)
                                        .sharedElement(rememberSharedContentState("multipop-hero"))
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.SubDetail> {
                        Box(Modifier.fillMaxSize().background(Color.White))
                    }
                }
            }
        }
        waitForIdle()

        runOnIdle { stack.add(SharedTestRoute.Detail) }
        waitForIdle()
        runOnIdle { stack.add(SharedTestRoute.SubDetail) }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle {
            stack.removeLastOrNull()
            stack.removeLastOrNull()
        }
        mainClock.advanceTimeBy(300)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        val detailRestCenter = pixels[230, 230]
        assertTrue(
            detailRestCenter.red > 0.85f && detailRestCenter.green > 0.85f && detailRestCenter.blue > 0.85f,
            "Detail hero at rest position (230,230) must hand off to overlay during continuous multi-pop, got $detailRestCenter",
        )
        var foundHeroInCorridor = false
        for (coord in 80..180 step 10) {
            val c = pixels[coord, coord]
            if (c.red > 0.85f && c.green < 0.25f && c.blue < 0.25f) {
                foundHeroInCorridor = true
                break
            }
        }
        assertTrue(foundHeroInCorridor, "Shared hero must render in overlay across continuous multi-pop")

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home), stack.toList())
    }
}
