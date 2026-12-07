// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.internal.ScrimBackdrop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LayerBackdropCaptureTest {
    @Test
    fun underlayIsDrawnOnlyInTheCapture() = runComposeUiTest {
        setContent {
            val backdrop = rememberLayerBackdrop(
                backgroundColor = Color.Green,
                onDrawUnderlay = { drawRect(Color.Blue, size = Size(12.dp.toPx(), size.height)) },
            )
            Row(Modifier.background(Color.White)) {
                Box(Modifier.size(48.dp).layerBackdrop(backdrop), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(16.dp).background(Color.Red))
                }
                Box(Modifier.size(48.dp).drawBehind { drawLayer(backdrop.graphicsLayer) })
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.White, pixels[6, 24])
        assertEquals(Color.White, pixels[42, 24])
        assertEquals(Color.Red, pixels[24, 24])
        assertEquals(Color.Blue, pixels[54, 24])
        assertEquals(Color.Green, pixels[90, 24])
        assertEquals(Color.Red, pixels[72, 24])
    }

    @Test
    fun captureSkipsItsOwnEffectAndKeepsTheConsumerContent() = assertSelfSamplingSkipped(withUnderlay = false)

    @Test
    fun captureWithUnderlaySkipsItsOwnEffectAndKeepsTheConsumerContent() = assertSelfSamplingSkipped(withUnderlay = true)

    private fun assertSelfSamplingSkipped(withUnderlay: Boolean) = runComposeUiTest {
        setContent {
            val backdrop = rememberLayerBackdrop(
                onDrawUnderlay = if (withUnderlay) ({ drawRect(Color.Yellow) }) else null,
            )
            val effect = Modifier.size(48.dp).drawBackdrop(
                backdrop = backdrop,
                shape = { RectangleShape },
                effects = {},
                onDrawSurface = { drawRect(Color.Blue) },
            )
            Row {
                Box(Modifier.size(48.dp).layerBackdrop(backdrop).background(Color.Green), contentAlignment = Alignment.Center) {
                    Box(effect, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(16.dp).background(Color.Red))
                    }
                }
                Box(effect)
            }
        }

        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Green, pixels[6, 24])
        assertEquals(Color.Red, pixels[24, 24])
        assertEquals(Color.Blue, pixels[72, 24])
    }

    @Test
    fun independentlyRecordedEffectTracksChangesToAncestorCapture() = runComposeUiTest {
        val capture = mutableStateOf<Int?>(null)
        setContent {
            val source = rememberLayerBackdrop()
            val unrelated = rememberLayerBackdrop()
            Box(
                Modifier.size(48.dp)
                    .then(
                        when (capture.value) {
                            1 -> Modifier.layerBackdrop(source)
                            2 -> Modifier.layerBackdrop(unrelated)
                            else -> Modifier
                        },
                    )
                    .background(Color.Green),
            ) {
                Box(
                    Modifier.size(48.dp)
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawBackdrop(source, shape = { RectangleShape }, effects = {}, onDrawSurface = { drawRect(Color.Blue) }),
                )
            }
        }

        fun surfaceColor() = onRoot().captureToImage().toPixelMap()[24, 24]

        assertEquals(Color.Blue, surfaceColor())
        runOnIdle { capture.value = 1 }
        assertEquals(Color.Green, surfaceColor())
        runOnIdle { capture.value = 2 }
        assertEquals(Color.Blue, surfaceColor())
        runOnIdle { capture.value = 1 }
        assertEquals(Color.Green, surfaceColor())
        runOnIdle { capture.value = null }
        assertEquals(Color.Blue, surfaceColor())
    }

    @Test
    fun effectSamplesCustomBackgroundInASiblingCapture() = runComposeUiTest {
        setContent {
            val source = rememberLayerBackdrop()
            Box(Modifier.size(48.dp)) {
                Box(Modifier.matchParentSize().layerBackdrop(source).drawBehind { drawRect(Color.Red) })
                Box(Modifier.matchParentSize().background(Color.Green))
                Box(Modifier.matchParentSize().drawBackdrop(source, shape = { RectangleShape }, effects = {}))
            }
        }

        assertEquals(Color.Red, onRoot().captureToImage().toPixelMap()[24, 24])
    }

    @Test
    fun scrimBackdropSkipsAnAncestorCaptureAndSamplesAnIndependentSource() = runComposeUiTest {
        val useAncestor = mutableStateOf(false)
        setContent {
            val ancestor = rememberLayerBackdrop()
            val independent = rememberLayerBackdrop()
            val scrim = remember { mutableStateOf(Color.Transparent) }
            val source = if (useAncestor.value) ancestor else independent
            val wrapped = remember(source) { ScrimBackdrop(source, scrim) }
            Box(Modifier.size(48.dp)) {
                Box(Modifier.matchParentSize().layerBackdrop(independent).background(Color.Red))
                Box(Modifier.matchParentSize().layerBackdrop(ancestor).background(Color.Green)) {
                    Box(
                        Modifier.matchParentSize()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawBackdrop(wrapped, shape = { RectangleShape }, effects = {}),
                    )
                }
            }
        }

        fun surfaceColor() = onRoot().captureToImage().toPixelMap()[24, 24]

        assertEquals(Color.Red, surfaceColor())
        runOnIdle { useAncestor.value = true }
        assertEquals(Color.Green, surfaceColor())
        runOnIdle { useAncestor.value = false }
        assertEquals(Color.Red, surfaceColor())
    }

    @Test
    fun wrappedSourceIsRejectedOutsideItsRecordingAcrossAnIntermediateCapture() = runComposeUiTest {
        var deferredSample: (DrawScope.() -> Unit)? = null
        var replayedSample = false
        setContent {
            val ancestor = rememberLayerBackdrop()
            val intermediate = rememberLayerBackdrop()
            val scrim = remember { mutableStateOf(Color.Transparent) }
            val wrapped = remember(ancestor) {
                val scrimBackdrop = ScrimBackdrop(ancestor, scrim)
                object : Backdrop by scrimBackdrop {
                    override fun DrawScope.drawBackdrop(
                        density: Density,
                        coordinates: LayoutCoordinates?,
                        layerBlock: (GraphicsLayerScope.() -> Unit)?,
                        downscaleFactor: Float,
                    ) {
                        if (coordinates?.isAttached != true || scrimBackdrop.backdropCoordinates == null) return
                        deferredSample = {
                            with(scrimBackdrop) { drawBackdrop(density, coordinates, layerBlock, downscaleFactor) }
                        }
                    }
                }
            }

            Box(Modifier.size(48.dp)) {
                Box(Modifier.matchParentSize().layerBackdrop(ancestor).background(Color.Green)) {
                    Box(Modifier.matchParentSize().layerBackdrop(intermediate)) {
                        Box(
                            Modifier.matchParentSize()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawBackdrop(wrapped, shape = { RectangleShape }, effects = {}),
                        )
                    }
                }
                // Replay the consumer's request after both captures have finished.
                Box(
                    Modifier.matchParentSize().drawBehind {
                        drawRect(Color.Blue)
                        deferredSample?.let { sample ->
                            replayedSample = true
                            sample()
                        }
                    },
                )
            }
        }

        assertEquals(Color.Blue, onRoot().captureToImage().toPixelMap()[24, 24])
        runOnIdle { assertTrue(replayedSample) }
    }
}
