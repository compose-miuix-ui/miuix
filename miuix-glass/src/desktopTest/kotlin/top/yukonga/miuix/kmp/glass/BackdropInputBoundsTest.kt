// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BackdropInputBoundsTest {
    @Test
    fun progressiveBlurClearEndMatchesNestedTextureBlurWithoutSeam() = runSkikoComposeUiTest(
        size = Size(393f * 3f, 600f * 3f),
        density = Density(3f),
    ) {
        setContent {
            val pageBackdrop = rememberLayerBackdrop(backgroundColor = Color(0xFFF7F7F7))
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().layerBackdrop(pageBackdrop)) {
                    val cardBackdrop = rememberLayerBackdrop()
                    Box(
                        Modifier
                            .offset(y = 10.dp)
                            .fillMaxWidth()
                            .height(280.dp),
                    ) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .layerBackdrop(cardBackdrop)
                                .drawBehind {
                                    drawRect(Color(0xFFAA3300), Offset.Zero, Size(size.width, size.height * 0.4f))
                                    drawRect(Color(0xFFFFEE00), Offset(0f, size.height * 0.4f), Size(size.width, size.height * 0.6f))
                                },
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.8f)
                                .height(140.dp)
                                .align(Alignment.Center)
                                .textureBlur(
                                    backdrop = cardBackdrop,
                                    shape = RoundedCornerShape(24.dp),
                                    blurRadius = 40f,
                                    noiseCoefficient = 0.0044f,
                                ),
                        )
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .progressiveTextureBlur(
                            backdrop = pageBackdrop,
                            shape = RectangleShape,
                            blurRadius = 20f,
                            gradient = ProgressiveBlur.Top,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val cx = pixels.width / 2
        val above = pixels[cx, 327]
        val below = pixels[cx, 333]
        val dr = abs(above.red - below.red)
        val dg = abs(above.green - below.green)
        val db = abs(above.blue - below.blue)
        assertTrue(
            maxOf(dr, dg, db) < 0.03f,
            "Seam across progressive clear end! above(y=327)=$above below(y=333)=$below diff=($dr,$dg,$db)",
        )
    }

    @Test
    fun textureBlurWithNoisePreservesEdgePadding() = runSkikoComposeUiTest(
        size = Size(393f * 3f, 400f * 3f),
        density = Density(3f),
    ) {
        setContent {
            val cardBackdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .layerBackdrop(cardBackdrop)
                        .drawBehind {
                            drawRect(Color.Green, Offset.Zero, Size(size.width, 70.dp.toPx()))
                            drawRect(Color.Red, Offset(0f, 70.dp.toPx()), Size(size.width, 140.dp.toPx()))
                            drawRect(Color.Blue, Offset(0f, 210.dp.toPx()), Size(size.width, 70.dp.toPx()))
                        },
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.8f)
                        .height(140.dp)
                        .align(Alignment.Center)
                        .textureBlur(
                            backdrop = cardBackdrop,
                            shape = RectangleShape,
                            blurRadius = 40f,
                            noiseCoefficient = 0.0044f,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val cx = pixels.width / 2
        val topEdge = pixels[cx, 70 * 3 + 2]
        val botEdge = pixels[cx, 210 * 3 - 3]
        assertTrue(
            topEdge.green > 0.25f && botEdge.blue > 0.25f,
            "Padding clipped with noiseLayer! topEdge=$topEdge botEdge=$botEdge",
        )
    }

    @Test
    fun textureBlurWithoutNoisePreservesEdgePadding() = runSkikoComposeUiTest(
        size = Size(393f * 3f, 400f * 3f),
        density = Density(3f),
    ) {
        setContent {
            val cardBackdrop = rememberLayerBackdrop()
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .layerBackdrop(cardBackdrop)
                        .drawBehind {
                            drawRect(Color.Green, Offset.Zero, Size(size.width, 70.dp.toPx()))
                            drawRect(Color.Red, Offset(0f, 70.dp.toPx()), Size(size.width, 140.dp.toPx()))
                            drawRect(Color.Blue, Offset(0f, 210.dp.toPx()), Size(size.width, 70.dp.toPx()))
                        },
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.8f)
                        .height(140.dp)
                        .align(Alignment.Center)
                        .textureBlur(
                            backdrop = cardBackdrop,
                            shape = RectangleShape,
                            blurRadius = 40f,
                            noiseCoefficient = 0f,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val cx = pixels.width / 2
        val topEdge = pixels[cx, 70 * 3 + 2]
        val botEdge = pixels[cx, 210 * 3 - 3]
        assertTrue(
            topEdge.green > 0.25f && botEdge.blue > 0.25f,
            "Padding clipped without noiseLayer! topEdge=$topEdge botEdge=$botEdge",
        )
    }

    @Test
    fun partiallyOffscreenTextureBlurPreservesSamplesAcrossViewportClip() = runSkikoComposeUiTest(
        size = Size(393f * 3f, 300f * 3f),
        density = Density(3f),
    ) {
        // Card shifted up by -120dp so the top half of the 140dp blur box is clipped above y = 0.
        // Green sits above y = 0 (card y = 0..120dp), Red sits below y = 0 (card y = 120..280dp).
        setContent {
            val cardBackdrop = rememberLayerBackdrop()
            Box(
                Modifier
                    .offset(y = (-120).dp)
                    .fillMaxWidth()
                    .height(280.dp),
            ) {
                Box(
                    Modifier
                        .matchParentSize()
                        .layerBackdrop(cardBackdrop)
                        .drawBehind {
                            drawRect(Color.Green, Offset.Zero, Size(size.width, 120.dp.toPx()))
                            drawRect(Color.Red, Offset(0f, 120.dp.toPx()), Size(size.width, 160.dp.toPx()))
                        },
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.8f)
                        .height(140.dp)
                        .align(Alignment.Center)
                        .textureBlur(
                            backdrop = cardBackdrop,
                            shape = RectangleShape,
                            blurRadius = 40f,
                            noiseCoefficient = 0.0044f,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val cx = pixels.width / 2
        val nearViewportTop = pixels[cx, 4]
        assertTrue(
            nearViewportTop.green > 0.25f && nearViewportTop.red > 0.25f,
            "Offscreen green above y=0 was clipped out of blur kernel! nearViewportTop=$nearViewportTop",
        )
    }

    @Test
    fun unpaddedDownscaledTextureBlurCoversTrailingPixelsWithoutWrapOrTransparency() = runSkikoComposeUiTest(
        // 1175px width at scale=16 -> 1175 / 16 = 73.4375 -> ceil = 74, covered = 73.
        // Left half RED, right half BLUE: rightmost pixel x=1174 must stay BLUE (no transparency, no RED wrap).
        size = Size(1175f, 420f),
        density = Density(3f),
    ) {
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.size((1175f / 3f).dp, (420f / 3f).dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .layerBackdrop(backdrop)
                        .drawBehind {
                            drawRect(Color.Red, Offset.Zero, Size(size.width * 0.5f, size.height))
                            drawRect(Color.Blue, Offset(size.width * 0.5f, 0f), Size(size.width * 0.5f, size.height))
                        },
                )
                Box(
                    Modifier
                        .matchParentSize()
                        .textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = 40f,
                            noiseCoefficient = 0f,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val rightEdge = pixels[1174, 210]
        assertTrue(
            rightEdge.alpha > 0.99f && rightEdge.blue > 0.9f && rightEdge.red < 0.05f,
            "Right edge truncated or wrapped! rightEdge=$rightEdge",
        )
    }

    @Test
    fun unpaddedDownscaledProgressiveBlurCoversTrailingEdgesWithoutDarkening() = runSkikoComposeUiTest(
        // 1221x421 at scale=8 -> 152.625 x 52.625 -> ceil 153x53, covered 152x52.
        // Verifies both axes clamp inside covered texels on the trailing ceil column and row.
        size = Size(1221f, 421f),
        density = Density(3f),
    ) {
        setContent {
            val backdrop = rememberLayerBackdrop()
            Box(Modifier.size((1221f / 3f).dp, (421f / 3f).dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .layerBackdrop(backdrop)
                        .drawBehind {
                            drawRect(Color.Blue)
                        },
                )
                Box(
                    Modifier
                        .matchParentSize()
                        .progressiveTextureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = 40f,
                            gradient = ProgressiveBlur.Top,
                        ),
                )
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        val rightTop = pixels[1220, 10]
        val rightMid = pixels[1220, 210]
        val bottomRight = pixels[1220, 420]
        for ((label, pixel) in listOf("rightTop" to rightTop, "rightMid" to rightMid, "bottomRight" to bottomRight)) {
            assertTrue(
                pixel.alpha > 0.99f && pixel.blue > 0.95f && pixel.red < 0.05f && pixel.green < 0.05f,
                "Progressive blur edge artifact at $label=$pixel",
            )
        }
    }
}
