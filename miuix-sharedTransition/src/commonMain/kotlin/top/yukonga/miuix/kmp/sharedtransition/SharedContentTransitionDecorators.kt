// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition.RotateDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedContentScratchProvider
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedRotatedCompositeScope
import top.yukonga.miuix.kmp.sharedtransition.internal.requireFractionRange
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import androidx.compose.ui.graphics.BlurEffect as ComposeBlurEffect

/**
 * Remaps [SharedContentScope.progress] through `[startFraction, endFraction]` and [easing] before
 * passing it to this [SharedContentTransition].
 *
 * Operates on the post-`boundsTransform` `sizeFraction`; leave `boundsTransform.easing` as `null`
 * to avoid double-easing.
 */
fun SharedContentTransition.withEasing(
    easing: Easing = LinearEasing,
    startFraction: Float = 0f,
    endFraction: Float = 1f,
): SharedContentTransition {
    requireFractionRange(startFraction, endFraction, "easing fraction")
    return SharedEasingDecorator(
        inner = this,
        easing = easing,
        startFraction = startFraction,
        endFraction = endFraction,
    )
}

/**
 * Decorates any [SharedContentTransition] with an in-plane rotation of `quarterTurns * 90°`
 * (`Clockwise` or `CounterClockwise`), compositing with flat strategies, [SharedContentTransition.flip],
 * [withEasing], [withBlur], and [withRenderEffect].
 */
fun SharedContentTransition.withRotate(
    direction: RotateDirection = RotateDirection.Clockwise,
    quarterTurns: Int = 1,
): SharedContentTransition {
    require(quarterTurns >= 1) {
        "quarterTurns must be >= 1, got $quarterTurns"
    }
    return SharedRotateDecorator(
        inner = this,
        direction = direction,
        quarterTurns = quarterTurns,
    )
}

/** Adds mid-flight motion blur ([ComposeBlurEffect]) on top of any [SharedContentTransition]. */
fun SharedContentTransition.withBlur(
    maxRadius: Dp = 14.dp,
    directional: Boolean = true,
): SharedContentTransition {
    require(maxRadius.value.isFinite() && maxRadius >= 0.dp) {
        "maxRadius must be finite and >= 0.dp, got $maxRadius"
    }
    return SharedBlurDecorator(
        inner = this,
        maxRadius = maxRadius,
        directional = directional,
    )
}

/**
 * Applies a progress-driven [RenderEffect] over any [SharedContentTransition].
 * Reuses the composite layer only when wrapping a bare [SharedContentTransition.flip] or
 * [withRotate] with ready endpoints; otherwise opens an outer decorator layer so chained effects
 * do not overwrite each other.
 */
fun SharedContentTransition.withRenderEffect(
    effect: DrawScope.(SharedContentScope) -> RenderEffect?,
): SharedContentTransition = SharedRenderEffectDecorator(
    inner = this,
    effectProvider = effect,
)

@Stable
internal data class SharedEasingDecorator(
    val inner: SharedContentTransition,
    val easing: Easing,
    val startFraction: Float,
    val endFraction: Float,
) : SharedContentTransition {
    override val clipExternally: Boolean
        get() = inner.clipExternally

    override val requiresTargetLayer: Boolean
        get() = inner.requiresTargetLayer

    override val compositesAllContent: Boolean
        get() = inner.compositesAllContent

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        val remapped = evaluateEasedProgress(
            progress = scope.progress,
            easing = easing,
            startFraction = startFraction,
            endFraction = endFraction,
        )
        val wrappedScope = RemappedProgressContentScope(delegate = scope, progress = remapped)
        with(inner) {
            drawContent(wrappedScope)
        }
    }
}

