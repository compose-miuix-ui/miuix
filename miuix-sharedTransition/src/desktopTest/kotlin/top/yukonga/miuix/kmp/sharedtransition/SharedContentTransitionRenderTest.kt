// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Skiko-backed canvas tests migrated from commonTest so Android host unit tests stay graphics-stub safe. */
class SharedContentTransitionRenderTest {

    @Test
    fun delayedCrossfadeKeepsOpaqueSourceBase() {
        val strategy = SharedContentTransition.crossfade(0.25f, 0.75f)
        val stepStrategy = SharedContentTransition.crossfade(0.5f, 0.5f)
        val bitmap = ImageBitmap(10, 10)
        val drawScope = CanvasDrawScope()

        fun recordAlphasAt(transition: SharedContentTransition, progress: Float): Pair<Float?, Float?> {
            var sourceAlpha: Float? = null
            var targetAlpha: Float? = null
            val scope = object : SharedContentScope {
                override val destRect = Rect(0f, 0f, 10f, 10f)
                override val startBounds = destRect
                override val endBounds = destRect
                override val silhouettePath = Path()
                override val progress = progress
                override val hasSource = true
                override val hasTarget = true
                override val scaleMode = SharedElementScaleMode.Crop

                override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
                    sourceAlpha = alpha
                }

                override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
                    targetAlpha = alpha
                }

                override fun withCompositeLayer(
                    clipToSilhouette: Boolean,
                    outsetPx: Float,
                    configure: GraphicsLayer.() -> Unit,
                    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
                ) = Unit
            }
            drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(10f, 10f)) {
                with(transition) { drawContent(scope) }
            }
            return sourceAlpha to targetAlpha
        }

        // Before startFraction: only opaque source draws (no wasted target draw).
        assertEquals(1f to null, recordAlphasAt(strategy, 0.1f))
        // Mid-window: source stays 100% opaque while target fades to 0.5f.
        val (midSrc, midDst) = recordAlphasAt(strategy, 0.5f)
        assertEquals(1f, midSrc)
        assertEquals(0.5f, midDst!!, absoluteTolerance = 1e-4f)
        // Past endFraction: only opaque target draws (no overdrawn source).
        assertEquals(null to 1f, recordAlphasAt(strategy, 0.8f))

        // Degenerate startFraction == endFraction performs a clean hard swap at the threshold.
        assertEquals(1f to null, recordAlphasAt(stepStrategy, 0.49f))
        assertEquals(null to 1f, recordAlphasAt(stepStrategy, 0.5f))
    }

    @Test
    fun customCompositesAllContentReusesSingleCompositeLayerForRenderEffect() {
        val effect: RenderEffect = BlurEffect(6f, 6f)
        val custom = object : SharedContentTransition {
            override val clipExternally: Boolean get() = false
            override val compositesAllContent: Boolean get() = true

            override fun DrawScope.drawContent(scope: SharedContentScope) {
                scope.withCompositeLayer(
                    clipToSilhouette = true,
                    outsetPx = 16f,
                    configure = { alpha = 0.8f },
                ) { layer ->
                    layer.drawSource()
                }
            }
        }
        val decorated = custom.withRenderEffect { effect }
        var compositeCalls = 0
        var capturedOutset = -1f
        var capturedClip = false
        val scope = object : SharedContentScope {
            override val destRect = Rect(0f, 0f, 20f, 20f)
            override val startBounds = destRect
            override val endBounds = destRect
            override val silhouettePath = Path()
            override val progress = 0.5f
            override val hasSource = true
            override val hasTarget = true
            override val scaleMode = SharedElementScaleMode.Crop

            override fun drawSource(alpha: Float, offset: Offset, scale: Float) = Unit

            override fun drawTarget(alpha: Float, offset: Offset, scale: Float) = Unit

            override fun withCompositeLayer(
                clipToSilhouette: Boolean,
                outsetPx: Float,
                configure: GraphicsLayer.() -> Unit,
                recordContent: DrawScope.(SharedCompositeScope) -> Unit,
            ) {
                compositeCalls++
                capturedClip = clipToSilhouette
                capturedOutset = outsetPx
            }
        }
        val bitmap = ImageBitmap(20, 20)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(20f, 20f)) {
            with(decorated) { drawContent(scope) }
        }
        assertEquals(1, compositeCalls)
        assertTrue(capturedClip)
        assertEquals(16f, capturedOutset)
    }
}
