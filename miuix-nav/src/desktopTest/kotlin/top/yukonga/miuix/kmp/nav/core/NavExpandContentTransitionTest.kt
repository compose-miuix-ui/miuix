// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.transition.NavExpansionReturnSource
import top.yukonga.miuix.kmp.nav.transition.NavTransitionCorners
import top.yukonga.miuix.kmp.nav.transition.NavTransitionDefaults
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.withBlur
import top.yukonga.miuix.kmp.sharedtransition.withRenderEffect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private data object ExpandHandoffRoot : NavKey

private data class ExpandHandoffDetail(val id: Int) : NavKey

@OptIn(ExperimentalTestApi::class)
class NavExpandContentTransitionTest {
    @Test
    fun expansionRouteContentTransitionRunsDuringPushAndPop() = runComposeUiTest {
        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(1)
        val seenProgresses = mutableListOf<Float>()
        var sawBothLayers = false
        val probe = SharedContentTransition { scope ->
            seenProgresses += scope.progress
            if (scope.hasSource && scope.hasTarget) {
                sawBothLayers = true
            }
            if (scope.progress < 0.5f) {
                scope.drawSource()
            } else {
                scope.drawTarget()
            }
        }
        setContent {
            NavDisplay(
                backStack = stack,
                effects = NavDisplayEffects.None,
                transition = NavTransitions.expansion(
                    containerColor = Color.Blue,
                    contentTransition = probe,
                ),
            ) {
                entry<ExpandHandoffRoot> {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        Box(
                            Modifier
                                .size(100.dp)
                                .testTag("card")
                                .navTransitionSource(detail, containerColor = Color.Red, sourceKey = "card-1")
                                .background(Color.Red)
                                .clickable { stack.add(detail) },
                        )
                    }
                }
                entry<ExpandHandoffDetail> {
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        onNodeWithTag("card").performTouchInput { click() }
        repeat(8) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
        }
        assertTrue(seenProgresses.isNotEmpty(), "Expected contentTransition to run during expansion push")
        assertTrue(sawBothLayers, "Expected both source and target layers to be available during push")

        // Settle push completely and ensure idle detail page renders cleanly without invoking transition.
        mainClock.advanceTimeBy(2_000L)
        waitForIdle()
        val countAtRest = seenProgresses.size
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertEquals(countAtRest, seenProgresses.size, "Settled expansion entry should not re-invoke contentTransition")

        // Pop back and confirm contentTransition drives the return flight as well.
        seenProgresses.clear()
        sawBothLayers = false
        runOnIdle { stack.removeLastOrNull() }
        repeat(8) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
        }
        assertTrue(seenProgresses.isNotEmpty(), "Expected contentTransition to run during expansion pop")
        assertTrue(sawBothLayers, "Expected source layer to remain available during expansion pop")

        mainClock.advanceTimeBy(2_000L)
        waitForIdle()
        assertEquals(listOf<NavKey>(ExpandHandoffRoot), stack.toList())
    }

