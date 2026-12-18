// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.PopupLayoutPosition
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CascadingMorphContentTest {
    @Test
    fun defaultShadowExtendsBeyondSmoothAndRoundPanels() = checkShadow(fraction = 1f, alpha = 1f)

    @Test
    fun fadingPanelKeepsItsOuterShadow() = checkShadow(fraction = 0.5f, alpha = 0.5f, checkFade = true)

    @Test
    fun shadowFollowsTheRevealPivot() = checkShadow(fraction = 0.5f, alpha = 0.7f)

    @Test
    fun shortRevealKeepsItsOuterShadowAndClippedCorners() = checkShadow(fraction = 0.15f, alpha = 0.7f)

    private fun checkShadow(fraction: Float, alpha: Float, checkFade: Boolean = false) = runComposeUiTest {
        val smooth = mutableStateOf(true)
        val pivot = mutableFloatStateOf(0f)
        val progress = mutableFloatStateOf(fraction)
        val opacity = mutableFloatStateOf(alpha)
        val custom = mutableStateOf(false)
        val entries = listOf(DropdownEntry(List(6) { DropdownItem(text = "Option $it") }))
        val margin = 40
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f), LocalSquircleEnabled provides smooth.value) {
                Box(Modifier.testTag("host").background(Color.White).padding(margin.dp)) {
                    CascadingPrimaryContent(
                        entries = entries,
                        expandedItem = null,
                        onExpand = {},
                        onLeafSelected = {},
                        onAnchorBounds = { _, _ -> },
                        enterFraction = { progress.floatValue },
                        enterAlpha = { opacity.floatValue },
                        popupLayoutPosition = {
                            val y = pivot.floatValue
                            PopupLayoutPosition(false, false, false, pivotFractionX = 1f - y, pivotFractionY = y)
                        },
                        transformOrigin = { TransformOrigin(1f - pivot.floatValue, pivot.floatValue) },
                        surfaceColor = Color.Red,
                        dropdownColors = DropdownDefaults.dropdownColors(containerColor = Color.Transparent),
                        primaryScale = { 1f },
                        maskAlpha = { 0f },
                        maskColor = Color.Black,
                        onCollapseSecondary = {},
                        surface = if (custom.value) ({ Modifier.background(Color.Blue) }) else null,
                    )
                }
            }
        }
        val host = onNodeWithTag("host")
        val scale = ENTER_SCALE_FROM + ENTER_SCALE_RANGE * fraction
        for (enabled in listOf(true, false)) {
            runOnIdle { smooth.value = enabled }
            for (anchor in listOf(0f, 0.5f, 1f)) {
                runOnIdle { pivot.floatValue = anchor }
                val pixels = host.captureToImage().toPixelMap()
                val width = pixels.width - 2 * margin
                val height = pixels.height - 2 * margin
                val visibleWidth = width * scale
                val visibleHeight = height * fraction * scale
                val left = margin + (width - visibleWidth) * (1f - anchor)
                val top = margin + (height - visibleHeight) * anchor
                val centerX = (left + visibleWidth / 2).roundToInt()
                val centerY = (top + visibleHeight / 2).roundToInt()
                val leftX = left.roundToInt()
                assertTrue(pixels[leftX + 4, centerY].green < 0.8f, "Missing panel fill")
                val corner = pixels[leftX, top.roundToInt()]
                assertEquals(corner.red, corner.green, 0.02f, "Panel fill leaked into the clipped corner at pivot $anchor")
                val sideX = leftX - 2
                val side = pixels[sideX, centerY]
                assertTrue(side.red < 0.99f, "Missing side shadow at pivot $anchor, got $side")
                assertTrue(pixels[centerX, (top + visibleHeight).roundToInt() + 2].red < 0.99f, "Missing lower shadow at pivot $anchor")
                if (checkFade) {
                    runOnIdle { opacity.floatValue = 1f }
                    val opaque = host.captureToImage().toPixelMap()[sideX, centerY]
                    assertEquals((1f - opaque.red) * alpha, 1f - side.red, 0.01f, "Shadow did not fade with its panel")
                    runOnIdle { opacity.floatValue = 0f }
                    assertEquals(Color.White, host.captureToImage().toPixelMap()[sideX, centerY])
                    runOnIdle { opacity.floatValue = alpha }
                }
                if (fraction < 1f && anchor != 0.5f) {
                    assertEquals(Color.White, pixels[centerX, pixels.height / 2], "Shadow leaked into unrevealed rows")
                }
            }
        }
        runOnIdle {
            pivot.floatValue = 0f
            progress.floatValue = 0f
        }
        assertEquals(Color.White, host.captureToImage().toPixelMap()[margin + 4, margin + 2])
        runOnIdle {
            custom.value = true
            progress.floatValue = 1f
        }
        val customPixels = host.captureToImage().toPixelMap()
        assertEquals(Color.White, customPixels[margin - 2, customPixels.height / 2])
        assertTrue(customPixels[margin + 4, customPixels.height / 2].red < 0.8f)
    }
}
