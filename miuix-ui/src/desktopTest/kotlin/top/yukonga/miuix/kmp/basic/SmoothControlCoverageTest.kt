// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.internal.clipCapsule
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SmoothControlCoverageTest {
    @Test
    fun surfacePreservesAnExplicitAsymmetricShapeWhenSquircleIsEnabled() = runComposeUiTest {
        val enabled = mutableStateOf(false)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f), LocalSquircleEnabled provides enabled.value) {
                Surface(
                    modifier = Modifier.size(100.dp).testTag("surface"),
                    shape = RoundedCornerShape(topStart = 80.dp),
                    color = Color.White,
                ) {}
            }
        }
        val surface = onNodeWithTag("surface")
        val original = surface.captureToImage().toPixelMap()
        runOnIdle { enabled.value = true }
        assertSameCoverage(original, surface.captureToImage().toPixelMap())
    }

    @Test
    fun smoothSurfaceGradientBorderPreservesContentAndClippedCorners() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Surface(
                    modifier = Modifier.size(120.dp, 80.dp).testTag("surface"),
                    shape = GlassShape(24.dp, extension = 1.3f),
                    color = Color.Green,
                    border = BorderStroke(4.dp, Brush.horizontalGradient(listOf(Color.Red, Color.Blue))),
                ) {}
            }
        }
        val pixels = onNodeWithTag("surface").captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[60, 40])
        assertTrue(pixels[1, 40].red > 0.9f)
        assertTrue(pixels[118, 40].blue > 0.9f)
        assertTrue(pixels[0, 0].red < 0.9f)
    }

    @Test
    fun fullSliderCoversItsSmoothTrack() = assertFullSlider(480.dp, 320.dp) { modifier, colors ->
        Slider(value = 1f, onValueChange = {}, modifier = modifier, height = 320.dp, colors = colors)
    }

    @Test
    fun fullVerticalSliderCoversItsSmoothTrack() = assertFullSlider(320.dp, 480.dp) { modifier, colors ->
        VerticalSlider(value = 1f, onValueChange = {}, modifier = modifier, width = 320.dp, colors = colors)
    }

    @Test
    fun reverseVerticalSliderFillsFromTheTopBeforeReachingFullValue() = runComposeUiTest {
        val value = mutableFloatStateOf(0.6f)
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                VerticalSlider(
                    value = value.floatValue,
                    onValueChange = {},
                    modifier = Modifier.size(48.dp, 240.dp).testTag("track"),
                    width = 48.dp,
                    reverseDirection = true,
                    showKeyPoints = true,
                    keyPoints = listOf(0.25f, 0.75f),
                    colors = SliderDefaults.sliderColors(
                        foregroundColor = Color.Blue,
                        backgroundColor = Color.Red,
                        thumbColor = Color.Transparent,
                        keyPointColor = Color.Yellow,
                        keyPointForegroundColor = Color.Green,
                    ),
                )
            }
        }
        val track = onNodeWithTag("track")
        val partial = track.captureToImage().toPixelMap()
        assertEquals(Color.Blue, partial[24, 12])
        assertEquals(Color.Green, partial[24, 72])
        assertEquals(Color.Yellow, partial[24, 168])
        assertEquals(Color.Red, partial[24, 228])

        runOnIdle { value.floatValue = 0.98f }
        assertEquals(Color.Blue, track.captureToImage().toPixelMap()[24, 24])
        runOnIdle { value.floatValue = 1f }
        val complete = track.captureToImage().toPixelMap()
        assertEquals(Color.Blue, complete[24, 24])
        assertEquals(Color.Blue, complete[24, 228])
    }

    @Test
    fun fullRangeSliderCoversBothSmoothCaps() = assertFullSlider(480.dp, 320.dp) { modifier, colors ->
        RangeSlider(value = 0f..1f, onValueChange = {}, modifier = modifier, height = 320.dp, colors = colors)
    }

    @Test
    fun rangeSliderKeepsTheSelectedCapFilledWhenTheOtherThumbMoves() = runComposeUiTest {
        val value = mutableStateOf(0f..1f)
        val direction = mutableStateOf(LayoutDirection.Ltr)
        val smooth = mutableStateOf(true)
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides direction.value,
                LocalSquircleEnabled provides smooth.value,
            ) {
                RangeSlider(
                    value = value.value,
                    onValueChange = {},
                    modifier = Modifier.size(480.dp, 320.dp).testTag("track").background(Color.Green),
                    height = 320.dp,
                    colors = SliderDefaults.sliderColors(
                        foregroundColor = Color.Blue,
                        backgroundColor = Color.Red,
                        thumbColor = Color.Transparent,
                    ),
                )
            }
        }
        val track = onNodeWithTag("track")
        for (enabled in listOf(true, false)) {
            runOnIdle {
                smooth.value = enabled
                value.value = 0f..1f
            }
            val full = track.captureToImage().toPixelMap()
            for (layout in LayoutDirection.entries) {
                for (range in listOf(0f..0.75f, 0.25f..1f)) {
                    runOnIdle {
                        direction.value = layout
                        value.value = range
                    }
                    val partial = track.captureToImage().toPixelMap()
                    val leftSelected = (range.start == 0f) == (layout == LayoutDirection.Ltr)
                    val context = "$layout, range=$range, smooth=$enabled"
                    val radius = partial.height / 2
                    // Sample midway through the unselected quarter, away from the antialiased edge.
                    val inset = (partial.width - partial.height) / 8
                    val unselectedX = if (leftSelected) partial.width - 1 - inset else inset
                    assertEquals(Color.Red, partial[unselectedX, radius], context)
                    val cap = if (leftSelected) 0 until radius else partial.width - radius until partial.width
                    assertSameCoverage(full, partial, cap, context)
                }
            }
        }
    }

    @Test
    fun rangeSliderStationaryCapStaysStableAtAnEndpointInLtr() = assertRangeSliderStationaryCap(LayoutDirection.Ltr)

    @Test
    fun rangeSliderStationaryCapStaysStableAtAnEndpointInRtl() = assertRangeSliderStationaryCap(LayoutDirection.Rtl)

    private fun assertRangeSliderStationaryCap(layoutDirection: LayoutDirection) = runComposeUiTest {
        val value = mutableStateOf(0.0001f..0.04f)
        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides layoutDirection,
                LocalSquircleEnabled provides true,
            ) {
                RangeSlider(
                    value = value.value,
                    onValueChange = {},
                    modifier = Modifier.size(480.dp, 320.dp).testTag("track").background(Color.Green),
                    height = 320.dp,
                    colors = SliderDefaults.sliderColors(
                        foregroundColor = Color.Blue,
                        backgroundColor = Color.Red,
                        thumbColor = Color.Transparent,
                    ),
                )
            }
        }
        val track = onNodeWithTag("track")
        for ((beforeEndpoint, endpoint) in listOf(0.0001f..0.04f to 0f..0.04f, 0.96f..0.9999f to 0.96f..1f)) {
            runOnIdle { value.value = beforeEndpoint }
            val before = track.captureToImage().toPixelMap()
            runOnIdle { value.value = endpoint }
            val atEndpoint = track.captureToImage().toPixelMap()

            val stationaryOnLeft = (endpoint.start == 0f) != (layoutDirection == LayoutDirection.Ltr)
            val radius = before.height / 2
            val y = radius
            fun stationaryX(x: Int): Int = if (stationaryOnLeft) before.width - 1 - x else x
            assertEquals(Color.Blue, before[stationaryX(2 * radius - 16), y])
            assertEquals(Color.Red, before[stationaryX(2 * radius + 16), y])
            assertEquals(Color.Blue, atEndpoint[stationaryX(2 * radius - 16), y])
            assertEquals(Color.Red, atEndpoint[stationaryX(2 * radius + 16), y])

            var changedPixels = 0
            for (row in 0 until before.height) {
                for (column in radius + 16 until 2 * radius + 16) {
                    val x = stationaryX(column)
                    if (abs(before[x, row].blue - atEndpoint[x, row].blue) > 0.1f) changedPixels++
                }
            }
            // The moving thumb travels only 0.016 pixels, so allow minor antialiasing differences.
            assertTrue(changedPixels < 8, "$layoutDirection, range=$endpoint: $changedPixels stationary cap pixels changed")
        }
    }

    @OptIn(ExperimentalScrollBarApi::class)
    @Test
    fun horizontalThumbKeepsItsEdgeCoverageWhenLeavingTheTrackCap() = runComposeUiTest {
        val offset = mutableFloatStateOf(0f)
        val adapter = object : ScrollBarAdapter {
            override val scrollOffset get() = offset.floatValue.toDouble()
            override val contentSize = 3.0
            override val viewportSize = 1.0

            override suspend fun scrollTo(scrollOffset: Double) = Unit
        }
        val width = mutableStateOf(10.dp)
        val padding = mutableStateOf(1.dp)
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                HorizontalScrollBar(
                    adapter = adapter,
                    modifier = Modifier.size(300.dp, 32.dp).testTag("track").background(Color.Green),
                    colors = ScrollBarColors(thumbColor = Color.Red, trackColor = Color.Blue),
                    thumbWidth = width.value,
                    endPadding = padding.value,
                    isFadeEnabled = false,
                    interactive = false,
                )
            }
        }
        val track = onNodeWithTag("track")
        for ((thumbWidth, endPadding) in listOf(10.dp to 1.dp, 9.5.dp to 1.dp, 10.dp to 1.25.dp)) {
            runOnIdle {
                width.value = thumbWidth
                padding.value = endPadding
                offset.floatValue = 0f
            }
            val start = track.captureToImage().toPixelMap()
            runOnIdle { offset.floatValue = 1f }
            val middle = track.captureToImage().toPixelMap()
            val centerY = middle.height - 6
            assertEquals(Color.Blue, middle[50, centerY])
            assertEquals(Color.Red, middle[150, centerY])
            for (y in 0 until start.height) {
                assertEquals(start[50, y], middle[150, y], "width=$thumbWidth padding=$endPadding y=$y")
            }
        }
    }

    @OptIn(ExperimentalScrollBarApi::class)
    @Test
    fun horizontalThumbKeepsItsEdgeCoverageUnderAHalfPixelAncestorTransform() = runComposeUiTest {
        val offset = mutableFloatStateOf(0f)
        val adapter = object : ScrollBarAdapter {
            override val scrollOffset get() = offset.floatValue.toDouble()
            override val contentSize = 3.0
            override val viewportSize = 1.0

            override suspend fun scrollTo(scrollOffset: Double) = Unit
        }
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                Box(
                    Modifier.size(300.dp, 36.dp).testTag("viewport").background(Color.Green).drawWithContent {
                        translate(top = 0.5f) { this@drawWithContent.drawContent() }
                    },
                ) {
                    HorizontalScrollBar(
                        adapter = adapter,
                        modifier = Modifier.size(300.dp, 32.dp),
                        colors = ScrollBarColors(thumbColor = Color.Red, trackColor = Color.Blue),
                        thumbWidth = 10.dp,
                        endPadding = 1.dp,
                        isFadeEnabled = false,
                        interactive = false,
                    )
                }
            }
        }
        val viewport = onNodeWithTag("viewport")
        val start = viewport.captureToImage().toPixelMap()
        runOnIdle { offset.floatValue = 1f }
        val middle = viewport.captureToImage().toPixelMap()

        assertEquals(Color.Red, start[50, 26])
        assertEquals(Color.Blue, middle[50, 26])
        assertEquals(Color.Red, middle[150, 26])
        for (y in 0 until start.height) {
            assertEquals(start[50, y], middle[150, y], "Translated thumb edge at y=$y")
        }

        val trackCoverage = (0 until middle.height).map { y -> middle[50, y].blue }
        assertTrue(trackCoverage.any { it in 0.1f..0.9f }, "Expected a partially covered track edge, but got $trackCoverage")
    }

    @OptIn(ExperimentalScrollBarApi::class)
    @Test
    fun transparentScrollbarTrackDoesNotClipTheThumb() = runComposeUiTest {
        val trackColor = mutableStateOf(Color.Unspecified)
        val adapter = object : ScrollBarAdapter {
            override val scrollOffset = 0.0
            override val contentSize = 3.0
            override val viewportSize = 2.0

            override suspend fun scrollTo(scrollOffset: Double) = Unit
        }
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                HorizontalScrollBar(
                    adapter = adapter,
                    modifier = Modifier.size(480.dp, 320.dp).testTag("track").background(Color.Green),
                    colors = ScrollBarColors(thumbColor = Color.Red, trackColor = trackColor.value),
                    thumbWidth = 320.dp,
                    thumbMinLength = 320.dp,
                    endPadding = 0.dp,
                    isFadeEnabled = false,
                    interactive = false,
                )
            }
        }
        val track = onNodeWithTag("track")
        val hidden = track.captureToImage().toPixelMap()
        assertEquals(Color.Red, hidden[160, 160])
        assertEquals(Color.Green, hidden[400, 160])

        trackColor.value = Color.Blue.copy(alpha = 0f)
        assertSameCoverage(hidden, track.captureToImage().toPixelMap())
    }

    @Test
    fun completedSmoothProgressCoversTheTrackWithoutLosingForegroundAlpha() = runComposeUiTest {
        val showReference = mutableStateOf(false)
        val progress = mutableFloatStateOf(0.5f)
        val foreground = Color.Red.copy(alpha = 0.5f)
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                val modifier = Modifier.size(480.dp, 320.dp).testTag("track").background(Color.Green)
                if (showReference.value) {
                    Box(
                        modifier.drawBehind {
                            val outline = Path().apply { addSquircleRect(size.width, size.height, size.height / 2f) }
                            drawPath(outline, Color.Blue)
                            drawPath(outline, foreground)
                        },
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progress.floatValue },
                        modifier = modifier,
                        height = 320.dp,
                        colors = ProgressIndicatorColors(foreground, Color.Gray, Color.Blue),
                    )
                }
            }
        }
        val track = onNodeWithTag("track")
        assertEquals(Color.Blue, track.captureToImage().toPixelMap()[475, 160])
        progress.floatValue = 1.2f
        val complete = track.captureToImage().toPixelMap()
        assertEquals(0.5f, complete[475, 160].red, 0.01f)
        assertEquals(0.5f, complete[475, 160].blue, 0.01f)

        showReference.value = true
        assertSameCoverage(track.captureToImage().toPixelMap(), complete)
    }

    private fun assertFullSlider(
        width: Dp,
        height: Dp,
        slider: @Composable (Modifier, SliderColors) -> Unit,
    ) = runComposeUiTest {
        val showReference = mutableStateOf(false)
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                val modifier = Modifier.size(width, height).testTag("track").background(Color.Green)
                if (showReference.value) {
                    Box(
                        modifier.clipCapsule().drawBehind {
                            drawRect(Color.Red)
                            drawRect(Color.Blue)
                        },
                    )
                } else {
                    slider(
                        modifier,
                        SliderDefaults.sliderColors(
                            foregroundColor = Color.Blue,
                            backgroundColor = Color.Red,
                            thumbColor = Color.Transparent,
                        ),
                    )
                }
            }
        }
        val track = onNodeWithTag("track")
        val complete = track.captureToImage().toPixelMap()
        assertEquals(Color.Blue, complete[complete.width / 2, complete.height / 2])
        assertEquals(Color.Green, complete[0, 0])

        showReference.value = true
        assertSameCoverage(track.captureToImage().toPixelMap(), complete)
    }

    private fun assertSameCoverage(
        expected: PixelMap,
        actual: PixelMap,
        columns: IntRange = 0 until expected.width,
        context: String = "Different coverage",
    ) {
        assertEquals(expected.width, actual.width)
        assertEquals(expected.height, actual.height)
        for (y in 0 until expected.height) {
            for (x in columns) {
                val expectedColor = expected[x, y]
                val actualColor = actual[x, y]
                if (expectedColor != actualColor) {
                    assertEquals(expectedColor, actualColor, "$context at ($x, $y)")
                }
            }
        }
    }
}
