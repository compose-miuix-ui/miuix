// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SharedWarpScaleModeTest {

    @Test
    fun warpScaleModeStretchesCircularSharedBoundsToFillTallCardWithoutBlackGaps() = runComposeUiTest {
        val warpSpec = SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.WarpToBounds,
            contentTransition = SharedContentTransition.fade(
                exitStart = 1f,
                exitEnd = 1f,
                enterStart = 1f,
                enterEnd = 1f,
            ),
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedTransitionHost(modifier = Modifier.size(200.dp, 320.dp).background(Color.White), state = rememberSharedTransitionHostState()) {
                    BindSharedTransition(true, "warp-bounds", "btn", "sheet", { 0.5f })
                    SharedTransitionScopeBox("btn", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(48.dp)
                                .sharedBounds("card", containerColor = Color.Black, shape = CircleShape, spec = warpSpec)
                                .clip(CircleShape)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox("sheet", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(160.dp, 280.dp)
                                .sharedBounds("card", containerColor = Color.Black, shape = RoundedCornerShape(16.dp), spec = warpSpec)
                                .background(Color.Blue),
                        )
                    }
                }
            }
        }
        waitForIdle()
        val pixels = onRoot().captureToImage().toPixelMap()
        var redCount = 0
        var blackGapCount = 0
        for (y in 0 until pixels.height step 4) {
            for (x in 0 until pixels.width step 4) {
                val c = pixels[x, y]
                if (c.red > 0.7f && c.green < 0.2f && c.blue < 0.2f) redCount++
                if (c.red < 0.1f && c.green < 0.1f && c.blue < 0.1f) blackGapCount++
            }
        }
        assertTrue(redCount > 300, "Expected Warp mode to fill tall flight bounds with red circle pixels (red=$redCount, black=$blackGapCount)")
        assertTrue(blackGapCount < redCount / 10, "Expected no exposed black container gaps under Warp mode (red=$redCount, black=$blackGapCount)")
    }

    @Test
    fun warpScaleModeBlendsTranslucentSourceAndTargetViaWarpLayerAlpha() = runComposeUiTest {
        val warpFadeSpec = SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.WarpToBounds,
            contentTransition = SharedContentTransition.fade(
                exitStart = 0f,
                exitEnd = 1f,
                enterStart = 0f,
                enterEnd = 1f,
            ),
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedTransitionHost(modifier = Modifier.size(200.dp, 200.dp).background(Color.White), state = rememberSharedTransitionHostState()) {
                    BindSharedTransition(true, "warp-fade", "src", "dst", { 0.5f })
                    SharedTransitionScopeBox("src", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .sharedBounds("card", shape = CircleShape, spec = warpFadeSpec)
                                .clip(CircleShape)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox("dst", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .sharedBounds("card", shape = RoundedCornerShape(16.dp), spec = warpFadeSpec)
                                .background(Color.Blue),
                        )
                    }
                }
            }
        }
        waitForIdle()
        val pixels = onRoot().captureToImage().toPixelMap()
        val center = pixels[100, 100]
        assertTrue(
            center.red in 0.3f..0.7f && center.blue in 0.55f..0.9f && center.green in 0.1f..0.4f,
            "Expected translucent red+blue over white blend around (0.5, 0.25, 0.75), got $center",
        )
    }

    @Test
    fun warpScaleModeInsideCompositeBlurLayerPreservesTranslucentBlending() = runComposeUiTest {
        val blurCrossfadeSpec = SharedElementSpec(
            scaleMode = SharedElementScaleMode.Warp,
            contentTransition = SharedContentTransition.crossfade(endFraction = 1f).withBlur(maxRadius = 4.dp),
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedTransitionHost(modifier = Modifier.size(200.dp, 200.dp).background(Color.White), state = rememberSharedTransitionHostState()) {
                    BindSharedTransition(true, "warp-blur", "src", "dst", { 0.5f })
                    SharedTransitionScopeBox("src", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .sharedElement("hero", spec = blurCrossfadeSpec)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox("dst", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .sharedElement("hero", spec = blurCrossfadeSpec)
                                .background(Color.Blue),
                        )
                    }
                }
            }
        }
        waitForIdle()
        val pixels = onRoot().captureToImage().toPixelMap()
        val center = pixels[100, 100]
        assertTrue(
            center.red in 0.35f..0.65f && center.blue in 0.35f..0.65f && center.green < 0.15f,
            "Expected purple crossfade blend inside composite blur layer around (0.5, 0, 0.5), got $center",
        )
    }

    @Test
    fun warpScaleModeRepeatedDrawsInSameFrameKeepIndependentAlphas() = runComposeUiTest {
        val dualAlphaTransition = SharedContentTransition { scope ->
            scope.drawSource(alpha = 0.25f, offset = Offset(-45f, 0f))
            scope.drawSource(alpha = 0.9f, offset = Offset(45f, 0f))
        }
        val spec = SharedElementSpec(
            scaleMode = SharedElementScaleMode.Warp,
            contentTransition = dualAlphaTransition,
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                SharedTransitionHost(modifier = Modifier.size(200.dp, 200.dp).background(Color.White), state = rememberSharedTransitionHostState()) {
                    BindSharedTransition(true, "warp-multi", "src", "dst", { 0.5f })
                    SharedTransitionScopeBox("src", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(80.dp)
                                .sharedElement("hero", spec = spec)
                                .background(Color.Red),
                        )
                    }
                    SharedTransitionScopeBox("dst", Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(180.dp, 80.dp)
                                .sharedElement("hero", spec = spec)
                                .background(Color.Blue),
                        )
                    }
                }
            }
        }
        waitForIdle()
        val pixels = onRoot().captureToImage().toPixelMap()
        // destRect spans x in [35, 165]: x=55 only receives the 0.25f draw, x=145 only receives the 0.9f draw.
        val leftSample = pixels[55, 100]
        val rightSample = pixels[145, 100]
        assertTrue(
            leftSample.red > 0.85f && rightSample.red > 0.85f && leftSample.green - rightSample.green > 0.35f,
            "Expected distinct per-draw warpLayer alphas (left=$leftSample, right=$rightSample)",
        )
    }
}
