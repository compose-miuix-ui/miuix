// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.BackdropPipeline
import top.yukonga.miuix.kmp.blur.drawBackdrop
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