@Stable
internal data class SharedRotateDecorator(
    val inner: SharedContentTransition,
    val direction: RotateDirection,
    val quarterTurns: Int,
) : SharedContentTransition {
    override val clipExternally: Boolean
        get() = false

    override val requiresTargetLayer: Boolean
        get() = inner.requiresTargetLayer

    override val compositesAllContent: Boolean
        get() = inner.clipExternally || inner.compositesAllContent

    @OptIn(InternalSharedTransitionApi::class)
    override fun DrawScope.drawContent(scope: SharedContentScope) {
        val readyForRotate = if (inner.skipsTargetCapture) {
            scope.hasSource || scope.hasTarget
        } else {
            scope.hasSource && scope.hasTarget
        }
        if (!readyForRotate) {
            clipPath(scope.silhouettePath) {
                if (scope.hasTarget) {
                    scope.drawTarget()
                } else if (scope.hasSource) {
                    scope.drawSource()
                }
            }
            return
        }
        val state = evaluateRotateState(scope.progress, direction, quarterTurns)
        if (!inner.clipExternally) {
            // Self-compositing inner (e.g. Flip or nested Rotate): apply in-plane rotation on the
            // unclipped host canvas so 3D perspective and rotated corners are never clipped.
            val wrappedScope = PreRotatedTargetContentScope(
                delegate = scope,
                targetPreRotationDegrees = state.targetPreRotationDegrees,
                swapTargetDimensions = state.swapTargetDimensions,
            )
            withTransform({
                rotate(degrees = state.angleDegrees, pivot = scope.destRect.center)
            }) {
                with(inner) {
                    drawContent(wrappedScope)
                }
            }
            return
        }
        val destRect = scope.destRect
        val localRect = Rect(0f, 0f, destRect.width, destRect.height)
        val wrapLayer: (SharedCompositeScope) -> SharedCompositeScope = { layer ->
            PreRotatedCompositeScope(
                delegate = layer,
                preRotationDegrees = state.targetPreRotationDegrees,
                swapDimensions = state.swapTargetDimensions,
            )
        }
        scope.withCompositeLayer(
            clipToSilhouette = true,
            configure = {
                rotationX = 0f
                rotationY = 0f
                rotationZ = state.angleDegrees
                renderEffect = null
            },
        ) { layer ->
            val localScope = LocalCompositeContentScope(
                parent = scope,
                compositeDrawScope = this,
                compositeLayer = wrapLayer(layer),
                localRect = localRect,
                localSilhouetteOffset = Offset(-destRect.left, -destRect.top),
                wrapCompositeLayer = wrapLayer,
            )
            with(inner) {
                drawContent(localScope)
            }
        }
    }
}

@Stable
internal data class SharedBlurDecorator(
    val inner: SharedContentTransition,
    val maxRadius: Dp,
    val directional: Boolean,
) : SharedContentTransition {
    override val clipExternally: Boolean
        get() = inner.clipExternally

    override val requiresTargetLayer: Boolean
        get() = inner.requiresTargetLayer

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        val radii = evaluateBlurMorphRadii(
            progress = scope.progress,
            maxRadiusPx = maxRadius.toPx(),
            startBounds = scope.startBounds,
            endBounds = scope.endBounds,
            directional = directional,
        )
        val effect = if (radii.radiusX > 0.5f || radii.radiusY > 0.5f) {
            val tileMode = if (inner.clipExternally) TileMode.Clamp else TileMode.Decal
            ComposeBlurEffect(
                radiusX = radii.radiusX,
                radiusY = radii.radiusY,
                edgeTreatment = tileMode,
            )
        } else {
            null
        }
        drawDecoratedWithRenderEffect(inner, scope, effect)
    }
}

@Stable
internal class SharedRenderEffectDecorator(
    val inner: SharedContentTransition,
    val effectProvider: DrawScope.(SharedContentScope) -> RenderEffect?,
) : SharedContentTransition {
    override val clipExternally: Boolean
        get() = inner.clipExternally

    override val requiresTargetLayer: Boolean
        get() = inner.requiresTargetLayer

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        drawDecoratedWithRenderEffect(inner, scope, effectProvider(scope))
    }

    override fun equals(other: Any?): Boolean = this === other ||
        (other is SharedRenderEffectDecorator && inner == other.inner && effectProvider == other.effectProvider)

    override fun hashCode(): Int = 31 * inner.hashCode() + effectProvider.hashCode()
}

@OptIn(InternalSharedTransitionApi::class)
private fun DrawScope.drawDecoratedWithRenderEffect(
    inner: SharedContentTransition,
    scope: SharedContentScope,
    effect: RenderEffect?,
) {
    if (effect == null) {
        with(inner) { drawContent(scope) }
        return
    }
    // Reuse a single composite layer when the inner transition declares all drawing goes through
    // withCompositeLayer; otherwise open an outer decorator layer.
    val endpointsReady = if (inner.skipsTargetCapture) {
        scope.hasSource || scope.hasTarget
    } else {
        scope.hasSource && scope.hasTarget
    }
    if (inner.compositesAllContent && endpointsReady) {
        val intercepted = InterceptCompositeRenderEffectScope(scope, effect)
        with(inner) { drawContent(intercepted) }
        return
    }
    val destRect = scope.destRect
    val localRect = Rect(0f, 0f, destRect.width, destRect.height)
    val configureOuter: GraphicsLayer.() -> Unit = {
        rotationX = 0f
        rotationY = 0f
        renderEffect = effect
    }
    val recordOuter: DrawScope.(SharedCompositeScope) -> Unit = { layer ->
        val localScope = LocalCompositeContentScope(
            parent = scope,
            compositeDrawScope = this,
            compositeLayer = layer,
            localRect = localRect,
            localSilhouetteOffset = Offset(-destRect.left, -destRect.top),
        )
        with(inner) { drawContent(localScope) }
    }
    scope.invokeDecoratorCompositeLayer(
        configure = configureOuter,
        recordContent = recordOuter,
    )
}

