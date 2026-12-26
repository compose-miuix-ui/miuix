// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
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
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.RedirectNavExpansionReturn
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavSharedExpansionIntegrationTest {

    @Test
    fun topLevelNavSharedElementCutsOutCoverFromExpansionSourceAndRedirectsReturn() = runComposeUiTest {
        val backOwner = TestBackOwner()
        val stack = navBackStackOf(SharedTestRoute.Home)
        var activeDetailId by mutableIntStateOf(1)
        var expansionState: NavExpansionState? = null

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalNavigationEventDispatcherOwner provides backOwner,
            ) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = NavTransitions.expansion(containerColor = Color.White),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        expansionState = LocalNavExpansionState.current
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(10.dp, 20.dp)
                                    .size(100.dp)
                                    .navTransitionSource(
                                        route = SharedTestRoute.Detail,
                                        containerColor = Color.LightGray,
                                        sourceKey = "card-1",
                                    )
                                    .background(Color.LightGray),
                            ) {
                                Box(
                                    Modifier
                                        .offset(10.dp, 10.dp)
                                        .size(60.dp)
                                        .navSharedElement(
                                            key = "cover-1",
                                            zIndexInOverlay = 1f,
                                        )
                                        .background(Color.Red),
                                )
                            }
                            Box(
                                Modifier
                                    .offset(180.dp, 180.dp)
                                    .size(100.dp)
                                    .navTransitionSource(
                                        route = SharedTestRoute.SubDetail,
                                        containerColor = Color.LightGray,
                                        sourceKey = "card-2",
                                    )
                                    .background(Color.LightGray),
                            ) {
                                Box(
                                    Modifier
                                        .offset(10.dp, 10.dp)
                                        .size(60.dp)
                                        .navSharedElement(
                                            key = "cover-2",
                                            zIndexInOverlay = 1f,
                                        )
                                        .background(Color.Green),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        RedirectNavExpansionReturn(sourceKey = "card-$activeDetailId")
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(40.dp, 40.dp)
                                    .size(220.dp, 120.dp)
                                    .navSharedElement(
                                        key = "cover-$activeDetailId",
                                        zIndexInOverlay = 1f,
                                    )
                                    .background(if (activeDetailId == 1) Color.Red else Color.Green),
                            )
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
        val state = assertNotNull(expansionState)
        assertEquals("card-1", assertNotNull(state.anchorState(SharedTestRoute.Detail).value).sourceKey)

        runOnIdle { activeDetailId = 2 }
        waitForIdle()
        assertEquals("card-2", assertNotNull(state.anchorState(SharedTestRoute.Detail).value).sourceKey)

        mainClock.autoAdvance = false
        runOnIdle {
            backOwner.input.backStarted(NavigationEvent(progress = 0f))
            backOwner.input.backProgressed(NavigationEvent(progress = 0.50f))
        }
        mainClock.advanceTimeBy(32)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        val midGreen = pixels[185, 160]
        assertTrue(
            midGreen.green > 0.85f && midGreen.red < 0.2f && midGreen.blue < 0.2f,
            "Redirected shared Green cover must fly toward Card 2 midpoint (185,160), got $midGreen",
        )

        runOnIdle { backOwner.input.backCompleted() }
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home), stack.toList())
    }

    @Test
    fun predictiveBackScrubsSharedElement1To1AndNestedDisplaysStayIsolated() = runComposeUiTest {
        val backOwner = TestBackOwner()
        val outerStack = navBackStackOf(SharedTestRoute.Home, SharedTestRoute.Detail)
        val innerStack = navBackStackOf(SharedTestRoute.InnerA)

        var outerScopeRef: NavSharedTransitionScope? = null
        var innerScopeRef: NavSharedTransitionScope? = null
        var innerHomeState: NavSharedTransitionScope.SharedContentState? = null

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalNavigationEventDispatcherOwner provides backOwner,
            ) {
                NavDisplay(
                    backStack = outerStack,
                    modifier = Modifier.size(200.dp, 200.dp),
                    transition = NavTransitions.Fade,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        outerScopeRef = sharedScope
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(10.dp, 10.dp)
                                        .sharedElement(
                                            rememberSharedContentState("same-key"),
                                            navTransitionScope = LocalNavTransitionScope.current,
                                        )
                                        .size(40.dp)
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val outerShared = LocalNavSharedTransitionScope.current
                        Column(Modifier.fillMaxSize().background(Color.White)) {
                            with(outerShared) {
                                Box(
                                    Modifier
                                        .offset(110.dp, 110.dp)
                                        .sharedElement(
                                            rememberSharedContentState("same-key"),
                                            navTransitionScope = LocalNavTransitionScope.current,
                                        )
                                        .size(40.dp)
                                        .background(Color.Red),
                                )
                            }
                            NavDisplay(
                                backStack = innerStack,
                                modifier = Modifier.size(80.dp, 40.dp),
                                transition = NavTransitions.Fade,
                                effects = NavDisplayEffects.None,
                            ) {
                                entry<SharedTestRoute.InnerA> {
                                    val innerShared = LocalNavSharedTransitionScope.current
                                    innerScopeRef = innerShared
                                    with(innerShared) {
                                        val s = rememberSharedContentState("same-key")
                                        innerHomeState = s
                                        Box(Modifier.size(20.dp).sharedElement(s).background(Color.Blue))
                                    }
                                }
                                entry<SharedTestRoute.InnerB> {
                                    Box(Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertTrue(outerScopeRef !== innerScopeRef, "Nested NavDisplay must provide its own isolated NavSharedTransitionScope")
        assertFalse(innerHomeState!!.isMatchFound, "Inner single entry must not match outer entries sharing the same key")

        mainClock.autoAdvance = false
        runOnIdle {
            backOwner.input.backStarted(NavigationEvent(progress = 0f))
            backOwner.input.backProgressed(NavigationEvent(progress = 0.5f))
        }
        mainClock.advanceTimeBy(32)
        waitForIdle()

        assertTrue(outerScopeRef!!.isTransitionActive)
        val midGesturePixels = onRoot().captureToImage().toPixelMap()
        val scrubbedCenter = midGesturePixels[80, 80]
        assertTrue(
            scrubbedCenter.red > 0.9f && scrubbedCenter.green < 0.15f,
            "Predictive back at 50% must scrub shared element 1:1 to center (80,80), got $scrubbedCenter",
        )

        runOnIdle { backOwner.input.backCompleted() }
        mainClock.advanceTimeBy(800)
        waitForIdle()

        assertEquals(listOf<NavKey>(SharedTestRoute.Home), outerStack.toList())
        assertFalse(outerScopeRef.isTransitionActive)
        val homePixels = onRoot().captureToImage().toPixelMap()
        val homeCenter = homePixels[30, 30]
        assertTrue(homeCenter.red > 0.9f, "Returned hero must settle at Home (30,30), got $homeCenter")
    }

    @Test
    fun clippedHeroRemainsVisibleOnProgrammaticPopAndPredictiveBackAfterSettling() = runComposeUiTest {
        val backOwner = TestBackOwner()
        val stack = navBackStackOf(SharedTestRoute.Home)

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalNavigationEventDispatcherOwner provides backOwner,
            ) {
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
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState("clipped-hero"),
                                            clipInOverlayDuringTransition = OverlayClip(CircleShape),
                                        )
                                        .size(60.dp)
                                        .clip(CircleShape)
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
                                        .offset(160.dp, 160.dp)
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState("clipped-hero"),
                                            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp)),
                                        )
                                        .size(120.dp, 80.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()

        runOnIdle { stack.add(SharedTestRoute.Detail) }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(184)
        waitForIdle()

        val midPopPixels = onRoot().captureToImage().toPixelMap()
        val midPopCenter = midPopPixels[135, 125]
        assertTrue(
            midPopCenter.red > 0.9f && midPopCenter.green < 0.15f && midPopCenter.blue < 0.15f,
            "Clipped hero must remain visibly painted mid-pop at (135,125), got $midPopCenter",
        )

        mainClock.advanceTimeBy(400)
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home), stack.toList())

        mainClock.autoAdvance = true
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle {
            backOwner.input.backStarted(NavigationEvent(progress = 0f))
            backOwner.input.backProgressed(NavigationEvent(progress = 0.5f))
        }
        mainClock.advanceTimeBy(32)
        waitForIdle()

        val midBackPixels = onRoot().captureToImage().toPixelMap()
        val midBackCenter = midBackPixels[135, 125]
        assertTrue(
            midBackCenter.red > 0.9f && midBackCenter.green < 0.15f && midBackCenter.blue < 0.15f,
            "Clipped hero must remain visibly painted mid predictive back at (135,125), got $midBackCenter",
        )
        runOnIdle { backOwner.input.backCancelled() }
        mainClock.advanceTimeBy(500)
        waitForIdle()
    }
}
