// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.drawGlassMask
import top.yukonga.miuix.kmp.material.drawGlassRim
import top.yukonga.miuix.kmp.material.drawGlassShadowForSize
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassOverlaysTest {

    @Test
    fun rimDrawsAtOnePixelAndSubpixelSizes() = runComposeUiTest {
        forEachSize {
            drawGlassRim(
                shape = GlassShape(16.dp),
                style = GlassDefaults.Style,
                surface = Color.White,
                alpha = 1f,
            )
        }
    }

    @Test
    fun bloomStrokeDrawsAtOnePixelAndSubpixelSizes() = runComposeUiTest {
        forEachSize {
            drawEdgeStroke(
                shape = GlassShape(16.dp),
                stroke = GlassEdgeStrokes.SmallLight,
                alpha = 1f,
            )
        }
    }

    @Test
    fun capsuleMaskMatchesItsClipAndRetainsCircularFallback() = runComposeUiTest {
        val density = Density(1f)
        val direction = LayoutDirection.Ltr
        val circle = GlassShape(80.dp)
        val square = Size(160f, 160f)
        assertFalse(circle.requiresContinuousMask(square, density))
        assertTrue(circle.createOutline(square, direction, density) is Outline.Rounded)
        for (size in listOf(Size(480f, 160f), Size(160f, 480f))) {
            val smooth = GlassShape(80.dp)
            val circular = GlassShape(80.dp, smoothing = 0f)
            assertTrue(smooth.requiresContinuousMask(size, density))
            fun render(draw: DrawScope.() -> Unit) = ImageBitmap(size.width.toInt(), size.height.toInt()).also {
                CanvasDrawScope().draw(density, direction, Canvas(it), size, draw)
            }.toPixelMap()
            val mask = render {
                drawRect(Color.White)
                drawGlassMask(smooth)
            }
            val path = (smooth.createOutline(size, direction, density) as Outline.Generic).path
            val clip = render { drawPath(path, Color.White) }
            val round = circular.createOutline(size, direction, density) as Outline.Rounded
            val fallback = render { drawRoundRect(Color.White, cornerRadius = round.roundRect.topLeftCornerRadius) }
            var disagreements = 0
            var changed = 0
            for (y in 0 until mask.height) {
                for (x in 0 until mask.width) {
                    val alpha = mask[x, y].alpha
                    val clipAlpha = clip[x, y].alpha
                    if (abs(alpha - clipAlpha) > 0.5f) disagreements++
                    if (abs(alpha - fallback[x, y].alpha) > 0.5f) changed++
                }
            }
            assertTrue(changed > 0 && disagreements < changed, "$size: $disagreements mask differences, $changed circular differences")
        }
    }

    @Test
    fun asymmetricRtlMaskMatchesTheNormalizedClip() = runComposeUiTest {
        val size = Size(180f, 120f)
        val density = Density(1f)
        val direction = LayoutDirection.Rtl
        for (smoothing in listOf(0f, 1f)) {
            val shape = GlassShape(150.dp, 18.dp, 0.dp, 75.dp, smoothing)
            fun render(draw: DrawScope.() -> Unit) = ImageBitmap(180, 120).also {
                CanvasDrawScope().draw(density, direction, Canvas(it), size, draw)
            }.toPixelMap()
            val mask = render {
                drawRect(Color.White)
                drawGlassMask(shape)
            }
            val clip = render { drawOutline(shape.createOutline(size, direction, density), Color.White) }
            // The oversized start pair resolves the bottom-start radius to 40 px at bottom right.
            assertTrue(mask[165, 105].alpha > 0.9f)
            assertTrue(mask[176, 116].alpha < 0.1f && mask[3, 116].alpha > 0.9f)
            var disagreements = 0
            for (y in 0 until mask.height) {
                for (x in 0 until mask.width) {
                    if (abs(mask[x, y].alpha - clip[x, y].alpha) > 0.75f) disagreements++
                }
            }
            assertTrue(disagreements < 24, "Smoothing $smoothing produced $disagreements mask differences")
        }
    }

    @Test
    fun shadowCrossesTheCornerTangentAndCoversTheSquareCorner() = runComposeUiTest {
        val bitmap = ImageBitmap(216, 176)
        val shape = GlassShape(32.dp, 0.dp, 32.dp, 0.dp)
        val shadow = GlassShadow(Color.Black, 0f, 0f, 48f * GlassDefaults.SourceDensity, 0.5f)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(216f, 176f)) {
            translate(48f, 48f) { drawGlassShadowForSize(Size(120f, 80f), shape, shadow) }
        }
        val pixels = bitmap.toPixelMap()
        // Compare samples on either side of the top-left tangent, 35.2 px along the top edge.
        val curvedEdgeAlpha = pixels[82, 23].alpha
        val straightEdgeAlpha = pixels[84, 23].alpha
        assertTrue(straightEdgeAlpha in 0.22f..0.26f)
        assertTrue(abs(curvedEdgeAlpha - straightEdgeAlpha) <= 0.02f, "Shadow alpha jumps across the tangent")
        // A point 8.5 px beyond each side of the square top-right corner has a diagonal distance.
        val squareCornerAlpha = pixels[176, 39].alpha
        assertTrue(squareCornerAlpha in 0.54f..0.59f, "Square-corner shadow alpha was $squareCornerAlpha")
    }

    private fun forEachSize(draw: DrawScope.() -> Unit) {
        val bitmap = ImageBitmap(32, 32)
        val canvas = Canvas(bitmap)
        val scope = CanvasDrawScope()
        // Cover both orientations, the clamp thresholds, and the existing empty-size guard.
        for (shortSide in listOf(0f, 0.5f, 1f, 1.5f, 2f, 32f)) {
            for (size in listOf(Size(shortSide, 32f), Size(32f, shortSide))) {
                scope.draw(Density(1f), LayoutDirection.Ltr, canvas, size, draw)
            }
        }
    }
}
