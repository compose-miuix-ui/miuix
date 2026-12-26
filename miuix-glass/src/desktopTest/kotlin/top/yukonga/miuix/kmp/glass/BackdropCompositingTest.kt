// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.BackdropPipeline
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.GlassCapsule
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BackdropCompositingTest {
    @Test
    fun equalGlassInputsKeepModifiersEqual() = runComposeUiTest {
        setContent {
            val backdrop = rememberLayerBackdrop()
            val provider = remember { { GlassEdgeStrokes.SmallLight } }
            fun glass(alpha: Float = 1f) = Modifier.glass(backdrop, GlassShape(16.dp), alpha = alpha, stroke = GlassEdgeStrokes.SmallLight)
            fun panel(alpha: Float = 1f) = Modifier.glassPanel(backdrop, GlassShape(16.dp), alpha = alpha, stroke = GlassEdgeStrokes.SmallLight)
            assertEquals(glass(), glass())
            assertNotEquals(glass(), glass(alpha = 0.5f))
            assertEquals(panel(), panel())
            assertNotEquals(panel(), panel(alpha = 0.5f))
            assertEquals(
                Modifier.glass(backdrop, GlassShape(16.dp), stroke = provider),
                Modifier.glass(backdrop, GlassShape(16.dp), stroke = provider),
            )
            assertEquals(
                Modifier.glassPanel(backdrop, GlassShape(16.dp), stroke = provider),
                Modifier.glassPanel(backdrop, GlassShape(16.dp), stroke = provider),
            )
        }
    }

    @Test
    fun rememberedGlassModifiersFollowSquircleSettingAndPreserveCircles() = runComposeUiTest {
        val smooth = mutableStateOf(true)
        setContent {
            val backdrop = rememberLayerBackdrop()
            val glass = remember(backdrop) { Modifier.glass(backdrop, GlassCapsule, shading = false) }
            val panel = remember {
                Modifier.glassPanel(backdrop = null, shape = GlassCapsule, shadow = null, fallback = Modifier.background(Color.Red))
            }
            val shadow = remember {
                Modifier.glassShadow(
                    shape = GlassCapsule,
                    shadow = GlassShadow(radius = 24f, offsetX = 0f, offsetY = 0f, dispersion = 0.5f, color = Color.Black),
                )
            }
            CompositionLocalProvider(LocalSquircleEnabled provides smooth.value) {
                Column(Modifier.background(Color.Green)) {
                    Box(Modifier.testTag("glass").size(144.dp, 48.dp).then(glass).background(Color.Red))
                    Box(Modifier.testTag("panel").size(144.dp, 48.dp).then(panel))
                    Box(Modifier.testTag("circle").size(48.dp).then(panel))
                    Box(Modifier.testTag("shadow").size(160.dp, 64.dp).background(Color.White).padding(8.dp)) {
                        Box(Modifier.size(144.dp, 48.dp).then(shadow))
                    }
                }
            }
        }
        fun pixels(tag: String) = onNodeWithTag(tag).captureToImage().toPixelMap()
        fun differences(first: PixelMap, second: PixelMap): Int {
            var changed = 0
            for (y in 0 until first.height) {
                for (x in 0 until first.width) {
                    if (first[x, y] != second[x, y]) changed++
                }
            }
            return changed
        }

        val smoothGlass = pixels("glass")
        val smoothPanel = pixels("panel")
        val circle = pixels("circle")
        val smoothShadow = pixels("shadow")
        runOnIdle { smooth.value = false }
        assertTrue(differences(smoothGlass, pixels("glass")) > 0)
        assertTrue(differences(smoothPanel, pixels("panel")) > 0)
        assertTrue(differences(smoothShadow, pixels("shadow")) > 0)
        assertEquals(0, differences(circle, pixels("circle")))
        runOnIdle { smooth.value = true }
        assertEquals(0, differences(smoothGlass, pixels("glass")))
        assertEquals(0, differences(smoothPanel, pixels("panel")))
        assertEquals(0, differences(smoothShadow, pixels("shadow")))
    }

    @Test
    fun textureBlurIsolatesChildClear() = assertTextureBlurIsolatesChildClear(progressive = false)

    @Test
    fun progressiveTextureBlurIsolatesChildClear() = assertTextureBlurIsolatesChildClear(progressive = true)

    @Test
    fun circularGlassCapsuleIsolatesChildClearWithExplicitLayer() = assertGlassChildClear(extension = 1f)

    @Test
    fun smoothGlassCapsuleIsolatesChildClearWithExplicitLayer() = assertGlassChildClear(extension = 1.1f)

    private fun assertGlassChildClear(extension: Float) = runComposeUiTest {
        val isolate = mutableStateOf(false)
        val shape = GlassCapsule(extension)
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.size(120.dp, 80.dp).background(Color.Green)) {
                Box(
                    Modifier
                        .size(120.dp, 80.dp)
                        .graphicsLayer {
                            compositingStrategy = if (isolate.value) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                        }
                        .glass(backdrop, shape, noiseCoefficient = 0f, shading = false),
                ) {
                    Box(
                        Modifier.size(120.dp, 80.dp).drawWithContent {
                            drawRect(Color.Red)
                            clearStrip()
                        },
                    )
                }
            }
        }

        assertNotEquals(Color.Green, onRoot().captureToImage().toPixelMap()[5, 40])
        runOnIdle { isolate.value = true }
        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[5, 40])
        assertEquals(Color.Red, pixels[25, 40])
    }

    @Test
    fun glassButtonWithoutBackdropIsolatesItsStroke() = runComposeUiTest {
        setContent {
            Box(Modifier.size(80.dp).background(Color.Green)) {
                GlassIconButton(
                    onClick = {},
                    size = 80.dp,
                    shape = GlassShape(16.dp),
                    fill = Color.Red,
                    stroke = GlassEdgeStrokes.SmallLight.copy(blendMode = BlendMode.Clear),
                    shadow = null,
                ) {}
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[40, 40])
    }

    @Test
    fun glassButtonWithBackdropIsolatesItsStroke() = runComposeUiTest {
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.size(80.dp).background(Color.Green)) {
                GlassIconButton(
                    onClick = {},
                    backdrop = backdrop,
                    size = 80.dp,
                    shape = GlassShape(16.dp),
                    fill = Color.Red,
                    stroke = GlassEdgeStrokes.SmallLight.copy(blendMode = BlendMode.Clear),
                    shadow = null,
                ) {}
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[40, 40])
    }

    @Test
    fun glassPanelWithoutBackdropIsolatesItsStroke() = runComposeUiTest {
        setContent {
            Box(Modifier.size(80.dp).background(Color.Green)) {
                Box(
                    Modifier
                        .size(80.dp)
                        .glassPanel(
                            backdrop = null,
                            shape = GlassShape(16.dp),
                            stroke = GlassEdgeStrokes.SmallLight.copy(blendMode = BlendMode.Clear),
                            shadow = null,
                            fallback = Modifier.background(Color.Red),
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[40, 40])
    }

    @Test
    fun glassSurfaceNonRoundedFallbackDrawsItsStroke() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val visuals = GlassPopupVisuals(
                    style = GlassDefaults.Style,
                    alpha = 1f,
                    stroke = GlassEdgeStrokes.SmallLight.copy(
                        width = 6.dp,
                        bevel = 0.dp,
                        color = Color.Green,
                        blendMode = BlendMode.SrcOver,
                    ),
                    shadow = null,
                    material = null,
                    containerColor = Color.Red,
                )
                val surface = glassSurface(backdrop = null, visuals = visuals)
                Box(Modifier.size(96.dp).background(Color.White).padding(24.dp)) {
                    Box(Modifier.size(48.dp).then(surface(RectangleShape)))
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, pixels[22, 48])
        assertEquals(Color.Red, pixels[48, 48])
        val edge = pixels[26, 48]
        assertTrue(edge.green > 0.9f && edge.red < 0.1f, "Expected green on the rectangular edge, got $edge")
    }

    @Test
    fun glassPanelWithoutBackdropContainsAdditiveStroke() = assertContainsAdditiveHighlight(useBackdrop = false, shading = false)

    @Test
    fun flatGlassWithBackdropContainsAdditiveStroke() = assertContainsAdditiveHighlight(useBackdrop = true, shading = false)

    @Test
    fun shadedGlassWithBackdropContainsAdditiveStroke() = assertContainsAdditiveHighlight(useBackdrop = true, shading = true)

    @Test
    fun shadedGlassWithoutStrokeContainsItsRim() = assertContainsAdditiveHighlight(useBackdrop = true, shading = true, includeStroke = false)

    private fun assertContainsAdditiveHighlight(useBackdrop: Boolean, shading: Boolean, includeStroke: Boolean = true) = runComposeUiTest {
        val isolate = mutableStateOf(false)
        val preset = GlassEdgeStrokes.SmallLight
        val stroke = if (includeStroke) {
            preset.copy(
                width = 8.dp,
                bevel = 8.dp,
                color = Color.Green.copy(alpha = 0.5f),
                primary = preset.primary.copy(intensity = 0f),
                secondary = preset.secondary.copy(intensity = 0f),
            )
        } else {
            null
        }
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val backdrop = rememberLayerBackdrop()
                val shape = GlassShape(8.dp)
                Box(Modifier.size(80.dp).background(Color(0.6f, 0f, 0f))) {
                    if (useBackdrop) Box(Modifier.matchParentSize().layerBackdrop(backdrop))
                    val glassModifier = if (useBackdrop) {
                        Modifier.glass(
                            backdrop,
                            shape,
                            tint = if (includeStroke) Color.Unspecified else Color.DarkGray,
                            noiseCoefficient = 0f,
                            stroke = stroke,
                            shading = shading,
                        )
                    } else {
                        Modifier.glassPanel(backdrop = null, shape = shape, stroke = { stroke }, shadow = null)
                    }
                    Box(
                        Modifier.offset(16.dp, 16.dp).size(48.dp)
                            .graphicsLayer {
                                compositingStrategy = if (isolate.value) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                            }
                            .then(glassModifier),
                    )
                }
            }
        }

        val actual = onRoot().captureToImage().toPixelMap()
        runOnIdle { isolate.value = true }
        val reference = onRoot().captureToImage().toPixelMap()
        val brightestPixel = (0 until 48 * 48).maxBy { reference[16 + it % 48, 16 + it / 48].green }
        val edgeX = 16 + brightestPixel % 48
        val edgeY = 16 + brightestPixel / 48
        val expectedEdge = reference[edgeX, edgeY]
        assertTrue(expectedEdge.green > 0.04f && expectedEdge.red < 0.96f, "Expected a translucent highlight, got $expectedEdge")
        assertEquals(expectedEdge.red, actual[edgeX, edgeY].red, 0.01f, "The highlight blended directly into its red parent")
        assertEquals(expectedEdge.green, actual[edgeX, edgeY].green, 0.01f, "Isolation should preserve highlight color")
        assertEquals(reference[40, 40], actual[40, 40])
    }

    @Test
    fun offscreenLayerPreservesPanelShadowWhenPlacedAfterShadow() = runComposeUiTest {
        val separateShadow = mutableStateOf(false)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                val shape = GlassShape(8.dp)
                val shadow = GlassShadow(radius = 24f, offsetX = 0f, offsetY = 0f, dispersion = 0.5f, color = Color.Black)
                val offscreen = Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                Box(Modifier.size(96.dp).background(Color.White).padding(24.dp)) {
                    val panel = if (separateShadow.value) {
                        Modifier.glassShadow(shape, shadow).then(offscreen).glassPanel(
                            backdrop = null,
                            shape = shape,
                            shadow = null,
                            fallback = Modifier.background(Color.Red),
                        )
                    } else {
                        offscreen.glassPanel(
                            backdrop = null,
                            shape = shape,
                            shadow = shadow,
                            fallback = Modifier.background(Color.Red),
                        )
                    }
                    Box(
                        Modifier.size(48.dp).then(panel).drawWithContent {
                            drawContent()
                            clearStrip()
                        },
                    )
                }
            }
        }

        val clipped = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, clipped[20, 48])
        runOnIdle { separateShadow.value = true }
        val preserved = onRoot().captureToImage().toPixelMap()
        assertTrue(preserved[20, 48].red < 0.95f, "The shadow should extend outside the panel after isolating its body")
        assertEquals(Color.Red, preserved[48, 48])
        assertEquals(Color.White, clipped[30, 48], "The clear cutout should reveal the parent when the shadow shares the layer")
        assertEquals(Color.Black, preserved[30, 48], "The clear cutout should reveal the separate shadow")
    }

    @Test
    fun glassSurfaceNonRoundedFallbackKeepsShadow() = runComposeUiTest {
        setContent {
            val visuals = GlassPopupVisuals(
                style = GlassDefaults.Style,
                alpha = 1f,
                stroke = null,
                shadow = GlassShadow(radius = 24f, offsetX = 0f, offsetY = 0f, dispersion = 0.5f, color = Color.Black),
                material = null,
                containerColor = Color.White,
            )
            val surface = glassSurface(backdrop = null, visuals = visuals)
            Box(Modifier.size(96.dp).background(Color.White).padding(24.dp)) {
                Box(Modifier.size(48.dp).then(surface(RectangleShape)))
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertTrue(pixels[20, 48].red < 0.95f, "Non-rounded fallback surface should keep its shadow")
    }

    private fun assertTextureBlurIsolatesChildClear(progressive: Boolean) = runComposeUiTest {
        setContent {
            val backdrop = rememberLayerBackdrop()
            val blur = if (progressive) {
                Modifier.progressiveTextureBlur(backdrop, RectangleShape, blurRadius = 0f)
            } else {
                Modifier.textureBlur(backdrop, RectangleShape, blurRadius = 0f)
            }
            Box(Modifier.size(80.dp).background(Color.Green)) {
                Box(Modifier.size(80.dp).then(blur)) {
                    Box(
                        Modifier.size(80.dp).drawWithContent {
                            drawRect(Color.Red)
                            clearStrip()
                        },
                    )
                }
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[5, 20])
        assertEquals(Color.Red, pixels[25, 20])
    }

    @Test
    fun stablePipelineCanToggleIsolationWithItsMask() = runComposeUiTest {
        val maskEnabled = mutableStateOf(false)
        val pipeline = object : BackdropPipeline {
            override val shape = RectangleShape
            override val requiresOffscreenCompositing: Boolean get() = maskEnabled.value

            override fun configureEffects(scope: BackdropEffectScope) {}

            override fun drawFront(scope: DrawScope) {
                if (maskEnabled.value) scope.clearStrip()
            }
        }
        setContent {
            Box(Modifier.size(80.dp).background(Color.Green)) {
                Box(
                    Modifier.size(80.dp)
                        .drawBackdrop(rememberLayerBackdrop(), pipeline)
                        .background(Color.Red),
                )
            }
        }

        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[5, 20])
        runOnIdle { maskEnabled.value = true }
        val masked = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, masked[5, 20])
        assertEquals(Color.Red, masked[25, 20])
        runOnIdle { maskEnabled.value = false }
        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[5, 20])
    }

    private fun DrawScope.clearStrip() {
        drawRect(Color.Black, size = Size(10.dp.toPx(), size.height), blendMode = BlendMode.Clear)
    }
}
