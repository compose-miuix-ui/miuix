// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur.internal

import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceIn
import kotlin.math.ceil
import kotlin.math.floor

internal fun backdropPaddedExtent(content: Float, leadingPadding: Float, trailingPadding: Float): Float = content + leadingPadding + trailingPadding

/**
 * Integer texture dimensions covering the full padded extent at [scale].
 *
 * Always rounds up so recorded layers and Android HWUI offscreen caches never stop short of the
 * surface's trailing edge when `fullExtent / scale` has a fractional remainder `< 0.5`.
 */
internal fun backdropTextureSize(fullWidth: Float, fullHeight: Float, scale: Float): IntSize = IntSize(
    ceil(fullWidth / scale).toInt().fastCoerceAtLeast(1),
    ceil(fullHeight / scale).toInt().fastCoerceAtLeast(1),
)

/**
 * Count of fully covered texels along one axis (`1..textureExtent`) inside `[0, fullExtent / scale]`.
 * Subtracting `0.5f` yields the safe `in_maxCoord` clamp so shaders do not sample into the partial
 * trailing texel created when [backdropTextureSize] rounds up.
 */
internal fun backdropCoveredTexels(fullExtent: Float, scale: Float, textureExtent: Int): Int = floor(fullExtent / scale).toInt().fastCoerceIn(1, textureExtent)

internal fun ContentDrawScope.recordContentLayer(
    layer: GraphicsLayer,
    block: ContentDrawScope.() -> Unit,
) {
    val density = drawContext.density
    layer.record {
        // Compose can install the ContentDrawScope itself as its density while recording.
        // Keep the original Density to prevent a recursive lookup on desktop.
        drawContext.density = density
        this@recordContentLayer.block()
    }
}

context(node: DelegatableNode)
internal fun DrawScope.recordLayer(
    layer: GraphicsLayer,
    size: IntSize = this.size.toIntSize(),
    block: DrawScope.() -> Unit,
) {
    layer.record(node.requireDensity(), layoutDirection, size, block)
}
