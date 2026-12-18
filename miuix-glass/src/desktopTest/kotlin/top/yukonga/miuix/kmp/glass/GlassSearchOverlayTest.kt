// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassSearchOverlayTest {
    @Test
    fun shortScrollFullyRevealsBlurBandAndReturningToTopClearsIt() = assertHeaderBand(blurEnabled = true)

    @Test
    fun shortScrollFullyRevealsFallbackBandAndReturningToTopClearsIt() = assertHeaderBand(blurEnabled = false)

    @Test
    fun unscrolledSearchCornersRespectTheSameSettingWithAndWithoutBlur() = runComposeUiTest {
        val blur = mutableStateOf(false)
        val smooth = mutableStateOf(false)
        val density = Density(4f)
        setContent {
            DialogTestHost {
                CompositionLocalProvider(LocalDensity provides density, LocalSquircleEnabled provides smooth.value) {
                    GlassSearchOverlay(
                        expanded = true,
                        onDismissRequest = {},
                        scrollMaterialThreshold = 1.dp,
                        topInsets = WindowInsets(0),
                        blurEnabled = blur.value,
                        shadow = null,
                    ) {}
                }
            }
        }
        val left = with(density) { GlassSearchOverlayDefaults.HorizontalPadding.roundToPx() }
        val top = with(density) { GlassSearchOverlayDefaults.VerticalPadding.roundToPx() }
        fun corner() = onRoot().captureToImage().toPixelMap()[left + 68, top + 2]
        val round = corner()
        runOnIdle { blur.value = true }
        assertColorNear(round, corner())
        runOnIdle { smooth.value = true }
        val continuous = corner()
        assertTrue(continuous != round)
        runOnIdle { blur.value = false }
        assertColorNear(continuous, corner())
    }

    private fun assertHeaderBand(blurEnabled: Boolean) = runComposeUiTest {
        val offset = mutableFloatStateOf(0f)
        setContent {
            DialogTestHost {
                GlassSearchOverlay(
                    expanded = true,
                    onDismissRequest = {},
                    scrollOffset = { offset.floatValue },
                    topInsets = WindowInsets(top = 24.dp),
                    blurEnabled = blurEnabled,
                ) {
                    Box(Modifier.fillMaxSize().background(Color.Black))
                }
            }
        }

        fun bandBrightness() = onRoot().captureToImage().toPixelMap()[8, 8].green

        val atTop = bandBrightness()
        runOnIdle { offset.floatValue = 1f }
        val shortScroll = bandBrightness()
        assertTrue(shortScroll > atTop + 0.1f)
        runOnIdle { offset.floatValue = 200f }
        assertEquals(shortScroll, bandBrightness(), 2f / 255f)
        runOnIdle { offset.floatValue = 0f }
        assertEquals(atTop, bandBrightness(), 2f / 255f)
    }
}
