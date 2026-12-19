// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavSharedRemeasureTest {

    @Test
    fun remeasureToBoundsAnimatedPlaceholderAndSkipToLookaheadSizeWorkTogether() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)

        var remeasuredDetailSize = IntSize.Zero
        var skippedChildSize = IntSize.Zero
        var detailSiblingX = 0f

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(320.dp, 200.dp),
                    transition = linearFadeTransition(),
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

    @Test
    fun remeasureToBoundsWithContentSizeRecordsFullGrownWidthWithoutClippingOrShiftingSibling() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        val siblingXs = mutableListOf<Float>()
        val homeInnerWidths = mutableListOf<Int>()

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 200.dp),
                    transition = linearFadeTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        LazyColumn(Modifier.fillMaxSize().background(Color.White)) {
                            item("row") {
                                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                    Box(
                                        Modifier
                                            .size(100.dp, 100.dp)
                                            .fillMaxHeight()
                                            .navSharedBounds(
                                                key = "reflow-card",
                                                resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                                placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                            )
                                            .onSizeChanged { homeInnerWidths.add(it.width) }
                                            .background(Color.Red),
                                    ) {
                                        Box(
                                            Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(20.dp)
                                                .background(Color.Green),
                                        )
                                    }
                                    Box(
                                        Modifier
                                            .padding(start = 20.dp)
                                            .size(100.dp, 100.dp)
                                            .onGloballyPositioned { coords ->
                                                siblingXs.add(coords.positionInRoot().x)
                                            }
                                            .background(Color.LightGray),
                                    )
                                }
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        LazyColumn(Modifier.fillMaxSize().background(Color.White)) {
                            item("detail") {
                                Box(
                                    Modifier
                                        .size(260.dp, 100.dp)
                                        .navSharedBounds(
                                            key = "reflow-card",
                                            resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                            placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                        )
                                        .background(Color.Blue),
                                ) {
                                    Box(
                                        Modifier
                                            .align(Alignment.CenterEnd)
                                            .size(20.dp)
                                            .background(Color.Yellow),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        siblingXs.clear()
        homeInnerWidths.clear()

        // Push Home(100dp) -> Detail(260dp). At t=100ms (p≈0.25), animated width ≈ 140px.
        // Home must actively remeasure inside LazyColumn + IntrinsicSize.Min Row past 100dp
        // without clipping its right-aligned green marker and without shifting the sibling at x=120.
        mainClock.autoAdvance = false
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(16)
        waitForIdle()
        mainClock.advanceTimeBy(100)
        waitForIdle()

        val earlyPixels = onRoot().captureToImage().toPixelMap()
        val earlyRightMarker = earlyPixels[130, 50]
        assertTrue(
            homeInnerWidths.any { it >= 130 },
            "Lower RemeasureToBounds card inside LazyColumn must actively remeasure past 100dp, saw $homeInnerWidths",
        )
        assertTrue(
            earlyRightMarker.green > 0.6f && earlyRightMarker.red < 0.45f && earlyRightMarker.blue < 0.35f,
            "Growing RemeasureToBounds lower card must render its green right marker at (130,50) past 100dp placeholder, got $earlyRightMarker",
        )
        assertTrue(
            siblingXs.all { abs(it - 120f) < 0.5f },
            "Stationary sibling must remain locked at x=120 under PlaceholderSize.ContentSize, saw $siblingXs",
        )

        // Advance to t=300ms (p≈0.75), animated width ≈ 220px.
        // Detail's right-aligned yellow 20dp marker must render 1:1 at x≈210 (not double-shrunk).
        mainClock.advanceTimeBy(200)
        waitForIdle()

        val latePixels = onRoot().captureToImage().toPixelMap()
        val lateRightMarker = latePixels[210, 50]
        assertTrue(
            lateRightMarker.red > 0.6f && lateRightMarker.green > 0.6f && lateRightMarker.blue < 0.35f,
            "Shrinking RemeasureToBounds upper card must render its remeasured right marker 1:1 at (210,50), got $lateRightMarker",
        )

        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(listOf<NavKey>(SharedTestRoute.Home, SharedTestRoute.Detail), stack.toList())
    }

    @Test
    fun nestedRemeasureToBoundsInsideOffscreenLayeredParentCardRemeasuresAndDrawsLive() = runComposeUiTest {
        val stack = navBackStackOf(SharedTestRoute.Home)
        val homeInnerWidths = mutableListOf<Int>()
        var siblingLeft = -1f

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                NavDisplay(
                    backStack = stack,
                    modifier = Modifier.size(300.dp, 240.dp),
                    transition = linearSlideTransition(),
                    effects = NavDisplayEffects.None,
                ) {
                    entry<SharedTestRoute.Home> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                Box(
                                    Modifier
                                        .size(120.dp, 120.dp)
                                        .navSharedBounds(
                                            key = "parent-card",
                                            resizeMode = NavSharedTransitionScope.ResizeMode.scaleToBounds(
                                                contentScale = ContentScale.FillBounds,
                                                alignment = Alignment.TopStart,
                                            ),
                                            clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(RoundedCornerShape(12.dp)),
                                            containerColor = Color.DarkGray,
                                        )
                                        // Mirrors Miuix Card's squircleSurface offscreen compositing layer.
                                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                        .background(Color.DarkGray),
                                ) {
                                    Box(
                                        Modifier
                                            .offset(10.dp, 40.dp)
                                            .size(100.dp, 60.dp)
                                            .navSharedBounds(
                                                key = "nested-reflow",
                                                enter = NavSharedEnterTransition.fadeIn(0.5f, 0.5f),
                                                exit = NavSharedExitTransition.fadeOut(0.5f, 0.5f),
                                                resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                                placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                                zIndexInOverlay = 1f,
                                            ),
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .onSizeChanged { homeInnerWidths.add(it.width) }
                                                .background(Color.Blue),
                                        ) {
                                            Box(
                                                Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .size(20.dp, 60.dp)
                                                    .background(Color.Green),
                                            )
                                        }
                                    }
                                }
                                Box(
                                    Modifier
                                        .size(80.dp, 120.dp)
                                        .onGloballyPositioned { siblingLeft = it.positionInRoot().x }
                                        .background(Color.Red),
                                )
                            }
                        }
                    }
                    entry<SharedTestRoute.Detail> {
                        Box(Modifier.fillMaxSize().background(Color.White)) {
                            Box(
                                Modifier
                                    .size(280.dp, 200.dp)
                                    .navSharedBounds(
                                        key = "parent-card",
                                        resizeMode = NavSharedTransitionScope.ResizeMode.scaleToBounds(
                                            contentScale = ContentScale.FillBounds,
                                            alignment = Alignment.TopStart,
                                        ),
                                        clipInOverlayDuringTransition = NavSharedDefaults.overlayClip(RoundedCornerShape(12.dp)),
                                        containerColor = Color.DarkGray,
                                    )
                                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                    .background(Color.DarkGray),
                            ) {
                                Box(
                                    Modifier
                                        .offset(10.dp, 80.dp)
                                        .size(260.dp, 60.dp)
                                        .navSharedBounds(
                                            key = "nested-reflow",
                                            enter = NavSharedEnterTransition.fadeIn(0.5f, 0.5f),
                                            exit = NavSharedExitTransition.fadeOut(0.5f, 0.5f),
                                            resizeMode = NavSharedTransitionScope.ResizeMode.RemeasureToBounds,
                                            placeholderSize = NavSharedTransitionScope.PlaceholderSize.ContentSize,
                                            zIndexInOverlay = 1f,
                                        ),
                                ) {
                                    Box(Modifier.fillMaxSize().background(Color.Blue)) {
                                        Box(
                                            Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(20.dp, 60.dp)
                                                .background(Color.Yellow),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(120f, siblingLeft)
        homeInnerWidths.clear()

        mainClock.autoAdvance = false
        runOnIdle { stack.add(SharedTestRoute.Detail) }
        mainClock.advanceTimeBy(16)
        waitForIdle()
        mainClock.advanceTimeBy(104)
        waitForIdle()

        assertEquals(120f, siblingLeft, "Sibling card must remain stationary under ContentSize placeholder")
        assertTrue(
            homeInnerWidths.any { it > 125 },
            "Nested RemeasureToBounds child inside offscreen parent card must remeasure past 100dp, saw $homeInnerWidths",
        )
        val earlyPixels = onRoot().captureToImage().toPixelMap()
        val sampleRow = listOf(50, 100, 120, 130, 140, 148).associateWith { x -> earlyPixels[x, 82] }
        val trailingMarker = earlyPixels[140, 82]
        assertTrue(
            trailingMarker.green > 0.75f && trailingMarker.blue < 0.25f,
            "Nested RemeasureToBounds child must redraw through ancestor Offscreen layer at (140,82), widths=$homeInnerWidths, samples=$sampleRow",
        )

        mainClock.autoAdvance = true
        waitForIdle()
    }
}
