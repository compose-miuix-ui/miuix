// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.internal.buildColorBlendEffect
import top.yukonga.miuix.kmp.material.GlassColorBlendMode
import top.yukonga.miuix.kmp.material.GlassColorLayer
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.withUnderlayBlur
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.fail

@OptIn(ExperimentalTestApi::class)
class GlassColorBlendTest {
    @Test
    fun glassPresetsPreserveHighlightsTintsAndAnimatedOpacity() = runSkikoComposeUiTest(
        size = Size(256f, 8f),
        density = Density(1f),
    ) {
        var material by mutableStateOf(GlassMaterials.PuredThinGlassLight)
        var underlay by mutableStateOf<GlassMaterial?>(null)
        var opacity by mutableFloatStateOf(1f)
        var noise by mutableFloatStateOf(0f)
        val background = Brush.horizontalGradient(listOf(Color.Black, Color.Red, Color.Cyan.copy(alpha = 0.25f), Color.White, Color.White))
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(background))
                Box(
                    Modifier.fillMaxSize().drawBackdrop(backdrop, { RectangleShape }, {
                        renderEffect = buildColorBlendEffect(material, opacity, underlay, noise)
                    }),
                )
            }
        }

        val transparent = GlassColorLayer(Color.Transparent, GlassColorBlendMode.SrcOver)
        val light = GlassMaterials.PuredThinGlassLight
        val dark = GlassMaterials.PuredThinGlassDark
        val lightMask = GlassMaterials.ActionBarMaskLight
        val darkMask = GlassMaterials.ActionBarMaskDark
        val tint = GlassColorLayer(Color(0x99A193DB), GlassColorBlendMode.SrcOver)
        val tinted = light.copy(third = tint)
        val extended = tint.copy(color = Color(1.5f, -0.25f, 0.5f, 1f, ColorSpaces.ExtendedSrgb))
        val surfaces = listOf(
            light to null,
            dark to null,
            light.withUnderlayBlur(lightMask) to lightMask,
            dark.withUnderlayBlur(darkMask) to darkMask,
            GlassMaterials.PopupViewGlassLight to null,
            GlassMaterials.DialogGlassDark to null,
            GlassMaterials.DialogGlassDark.copy(third = tint) to null,
            dark.copy(third = tint) to darkMask,
            // Reusing the dark shader must reset the finish mode back to Overlay.
            dark to null,
            tinted to null,
            tinted.withUnderlayBlur(lightMask) to lightMask,
            light.copy(third = extended) to null,
            light.copy(third = GlassColorLayer(Color(0xEB1875FF), GlassColorBlendMode.SrcOver)) to null,
        )
        for ((surface, mask) in surfaces) {
            // An extra transparent layer selects the generic, unfused reference.
            val referenceMask = mask?.copy(third = transparent) ?: GlassMaterial(0.dp, transparent)
            for (alpha in listOf(0f, 0.63f, 1f)) {
                for (dither in listOf(0f, 0.004f, 0.05f)) {
                    runOnIdle {
                        material = surface
                        underlay = mask
                        opacity = alpha
                        noise = dither
                    }
                    val actual = onRoot().captureToImage().toPixelMap()
                    runOnIdle { underlay = referenceMask }
                    val reference = onRoot().captureToImage().toPixelMap()
                    for (y in 0 until actual.height) {
                        for (x in 0 until actual.width) {
                            val a = actual[x, y]
                            val b = reference[x, y]
                            // The split fallback round-trips through an 8-bit premultiplied buffer;
                            // compare premultiplied 8-bit channels so low-alpha unpremultiply does
                            // not amplify a 1-LSB intermediate rounding difference.
                            val delta = maxOf(
                                abs((a.red * a.alpha * 255).roundToInt() - (b.red * b.alpha * 255).roundToInt()),
                                abs((a.green * a.alpha * 255).roundToInt() - (b.green * b.alpha * 255).roundToInt()),
                                abs((a.blue * a.alpha * 255).roundToInt() - (b.blue * b.alpha * 255).roundToInt()),
                            )
                            if (delta > 1 || a.alpha != b.alpha) {
                                fail("($x,$y) surface=$surface mask=$mask alpha=$alpha noise=$dither: $a vs $b")
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun customStacksKeepUnderlayOpacityAcrossTheThreeLayerBoundary() = runSkikoComposeUiTest(
        size = Size(8f, 8f),
        density = Density(1f),
    ) {
        var material by mutableStateOf<GlassMaterial?>(null)
        var underlay by mutableStateOf<GlassMaterial?>(null)
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(Color.Black))
                Box(
                    Modifier.fillMaxSize().drawBackdrop(backdrop, { RectangleShape }, {
                        renderEffect = buildColorBlendEffect(material, 0.5f, underlay)
                    }),
                )
            }
        }

        val red = GlassColorLayer(Color(0x40FF0000), GlassColorBlendMode.PlusLighter)
        val green = GlassColorLayer(Color.Green, GlassColorBlendMode.SrcOver)
        fun stack(layer: GlassColorLayer, n: Int) = when (n) {
            0 -> null
            1 -> GlassMaterial(0.dp, layer)
            2 -> GlassMaterial(0.dp, layer, layer)
            else -> GlassMaterial(0.dp, layer, layer, layer)
        }

        for (bottom in 0..3) {
            for (top in 3 downTo 0) {
                runOnIdle {
                    underlay = stack(red, bottom)
                    material = stack(green, top)
                }
                val pixel = onRoot().captureToImage().toPixelMap()[4, 4]
                // Each surface layer covers half the red already accumulated underneath it.
                val transmission = 1f / (1 shl top)
                val expected = Color(bottom * 64f / 255f * transmission, 1f - transmission, 0f)
                assertEquals(expected, pixel, "underlay=$bottom material=$top")
            }
        }
    }

    @Test
    fun switchingUnderlaysPreservesCustomColorsAndLayerOrder() = runSkikoComposeUiTest(
        size = Size(64f, 16f),
        density = Density(1f),
    ) {
        var material by mutableStateOf(GlassMaterials.PuredThinGlassLight)
        var underlay by mutableStateOf<GlassMaterial?>(null)
        var noise by mutableFloatStateOf(0f)
        val background = Brush.horizontalGradient(listOf(Color.Black, Color.Cyan, Color.Magenta, Color.White))
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(background))
                Box(
                    Modifier.fillMaxSize().drawBackdrop(backdrop, { RectangleShape }, {
                        renderEffect = buildColorBlendEffect(material, 0.63f, underlay, noise)
                    }),
                )
            }
        }

        val transparent = GlassColorLayer(Color.Transparent, GlassColorBlendMode.SrcOver)
        for (dark in listOf(false, true)) {
            val surface = GlassMaterials.puredThinGlass(dark).copy(
                first = GlassColorLayer(Color(0x782367AB), GlassColorBlendMode.PlusDarker),
            )
            val mask = GlassMaterials.actionBarMask(dark)
            for (dither in listOf(0f, 0.004f)) {
                var unmaskedPixel: Color? = null
                for (useMask in listOf(false, true, false)) {
                    runOnIdle {
                        noise = dither
                        material = surface
                        underlay = if (useMask) mask else null
                    }
                    val actual = onRoot().captureToImage().toPixelMap()
                    val pixel = actual[32, 8]
                    when {
                        useMask -> assertNotEquals(unmaskedPixel, pixel)
                        unmaskedPixel == null -> unmaskedPixel = pixel
                        else -> assertEquals(unmaskedPixel, pixel)
                    }
                    // A transparent extra layer forces the arbitrary four/six-layer path.
                    runOnIdle {
                        underlay = if (useMask) mask.copy(third = transparent) else GlassMaterial(0.dp, transparent)
                    }
                    val reference = onRoot().captureToImage().toPixelMap()
                    for (y in 0 until actual.height) {
                        for (x in 0 until actual.width) {
                            assertEquals(reference[x, y], actual[x, y], "($x,$y) dark=$dark mask=$useMask noise=$dither")
                        }
                    }
                }
            }
        }
    }
}
