// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.FillableData
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AutofillHighlightTest {

    @Test
    fun highlightHugsFilledTextWithoutSharpCornerSpill() = runSkikoComposeUiTest(
        size = Size(720f, 240f),
        density = Density(2f),
    ) {
        val state = TextFieldState()
        setContent {
            MiuixTheme(controller = ThemeController(ColorSchemeMode.Light)) {
                Box(
                    modifier = Modifier
                        .background(MiuixTheme.colorScheme.surface)
                        .padding(16.dp),
                ) {
                    TextField(
                        state = state,
                        label = "Username",
                        modifier = Modifier
                            .width(320.dp)
                            .testTag("field"),
                    )
                }
            }
        }
        waitForIdle()

        triggerAutofill("field", "miuix")
        mainClock.advanceTimeBy(600L)
        waitForIdle()

        val pixels = onNodeWithTag("field").captureToImage().toPixelMap()
        val pageSurface = Color(0xFFF7F7F7)
        val fieldBg = Color(0xFFF0F0F0)

        assertColorNear(pageSurface, pixels[1, 1], "top-left sharp corner")
        assertColorNear(pageSurface, pixels[pixels.width - 2, 1], "top-right sharp corner")
        assertColorNear(pageSurface, pixels[1, pixels.height - 2], "bottom-left sharp corner")
        assertColorNear(pageSurface, pixels[pixels.width - 2, pixels.height - 2], "bottom-right sharp corner")
        assertColorNear(fieldBg, pixels[pixels.width - 30, pixels.height / 2], "trailing empty area")

        assertTrue(
            hasPrimaryAccentBand(pixels, xRange = 20..(pixels.width / 2)),
            "Expected rounded primary accent band beneath autofilled text",
        )
        assertFalse(
            hasPrimaryAccentBand(pixels, xRange = (pixels.width * 2 / 3)..(pixels.width - 10)),
            "Unexpected primary accent band in trailing empty half",
        )
    }

    @Test
    fun secondAutofillResizesHighlightBounds() = runSkikoComposeUiTest(
        size = Size(720f, 240f),
        density = Density(2f),
    ) {
        val state = TextFieldState()
        setContent {
            MiuixTheme(controller = ThemeController(ColorSchemeMode.Light)) {
                Box(
                    modifier = Modifier
                        .background(MiuixTheme.colorScheme.surface)
                        .padding(16.dp),
                ) {
                    TextField(
                        state = state,
                        label = "Email",
                        useLabelAsPlaceholder = true,
                        modifier = Modifier
                            .width(320.dp)
                            .testTag("field"),
                    )
                }
            }
        }
        waitForIdle()

        triggerAutofill("field", "hi")
        val shortPixels = onNodeWithTag("field").captureToImage().toPixelMap()
        val shortMaxX = accentBandMaxX(shortPixels)
        assertTrue(shortMaxX > 0, "Expected accent band for short autofilled text")

        // Edit completes Compose's text-change observer before triggering a wider second autofill.
        onNodeWithTag("field").performTextInput("!")
        waitForIdle()
        triggerAutofill("field", "miuix.compose@example.com")
        val longPixels = onNodeWithTag("field").captureToImage().toPixelMap()
        val longMaxX = accentBandMaxX(longPixels, yRange = 12..(longPixels.height - 12))
        assertTrue(
            longMaxX > shortMaxX + 120,
            "Expected highlight to expand on wider second autofill (shortMaxX=$shortMaxX, longMaxX=$longMaxX)",
        )
    }

    @Test
    fun customLocalAutofillHighlightBrushIsRespected() = runSkikoComposeUiTest(
        size = Size(720f, 240f),
        density = Density(2f),
    ) {
        val state = TextFieldState()
        setContent {
            MiuixTheme(controller = ThemeController(ColorSchemeMode.Light)) {
                CompositionLocalProvider(
                    LocalAutofillHighlightBrush provides SolidColor(Color.Transparent),
                ) {
                    Box(
                        modifier = Modifier
                            .background(MiuixTheme.colorScheme.surface)
                            .padding(16.dp),
                    ) {
                        TextField(
                            state = state,
                            label = "Username",
                            modifier = Modifier
                                .width(320.dp)
                                .testTag("field"),
                        )
                    }
                }
            }
        }
        waitForIdle()

        triggerAutofill("field", "miuix@example.com")
        mainClock.advanceTimeBy(600L)
        waitForIdle()

        val pixels = onNodeWithTag("field").captureToImage().toPixelMap()
        assertFalse(
            hasPrimaryAccentBand(pixels, xRange = 10..(pixels.width - 10)),
            "Caller override LocalAutofillHighlightBrush=Transparent must suppress Miuix highlight",
        )
    }

    @Test
    fun transparentBorderColorUsesThemePrimaryHighlight() = runSkikoComposeUiTest(
        size = Size(720f, 240f),
        density = Density(2f),
    ) {
        val state = TextFieldState()
        setContent {
            MiuixTheme(controller = ThemeController(ColorSchemeMode.Light)) {
                Box(
                    modifier = Modifier
                        .background(MiuixTheme.colorScheme.surface)
                        .padding(16.dp),
                ) {
                    TextField(
                        state = state,
                        label = "Username",
                        colors = TextFieldDefaults.textFieldColors(borderColor = Color.Transparent),
                        modifier = Modifier
                            .width(320.dp)
                            .testTag("field"),
                    )
                }
            }
        }
        waitForIdle()

        triggerAutofill("field", "miuix@example.com")
        mainClock.advanceTimeBy(600L)
        waitForIdle()

        val pixels = onNodeWithTag("field").captureToImage().toPixelMap()
        assertTrue(
            hasPrimaryAccentBand(pixels, xRange = 20..(pixels.width * 2 / 3)),
            "Expected theme primary accent band even when borderColor is Transparent",
        )
    }

    private fun ComposeUiTest.triggerAutofill(tag: String, text: String) {
        val node = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val action = requireNotNull(node.config[SemanticsActions.OnFillData].action) {
            "Missing OnFillData on node $tag"
        }
        runOnIdle {
            action(
                object : FillableData {
                    override val textValue: CharSequence = text
                },
            )
        }
        waitForIdle()
    }

    private fun hasPrimaryAccentBand(
        pixels: PixelMap,
        xRange: IntRange,
        yRange: IntRange = 0 until pixels.height,
    ): Boolean {
        for (y in yRange) {
            var run = 0
            for (x in xRange) {
                if (isBlueAccentPixel(pixels[x, y])) {
                    run++
                    if (run >= 12) return true
                } else {
                    run = 0
                }
            }
        }
        return false
    }

    private fun accentBandMaxX(
        pixels: PixelMap,
        yRange: IntRange = 0 until pixels.height,
    ): Int {
        var maxX = -1
        for (y in yRange) {
            for (x in 0 until pixels.width) {
                if (isBlueAccentPixel(pixels[x, y]) && x > maxX) {
                    maxX = x
                }
            }
        }
        return maxX
    }

    private fun isBlueAccentPixel(c: Color): Boolean = c.blue - c.red > 0.15f && c.blue > 0.65f

    private fun assertColorNear(expected: Color, actual: Color, label: String) {
        val tolerance = 0.03f
        assertTrue(
            abs(expected.red - actual.red) <= tolerance &&
                abs(expected.green - actual.green) <= tolerance &&
                abs(expected.blue - actual.blue) <= tolerance,
            "Expected $label near $expected, got $actual",
        )
    }
}
