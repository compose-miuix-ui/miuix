// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ProgressIndicatorTest {
    @Test
    fun emptyProgressDotStaysInsideSmoothTrack() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier.width(480.dp).testTag("track").background(Color.Green),
                    height = 320.dp,
                    colors = ProgressIndicatorColors(Color.Red, Color.Gray, Color.Blue),
                )
            }
        }
        val pixels = onNodeWithTag("track").captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[160, 160])
        assertEquals(Color.Blue, pixels[400, 160])
        // At this scale the circular dot extends a full pixel past the smooth top edge.
        assertTrue(pixels[113, 7].green > 0.9f, "Outside track: ${pixels[113, 7]}")
    }

    @Test
    fun wrappedSegmentsStayInsideBothSmoothCaps() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            CompositionLocalProvider(LocalSquircleEnabled provides true, LocalDensity provides Density(1f)) {
                LinearProgressIndicator(
                    modifier = Modifier.width(480.dp).testTag("track").background(Color.Green),
                    height = 320.dp,
                    colors = ProgressIndicatorColors(Color.Red, Color.Gray, Color.Blue),
                )
            }
        }
        mainClock.advanceTimeBy(800)
        val pixels = onNodeWithTag("track").captureToImage().toPixelMap()
        for (x in listOf(4, 475)) {
            assertEquals(Color.Red, pixels[x, 160])
            assertEquals(Color.Green, pixels[x, 90])
        }
        assertEquals(Color.Blue, pixels[240, 160])
    }

    @Test
    fun translucentSegmentKeepsItsOpacityAcrossWrap() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            LinearProgressIndicator(
                modifier = Modifier.width(100.dp).testTag("track"),
                colors = ProgressIndicatorColors(Color.Red.copy(alpha = 0.5f), Color.Gray, Color.Blue),
            )
        }
        val track = onNodeWithTag("track")
        mainClock.advanceTimeBy(400)
        val full = track.captureToImage().toPixelMap()
        val center = full[full.width / 2, full.height / 2]
        assertEquals(0.875f, center.red, 0.01f)
        mainClock.advanceTimeBy(400)
        val wrapped = track.captureToImage().toPixelMap()
        assertEquals(center, wrapped[wrapped.width / 25, wrapped.height / 2])
        assertEquals(center, wrapped[wrapped.width * 4 / 5, wrapped.height / 2])
    }

    @Test
    fun lambdaProgressUpdatesSemanticsAndDrawWithoutRecomposingScope() = runComposeUiTest {
        val progressState = mutableFloatStateOf(0.2f)
        var compositionCount = 0
        val colors = ProgressIndicatorColors(
            foregroundColor = Color.Red,
            disabledForegroundColor = Color.Gray,
            backgroundColor = Color.Blue,
        )

        setContent {
            compositionCount++
            Column {
                LinearProgressIndicator(
                    progress = { progressState.floatValue },
                    modifier = Modifier.width(100.dp).testTag("linear"),
                    colors = colors,
                )
                CircularProgressIndicator(
                    progress = { progressState.floatValue },
                    modifier = Modifier.testTag("circular"),
                    colors = colors,
                )
            }
        }

        waitForIdle()
        assertEquals(1, compositionCount)

        val linearNode = onNodeWithTag("linear")
        val circularNode = onNodeWithTag("circular")

        linearNode.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(0.2f, 0f..1f),
            ),
        )
        val initialLinearPixel = linearNode.captureToImage().toPixelMap()
        val midX = initialLinearPixel.width / 2
        val midY = initialLinearPixel.height / 2
        assertTrue(initialLinearPixel[midX, midY].blue > 0.9f, "At 0.2 progress, midpoint should show background")

        progressState.floatValue = 0.8f
        waitForIdle()

        assertEquals(1, compositionCount, "Frame-rate progress updates via lambda must not recompose parent scope")
        linearNode.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(0.8f, 0f..1f),
            ),
        )
        circularNode.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(0.8f, 0f..1f),
            ),
        )
        val updatedLinearPixel = linearNode.captureToImage().toPixelMap()
        assertTrue(updatedLinearPixel[midX, midY].red > 0.9f, "At 0.8 progress, midpoint must redraw with foreground")
    }

    @Test
    fun indeterminateProgressAnimatesWithoutRecomposingScope() = runComposeUiTest {
        mainClock.autoAdvance = false
        var compositionCount = 0
        val colors = ProgressIndicatorColors(
            foregroundColor = Color.Red,
            disabledForegroundColor = Color.Gray,
            backgroundColor = Color.Blue,
        )

        setContent {
            SideEffect { compositionCount++ }
            Column {
                CompositionLocalProvider(LocalSquircleEnabled provides true) {
                    LinearProgressIndicator(
                        modifier = Modifier.width(100.dp).testTag("indeterminate_linear"),
                        colors = colors,
                    )
                }
                CircularProgressIndicator(
                    modifier = Modifier.testTag("indeterminate_circular"),
                    colors = colors,
                )
                InfiniteProgressIndicator(
                    modifier = Modifier.testTag("infinite"),
                )
            }
        }

        mainClock.advanceTimeBy(100)
        val initialSnapshot = onNodeWithTag("indeterminate_linear").captureToImage().toPixelMap()

        mainClock.advanceTimeBy(300)
        val laterSnapshot = onNodeWithTag("indeterminate_linear").captureToImage().toPixelMap()

        mainClock.advanceTimeBy(400)
        val wrappedSnapshot = onNodeWithTag("indeterminate_linear").captureToImage().toPixelMap()
        assertEquals(1, compositionCount, "Indeterminate indicators must animate in draw phase without recomposition")
        var differs = false
        val midY = initialSnapshot.height / 2
        for (x in 0 until initialSnapshot.width) {
            if (initialSnapshot[x, midY] != laterSnapshot[x, midY]) {
                differs = true
                break
            }
        }
        assertTrue(differs, "Indeterminate linear indicator must redraw across animation frames")

        val width = wrappedSnapshot.width
        assertTrue(laterSnapshot[width / 2, midY].red > 0.9f, "The full segment should move across the midpoint")
        assertTrue(wrappedSnapshot[width / 50, midY].red > 0.9f, "The wrapped tail should appear at the left edge")
        assertTrue(wrappedSnapshot[width / 2, midY].blue > 0.9f, "The wrapped pieces should leave the midpoint clear")
        assertTrue(wrappedSnapshot[width * 4 / 5, midY].red > 0.9f, "The main piece should remain near the right edge")
    }
}