@OptIn(InternalSharedTransitionApi::class)
private fun SharedContentScope.invokeDecoratorCompositeLayer(
    configure: GraphicsLayer.() -> Unit,
    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
) {
    when (this) {
        is SharedContentScratchProvider -> withDecoratorCompositeLayer(configure, recordContent)

        is LocalCompositeContentScope -> withDecoratorCompositeLayer(configure, recordContent)

        is RemappedProgressContentScope -> delegate.invokeDecoratorCompositeLayer(configure, recordContent)

        is InterceptCompositeRenderEffectScope -> delegate.invokeDecoratorCompositeLayer(configure, recordContent)

        is PreRotatedTargetContentScope -> delegate.invokeDecoratorCompositeLayer(configure) { layer ->
            recordContent(
                PreRotatedCompositeScope(
                    delegate = layer,
                    preRotationDegrees = targetPreRotationDegrees,
                    swapDimensions = swapTargetDimensions,
                ),
            )
        }

        else -> withCompositeLayer(clipToSilhouette = false, configure = configure, recordContent = recordContent)
    }
}

@OptIn(InternalSharedTransitionApi::class)
internal fun SharedContentScope.invokeObliqueCompositeLayer(
    pivot: TransformOrigin,
    preRotateDegrees: Float,
    clipToSilhouette: Boolean,
    configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
    recordContent: DrawScope.(SharedCompositeScope) -> Unit,
) {
    when (this) {
        is SharedContentScratchProvider -> withObliqueCompositeLayer(
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            configure = configure,
            recordContent = recordContent,
        )

        is LocalCompositeContentScope -> withObliqueCompositeLayer(
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            configure = configure,
            recordContent = recordContent,
        )

        is RemappedProgressContentScope -> delegate.invokeObliqueCompositeLayer(
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            configure = configure,
            recordContent = recordContent,
        )

        is InterceptCompositeRenderEffectScope -> delegate.invokeObliqueCompositeLayer(
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            configure = { pivotInLayer ->
                configure(pivotInLayer)
                if (renderEffect == null) {
                    renderEffect = extraEffect
                }
            },
            recordContent = recordContent,
        )

        is PreRotatedTargetContentScope -> delegate.invokeObliqueCompositeLayer(
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            configure = configure,
        ) { layer ->
            recordContent(
                PreRotatedCompositeScope(
                    delegate = layer,
                    preRotationDegrees = targetPreRotationDegrees,
                    swapDimensions = swapTargetDimensions,
                ),
            )
        }

        else -> {
            val pivotPx = Offset(destRect.width * pivot.pivotFractionX, destRect.height * pivot.pivotFractionY)
            withCompositeLayer(
                clipToSilhouette = clipToSilhouette,
                configure = {
                    pivotOffset = pivotPx
                    configure(pivotPx)
                },
                recordContent = recordContent,
            )
        }
    }
}

@OptIn(InternalSharedTransitionApi::class)
internal fun SharedContentScope.findScratchProvider(): SharedContentScratchProvider? = when (this) {
    is SharedContentScratchProvider -> this
    is InterceptCompositeRenderEffectScope -> delegate.findScratchProvider()
    is RemappedProgressContentScope -> delegate.findScratchProvider()
    is PreRotatedTargetContentScope -> delegate.findScratchProvider()
    is LocalCompositeContentScope -> parent.findScratchProvider()
    else -> null
}

private class RemappedProgressContentScope(
    val delegate: SharedContentScope,
    override val progress: Float,
) : SharedContentScope by delegate

