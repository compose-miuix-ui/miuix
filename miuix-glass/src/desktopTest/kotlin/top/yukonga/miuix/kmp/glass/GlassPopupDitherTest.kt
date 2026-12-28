// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GlassPopupDitherTest {
    @Test
    fun largeRadiusDarkPopupHasNoUpscaledColorBlotches() = runSkikoComposeUiTest(
        size = Size(240f * 3f, 240f * 3f),
        density = Density(3f),
    ) {
        val neutralDark = Color(0xFF1E1E1E)
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(neutralDark))
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(180.dp)
                        .glass(
                            backdrop = backdrop,
                            shape = GlassShape(24.dp),
                            material = GlassMaterials.PopupViewGlassDark,
                            noiseCoefficient = GlassDefaults.NoiseCoefficient,
                            shading = false,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val startX = pixels.width / 4
        val endX = pixels.width * 3 / 4
        val startY = pixels.height / 4
        val endY = pixels.height * 3 / 4
        var minLum = 255
        var maxLum = 0
        var maxChromaDiff = 0
        for (y in startY until endY step 2) {
            for (x in startX until endX step 2) {
                val c = pixels[x, y]
                val r = (c.red * 255f).roundToInt()
                val g = (c.green * 255f).roundToInt()
                val b = (c.blue * 255f).roundToInt()
                minLum = minOf(minLum, r, g, b)
                maxLum = maxOf(maxLum, r, g, b)
                maxChromaDiff = maxOf(maxChromaDiff, abs(r - g), abs(g - b), abs(r - b))
            }
        }
        assertTrue(
            maxChromaDiff <= 1,
            "Neutral dark popup acquired chromatic blotches: maxChromaDiff=$maxChromaDiff (lum=$minLum..$maxLum)",
        )
        assertTrue(
            maxLum - minLum <= 1,
            "Neutral dark popup acquired magnified dither blocks: lum range=$minLum..$maxLum",
        )
    }

    @Test
    fun explicitVisibleGrainStaysAchromaticAndFineGrained() = runSkikoComposeUiTest(
        size = Size(160f * 2f, 160f * 2f),
        density = Density(2f),
    ) {
        val neutralDark = Color(0xFF282828)
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(neutralDark))
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(120.dp)
                        .glass(
                            backdrop = backdrop,
                            shape = GlassShape(20.dp),
                            material = GlassMaterials.PopupViewGlassDark,
                            noiseCoefficient = 0.04f,
                            shading = false,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val startX = pixels.width / 4
        val endX = pixels.width * 3 / 4
        val startY = pixels.height / 4
        val endY = pixels.height * 3 / 4
        var maxChromaDiff = 0
        var minR = 255
        var maxR = 0
        var adjacentDiffSum = 0
        var count = 0
        for (y in startY until endY) {
            for (x in startX until endX - 1) {
                val c = pixels[x, y]
                val next = pixels[x + 1, y]
                val r = (c.red * 255f).roundToInt()
                val g = (c.green * 255f).roundToInt()
                val b = (c.blue * 255f).roundToInt()
                val nr = (next.red * 255f).roundToInt()
                minR = minOf(minR, r)
                maxR = maxOf(maxR, r)
                maxChromaDiff = maxOf(maxChromaDiff, abs(r - g), abs(g - b), abs(r - b))
                adjacentDiffSum += abs(r - nr)
                count++
            }
        }
        assertTrue(
            maxChromaDiff <= 1,
            "Explicit grain should be achromatic on neutral background: maxChromaDiff=$maxChromaDiff",
        )
        assertTrue(
            maxR - minR >= 6,
            "Explicit visible grain (0.04f) should remain active: rRange=$minR..$maxR",
        )
        val meanAdjacentDiff = adjacentDiffSum.toFloat() / count
        assertTrue(
            meanAdjacentDiff >= 2f,
            "Explicit visible grain should vary per screen pixel (not upscaled blocks): meanAdjacentDiff=$meanAdjacentDiff",
        )
    }
}
