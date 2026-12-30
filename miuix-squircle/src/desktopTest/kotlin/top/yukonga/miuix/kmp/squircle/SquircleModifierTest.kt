// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.squircle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.GlassCapsule
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SquircleModifierTest {

    @Test
    fun ultraTallSquircleSurfaceCardRemainsClickableBeforeAndAfterGrowth() = runComposeUiTest {
        val tall = mutableStateOf(false)
        var topClicks = 0
        var bottomClicks = 0

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .size(width = 300.dp, height = 600.dp)
                        .verticalScroll(scrollState),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .squircleSurface(color = Color.Blue, cornerRadius = 24.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .testTag("top_item")
                                .fillMaxWidth()
                                .height(60.dp)
                                .clickable { topClicks++ },
                        )
                        Spacer(Modifier.height(if (tall.value) 5200.dp else 100.dp))
                        Box(
                            modifier = Modifier
                                .testTag("bottom_item")
                                .fillMaxWidth()
                                .height(60.dp)
                                .clickable { bottomClicks++ },
                        )
                    }
                }
            }
        }

        // Normal height (<= MAX_OFFSCREEN_PX): both items clickable inside Offscreen layer.
        onNodeWithTag("top_item").performClick()
        onNodeWithTag("bottom_item").performClick()
        assertEquals(1, topClicks)
        assertEquals(1, bottomClicks)

        // Expand past MAX_OFFSCREEN_PX (height > 5300 px > 4096 px) and verify bottom item clickability.
        runOnIdle { tall.value = true }
        onNodeWithTag("top_item").performClick()
        onNodeWithTag("bottom_item").performScrollTo().performClick()
        assertEquals(2, topClicks)
        assertEquals(2, bottomClicks)
    }

    @Test
    fun rtlFlipsRelativeSquircleCornersButPreservesAbsoluteCorners() = runComposeUiTest {
        val useAbsolute = mutableStateOf(false)

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White)
                        .then(
                            if (useAbsolute.value) {
                                Modifier.absoluteSquircleSurface(
                                    color = Color.Red,
                                    topLeft = 28.dp,
                                    topRight = 0.dp,
                                    bottomRight = 0.dp,
                                    bottomLeft = 0.dp,
                                )
                            } else {
                                Modifier.squircleSurface(
                                    color = Color.Red,
                                    topStart = 28.dp,
                                    topEnd = 0.dp,
                                    bottomEnd = 0.dp,
                                    bottomStart = 0.dp,
                                )
                            },
                        ),
                )
            }
        }

        // Relative topStart in RTL maps to physical top-right (carved to White); physical top-left stays sharp Red.
        val rtlPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, rtlPixels[2, 2], "Physical top-left (topEnd in RTL) should be sharp")
        assertEquals(Color.White, rtlPixels[77, 2], "Physical top-right (topStart in RTL) should be carved")

        // Absolute topLeft stays anchored to physical top-left regardless of RTL.
        runOnIdle { useAbsolute.value = true }
        val absPixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, absPixels[2, 2], "Physical top-left should be carved for absoluteSquircleSurface")
        assertEquals(Color.Red, absPixels[77, 2], "Physical top-right should stay sharp for absoluteSquircleSurface")
    }

    @Test
    fun capsuleCornersFollowGlobalSettingInBothOrientationsWhileCirclesStayRound() = runComposeUiTest {
        val enabled = mutableStateOf(true)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f), LocalSquircleEnabled provides enabled.value) {
                val capsule = rememberSquircleShape(GlassCapsule)
                val squircleEnabled = isSquircleEnabled()
                Row(Modifier.background(Color.White)) {
                    Box(Modifier.testTag("wide").size(144.dp, 48.dp).background(Color.Blue, capsule))
                    Box(Modifier.testTag("tall").size(48.dp, 144.dp).background(Color.Blue, capsule))
                    Box(Modifier.testTag("circleShape").size(48.dp).background(Color.Blue, capsule))
                    Box(Modifier.testTag("circleSurface").size(48.dp).squircleSurface(Color.Blue, Dp.Infinity))
                    Box(
                        Modifier.testTag("circlePath").size(48.dp).drawWithCache {
                            val path = Path().apply {
                                addSquircleRect(size.width, size.height, size.minDimension / 2f, squircleEnabled = squircleEnabled)
                            }
                            onDrawBehind { drawPath(path, Color.Blue) }
                        },
                    )
                    Box(Modifier.testTag("squareCorners").size(48.dp).squircleSurface(Color.Blue, 16.dp))
                }
            }
        }

        val changing = listOf("wide", "tall", "squareCorners")
        val circular = listOf("circleShape", "circleSurface", "circlePath")
        fun pixels(tag: String) = onNodeWithTag(tag).captureToImage().toPixelMap()
        val smooth = (changing + circular).associateWith { tag ->
            pixels(tag).also {
                assertEquals(Color.White, it[0, 0], tag)
                assertEquals(Color.Blue, it[it.width / 2, it.height / 2], tag)
            }
        }

        runOnIdle { enabled.value = false }
        for ((tag, before) in smooth) {
            val after = pixels(tag)
            val changed = (0 until before.height).any { y ->
                (0 until before.width).any { x -> before[x, y] != after[x, y] }
            }
            assertEquals(tag in changing, changed, tag)
        }
    }

    @Test
    fun capsuleFastPathClipsChildOverflowAndBorderUpdatesColor() = runComposeUiTest {
        val borderColor = mutableStateOf(Color.Green)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 40.dp)
                        .background(Color.White),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .squircleSurface(color = Color.Blue, cornerRadius = 20.dp, extension = 1f)
                            .squircleBorder(width = 4.dp, color = borderColor.value, cornerRadius = 20.dp, extension = 1f),
                    ) {
                        // Top-left overflow box: covers (1, 1) to test capsule clipping while leaving x=60 border unobstructed.
                        Box(Modifier.size(24.dp).background(Color.Red))
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, pixels[1, 1], "Capsule fast-path must clip child overflow at outer corner")
        assertEquals(Color.Red, pixels[14, 14], "Inside of child box within capsule must render Red")
        assertEquals(Color.Green, pixels[60, 1], "Unobstructed top border stroke must initially render Green")
        assertEquals(Color.Blue, pixels[60, 20], "Center of capsule must render surface fill")

        runOnIdle { borderColor.value = Color.Black }
        val updated = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Black, updated[60, 1], "Border color update must invalidate draw and render Black")
    }

    @Test
    fun wideNearCapsuleEndCapsAndNonFiniteParametersRenderCleanly() = runComposeUiTest {
        val deferredColor = mutableStateOf(Color.Green)
        val deferredWidth = mutableStateOf(4.dp)
        val squircleEnabled = mutableStateOf(true)

        setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalSquircleEnabled provides squircleEnabled.value,
            ) {
                Column(Modifier.background(Color.White)) {
                    Box(
                        modifier = Modifier
                            .size(width = 200.dp, height = 40.dp)
                            .squircleSurface(color = Color.Blue, cornerRadius = 18.dp, extension = Float.NaN),
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 100.dp, height = 40.dp)
                            .squircleBackground(color = Color.Red, cornerRadius = Dp.Unspecified, extension = Float.NaN)
                            .squircleClip(cornerRadius = (-8).dp, extension = Float.NaN)
                            .squircleBorder(
                                width = deferredWidth::value,
                                color = deferredColor::value,
                                cornerRadius = Dp.Unspecified,
                                extension = Float.NaN,
                            ),
                    )
                    // A square with no straight edges renders as a circle and keeps the inset border aligned.
                    // Dp.Infinity must also render when LocalSquircleEnabled selects the rounded-rect fallback.
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .squircleSurface(color = Color.Blue, cornerRadius = Dp.Infinity)
                            .squircleBorder(width = 6.dp, color = Color.Green, cornerRadius = Dp.Infinity),
                    )
                }
            }
        }

        val initial = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, initial[1, 1])
        assertEquals(Color.White, initial[198, 1])
        assertEquals(Color.White, initial[1, 38])
        assertEquals(Color.White, initial[198, 38])
        assertEquals(Color.Blue, initial[100, 1])
        assertEquals(Color.Blue, initial[100, 20])

        assertEquals(Color.Green, initial[50, 41])
        assertEquals(Color.Red, initial[50, 60])

        // Third row (y = 80..159): 80x80 circle centered at (40, 120); (14, 94) is r ≈ 36.8 px (inside 6px Green stroke [34, 40]).
        assertEquals(Color.White, initial[2, 82])
        assertEquals(Color.Green, initial[14, 94], "45-degree diagonal of the circular border must align with the clip")
        assertEquals(Color.Blue, initial[40, 120])

        runOnIdle {
            deferredColor.value = Color.Black
            deferredWidth.value = Dp.Unspecified
            squircleEnabled.value = false
        }
        val afterDisabledAndUnspecified = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Red, afterDisabledAndUnspecified[50, 41], "Dp.Unspecified deferred width must skip drawing border")
        assertEquals(Color.White, afterDisabledAndUnspecified[2, 82], "Dp.Infinity RoundedCornerShape fallback must clip cleanly")
        assertEquals(Color.Green, afterDisabledAndUnspecified[14, 94])

        runOnIdle {
            deferredWidth.value = 4.dp
            squircleEnabled.value = true
        }
        val afterRestoredWidth = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Black, afterRestoredWidth[50, 41], "Restoring finite deferred width must draw Black border")
    }

    @Test
    fun smoothCornersMatchTheCircularRadiusOnTheDiagonal() = runComposeUiTest {
        val side = 140
        val radius = 48.dp
        val extensions = listOf(SquircleDefaults.Extension, 1.5f, SquircleDefaults.ExtensionMax)

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Column(Modifier.background(Color.White)) {
                    for (extension in extensions) {
                        val bounds = Modifier.size(side.dp)
                        Row {
                            Box(bounds.background(Color.Blue, RoundedCornerShape(radius)))
                            Box(bounds.squircleBackground(Color.Blue, cornerRadius = radius, extension = extension))
                            Box(
                                bounds.drawWithCache {
                                    val path = Path().apply { addSquircleRect(size.width, size.height, radius.toPx(), extension) }
                                    onDrawBehind { drawPath(path, Color.Blue) }
                                },
                            )
                        }
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        for ((row, extension) in extensions.withIndex()) {
            fun boundary(tile: Int): Int = (0 until side / 2).first { pixels[tile * side + it, row * side + it].red < 0.5f }

            val circularBoundary = boundary(0)
            assertEquals(circularBoundary, boundary(1), "SDF diagonal radius at extension $extension")
            assertEquals(circularBoundary, boundary(2), "Path diagonal radius at extension $extension")
        }
    }

    @Test
    fun circularSquircleContourCutsAHoleInAnOppositeWindingPath() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(
                    Modifier.size(80.dp).background(Color.White).drawWithCache {
                        val inner = Path().apply { addSquircleRect(40f, 40f, 10f, extension = 1f) }
                        val outline = Path().apply {
                            addRect(Rect(0f, 0f, size.width, size.height), Path.Direction.CounterClockwise)
                            addPath(inner, Offset(20f, 20f))
                        }
                        onDrawBehind { drawPath(outline, Color.Blue) }
                    },
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Blue, pixels[5, 5])
        assertEquals(Color.White, pixels[40, 40])
    }

    @Test
    fun thickSquircleBorderReachesTheDiagonalWithoutPaintingOutside() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val radius = 40.dp
                val extension = SquircleDefaults.ExtensionMax
                Box(
                    Modifier
                        .size(320.dp)
                        .background(Color.White)
                        .squircleBackground(Color.Blue, radius, extension)
                        .squircleBorder(width = 40.dp, color = Color.Green, cornerRadius = radius, extension = extension),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, pixels[9, 9], "The border must stay inside the squircle")
        assertEquals(Color.Green, pixels[13, 13], "The border must reach the outer diagonal without exposing the blue fill")
        assertEquals(Color.Green, pixels[38, 38], "The border must extend inward by the requested width")
        assertEquals(Color.Blue, pixels[42, 42], "The fill inside the border must remain visible")
    }

    @Test
    fun translucentSquircleBackgroundMatchesAPlainFill() = runComposeUiTest {
        val color = Color(0xFF277AF7).copy(alpha = 0.2f)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Column(Modifier.background(Color.Black)) {
                    Box(Modifier.size(80.dp, 40.dp).squircleBackground(color, 20.dp))
                    Box(Modifier.size(80.dp, 40.dp).background(color))
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val smooth = pixels[40, 20]
        val plain = pixels[40, 60]
        assertEquals(plain.red, smooth.red, 1.5f / 255f)
        assertEquals(plain.green, smooth.green, 1.5f / 255f)
        assertEquals(plain.blue, smooth.blue, 1.5f / 255f)
    }

    @Test
    fun smoothHorizontalAndVerticalCapsulesMatchPath() = runComposeUiTest {
        val longSide = 241
        val shortSide = 101
        val radius = 51.dp

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Column(Modifier.background(Color.White)) {
                    for (horizontal in listOf(true, false)) {
                        val width = if (horizontal) longSide.dp else shortSide.dp
                        val height = if (horizontal) shortSide.dp else longSide.dp
                        val bounds = Modifier.size(width, height)
                        Row {
                            Box(bounds.squircleBackground(Color.Blue, cornerRadius = radius))
                            Box(bounds.squircleClip(cornerRadius = radius)) {
                                Box(Modifier.fillMaxSize().background(Color.Blue))
                            }
                            Box(
                                bounds.drawWithCache {
                                    val path = Path().apply { addSquircleRect(size.width, size.height, radius.toPx()) }
                                    onDrawBehind { drawPath(path, Color.Blue) }
                                },
                            )
                            Box(bounds.squircleBackground(Color.Blue, cornerRadius = radius, extension = 1f))
                        }
                    }
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        for (horizontal in listOf(true, false)) {
            val originY = if (horizontal) 0 else shortSide
            val tileWidth = if (horizontal) longSide else shortSide

            fun blue(tile: Int, along: Int, across: Int): Boolean {
                val x = if (horizontal) along else across
                val y = if (horizontal) across else along
                return pixels[tile * tileWidth + x, originY + y].red < 0.5f
            }

            val circularDiagonal = (0 until shortSide / 2).first { blue(3, it, it) }
            for (tile in 0..2) {
                assertEquals(circularDiagonal, (0 until shortSide / 2).first { blue(tile, it, it) }, "Capsule diagonal radius")
            }
            // Off the diagonal, the smoothed cap has a longer transition from the straight edge.
            val shoulderX = if (horizontal) 29 else 4
            val shoulderY = originY + if (horizontal) 4 else 29
            assertTrue(pixels[shoulderX, shoulderY].red > pixels[3 * tileWidth + shoulderX, shoulderY].red + 0.05f)
            for (across in 0 until shortSide) {
                val left = (0 until longSide).first { blue(0, it, across) }
                val right = (longSide - 1 downTo 0).first { blue(0, it, across) }
                // At the grazing tangent rows (dy/dx ≈ 0), Skia's AA clip mask and analytic path
                // rasterizer can cross the 0.5 alpha threshold 2px apart for the exact same Path.
                val tolerance = if (across == 0 || across == shortSide - 1) 2 else 1
                for (tile in 1..2) {
                    val otherLeft = (0 until longSide).first { blue(tile, it, across) }
                    val otherRight = (longSide - 1 downTo 0).first { blue(tile, it, across) }
                    assertTrue(
                        abs(left - otherLeft) <= tolerance && abs(right - otherRight) <= tolerance,
                        "Capsule edges differ at $across (tile=$tile): ($left,$right) vs ($otherLeft,$otherRight)",
                    )
                }
            }
        }
    }

    @Test
    fun fitsInOffscreenLayerRespectsHwui64PxAlignmentAndNonFiniteSizes() {
        assertTrue(fitsInOffscreenLayer(1080f, 2400f))
        assertTrue(fitsInOffscreenLayer(4096f, 2112f))
        // 2160 rounds up to 2176 under HWUI LAYER_SIZE=64, exceeding 4096*2160 backing-store area.
        assertFalse(fitsInOffscreenLayer(4096f, 2160f))
        assertFalse(fitsInOffscreenLayer(4096f, 2113f))
        assertFalse(fitsInOffscreenLayer(4097f, 100f))
        assertFalse(fitsInOffscreenLayer(0f, 100f))
        assertFalse(fitsInOffscreenLayer(-10f, 100f))
        assertFalse(fitsInOffscreenLayer(Float.NaN, 100f))
        assertFalse(fitsInOffscreenLayer(Float.POSITIVE_INFINITY, 100f))
    }

    @Test
    fun dynamicCornerTransitionAcrossCapsuleAndSquircleMaintainsClipping() = runComposeUiTest {
        val cornerRadius = mutableStateOf(40.dp)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .squircleSurface(color = Color.Blue, cornerRadius = cornerRadius.value),
                    ) {
                        Box(Modifier.size(32.dp).background(Color.Red))
                    }
                }
            }
        }

        for (target in listOf(40.dp, 20.dp, 16.dp, 40.dp)) {
            runOnIdle { cornerRadius.value = target }
            val pixels = onRoot().captureToImage().toPixelMap()
            assertEquals(Color.White, pixels[1, 1], "Outer corner must stay clipped at radius=$target")
            assertEquals(Color.Red, pixels[20, 20], "Interior child must stay visible at radius=$target")
            assertEquals(Color.Blue, pixels[60, 60], "Surface fill must stay visible at radius=$target")
        }
    }

    @Test
    fun squircleLayerNodeSkipsRemeasureAndSameModePlacementUpdates() = runComposeUiTest {
        val cornerRadius = mutableStateOf(16.dp)
        val offscreenCached = mutableStateOf(true)
        var childMeasures = 0
        var childPlacements = 0
        val countLayout = Modifier.layout { measurable, constraints ->
            childMeasures++
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                childPlacements++
                placeable.place(0, 0)
            }
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val r = cornerRadius.value
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .squircleLayerForTest(r, offscreenCached = offscreenCached.value)
                            .then(countLayout),
                    ) {
                        Box(Modifier.size(24.dp).background(Color.Red))
                    }
                }
            }
        }

        for (cached in listOf(true, false)) {
            runOnIdle {
                offscreenCached.value = cached
                cornerRadius.value = 16.dp
            }
            waitForIdle()
            val initialMeasures = childMeasures
            val initialPlacements = childPlacements
            assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[1, 1], "Non-capsule mode (cached=$cached) should not clip")

            // Same-mode radius updates (OFFSCREEN->OFFSCREEN or NONE->NONE) must trigger neither re-measure nor re-placement.
            for (r in listOf(20.dp, 24.dp, 12.dp)) {
                runOnIdle { cornerRadius.value = r }
                waitForIdle()
            }
            assertEquals(initialMeasures, childMeasures, "Same-mode radius changes (cached=$cached) must not re-measure")
            assertEquals(initialPlacements, childPlacements, "Same-mode radius changes (cached=$cached) must not re-place")

            // Cross-mode transition to capsule (40.dp on 80x80) must apply CapsuleLayerBlock without re-measuring.
            runOnIdle { cornerRadius.value = 40.dp }
            waitForIdle()
            assertEquals(initialMeasures, childMeasures, "Cross-mode transition to capsule (cached=$cached) must not re-measure")
            assertEquals(Color.White, onRoot().captureToImage().toPixelMap()[1, 1], "CapsuleLayerBlock (cached=$cached) must clip at 40.dp")

            // Cross-mode transition back from capsule must clear CapsuleLayerBlock without re-measuring.
            runOnIdle { cornerRadius.value = 20.dp }
            waitForIdle()
            assertEquals(initialMeasures, childMeasures, "Cross-mode transition from capsule (cached=$cached) must not re-measure")
            assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[1, 1], "Leaving capsule mode (cached=$cached) must clear clip")
        }
    }
}