    @Test
    fun sourceContentTransitionOverridesRouteAndFollowsReturnRedirect() = runComposeUiTest {
        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(1)
        val returnSourceKey = mutableStateOf("card-a")
        var routeCalls = 0
        var sourceACalls = 0
        var sourceBCalls = 0
        val routeFallback = SharedContentTransition { scope ->
            routeCalls++
            scope.drawTarget()
        }
        val transitionA = SharedContentTransition { scope ->
            sourceACalls++
            scope.drawSource()
            scope.drawTarget(alpha = scope.progress)
        }
        val transitionB = SharedContentTransition { scope ->
            sourceBCalls++
            scope.drawSource()
            scope.drawTarget(alpha = scope.progress)
        }

        setContent {
            NavDisplay(
                backStack = stack,
                effects = NavDisplayEffects.None,
                transition = NavTransitions.expansion(
                    containerColor = Color.Blue,
                    contentTransition = routeFallback,
                ),
            ) {
                entry<ExpandHandoffRoot> {
                    Row(Modifier.fillMaxSize().background(Color.White)) {
                        Box(
                            Modifier
                                .size(90.dp)
                                .testTag("card-a")
                                .navTransitionSource(
                                    route = detail,
                                    containerColor = Color.Red,
                                    sourceKey = "card-a",
                                    contentTransition = transitionA,
                                )
                                .background(Color.Red)
                                .clickable { stack.add(detail) },
                        )
                        Box(
                            Modifier
                                .size(90.dp)
                                .testTag("card-b")
                                .navTransitionSource(
                                    route = detail,
                                    containerColor = Color.Green,
                                    sourceKey = "card-b",
                                    contentTransition = transitionB,
                                )
                                .background(Color.Green)
                                .clickable { stack.add(detail) },
                        )
                    }
                }
                entry<ExpandHandoffDetail> {
                    NavExpansionReturnSource(sourceKey = returnSourceKey.value)
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        // Push from card A: source A's contentTransition overrides route default.
        onNodeWithTag("card-a").performTouchInput { click() }
        repeat(6) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
        }
        assertTrue(sourceACalls > 0, "Expected card A's contentTransition to run on push")
        assertEquals(0, sourceBCalls, "Card B's contentTransition should not run while opening from card A")
        assertEquals(0, routeCalls, "Route fallback should not run when source provides contentTransition")

        // Settle, redirect return target to card B, then pop.
        mainClock.advanceTimeBy(2_000L)
        waitForIdle()
        sourceACalls = 0
        runOnIdle { returnSourceKey.value = "card-b" }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        runOnIdle { stack.removeLastOrNull() }
        repeat(6) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
        }
        assertTrue(sourceBCalls > 0, "Expected redirected card B's contentTransition to run on pop")
        assertEquals(0, sourceACalls, "Card A's contentTransition should not run after redirecting to card B")
    }

    @Test
    fun wipeFlipAndBlurContentTransitionsRenderAcrossMidpointWithoutCrash() = runComposeUiTest {
        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(1)
        val activeTransition = mutableStateOf<SharedContentTransition>(
            SharedContentTransition.wipe(SharedContentTransition.WipeDirection.StartToEnd),
        )

        setContent {
            NavDisplay(
                backStack = stack,
                effects = NavDisplayEffects.None,
                transition = NavTransitions.Expansion,
            ) {
                entry<ExpandHandoffRoot> {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        Box(
                            Modifier
                                .size(120.dp)
                                .testTag("source")
                                .navTransitionSource(
                                    route = detail,
                                    containerColor = Color.Red,
                                    sourceKey = "source",
                                    contentTransition = activeTransition.value,
                                )
                                .background(Color.Red)
                                .clickable { stack.add(detail) },
                        )
                    }
                }
                entry<ExpandHandoffDetail> {
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        // 1. Wipe(StartToEnd): verify mid-flight frame shows target (blue) on left and source (red) on right.
        onNodeWithTag("source").performTouchInput { click() }
        var sawSplitWipe = false
        repeat(15) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            var hasBlue = false
            var hasRed = false
            val y = pixels.height / 4
            for (x in 0 until pixels.width step 8) {
                val c = pixels[x, y]
                if (c.blue > 0.8f && c.red < 0.2f) hasBlue = true
                if (c.red > 0.8f && c.blue < 0.2f) hasRed = true
            }
            if (hasBlue && hasRed) sawSplitWipe = true
        }
        assertTrue(sawSplitWipe, "Expected Wipe(StartToEnd) expansion to show both blue target and red source mid-flight")
        mainClock.advanceTimeBy(2_000L)
        waitForIdle()
        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(2_000L)
        waitForIdle()

        // 2. Flip(Horizontal), Slide.withBlur(), and nested Flip.withBlur().withRenderEffect(): exercise push + pop full lifecycle.
        var nestedEffectEvaluations = 0
        var sawNested3dPerspectiveShrink = false
        val stackedFlipStrategy = SharedContentTransition.flip(axis = SharedContentTransition.FlipAxis.Horizontal)
            .withBlur(maxRadius = 6.dp, directional = true)
            .withRenderEffect {
                nestedEffectEvaluations++
                androidx.compose.ui.graphics.BlurEffect(1.5f, 1.5f)
            }
        val strategies = listOf(
            SharedContentTransition.flip(axis = SharedContentTransition.FlipAxis.Horizontal),
            SharedContentTransition.slide().withBlur(maxRadius = 12.dp, directional = true),
            stackedFlipStrategy,
        )
        for (strategy in strategies) {
            runOnIdle { activeTransition.value = strategy }
            mainClock.advanceTimeByFrame()
            waitForIdle()
            onNodeWithTag("source").performTouchInput { click() }
            repeat(18) {
                mainClock.advanceTimeBy(16L)
                waitForIdle()
                val frameMap = onRoot().captureToImage().toPixelMap()
                if (strategy === stackedFlipStrategy) {
                    // The source card is anchored at x = 0, so a flat 2D expansion always covers
                    // the far-left edge (x = 6). Only 3D Y-axis rotation narrows the card around
                    // its horizontal center, exposing white backdrop on BOTH left and right edges
                    // while the center column still renders the red/blue card.
                    val midY = frameMap.height / 3
                    val farLeft = frameMap[6, midY]
                    val farRight = frameMap[frameMap.width - 6, midY]
                    val centerCol = frameMap[frameMap.width / 2, midY]
                    val farLeftIsWhite = farLeft.red > 0.9f && farLeft.green > 0.9f && farLeft.blue > 0.9f
                    val farRightIsWhite = farRight.red > 0.9f && farRight.green > 0.9f && farRight.blue > 0.9f
                    val centerIsColored = centerCol.green < 0.5f && (centerCol.red > 0.5f || centerCol.blue > 0.5f)
                    if (farLeftIsWhite && farRightIsWhite && centerIsColored) {
                        sawNested3dPerspectiveShrink = true
                    }
                }
            }
            mainClock.advanceTimeBy(2_000L)
            waitForIdle()
            val settled = onRoot().captureToImage().toPixelMap()
            val center = settled[settled.width / 2, settled.height / 2]
            assertTrue(center.blue > 0.9f && center.red < 0.1f, "Expected settled destination page to be blue for $strategy")

            runOnIdle { stack.removeLastOrNull() }
            repeat(10) {
                mainClock.advanceTimeBy(16L)
                waitForIdle()
                onRoot().captureToImage()
            }
            mainClock.advanceTimeBy(2_000L)
            waitForIdle()
            assertEquals(listOf<NavKey>(ExpandHandoffRoot), stack.toList())
        }
        assertTrue(nestedEffectEvaluations > 0, "Expected stacked withRenderEffect decorator to evaluate during expansion")
        assertTrue(sawNested3dPerspectiveShrink, "Expected nested Flip.withBlur().withRenderEffect() to preserve 3D Y-rotation shrink")

        // Verify @Deprecated navTransitionSource overloads (including nullable Shape? and NavTransitionDefaults.SourceShape) compile and bridge cleanly.
        val nullableShape: Shape? = null

        @Suppress("DEPRECATION")
        val legacyModifiers = listOf(
            Modifier.navTransitionSource(route = detail, shape = NavTransitionDefaults.SourceShape),
            Modifier.navTransitionSource(route = detail, shape = nullableShape, containerColor = Color.Red),
            Modifier.navTransitionSource(route = detail, cornerRadius = 20.dp, containerColor = Color.Red),
            Modifier.navTransitionSource(
                route = detail,
                corners = NavTransitionCorners(topLeft = 20.dp, topRight = 8.dp, bottomRight = 8.dp, bottomLeft = 20.dp),
            ),
        )
        assertEquals(4, legacyModifiers.size)
    }

    @Test
    fun transparentSourceDoesNotPaintOpaqueBackdropPatchOverTintedHeader() = runComposeUiTest {
        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(10)
        // Reproduces the dark-mode Loop header: a transparent icon button over a tinted green
        // backdrop, with a black NavDisplayEffects.backdropColor and delayed scaleDissolve.
        val blurStyleTransition = NavTransitions.expansion(
            contentTransition = SharedContentTransition.scaleDissolve(
                scale = 1.08f,
                startFraction = 0.08f,
                endFraction = 0.72f,
            ),
        )
        setContent {
            NavDisplay(
                backStack = stack,
                modifier = Modifier.size(320.dp, 480.dp),
                effects = NavDisplayEffects.None.copy(backdropColor = Color.Black),
                transition = blurStyleTransition,
            ) {
                entry<ExpandHandoffRoot> {
                    Box(Modifier.fillMaxSize().background(Color.Green)) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(48.dp)
                                .testTag("transparent-src")
                                .navTransitionSource(
                                    route = detail,
                                    shape = CircleShape,
                                    containerColor = Color.Transparent,
                                    sourceKey = "transparent-btn",
                                )
                                .clickable { stack.add(detail) },
                            contentAlignment = Alignment.Center,
                        ) {
                            // Centered small white icon leaving transparent padding around it.
                            Box(Modifier.size(12.dp).background(Color.White))
                        }
                    }
                }
                entry<ExpandHandoffDetail> {
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        onNodeWithTag("transparent-src").performTouchInput { click() }
        // Advance a single frame (progress inside [0, 0.08], where scaleDissolve draws 100% source).
        mainClock.advanceTimeBy(16L)
        waitForIdle()
        val early = onRoot().captureToImage().toPixelMap()
        // Sample inside the expanding top-right source rect but outside the centered 12.dp white icon:
        // must reveal the green header underneath rather than a solid black fallback patch.
        var blackPixels = 0
        var greenPixels = 0
        for (y in 16..52 step 4) {
            for (x in (early.width - 56)..(early.width - 16) step 4) {
                val c = early[x, y]
                if (c.red < 0.08f && c.green < 0.08f && c.blue < 0.08f) blackPixels++
                if (c.green > 0.6f && c.red < 0.2f && c.blue < 0.2f) greenPixels++
            }
        }
        assertEquals(0, blackPixels, "Transparent source must not paint a black fallback patch (green=$greenPixels)")
        assertTrue(greenPixels > 10, "Expected green header to show through transparent source area (green=$greenPixels)")
    }

    @Test
    fun transparentToTransparentExpansionRunsWithoutFallbackBlackPatch() = runComposeUiTest {
        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(11)
        val bothTransparentTransition = NavTransitions.expansion(
            containerColor = Color.Transparent,
            contentTransition = SharedContentTransition.Crossfade,
        )
        setContent {
            NavDisplay(
                backStack = stack,
                modifier = Modifier.size(300.dp, 400.dp),
                effects = NavDisplayEffects.None,
                transition = bothTransparentTransition,
            ) {
                entry<ExpandHandoffRoot> {
                    Box(Modifier.fillMaxSize().background(Color.Green)) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(48.dp)
                                .testTag("both-transparent-src")
                                .navTransitionSource(
                                    route = detail,
                                    shape = CircleShape,
                                    containerColor = Color.Transparent,
                                    sourceKey = "both-transparent-btn",
                                )
                                .clickable { stack.add(detail) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(16.dp).background(Color.White))
                        }
                    }
                }
                entry<ExpandHandoffDetail> {
                    // Transparent destination page with only a centered red card.
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(100.dp).background(Color.Red))
                    }
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        onNodeWithTag("both-transparent-src").performTouchInput { click() }
        var sawTransparentCardOverGreen = false
        repeat(15) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            val corner = pixels[12, 12]
            // Both ends are transparent, so the corner must stay green with zero solid black fill.
            assertTrue(
                corner.green > 0.6f && corner.red < 0.2f && corner.blue < 0.2f,
                "Expected transparent-to-transparent expansion corner to stay green, got $corner",
            )
            var hasRed = false
            for (y in 0 until pixels.height step 10) {
                for (x in 0 until pixels.width step 10) {
                    val c = pixels[x, y]
                    if (c.red > 0.5f && c.blue < 0.2f) hasRed = true
                }
            }
            if (hasRed) sawTransparentCardOverGreen = true
        }
        assertTrue(sawTransparentCardOverGreen, "Expected transparent destination card to render over green base")
    }

    @Test
    fun expansionSkipFallsBackToNullAndSourceSkipOverridesRouteTransition() = runComposeUiTest {
        assertEquals(
            NavTransitions.expansion(contentTransition = null),
            NavTransitions.expansion(contentTransition = SharedContentTransition.Skip),
        )
        assertEquals(
            NavTransitions.expansion(contentTransition = null),
            NavTransitions.expansion(contentTransition = SharedContentTransition.Skip.withBlur(12.dp)),
        )

        mainClock.autoAdvance = false
        val stack = navBackStackOf(ExpandHandoffRoot)
        val detail = ExpandHandoffDetail(12)
        var routeProbeCalls = 0
        val routeProbe = SharedContentTransition { scope ->
            routeProbeCalls++
            scope.drawSource()
        }

        setContent {
            NavDisplay(
                backStack = stack,
                modifier = Modifier.size(300.dp, 400.dp),
                effects = NavDisplayEffects.None,
                transition = NavTransitions.expansion(
                    containerColor = Color.White,
                    contentTransition = routeProbe,
                ),
            ) {
                entry<ExpandHandoffRoot> {
                    Box(Modifier.fillMaxSize().background(Color.White)) {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .size(80.dp)
                                .testTag("skip-override-src")
                                .navTransitionSource(
                                    route = detail,
                                    containerColor = Color.Red,
                                    contentTransition = SharedContentTransition.Skip,
                                )
                                .background(Color.Red)
                                .clickable { stack.add(detail) },
                        )
                    }
                }
                entry<ExpandHandoffDetail> {
                    Box(Modifier.fillMaxSize().background(Color.Green))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()

        onNodeWithTag("skip-override-src").performTouchInput { click() }
        var sawDestinationMidFlight = false
        repeat(15) {
            mainClock.advanceTimeBy(16L)
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            val center = pixels[pixels.width / 2, pixels.height / 2]
            if (center.green > 0.6f && center.red < 0.4f) {
                sawDestinationMidFlight = true
            }
        }
        assertEquals(0, routeProbeCalls, "Source Skip override must fall back to default veil reveal instead of route contentTransition")
        assertTrue(sawDestinationMidFlight, "Expected default veil reveal to show destination page during expansion instead of hard-cutting")
    }
}
