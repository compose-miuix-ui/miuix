// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SharedOverlayTransitionRenderTest {

    @Test
    fun renderInSharedOverlaySlideAndFadeIsStrictlyReversibleUnderSeekTo() = runComposeUiTest {
        lateinit var contentState: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                scope = rememberCoroutineScope()
                contentState = rememberSharedAnimatedContentState(initialState = false)
                SharedAnimatedContent(
                    state = contentState,
                    modifier = Modifier.size(200.dp),
                    contentFade = SharedAnimatedContentFade.None,
                ) { expanded ->
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .sharedElement(key = "hero-bg")
                                .background(Color.Red),
                        )
                        if (!expanded) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .renderInSharedOverlay(
                                        zIndex = 2f,
                                        transition = SharedOverlayPinTransition.fade() +
                                            SharedOverlayPinTransition.slideVertically { it },
                                    )
                                    .background(Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        val idlePixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, idlePixels[100, 140])
        assertEquals(Color.Green, idlePixels[100, 180])

        // At progress=0.5, lower visibility is 0.5 -> slides down 40px to y=[160, 240) at 50% alpha.
        runOnIdle { scope.launch { contentState.seekTo(0.5f, targetState = true) } }
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val midPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, midPixels[100, 140])
        val blended = midPixels[100, 180]
        assertTrue(
            blended.green in 0.35f..0.65f && blended.red in 0.35f..0.65f,
            "Expected semi-transparent green bottom bar blended over red hero at y=180, got $blended",
        )

        runOnIdle { scope.launch { contentState.seekTo(0f, targetState = true) } }
        waitForIdle()
        val restoredPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, restoredPixels[100, 140])
        assertEquals(Color.Green, restoredPixels[100, 180])
    }

    @Test
    fun upperPinExplicitFadeAndScaleAreNotSwallowedBySequentialContainerFade() = runComposeUiTest {
        lateinit var contentState: SharedAnimatedContentState<Boolean>
        lateinit var scope: CoroutineScope

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                scope = rememberCoroutineScope()
                contentState = rememberSharedAnimatedContentState(initialState = false)
                SharedAnimatedContent(
                    state = contentState,
                    modifier = Modifier.size(200.dp),
                    // Sequential forces upper entryAlpha == 0 for progress < 0.35;
                    // explicit SharedOverlayPinTransition.fade() must override rather than be suppressed.
                    contentFade = SharedAnimatedContentFade.Sequential,
                ) { expanded ->
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .sharedElement(key = "hero")
                                .background(Color.Black),
                        )
                        if (expanded) {
                            Box(
                                Modifier
                                    .offset(x = 60.dp, y = 60.dp)
                                    .size(80.dp)
                                    .renderInSharedOverlay(
                                        zIndex = 2f,
                                        transition = SharedOverlayPinTransition.fade(hiddenAlpha = 0f) +
                                            SharedOverlayPinTransition.scale(hiddenScale = 0.5f),
                                    )
                                    .background(Color.Green),
                            )
                        }
                    }
                }
            }
        }
        waitForIdle()

        runOnIdle { scope.launch { contentState.seekTo(0.25f, targetState = true) } }
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val earlyPixels = onRoot().captureToImage().toPixelMap()
        val earlyCenter = earlyPixels[100, 100]
        assertTrue(
            earlyCenter.green in 0.15f..0.4f,
            "Expected explicit fade to drive upper pin opacity at progress=0.25 despite Sequential entryAlpha=0, got $earlyCenter",
        )
        // scale = lerp(0.5, 1.0, 0.25) = 0.625 -> covers [75, 125], so (65, 65) stays outside.
        assertEquals(Color.Black, earlyPixels[65, 65])

        runOnIdle { scope.launch { contentState.seekTo(0.9f, targetState = true) } }
        waitForIdle()
        mainClock.advanceTimeByFrame()
        waitForIdle()

        val latePixels = onRoot().captureToImage().toPixelMap()
        assertTrue(
            latePixels[100, 100].green > 0.8f,
            "Expected upper pin center near full green at progress=0.9, got ${latePixels[100, 100]}",
        )
        assertTrue(
            latePixels[65, 65].green > 0.8f,
            "Expected scaled corner (65, 65) to be covered at progress=0.9, got ${latePixels[65, 65]}",
        )
    }
}