@OptIn(InternalSharedTransitionApi::class)
private class PreRotatedCompositeScope(
    private val delegate: SharedCompositeScope,
    private val preRotationDegrees: Float,
    private val swapDimensions: Boolean,
) : SharedCompositeScope,
    SharedRotatedCompositeScope {
    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        delegate.drawSource(alpha = alpha, offset = offset, scale = scale)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        if (preRotationDegrees == 0f && !swapDimensions) {
            delegate.drawTarget(alpha = alpha, offset = offset, scale = scale)
        } else if (delegate is SharedRotatedCompositeScope) {
            delegate.drawTargetPreRotated(
                preRotationDegrees = preRotationDegrees,
                swapDimensions = swapDimensions,
                alpha = alpha,
                offset = offset,
                scale = scale,
            )
        } else {
            delegate.drawTarget(alpha = alpha, offset = offset, scale = scale)
        }
    }

    override fun drawTargetPreRotated(
        preRotationDegrees: Float,
        swapDimensions: Boolean,
        alpha: Float,
        offset: Offset,
        scale: Float,
    ) {
        val combinedDegrees = normalizeAngleDegrees(this.preRotationDegrees + preRotationDegrees)
        val combinedSwap = this.swapDimensions xor swapDimensions
        if (combinedDegrees == 0f && !combinedSwap) {
            delegate.drawTarget(alpha = alpha, offset = offset, scale = scale)
        } else if (delegate is SharedRotatedCompositeScope) {
            delegate.drawTargetPreRotated(
                preRotationDegrees = combinedDegrees,
                swapDimensions = combinedSwap,
                alpha = alpha,
                offset = offset,
                scale = scale,
            )
        } else {
            delegate.drawTarget(alpha = alpha, offset = offset, scale = scale)
        }
    }
}

private class PreRotatedTargetContentScope(
    val delegate: SharedContentScope,
    val targetPreRotationDegrees: Float,
    val swapTargetDimensions: Boolean,
) : SharedContentScope by delegate {
    override fun withCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        delegate.withCompositeLayer(
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            configure = configure,
        ) { layer ->
            recordContent(
                PreRotatedCompositeScope(
                    delegate = layer,
                    preRotationDegrees = targetPreRotationDegrees,
                    swapDimensions = swapTargetDimensions,
                ),
            )
        }
    }
}

private class InterceptCompositeRenderEffectScope(
    val delegate: SharedContentScope,
    val extraEffect: RenderEffect,
) : SharedContentScope by delegate {
    override fun withCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        delegate.withCompositeLayer(
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            configure = {
                configure()
                if (renderEffect == null) {
                    renderEffect = extraEffect
                }
            },
            recordContent = recordContent,
        )
    }
}

private class LocalCompositeContentScope(
    val parent: SharedContentScope,
    private val compositeDrawScope: DrawScope,
    private val compositeLayer: SharedCompositeScope,
    localRect: Rect,
    private val localSilhouetteOffset: Offset,
    private val wrapCompositeLayer: (SharedCompositeScope) -> SharedCompositeScope = { it },
) : SharedContentScope {
    override val destRect: Rect = localRect
    override val startBounds: Rect = parent.startBounds
    override val endBounds: Rect = parent.endBounds
    override val progress: Float = parent.progress
    override val scaleMode: SharedElementScaleMode = parent.scaleMode
    override val hasSource: Boolean get() = parent.hasSource
    override val hasTarget: Boolean get() = parent.hasTarget

    private var cachedSilhouette: Path? = null

    @OptIn(InternalSharedTransitionApi::class)
    override val silhouettePath: Path
        get() {
            cachedSilhouette?.let { return it }
            val parentPath = parent.silhouettePath
            if (localSilhouetteOffset.x == 0f && localSilhouetteOffset.y == 0f) {
                cachedSilhouette = parentPath
                return parentPath
            }
            // Avoid resetting the same scratch Path instance as parentPath under nested decorators.
            val scratch = parent.findScratchProvider()?.scratchLocalSilhouettePath
            val target = if (scratch != null && scratch !== parentPath) {
                scratch.also { it.reset() }
            } else {
                Path()
            }
            target.addPath(parentPath, localSilhouetteOffset)
            cachedSilhouette = target
            return target
        }

    override fun drawSource(alpha: Float, offset: Offset, scale: Float) {
        compositeLayer.drawSource(alpha = alpha, offset = offset, scale = scale)
    }

    override fun drawTarget(alpha: Float, offset: Offset, scale: Float) {
        compositeLayer.drawTarget(alpha = alpha, offset = offset, scale = scale)
    }

    @OptIn(InternalSharedTransitionApi::class)
    override fun withCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        withLocalCompositeLayer(
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            includeBackground = true,
            configure = configure,
            recordContent = recordContent,
        )
    }

    @OptIn(InternalSharedTransitionApi::class)
    fun withDecoratorCompositeLayer(
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        withLocalCompositeLayer(
            clipToSilhouette = false,
            outsetPx = 0f,
            includeBackground = false,
            configure = configure,
            recordContent = recordContent,
        )
    }

    @OptIn(InternalSharedTransitionApi::class)
    fun withObliqueCompositeLayer(
        pivot: TransformOrigin,
        preRotateDegrees: Float,
        clipToSilhouette: Boolean,
        configure: GraphicsLayer.(pivotInLayer: Offset) -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        val clipPathForLayer = if (clipToSilhouette) silhouettePath else null
        val drewNested = parent.findScratchProvider()?.drawNestedObliqueCompositeLayer(
            targetDrawScope = compositeDrawScope,
            localRect = destRect,
            localSilhouettePath = clipPathForLayer,
            pivot = pivot,
            preRotateDegrees = preRotateDegrees,
            clipToSilhouette = clipToSilhouette,
            includeBackground = true,
            configure = configure,
            recordContent = { nestedLayer -> recordContent(wrapCompositeLayer(nestedLayer)) },
        ) == true
        if (drewNested) return
        if (clipToSilhouette && clipPathForLayer != null) {
            compositeDrawScope.clipPath(clipPathForLayer) {
                compositeDrawScope.recordContent(compositeLayer)
            }
        } else {
            compositeDrawScope.recordContent(compositeLayer)
        }
    }

    @OptIn(InternalSharedTransitionApi::class)
    private fun withLocalCompositeLayer(
        clipToSilhouette: Boolean,
        outsetPx: Float,
        includeBackground: Boolean,
        configure: GraphicsLayer.() -> Unit,
        recordContent: DrawScope.(SharedCompositeScope) -> Unit,
    ) {
        val clipPathForLayer = if (clipToSilhouette) silhouettePath else null
        val drewNested = parent.findScratchProvider()?.drawNestedCompositeLayer(
            targetDrawScope = compositeDrawScope,
            localRect = destRect,
            localSilhouettePath = clipPathForLayer,
            clipToSilhouette = clipToSilhouette,
            outsetPx = outsetPx,
            includeBackground = includeBackground,
            configure = configure,
            recordContent = { nestedLayer -> recordContent(wrapCompositeLayer(nestedLayer)) },
        ) == true
        if (drewNested) return
        if (clipToSilhouette && clipPathForLayer != null) {
            compositeDrawScope.clipPath(clipPathForLayer) {
                compositeDrawScope.recordContent(compositeLayer)
            }
        } else {
            compositeDrawScope.recordContent(compositeLayer)
        }
    }
}

