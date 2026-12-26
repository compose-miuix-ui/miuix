// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.transition

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.entryProvider
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition
import top.yukonga.miuix.kmp.sharedtransition.SharedElementScaleMode
import kotlin.test.Test
import kotlin.test.assertTrue

private data object WarpHomeKey : NavKey

private data object WarpDetailKey : NavKey

@OptIn(ExperimentalTestApi::class)
class NavExpandWarpTest {

    @Test
    fun circularSourceWarpsToFillTallExpandedSilhouetteWithoutBottomBlackGap() = runComposeUiTest {
        mainClock.autoAdvance = false
        val backStack = navBackStackOf(WarpHomeKey)
        val sourceOnlyTransition = NavTransitions.expansion(
            contentTransition = SharedContentTransition { scope ->
                scope.drawSource(alpha = 1f)
            },
            scaleMode = SharedElementScaleMode.Warp,
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(Modifier.size(240.dp, 480.dp).background(Color.White)) {
                    NavDisplay(
                        backStack = backStack,
                        entryProvider = entryProvider {
                            entry<WarpHomeKey> {
                                Box(Modifier.fillMaxSize().background(Color.White)) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(16.dp)
                                            .size(44.dp)
                                            .testTag("circle-btn")
                                            .navTransitionSource(WarpDetailKey, shape = CircleShape, containerColor = Color.Black)
                                            .clip(CircleShape)
                                            .background(Color.Red)
                                            .clickable { backStack.add(WarpDetailKey) },
                                    )
                                }
                            }
                            entry<WarpDetailKey>(transition = sourceOnlyTransition) {
                                Box(Modifier.fillMaxSize().background(Color.Blue))
                            }
                        },
                    )
                }
            }
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        onNodeWithTag("circle-btn").performTouchInput { click() }
        mainClock.advanceTimeBy(140)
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
        assertTrue(redCount > 400, "Expected warped red circle to fill expanded container (red=$redCount, black=$blackGapCount)")
        assertTrue(
            blackGapCount < redCount / 10,
            "Expected UV warp to cover container without exposing black containerColor gap (red=$redCount, black=$blackGapCount)",
        )
    }
}
