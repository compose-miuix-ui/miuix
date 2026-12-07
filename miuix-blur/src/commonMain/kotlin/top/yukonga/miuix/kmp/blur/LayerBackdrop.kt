// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Density
import top.yukonga.miuix.kmp.blur.internal.InverseLayerScope
import top.yukonga.miuix.kmp.blur.internal.activeBackdropRecordings
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.rememberGraphicsResourceGeneration

/**
 * Creates and remembers a [LayerBackdrop] over [graphicsLayer].
 *
 * Attach [Modifier.layerBackdrop][layerBackdrop] to the content to capture.
 *
 * @param graphicsLayer The capture layer. Graphics resource resets can replace the default layer
 *   and its associated [LayerBackdrop].
 * @param backgroundColor Optional opaque backdrop fill painted before the captured content.
 * @param onDrawUnderlay Draws behind the captured content in [graphicsLayer]. The underlay is only sampled.
 */
@Composable
@OptIn(InternalGraphicsResourceApi::class)
fun rememberLayerBackdrop(
    graphicsLayer: GraphicsLayer = key(rememberGraphicsResourceGeneration()) { rememberGraphicsLayer() },
    backgroundColor: Color = Color.Unspecified,
    onDrawUnderlay: (DrawScope.() -> Unit)? = null,
): LayerBackdrop {
    val currentBackgroundColor by rememberUpdatedState(backgroundColor)
    val currentOnDrawUnderlay by rememberUpdatedState(onDrawUnderlay)
    return remember(graphicsLayer) {
        LayerBackdrop(
            graphicsLayer = graphicsLayer,
            backgroundColor = { currentBackgroundColor },
            onDrawUnderlay = { currentOnDrawUnderlay },
        )
    }
}

/**
 * A [Backdrop] drawing from a captured [GraphicsLayer].
 *
 * @property graphicsLayer The [GraphicsLayer] holding the captured content drawn as the backdrop.
 */
@Stable
class LayerBackdrop internal constructor(
    val graphicsLayer: GraphicsLayer,
    internal val backgroundColor: () -> Color = { Color.Unspecified },
    internal val onDrawUnderlay: () -> (DrawScope.() -> Unit)? = { null },
) : Backdrop {

    override val isCoordinatesDependent: Boolean = true

    internal var layerCoordinates: LayoutCoordinates? by mutableStateOf(null)

    override val backdropCoordinates: LayoutCoordinates?
        get() = layerCoordinates?.takeIf { it.isAttached }

    override var offsetResidualX: Float = 0f
        internal set
    override var offsetResidualY: Float = 0f
        internal set

    private var inverseLayerScope: InverseLayerScope? = null
    private var reportedSelfSampling = false

    internal fun shouldSkipSampling(scope: BackdropEffectScopeImpl?): Boolean {
        if (!isRecording() && scope?.isCapturedByAncestor(this) != true) return false
        if (!reportedSelfSampling) {
            reportedSelfSampling = true
            println("Miuix: Skipping backdrop self-sampling. Place consumers outside the layerBackdrop capture.")
        }
        return true
    }

    private fun isRecording(): Boolean {
        val recordings = activeBackdropRecordings
        for (index in recordings.lastIndex downTo 0) {
            if (recordings[index] === graphicsLayer) return true
        }
        return false
    }

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        downscaleFactor: Float,
    ) {
        val coordinates = coordinates ?: return
        val layerCoordinates = layerCoordinates ?: return
        if (shouldSkipSampling(density as? BackdropEffectScopeImpl)) return

        val offset = try {
            layerCoordinates.localPositionOf(coordinates)
        } catch (_: Exception) {
            coordinates.positionInWindow() - layerCoordinates.positionInWindow()
        }

        val consumerSize = (density as? BackdropEffectScope)?.size ?: size

        withTransform({
            if (layerBlock != null) {
                with(obtainInverseLayerScope()) { inverseTransform(density, consumerSize, layerBlock) }
            }
            if (downscaleFactor > 1f) {
                val inv = 1f / downscaleFactor
                val scaledX = offset.x * inv
                val scaledY = offset.y * inv
                // Keep moving surfaces continuous. Snapping this origin and compensating only
                // after filtering changes the sampled pixels abruptly at each grid boundary.
                offsetResidualX = 0f
                offsetResidualY = 0f
                translate(-scaledX, -scaledY)
                scale(inv, inv, Offset.Zero)
            } else {
                offsetResidualX = 0f
                offsetResidualY = 0f
                translate(-offset.x, -offset.y)
            }
        }) {
            drawLayer(graphicsLayer)
        }
    }

    private fun obtainInverseLayerScope(): InverseLayerScope = inverseLayerScope?.apply { reset() }
        ?: InverseLayerScope().also { inverseLayerScope = it }
}