internal fun evaluateEasedProgress(
    progress: Float,
    easing: Easing,
    startFraction: Float,
    endFraction: Float,
): Float {
    val ranged = normalizedProgress(progress, startFraction, endFraction)
    val eased = easing.transform(ranged)
    return if (eased.isFinite()) eased.coerceIn(0f, 1f) else ranged
}

@Immutable
internal data class SharedRotateState(
    val angleDegrees: Float,
    val targetPreRotationDegrees: Float,
    val swapTargetDimensions: Boolean,
)

internal fun evaluateRotateState(
    progress: Float,
    direction: RotateDirection,
    quarterTurns: Int = 1,
): SharedRotateState {
    val t = progress.coerceIn(0f, 1f)
    val sign = if (direction == RotateDirection.Clockwise) 1f else -1f
    val totalDegrees = sign * 90f * quarterTurns
    return SharedRotateState(
        angleDegrees = totalDegrees * t,
        targetPreRotationDegrees = normalizeAngleDegrees(-totalDegrees),
        swapTargetDimensions = (quarterTurns and 1) != 0,
    )
}

@Immutable
internal data class SharedBlurRadii(
    val radiusX: Float,
    val radiusY: Float,
)

internal fun evaluateBlurMorphRadii(
    progress: Float,
    maxRadiusPx: Float,
    startBounds: Rect,
    endBounds: Rect,
    directional: Boolean,
): SharedBlurRadii {
    val t = progress.coerceIn(0f, 1f)
    if (maxRadiusPx <= 0f || t <= 0.001f || t >= 0.999f) {
        return SharedBlurRadii(0f, 0f)
    }
    val bell = sin(PI * t).toFloat().coerceAtLeast(0f).pow(1.4f)
    val base = maxRadiusPx * bell
    if (!directional) {
        return SharedBlurRadii(base, base)
    }
    val dx = abs(endBounds.center.x - startBounds.center.x)
    val dy = abs(endBounds.center.y - startBounds.center.y)
    val dist = hypot(dx, dy)
    if (dist <= 1f) {
        return SharedBlurRadii(base, base)
    }
    val nx = dx / dist
    val ny = dy / dist
    return SharedBlurRadii(
        radiusX = base * (0.35f + 1.0f * nx),
        radiusY = base * (0.35f + 1.0f * ny),
    )
}
