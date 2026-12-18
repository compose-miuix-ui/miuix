// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.style.MiuixStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassTabRowStyleTest {
    private val colours = lightColorScheme().copy(primary = Color(0xFF00AA00))

    @Test
    fun defaultTabsUseThePrimaryFillAndTheRestingFill() = runComposeUiTest {
        setTabs { GlassTabRow(Tabs, 0, {}, backdrop = null, modifier = it, stroke = null, shadow = null) }

        val pixels = capture()
        assertColour(colours.primary, pixels.at(0.08f), "selected tab")
        assertColour(Color.White, pixels.at(0.58f), "resting tab")
    }

    @Test
    fun tabPartOverridesTheSelectedAndRestingFills() = runComposeUiTest {
        val style = MiuixStyle {
            part(GlassTabRowDefaults.TabPart) {
                selected { background(Color.Red) }
            }
            part(GlassTabRowDefaults.RestingPart) {
                background(Color.Blue)
            }
        }
        setTabs { GlassTabRow(Tabs, 0, {}, backdrop = null, modifier = it, stroke = null, shadow = null, style = style) }

        val pixels = capture()
        assertColour(Color.Red, pixels.at(0.08f), "selected tab")
        assertColour(Color.Blue, pixels.at(0.58f), "resting tab")
    }

    @Test
    fun neutralStyleUsesTheNeutralSelectedFill() = runComposeUiTest {
        setTabs {
            GlassTabRow(
                Tabs,
                0,
                {},
                backdrop = null,
                modifier = it,
                stroke = null,
                shadow = null,
                height = GlassTabRowDefaults.NeutralHeight,
                style = GlassTabRowDefaults.NeutralStyle,
            )
        }

        assertColour(Color(0xFF383838), capture().at(0.08f), "selected neutral tab")
    }

    @Test
    fun segmentedTrackAndIndicatorFollowTheStyle() = runComposeUiTest {
        val style = MiuixStyle {
            background(Color.Blue)
            part(GlassSegmentedTabRowDefaults.IndicatorPart) {
                background(Color.Red)
            }
        }
        setTabs { modifier ->
            val backdrop: LayerBackdrop = rememberLayerBackdrop()
            GlassSegmentedTabRow(
                Tabs,
                0,
                {},
                backdrop = backdrop,
                modifier = modifier,
                surfaceAlpha = 0f,
                stroke = null,
                shadow = null,
                style = style,
            )
        }

        val pixels = capture()
        assertColour(Color.Red, pixels.at(0.08f), "indicator")
        assertColour(Color.Blue, pixels.at(0.58f), "track")
    }

    private fun ComposeUiTest.setTabs(content: @Composable (Modifier) -> Unit) {
        setContent {
            MiuixTheme(colors = colours) {
                Box(Modifier.size(320.dp, 80.dp)) {
                    content(Modifier.size(320.dp, 40.dp).testTag(TAG))
                }
            }
        }
        waitForIdle()
    }

    private fun ComposeUiTest.capture(): PixelMap = onNodeWithTag(TAG).captureToImage().toPixelMap()

    /** The pixel at [fraction] of the width, on the vertical centre line. */
    private fun PixelMap.at(fraction: Float): Color = this[(width * fraction).roundToInt(), height / 2]

    private fun assertColour(expected: Color, actual: Color, label: String) {
        val close = abs(expected.red - actual.red) < 0.03f &&
            abs(expected.green - actual.green) < 0.03f &&
            abs(expected.blue - actual.blue) < 0.03f
        assertTrue(close, "$label: expected $expected, got $actual")
    }

    private companion object {
        const val TAG = "tabs"
        val Tabs = listOf("A", "B")
    }
}
