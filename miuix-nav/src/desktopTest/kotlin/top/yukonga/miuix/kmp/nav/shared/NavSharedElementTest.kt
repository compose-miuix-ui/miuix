// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.shared.internal.NavShapeMorph
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavSharedElementTest {

    @Test
    fun heroSharedElementElevatesIntoOverlayAndStripsPageSlideTransforms() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        val linearSlide = linearSlideTransition(parallax = 0.25f)

        var homeState: NavSharedTransitionScope.SharedContentState? = null
        var detailState: NavSharedTransitionScope.SharedContentState? = null
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 300.dp),
                    transition = linearSlide,
                    effects = NavDisplayEffects(enableCornerClip = false, dimAmount = 0.5f),
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        outerScope = sharedScope
                        with(sharedScope) {
                            val state = rememberSharedContentState("hero-box")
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
                            val state = rememberSharedContentState("hero-box")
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
                }
            }
        }
        waitForIdle()
        assertFalse(outerScope!!.isTransitionActive)
        assertFalse(homeState!!.isMatchFound)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(184)
        waitForIdle()

        assertTrue(outerScope.isTransitionActive)
        assertTrue(homeState.isMatchFound)
        assertTrue(detailState!!.isMatchFound)

        val midPixels = onRoot().captureToImage().toPixelMap()
        val midCenter = midPixels[140, 140]
        assertTrue(
            midCenter.red > 0.9f && midCenter.green < 0.15f && midCenter.blue < 0.15f,
            "Expected elevated red hero at (140,140), got $midCenter",
        )
        val oldSourcePixel = midPixels[35, 35]
        assertTrue(
            abs(oldSourcePixel.red - oldSourcePixel.blue) < 0.1f,
            "In-place source must not double-draw red while elevated in overlay, got $oldSourcePixel",
        )

        mainClock.advanceTimeBy(400)
        waitForIdle()
        assertFalse(outerScope.isTransitionActive)
        val settledPixels = onRoot().captureToImage().toPixelMap()
        val targetCenter = settledPixels[230, 230]
        assertTrue(
            targetCenter.red > 0.9f && targetCenter.green < 0.15f,
            "Settled target at (230,230) must render in place, got $targetCenter",
        )
    }

    @Test
    fun navSharedElementRendersSingleLayerWithoutForcedCrossfade() = runComposeUiTest {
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
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(20.dp, 20.dp)
                                    .navSharedElement(key = "single-layer")
                                    .size(60.dp)
                                    .background(Color.Red),
                            )
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .offset(180.dp, 180.dp)
                                    .navSharedElement(key = "single-layer")
                                    .size(100.dp)
                                    .background(Color.Blue),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(184)
        waitForIdle()

        val midPixels = onRoot().captureToImage().toPixelMap()
        val midCenter = midPixels[140, 140]
        assertTrue(
            midCenter.blue > 0.9f && midCenter.red < 0.1f && midCenter.green < 0.1f,
            "navSharedElement must draw one continuous layer at alpha=1f without red/blue crossfade, got $midCenter",
        )
        val oldSource = midPixels[35, 35]
        assertTrue(
            oldSource.red > 0.9f && oldSource.green > 0.9f && oldSource.blue > 0.9f,
            "Source position must remain clear white while elevated, got $oldSource",
        )
    }

    @Test
    fun elevatedChromeRendersAboveSharedElementsAndParentClipContainsNestedChildren() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        var homeChildState: NavSharedTransitionScope.SharedContentState? = null
        var homeParentState: NavSharedTransitionScope.SharedContentState? = null

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(240.dp, 240.dp),
                    transition = linearFadeTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            val pState = rememberSharedContentState("parent-card")
                            val cState = rememberSharedContentState("nested-badge")
                            homeParentState = pState
                            homeChildState = cState
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .renderInSharedTransitionScopeOverlay(zIndexInOverlay = 5f)
                                        .size(240.dp, 60.dp)
                                        .background(Color.Blue),
                                )
                                Box(
                                    Modifier
                                        .offset(20.dp, 140.dp)
                                        .sharedBounds(
                                            sharedContentState = pState,
                                            zIndexInOverlay = 0f,
                                            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(30.dp)),
                                            containerColor = Color.Green,
                                        )
                                        .size(80.dp, 80.dp),
                                ) {
                                    Box(
                                        Modifier
                                            .sharedElement(cState, zIndexInOverlay = 1f)
                                            .size(80.dp, 80.dp)
                                            .background(Color.Red),
                                    )
                                }
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            val pState = rememberSharedContentState("parent-card")
                            val cState = rememberSharedContentState("nested-badge")
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .offset(20.dp, 0.dp)
                                        .sharedBounds(
                                            sharedContentState = pState,
                                            zIndexInOverlay = 0f,
                                            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(30.dp)),
                                            containerColor = Color.Green,
                                        )
                                        .size(80.dp, 80.dp),
                                ) {
                                    Box(
                                        Modifier
                                            .sharedElement(cState, zIndexInOverlay = 1f)
                                            .size(80.dp, 80.dp)
                                            .background(Color.Red),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertSame(homeParentState, homeChildState!!.parentSharedContentState)

        mainClock.autoAdvance = false
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(284)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        val overlap = pixels[60, 48]
        assertTrue(
            overlap.blue > 0.85f && overlap.red < 0.15f,
            "Elevated chrome at zIndex=5f must render above shared element at zIndex=1f, got $overlap",
        )
        val body = pixels[60, 80]
        assertTrue(
            body.red > 0.85f && body.blue < 0.15f,
            "Shared element body below chrome must be Red, got $body",
        )
        val clippedCorner = pixels[21, 113]
        assertTrue(
            clippedCorner.red > 0.85f && clippedCorner.green > 0.85f && clippedCorner.blue > 0.85f,
            "Nested sharedElement corner at (21,113) must be clipped by ParentClip rounded corners, got $clippedCorner",
        )
    }

    @Test
    fun scrolledOffscreenSourceGracefullySkipsOverlayMatchWhenRenderOnlyWhenVisible() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        var targetItemIndex by mutableIntStateOf(0)
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            val listState = rememberLazyListState()
            LaunchedEffect(targetItemIndex) {
                if (targetItemIndex > 0) listState.scrollToItem(targetItemIndex)
            }
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(200.dp, 120.dp),
                    transition = NavTransitions.Fade,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        outerScope = sharedScope
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                            items(20) { index ->
                                with(sharedScope) {
                                    Box(
                                        Modifier
                                            .padding(4.dp)
                                            .then(
                                                if (index == 0) {
                                                    Modifier.sharedElement(rememberSharedContentState("item-0"))
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .size(180.dp, 40.dp)
                                            .background(if (index == 0) Color.Red else Color.LightGray),
                                    )
                                }
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Box(Modifier.fillMaxSize().background(Color.White)) {
                                Box(
                                    Modifier
                                        .align(Alignment.Center)
                                        .sharedElement(rememberSharedContentState("item-0"))
                                        .size(100.dp, 60.dp)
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

        runOnIdle { targetItemIndex = 15 }
        waitForIdle()

        runOnIdle { stack.removeLastOrNull() }
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home), stack.toList())
        assertFalse(outerScope!!.isTransitionActive)
    }

    @Test
    fun shapeMorphInterpolatesRoundedConicAndGenericContoursWithinBounds() = runComposeUiTest {
        setContent { Box(Modifier.size(10.dp)) }
        waitForIdle()

        val morph = NavShapeMorph()
        val density = Density(2f)
        val bounds = Rect(20f, 30f, 220f, 130f)

        // Circular corner preservation: CircleShape (60x60) <-> RoundedCornerShape(20.dp) (240x120)
        // must produce symmetric circular corners inside a wide rect, not ovally stretched radii.
        val roundedPath = morph.morphClipPath(
            lowerShape = CircleShape,
            lowerSize = Size(60f, 60f),
            upperShape = RoundedCornerShape(20.dp),
            upperSize = Size(240f, 120f),
            currentBounds = bounds,
            progress = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
        )
        assertNotNull(roundedPath)
        val roundedBounds = roundedPath.getBounds()
        assertTrue(abs(roundedBounds.left - bounds.left) < 1f)
        assertTrue(abs(roundedBounds.right - bounds.right) < 1f)
        assertTrue(abs(roundedBounds.top - bounds.top) < 1f)
        assertTrue(abs(roundedBounds.bottom - bounds.bottom) < 1f)

        val starShape = GenericShape { size, _ ->
            repeat(10) { i ->
                val angle = -PI / 2.0 + i * PI / 5.0
                val r = if (i % 2 == 0) 0.5f else 0.24f
                val x = size.width * (0.5f + (r * cos(angle)).toFloat())
                val y = size.height * (0.5f + (r * sin(angle)).toFloat())
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        val genericPath = morph.morphClipPath(
            lowerShape = starShape,
            lowerSize = Size(80f, 80f),
            upperShape = CircleShape,
            upperSize = Size(160f, 160f),
            currentBounds = Rect(20f, 30f, 140f, 150f),
            progress = 0.4f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
        )
        assertNotNull(genericPath)
        val genericBounds = genericPath.getBounds()
        assertTrue(genericBounds.width > 96f)
        assertTrue(genericBounds.height > 96f)
    }
}
