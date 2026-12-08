// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.shared.internal.NavShapeMorph
import top.yukonga.miuix.kmp.nav.transition.NavMotion
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.navGraphicsTransition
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

private sealed interface SharedTestRoute : NavKey {
    data object Home : SharedTestRoute
    data object Detail : SharedTestRoute
    data object InnerA : SharedTestRoute
    data object InnerB : SharedTestRoute
}

@OptIn(ExperimentalTestApi::class)
class NavSharedTransitionTest {

    @Test
    fun heroSharedElementElevatesIntoOverlayAndStripsPageSlideTransforms() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        // Linear 400ms slide transition to inspect exact 50% progress geometry and pixel colors.
        val linearSlide = navGraphicsTransition(
            motion = NavMotion(
                programmatic = NavSettleSpec.Tween(
                    durationMillis = 400,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
            ),
        ) { scope ->
            val d = scope.relativeDepth
            val w = scope.layoutSize.width.toFloat()
            translationX = if (d <= 0f) (-d).coerceIn(0f, 1f) * w else -0.25f * d.coerceIn(0f, 1f) * w
        }

        var homeState: NavSharedTransitionScope.SharedContentState? = null
        var detailState: NavSharedTransitionScope.SharedContentState? = null
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides Density(1f)) {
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
        // Advance to ~50% of 400ms linear tween: lower=(20,20,80,80), upper=(180,180,280,280)
        // -> interpolated mid bounds ≈ (100, 100, 180, 180), center = (140, 140).
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(184)
        waitForIdle()

        assertTrue(outerScope.isTransitionActive)
        assertTrue(homeState.isMatchFound)
        assertTrue(detailState!!.isMatchFound)

        val midPixels = onRoot().captureToImage().toPixelMap()
        // Center of interpolated overlay box (140, 140) must be bright Red (undimmed by scrim!).
        val midCenter = midPixels[140, 140]
        assertTrue(
            midCenter.red > 0.9f && midCenter.green < 0.15f && midCenter.blue < 0.15f,
            "Expected elevated red hero at (140,140), got $midCenter",
        )
        // Original source slot (35, 35) must be punched out (showing dimmed white background, not red).
        val oldSourcePixel = midPixels[35, 35]
        assertTrue(
            abs(oldSourcePixel.red - oldSourcePixel.blue) < 0.1f,
            "In-place source must not double-draw red while elevated in overlay, got $oldSourcePixel",
        )

        // Finish transition -> settles at target (180..280, 180..280) and drops out of overlay.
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
    fun elevatedChromeRendersAboveSharedElementsAndParentClipContainsNestedChildren() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        val linearFade = navGraphicsTransition(
            motion = NavMotion(
                programmatic = NavSettleSpec.Tween(
                    durationMillis = 400,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
            ),
        ) { scope ->
            val d = scope.relativeDepth
            if (d <= 0f) alpha = (1f + d).coerceIn(0f, 1f)
        }

        var homeChildState: NavSharedTransitionScope.SharedContentState? = null
        var homeParentState: NavSharedTransitionScope.SharedContentState? = null

        setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(240.dp, 240.dp),
                    transition = linearFade,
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
                                // Top bar elevated at zIndex = 5f over the top 60px.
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
                                    // Oversized red child at top-left corner (0,0) to verify ParentClip
                                    // trims its sharp top-left corner to the parent's 30px rounded clip!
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
        // At ~75% progress, the box sits around y = 35..115, overlapping the 0..60 Blue top bar!
        mainClock.advanceTimeBy(32)
        mainClock.advanceTimeBy(284)
        waitForIdle()

        val pixels = onRoot().captureToImage().toPixelMap()
        // (60, 48) is inside both the top bar (y=0..60) and the flying red shared element:
        // Blue chrome (zIndex = 5f) must render ON TOP of the Red shared element (zIndex = 1f).
        val overlap = pixels[60, 48]
        assertTrue(
            overlap.blue > 0.85f && overlap.red < 0.15f,
            "Elevated chrome at zIndex=5f must render above shared element at zIndex=1f, got $overlap",
        )
        // (60, 80) is below the top bar and inside the flying shared element -> must be Red.
        val body = pixels[60, 80]
        assertTrue(
            body.red > 0.85f && body.blue < 0.15f,
            "Shared element body below chrome must be Red, got $body",
        )
        // Bottom-left sharp corner outside the 30px rounded parent clip must remain White (clipped by ParentClip!).
        // Find exact bottom of the flying rect around y ~ 115, x = 21 (1px inside left edge, 1px inside bottom edge).
        val clippedCorner = pixels[21, 113]
        assertTrue(
            clippedCorner.red > 0.85f && clippedCorner.green > 0.85f && clippedCorner.blue > 0.85f,
            "Nested sharedElement corner at (21,113) must be clipped by ParentClip rounded corners, got $clippedCorner",
        )
    }

    @Test
    fun remeasureToBoundsAnimatedPlaceholderAndSkipToLookaheadSizeWorkTogether() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        val linearFade = navGraphicsTransition(
            motion = NavMotion(
                programmatic = NavSettleSpec.Tween(
                    durationMillis = 400,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
            ),
        ) { scope ->
            val d = scope.relativeDepth
            if (d <= 0f) alpha = (1f + d).coerceIn(0f, 1f)
        }

        var remeasuredDetailSize = IntSize.Zero
        var skippedChildSize = IntSize.Zero
        var detailSiblingX = 0f

        setContent {
            androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp, 200.dp),
                    transition = linearFade,
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Row(Modifier.fillMaxSize()) {
                                Box(
                                    Modifier
                                        .sharedBounds(
                                            sharedContentState = rememberSharedContentState("grow-box"),
                                            resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                            placeholderSize = NavSharedTransitionScope.PlaceholderSize.AnimatedSize,
                                        )
                                        .size(60.dp, 60.dp),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        val sharedScope = LocalNavSharedTransitionScope.current
                        with(sharedScope) {
                            Row(Modifier.fillMaxSize()) {
                                Box(
                                    Modifier
                                        .sharedBounds(
                                            sharedContentState = rememberSharedContentState("grow-box"),
                                            resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                            placeholderSize = NavSharedTransitionScope.PlaceholderSize.AnimatedSize,
                                        )
                                        .size(180.dp, 100.dp)
                                        .onSizeChanged { remeasuredDetailSize = it },
                                ) {
                                    Box(
                                        Modifier
                                            .skipToLookaheadSize()
                                            .size(180.dp, 40.dp)
                                            .onSizeChanged { skippedChildSize = it },
                                    )
                                }
                                Box(
                                    Modifier
                                        .size(30.dp)
                                        .onGloballyPositioned { detailSiblingX = it.positionInRoot().x },
                                )
                            }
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

        // Mid-transition: RemeasureToBounds measures the detail box between 60 and 180 (not settled 180),
        // PlaceholderSize.AnimatedSize shifts the sibling to match, while skipToLookaheadSize keeps 180!
        assertTrue(
            remeasuredDetailSize.width in 85..155,
            "Expected intermediate remeasured width in 85..155, got ${remeasuredDetailSize.width}",
        )
        assertEquals(
            remeasuredDetailSize.width.toFloat(),
            detailSiblingX,
            1.5f,
            "AnimatedSize placeholder must push sibling X ($detailSiblingX) to match animated width (${remeasuredDetailSize.width})",
        )
        assertEquals(
            180,
            skippedChildSize.width,
            "skipToLookaheadSize child must stay at its 180px lookahead width during transition",
        )

        mainClock.advanceTimeBy(400)
        waitForIdle()
        assertEquals(180, remeasuredDetailSize.width)
        assertEquals(180f, detailSiblingX, 1f)
    }

    private class TestBackOwner : NavigationEventDispatcherOwner {
        override val navigationEventDispatcher = NavigationEventDispatcher()
        val input = DirectNavigationEventInput().also { navigationEventDispatcher.addInput(it) }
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
            androidx.compose.runtime.CompositionLocalProvider(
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
                            // Nested NavDisplay using the EXACT same key "same-key" — must NOT
                            // collide with the outer NavDisplay's match registry!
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

        // Start predictive back at 50% progress: red box must scrub halfway back from (110,110) to (10,10) -> (60,60), center=(80,80)!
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

        // Commit predictive back -> pops Detail and settles cleanly back to Home (10..50, 10..50).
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
    fun scrolledOffscreenSourceGracefullySkipsOverlayMatchWhenRenderOnlyWhenVisible() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        var targetItemIndex by mutableIntStateOf(0)
        var outerScope: NavSharedTransitionScope? = null

        setContent {
            val listState = rememberLazyListState()
            androidx.compose.runtime.LaunchedEffect(targetItemIndex) {
                if (targetItemIndex > 0) listState.scrollToItem(targetItemIndex)
            }
            androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides Density(1f)) {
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

        // Scroll Home's LazyColumn far past item 0 while covered, then pop Detail:
        // item 0 is offscreen, so return must gracefully fall back without crashing or wedging.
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
        val bounds = Rect(20f, 30f, 140f, 150f)

        // Fast rounded path: CircleShape <-> RectangleShape
        val roundedPath = morph.morphClipPath(
            lowerShape = CircleShape,
            lowerSize = Size(60f, 60f),
            upperShape = RectangleShape,
            upperSize = Size(200f, 200f),
            currentBounds = bounds,
            progress = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
        )
        assertNotNull(roundedPath)
        val roundedBounds = roundedPath.getBounds()
        assertTrue(abs(roundedBounds.left - bounds.left) < 1f)
        assertTrue(abs(roundedBounds.right - bounds.right) < 1f)

        // Generic contour + Skia Conic path: 5-point star <-> CircleShape (conic segments in Skia)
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
            currentBounds = bounds,
            progress = 0.4f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
        )
        assertNotNull(genericPath)
        val genericBounds = genericPath.getBounds()
        assertTrue(genericBounds.width > bounds.width * 0.8f)
        assertTrue(genericBounds.height > bounds.height * 0.8f)
    }
}
