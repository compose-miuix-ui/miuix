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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class GlassColorBlendTest {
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
                var maskedPixel: Color? = null
                for (useMask in listOf(true, false)) {
                    runOnIdle {
                        noise = dither
                        material = surface
                        underlay = if (useMask) mask else null
                    }
                    val actual = onRoot().captureToImage().toPixelMap()
                    if (useMask) {
                        maskedPixel = actual[32, 8]
                    } else {
                        assertNotEquals(maskedPixel, actual[32, 8])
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
