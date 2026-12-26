// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import top.yukonga.miuix.kmp.sharedtransition.SharedCompositeScope

/**
 * Marks low-level shared-transition SPIs intended only for host integrations (`miuix-nav`, `miuix-ui`).
 */
@RequiresOptIn(
    message = "Low-level shared-transition host API for host integrations (e.g. NavDisplay, Scaffold). " +
        "Prefer Modifier.sharedElement / Modifier.sharedBounds / SharedTransitionHost.",
)
@Retention(AnnotationRetention.BINARY)
annotation class InternalSharedTransitionApi

/**
 * Reusable scratch resources and layered compositing hooks for built-in `SharedContentScope`
 * adapters to avoid per-frame [Path] and [Paint] allocations.
 */
@InternalSharedTransitionApi
interface SharedContentScratchProvider {
    val scratchTransitionPath: Path
    val scratchLayerPaint: Paint
    val scratchLocalSilhouettePath: Path

    /** Opens a pure wrapper composite layer without painting container surface color (prevents double-fill under stacked decorators). */
    fun withDecoratorCompositeLayer(
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    )

    /** Records an isolated composite layer in nested local coordinates and draws it into [targetDrawScope]. */
    fun drawNestedCompositeLayer(
        targetDrawScope: DrawScope,
        localRect: Rect,
        localSilhouettePath: Path?,
        clipToSilhouette: Boolean,
        outsetPx: Float = 0f,
        includeBackground: Boolean,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ): Boolean

    /**
     * Records a card pre-rotated by `-[preRotateDegrees]` around [pivot] into an expanded bounding
     * layer, applies [configure] with `pivotOffset` pre-aligned to the layer-local pivot, and draws
     * it rotated back by `+[preRotateDegrees]` around the same pivot.
     */
    fun withObliqueCompositeLayer(
        pivot: TransformOrigin,
        preRotateDegrees: Float,
        clipToSilhouette: Boolean,
        configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    )

    /** Nested counterpart of [withObliqueCompositeLayer] drawing into [targetDrawScope] at [localRect]. */
    fun drawNestedObliqueCompositeLayer(
        targetDrawScope: DrawScope,
        localRect: Rect,
        localSilhouettePath: Path?,
        pivot: TransformOrigin,
        preRotateDegrees: Float,
        clipToSilhouette: Boolean,
        includeBackground: Boolean,
        configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ): Boolean
}

/**
 * Optional capability implemented by built-in [SharedCompositeScope] adapters so 90-degree
 * multiple in-plane rotations can draw the target layer pre-rotated (and dimension-swapped for
 * odd quarter turns) inside the composite layer.
 */
@InternalSharedTransitionApi
interface SharedRotatedCompositeScope {
    fun drawTargetPreRotated(
        preRotationDegrees: Float,
        swapDimensions: Boolean,
        alpha: Float = 1f,
        offset: Offset = Offset.Zero,
        scale: Float = 1f,
    )
}
