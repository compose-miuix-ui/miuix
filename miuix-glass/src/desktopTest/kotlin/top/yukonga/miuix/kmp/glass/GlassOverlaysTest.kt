// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.material.EdgeLightSource
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.RuntimeShader
import top.yukonga.miuix.kmp.material.ShaderBrushCache
import top.yukonga.miuix.kmp.material.agsl.MaterialAgsl
import top.yukonga.miuix.kmp.material.asBrush
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.drawGlassEdge
import top.yukonga.miuix.kmp.material.drawGlassFill
import top.yukonga.miuix.kmp.material.drawGlassMask
import top.yukonga.miuix.kmp.material.drawGlassRim
import top.yukonga.miuix.kmp.material.drawGlassShadow
import top.yukonga.miuix.kmp.material.drawGlassShadowForSize
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.setGlassSilhouetteUniforms
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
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
        val circle = GlassCapsule
        val square = Size(160f, 160f)
        assertFalse(circle.requiresContinuousMask(square, density))
        assertTrue(circle.createOutline(square, direction, density) is Outline.Rounded)
        for (size in listOf(Size(480f, 160f), Size(160f, 480f))) {
            val smooth = GlassCapsule
            val circular = GlassCapsule(extension = 1f)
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
            assertTrue(changed > 0, "$size: smooth mask matches the circular fallback")
            assertTrue(disagreements < 24, "$size: $disagreements mask differences")
        }
    }

    @OptIn(InternalGraphicsResourceApi::class)
    @Test
    fun capsuleFillMatchesItsOutlineForSuccessiveColors() {
        val size = Size(240f, 80f)
        val density = Density(1f)
        val direction = LayoutDirection.Ltr
        val cache = ShaderBrushCache()
        fun render(draw: DrawScope.() -> Unit) = ImageBitmap(240, 80).also {
            CanvasDrawScope().draw(density, direction, Canvas(it), size, draw)
        }.toPixelMap()
        for (shape in listOf(GlassCapsule, GlassCapsule(extension = 1f))) {
            val outline = shape.createOutline(size, direction, density)
            for (color in listOf(Color.Red, Color.Blue.copy(alpha = 0.5f))) {
                val fill = render { drawGlassFill(shape, color, cache) }
                val expected = render { drawOutline(outline, color) }
                assertEquals(expected[120, 40], fill[120, 40])
                var disagreements = 0
                for (y in 0 until fill.height) {
                    for (x in 0 until fill.width) {
                        if (abs(fill[x, y].alpha - expected[x, y].alpha) > 0.5f * color.alpha) disagreements++
                    }
                }
                assertTrue(disagreements < 24, "$shape $color: $disagreements fill differences")
            }
        }
    }

    @Test
    fun customCapsuleExtensionUpdatesBothOutlineAndCachedMask() = runComposeUiTest {
        val size = Size(240f, 80f)
        val density = Density(1f)
        val direction = LayoutDirection.Ltr
        val cache = ShaderBrushCache()
        val widerCapsule = GlassCapsule(extension = 1.6f)
        fun render(draw: DrawScope.() -> Unit) = ImageBitmap(240, 80).also {
            CanvasDrawScope().draw(density, direction, Canvas(it), size, draw)
        }.toPixelMap()
        fun mask(shape: GlassShape) = render {
            drawRect(Color.White)
            drawGlassMask(shape, cache)
        }
        val defaultMask = mask(GlassCapsule)
        val widerMask = mask(widerCapsule)
        val widerOutline = render { drawOutline(widerCapsule.createOutline(size, direction, density), Color.White) }
        var changed = 0
        var disagreements = 0
        for (y in 0 until widerMask.height) {
            for (x in 0 until widerMask.width) {
                val alpha = widerMask[x, y].alpha
                if (abs(alpha - defaultMask[x, y].alpha) > 0.5f) changed++
                if (abs(alpha - widerOutline[x, y].alpha) > 0.5f) disagreements++
            }
        }
        assertTrue(changed > 24, "Only $changed pixels changed with a wider extension")
        assertTrue(disagreements < 24, "$disagreements differences between the mask and outline")
    }

    @Test
    fun asymmetricRtlMaskMatchesTheNormalizedClip() = runComposeUiTest {
        val size = Size(180f, 120f)
        val density = Density(1f)
        val direction = LayoutDirection.Rtl
        for (extension in listOf(1f, GlassDefaults.Extension)) {
            val shape = GlassShape(150.dp, 18.dp, 0.dp, 75.dp, extension)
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
            assertTrue(disagreements < 24, "Extension $extension produced $disagreements mask differences")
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

    @Test
    fun smallCornersFadeBeforeTheShadowLayerEnds() = runComposeUiTest {
        val shadow = GlassShadow(Color.Black, 0f, 0f, 48f * GlassDefaults.SourceDensity, 0.5f)
        val pixels = renderEdge {
            translate(48f, 48f) { drawGlassShadowForSize(Size(24f, 16f), GlassShape(4.dp), shadow) }
        }
        assertTrue(pixels[24, 47].alpha > 0.1f)
        assertTrue(pixels[0, 47].alpha < 0.01f)
        assertTrue(pixels[47, 0].alpha < 0.01f)
    }

    @Test
    fun shadowApproachesRoundedFalloffAsExtensionApproachesOne() = runComposeUiTest {
        val shadow = GlassShadow(Color.Black, 0f, 0f, 48f * GlassDefaults.SourceDensity, 0.5f)
        fun render(extension: Float) = renderEdge {
            translate(48f, 48f) {
                drawGlassShadowForSize(Size(120f, 100f), GlassShape(40.dp, extension = extension), shadow)
            }
        }
        val rounded = render(1f)
        val smooth = render(1.0001f)
        // The last sample is far off the diagonal, where projecting the exterior offset onto
        // the corner normal would still flatten the circular falloff beyond both sides.
        for ((x, y) in listOf(48 to 48, 51 to 44, 21 to 47)) {
            val roundedAlpha = rounded[x, y].alpha
            assertTrue(roundedAlpha in 0.03f..0.5f)
            assertEquals(roundedAlpha, smooth[x, y].alpha, 0.01f, "Shadow alpha at ($x, $y)")
        }
    }

    @Test
    fun publicSilhouetteShaderUsesScaledRtlGlassCorners() = runComposeUiTest {
        val shader = RuntimeShader(
            """
            ${MaterialAgsl.GlassSilhouetteSdf}
            half4 main(float2 coord) {
                return silhouetteSdf(coord) < 0.0 ? half4(0.0, 1.0, 0.0, 1.0) : half4(1.0, 0.0, 0.0, 1.0);
            }
            """.trimIndent(),
        )
        shader.setGlassSilhouetteUniforms(
            shape = GlassShape(0.dp, 80.dp, 0.dp, 0.dp),
            layoutDirection = LayoutDirection.Rtl,
            size = Size(240f, 200f),
            density = Density(1f),
            scale = 2f,
        )
        val pixels = renderEdge { drawRect(brush = shader.asBrush()) }
        // These top-left samples straddle the smooth profile; the first is inside a circular corner.
        assertEquals(Color.Red, pixels[29, 1])
        assertEquals(Color.Green, pixels[31, 1])
        assertEquals(Color.Green, pixels[119, 1]) // The top-right corner has no radius in RTL.
    }

    private val unlit = EdgeLightSource(0f, 0f, -1f, intensity = 0f)
    private val stroke = EdgeStroke(2.dp, 2.dp, Color.White, unlit, unlit)

    private fun renderEdge(draw: DrawScope.() -> Unit) = ImageBitmap(120, 100).also {
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(it), Size(120f, 100f), draw)
    }.toPixelMap()

    @Test
    fun smoothStrokeSurvivesSquarePredecessor() = runComposeUiTest {
        assertCornerStroke { drawEdgeStroke(it, stroke) }
    }

    @Test
    fun fusedSmoothStrokeSurvivesSquarePredecessor() = runComposeUiTest {
        assertCornerStroke { drawGlassEdge(it, stroke, GlassDefaults.Style, Color.White, 1f) }
    }

    private fun assertCornerStroke(draw: DrawScope.(GlassShape) -> Unit) {
        val smooth = GlassShape(20.dp)
        fun after(previous: GlassShape): Float {
            renderEdge { draw(previous) }
            return renderEdge { draw(smooth) }[6, 6].alpha
        }
        val afterRound = after(GlassShape(20.dp, extension = 1f))
        val afterSquare = after(GlassShape(0.dp))
        assertTrue(afterRound > 0.9f)
        assertEquals(afterRound, afterSquare, "The preceding radius must not change corner coverage")
    }

    @Test
    fun strokeBandIsContinuousAtCornerTangent() = runComposeUiTest {
        val wide = stroke.copy(width = 12.dp, bevel = 40.dp)
        val pixels = renderEdge { drawEdgeStroke(GlassShape(32.dp), wide) }
        // The top edge meets the corner at x = 35.2. Both samples lie inside the 12 px band.
        assertTrue(pixels[35, 10].alpha > 0.9f)
        assertEquals(pixels[35, 10].alpha, pixels[34, 10].alpha, 0.05f)
        assertTrue(pixels[34, 13].alpha < 0.1f)
    }

    @Test
    fun switchingShapeKindRefreshesCachedStroke() = runComposeUiTest {
        val cache = ShaderBrushCache()
        fun sample(shape: Shape, brushCache: ShaderBrushCache?) = renderEdge {
            drawEdgeStroke(shape, stroke, 1f, brushCache)
        }[10, 89].alpha
        val round = RoundedCornerShape(80.dp, 0.dp, 0.dp, 40.dp)
        val glass = GlassShape(80.dp, 0.dp, 0.dp, 40.dp, extension = 1f)
        val expected = sample(glass, null)
        assertTrue(expected > 0.9f)
        assertTrue(sample(round, cache) < 0.1f)
        assertEquals(expected, sample(glass, cache))
        assertTrue(sample(round, cache) < 0.1f)
    }

    @Test
    fun infiniteGlassRadiusClampsWithoutNaN() = runComposeUiTest {
        val infinite = GlassShape(Dp.Infinity)
        assertTrue(infinite.requiresContinuousMask(Size(120f, 100f), Density(1f)))
        assertFalse(infinite.requiresContinuousMask(Size.Unspecified, Density(1f)))

        val expected = renderEdge { drawEdgeStroke(GlassCapsule, stroke) }
        val actual = renderEdge { drawEdgeStroke(infinite, stroke) }
        assertTrue(expected[60, 0].alpha > 0.9f)
        assertEquals(expected[60, 0], actual[60, 0])
        assertEquals(expected[10, 10], actual[10, 10])
    }

    @OptIn(InternalGraphicsResourceApi::class)
    @Test
    fun switchingAbsoluteAndLogicalShapesInRtlRefreshesCachedStroke() = runComposeUiTest {
        val cache = ShaderBrushCache()
        fun renderRtl(shape: Shape, brushCache: ShaderBrushCache?) = ImageBitmap(120, 100).also {
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Rtl, Canvas(it), Size(120f, 100f)) {
                drawEdgeStroke(shape, stroke, 1f, brushCache)
            }
        }.toPixelMap()

        val logicalRound = RoundedCornerShape(40.dp, 0.dp, 0.dp, 0.dp)
        val absoluteRound = AbsoluteRoundedCornerShape(40.dp, 0.dp, 0.dp, 0.dp)
        assertEquals(renderRtl(logicalRound, null)[1, 1].alpha, renderRtl(logicalRound, cache)[1, 1].alpha)
        val expectedAbsolute = renderRtl(absoluteRound, null)[1, 1].alpha
        assertTrue(expectedAbsolute < 0.1f)
        assertEquals(expectedAbsolute, renderRtl(absoluteRound, cache)[1, 1].alpha)
        assertTrue(renderRtl(logicalRound, cache)[1, 1].alpha > 0.9f)

        val logicalGlass = GlassShape(40.dp, 0.dp, 0.dp, 0.dp)
        val absoluteGlass = logicalGlass.withAbsoluteCorners()
        assertTrue(renderRtl(logicalGlass, cache)[1, 1].alpha > 0.9f)
        assertTrue(renderRtl(absoluteGlass, cache)[1, 1].alpha < 0.1f)
    }

    @Test
    fun cachedShadowAndRimMatchUncachedAcrossAlphaChanges() = runComposeUiTest {
        val density = Density(2f)
        val direction = LayoutDirection.Ltr
        val shadow = GlassShadow(Color.Black, 0f, 6f, 24f * GlassDefaults.SourceDensity, 0.5f)
        val shadowCache = ShaderBrushCache()
        val rimCache = ShaderBrushCache()
        val shapes = listOf(
            GlassShape(20.dp),
            GlassShape(24.dp, 24.dp, 0.dp, 0.dp),
            GlassCapsule,
        )
        for (shape in shapes) {
            for (alpha in listOf(0.25f, 0.6f, 1f)) {
                fun renderShadow(cache: ShaderBrushCache?) = ImageBitmap(260, 180).also {
                    CanvasDrawScope().draw(density, direction, Canvas(it), Size(260f, 180f)) {
                        translate(40f, 30f) {
                            drawContext.size = Size(180f, 110f)
                            drawGlassShadow(shape, shadow, alpha, cache)
                        }
                    }
                }.toPixelMap()

                val expectedShadow = renderShadow(null)
                val cachedShadow = renderShadow(shadowCache)
                for (y in 0 until expectedShadow.height step 2) {
                    for (x in 0 until expectedShadow.width step 2) {
                        assertEquals(
                            expectedShadow[x, y].alpha,
                            cachedShadow[x, y].alpha,
                            1.5f / 255f,
                            "Shadow alpha mismatch for $shape alpha=$alpha at ($x,$y)",
                        )
                    }
                }

                fun renderRim(cache: ShaderBrushCache?) = ImageBitmap(180, 110).also {
                    CanvasDrawScope().draw(density, direction, Canvas(it), Size(180f, 110f)) {
                        drawRect(Color(0xFF303030))
                        drawGlassRim(shape, GlassDefaults.Style, Color.White, alpha, cache)
                    }
                }.toPixelMap()

                val expectedRim = renderRim(null)
                val cachedRim = renderRim(rimCache)
                for (y in 0 until expectedRim.height step 2) {
                    for (x in 0 until expectedRim.width step 2) {
                        val e = expectedRim[x, y]
                        val a = cachedRim[x, y]
                        assertEquals(e.red, a.red, 1.5f / 255f, "Rim red mismatch for $shape alpha=$alpha at ($x,$y)")
                        assertEquals(e.green, a.green, 1.5f / 255f, "Rim green mismatch for $shape alpha=$alpha at ($x,$y)")
                        assertEquals(e.blue, a.blue, 1.5f / 255f, "Rim blue mismatch for $shape alpha=$alpha at ($x,$y)")
                    }
                }
            }
        }
    }

    @Test
    fun shadowInteriorHasNoSeamUnderFractionalOffsetAndScale() = runComposeUiTest {
        val density = Density(2.625f)
        val direction = LayoutDirection.Ltr
        // Opaque black shadow maximizes visibility of any AA seam along interior split boundaries.
        val shadow = GlassShadow(Color.Black, 1.5f, 6f, 24f * GlassDefaults.SourceDensity, 0.5f)
        val cache = ShaderBrushCache()
        val shape = GlassShape(20.dp)
        val bitmap = ImageBitmap(420, 280)
        CanvasDrawScope().draw(density, direction, Canvas(bitmap), Size(420f, 280f)) {
            scale(0.87f, 0.87f, pivot = Offset.Zero) {
                translate(40.37f, 30.63f) {
                    drawContext.size = Size(320f, 180f)
                    drawGlassShadow(shape, shadow, 1f, cache)
                }
            }
        }
        val pixels = bitmap.toPixelMap()
        // With pivot=Zero: shadow silhouette spans x ≈ [36.3..314.7], y ≈ [31.2..187.8].
        // Check well inside the silhouette across all four solid/shader seam lines (solidL ≈ 87, solidR ≈ 263, solidT ≈ 31.2, solidB ≈ 187.8).
        for (y in 34..185) {
            for (x in 80..270) {
                assertEquals(
                    1f,
                    pixels[x, y].alpha,
                    1f / 255f,
                    "Shadow hairline seam at ($x, $y): alpha=${pixels[x, y].alpha}",
                )
            }
        }
    }

    @Test
    fun asymmetricOversizedRoundedCornerStrokeCoversBottomLeftCorner() = runComposeUiTest {
        val density = Density(1f)
        val direction = LayoutDirection.Ltr
        // Non-GlassShape clamps corners independently (tl=50, bl=40); pair-scaling would wrongly shrink bl to 33.3.
        val round = RoundedCornerShape(80.dp, 0.dp, 0.dp, 40.dp)
        val wideStroke = stroke.copy(width = 3.dp, bevel = 3.dp)
        val bitmap = ImageBitmap(300, 100)
        CanvasDrawScope().draw(density, direction, Canvas(bitmap), Size(300f, 100f)) {
            drawEdgeStroke(round, wideStroke, 1f, ShaderBrushCache())
        }
        val pixels = bitmap.toPixelMap()
        // At x=38, y=99 (inside the 40px bottom-left circular arc tangent, beyond 33.3px), stroke must be present.
        assertTrue(pixels[38, 99].alpha > 0.5f, "Bottom-left corner tangent clipped at (38, 99): ${pixels[38, 99]}")
        // Flat center must remain completely unlit.
        assertEquals(0f, pixels[150, 50].alpha, "Center should be unlit")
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
