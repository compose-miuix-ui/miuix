// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition.FlipDirection
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition.SlideDirection
import top.yukonga.miuix.kmp.sharedtransition.SharedContentTransition.WipeDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.requireFractionRange
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedSmoothstep
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

@Immutable
internal data object SourceOnlyTransition : SharedContentTransition {
    override val requiresTargetLayer: Boolean
        get() = false

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        when {
            scope.hasSource -> scope.drawSource(alpha = 1f)
            scope.hasTarget -> scope.drawTarget(alpha = 1f)
        }
    }
}

@Immutable
internal data class CrossfadeTransition(
    val startFraction: Float,
    val endFraction: Float,
) : SharedContentTransition {
    init {
        requireFractionRange(startFraction, endFraction, "crossfade fraction")
    }

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        when {
            scope.hasTarget && scope.hasSource -> {
                val p = scope.progress
                when {
                    p < startFraction -> scope.drawSource(alpha = 1f)

                    p < endFraction && endFraction > startFraction -> {
                        val targetAlpha = ((p - startFraction) / (endFraction - startFraction)).coerceIn(0f, 1f)
                        if (targetAlpha < 0.999f) {
                            scope.drawSource(alpha = 1f)
                        }
                        if (targetAlpha > 0.001f) {
                            scope.drawTarget(alpha = targetAlpha)
                        }
                    }

                    else -> scope.drawTarget(alpha = 1f)
                }
            }

            scope.hasTarget -> scope.drawTarget(alpha = 1f)

            scope.hasSource -> scope.drawSource(alpha = 1f)
        }
    }
}

@Immutable
internal data class FadeTransition(
    val exitStart: Float,
    val exitEnd: Float,
    val enterStart: Float,
    val enterEnd: Float,
) : SharedContentTransition {
    init {
        requireFractionRange(exitStart, exitEnd, "exit fade")
        requireFractionRange(enterStart, enterEnd, "enter fade")
    }

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        when {
            scope.hasSource && scope.hasTarget -> {
                val alphas = evaluateFadeAlphas(scope.progress, exitStart, exitEnd, enterStart, enterEnd)
                if (alphas.sourceAlpha > 0.001f) {
                    scope.drawSource(alpha = alphas.sourceAlpha)
                }
                if (alphas.targetAlpha > 0.001f) {
                    scope.drawTarget(alpha = alphas.targetAlpha)
                }
            }

            scope.hasTarget -> scope.drawTarget(alpha = 1f)

            scope.hasSource -> scope.drawSource(alpha = 1f)
        }
    }
}

@Immutable
internal data class ScaleDissolveTransition(
    val scale: Float,
    val startFraction: Float,
    val endFraction: Float,
) : SharedContentTransition {
    init {
        require(scale.isFinite() && scale in 0.5f..2f) {
            "scale must be finite and in [0.5, 2], got $scale"
        }
        requireFractionRange(startFraction, endFraction, "ScaleDissolve")
    }

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            if (scope.hasTarget) {
                scope.drawTarget()
            } else if (scope.hasSource) {
                scope.drawSource()
            }
            return
        }
        val state = evaluateScaleDissolveState(
            progress = scope.progress,
            scale = scale,
            startFraction = startFraction,
            endFraction = endFraction,
        )
        if (state.sourceAlpha > 0.001f) {
            scope.drawSource(alpha = state.sourceAlpha, scale = state.sourceScale)
        }
        if (state.targetAlpha > 0.001f) {
            scope.drawTarget(alpha = state.targetAlpha, scale = state.targetScale)
        }
    }
}

@Immutable
internal data class DissolveTransition(
    val featherFraction: Float,
    val followTravelDirection: Boolean,
) : SharedContentTransition {
    init {
        require(featherFraction.isFinite() && featherFraction in 0.05f..1f) {
            "featherFraction must be finite and in [0.05, 1], got $featherFraction"
        }
    }

    @OptIn(InternalSharedTransitionApi::class)
    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            if (scope.hasTarget) {
                scope.drawTarget()
            } else if (scope.hasSource) {
                scope.drawSource()
            }
            return
        }
        val t = scope.progress.coerceIn(0f, 1f)
        if (t <= 0.001f) {
            scope.drawSource()
            return
        }
        if (t >= 0.999f) {
            scope.drawTarget()
            return
        }
        val rect = scope.destRect
        val sweep = evaluateDissolveSweep(
            destRect = rect,
            startBounds = scope.startBounds,
            endBounds = scope.endBounds,
            progress = t,
            featherFraction = featherFraction,
            followTravelDirection = followTravelDirection,
            layoutDirection = layoutDirection,
        )
        scope.drawSource()
        val canvas = drawContext.canvas
        val savePaint = scope.findScratchProvider()?.scratchLayerPaint ?: Paint()
        canvas.saveLayer(rect, savePaint)
        try {
            scope.drawTarget()
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color.Transparent),
                    start = sweep.solidEdge,
                    end = sweep.transparentEdge,
                    tileMode = TileMode.Clamp,
                ),
                topLeft = rect.topLeft,
                size = rect.size,
                blendMode = BlendMode.DstIn,
            )
        } finally {
            canvas.restore()
        }
    }
}

@Immutable
internal data class DipThroughTransition(
    val dipColor: Color,
    val dipAlpha: Float,
    val startFraction: Float,
    val endFraction: Float,
) : SharedContentTransition {
    init {
        require(dipAlpha.isFinite() && dipAlpha in 0f..1f) {
            "dipAlpha must be finite and in [0, 1], got $dipAlpha"
        }
        requireFractionRange(startFraction, endFraction, "DipThrough")
    }

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            if (scope.hasTarget) {
                scope.drawTarget()
            } else if (scope.hasSource) {
                scope.drawSource()
            }
            return
        }
        val state = evaluateDipThroughState(
            progress = scope.progress,
            startFraction = startFraction,
            endFraction = endFraction,
            dipAlpha = dipAlpha,
        )
        if (state.sourceAlpha > 0.001f) {
            scope.drawSource(alpha = state.sourceAlpha)
        }
        if (state.targetAlpha > 0.001f) {
            scope.drawTarget(alpha = state.targetAlpha)
        }
        if (state.veilAlpha > 0.001f) {
            drawRect(
                color = dipColor.copy(alpha = dipColor.alpha * state.veilAlpha),
                topLeft = scope.destRect.topLeft,
                size = scope.destRect.size,
            )
        }
    }
}

@Immutable
internal data class FlipTransition(
    val axisAngleDegrees: Float,
    val cameraDistance: Float,
    val direction: FlipDirection,
    val pivot: TransformOrigin,
    val halfTurns: Int,
) : SharedContentTransition {
    init {
        require(axisAngleDegrees.isFinite()) {
            "axisAngleDegrees must be finite, got $axisAngleDegrees"
        }
        require(cameraDistance.isFinite() && cameraDistance > 0f) {
            "cameraDistance must be finite and > 0, got $cameraDistance"
        }
        require(pivot.pivotFractionX.isFinite() && pivot.pivotFractionY.isFinite()) {
            "pivot fractions must be finite, got $pivot"
        }
        require(halfTurns >= 1) {
            "halfTurns must be >= 1, got $halfTurns"
        }
    }

    override val clipExternally: Boolean
        get() = false

    override val compositesAllContent: Boolean
        get() = true

    @OptIn(InternalSharedTransitionApi::class)
    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            clipPath(scope.silhouettePath) {
                if (scope.hasTarget) {
                    scope.drawTarget()
                } else if (scope.hasSource) {
                    scope.drawSource()
                }
            }
            return
        }
        val flip = evaluateFlipState(scope.progress, direction, halfTurns)
        val normAngle = normalizeAngleDegrees(axisAngleDegrees)
        val effectiveCameraDistance = computeEffectiveFlipCameraDistance(cameraDistance, pivot, normAngle)
        val axisAlignedY = abs(normAngle) < AXIS_SNAP_EPSILON || abs(normAngle - 180f) < AXIS_SNAP_EPSILON
        val axisAlignedX = abs(normAngle - 90f) < AXIS_SNAP_EPSILON || abs(normAngle - 270f) < AXIS_SNAP_EPSILON
        if (axisAlignedY || axisAlignedX) {
            val angleSign = if (abs(normAngle - 180f) < AXIS_SNAP_EPSILON || abs(normAngle - 270f) < AXIS_SNAP_EPSILON) -1f else 1f
            val signedAngle = flip.angleDegrees * angleSign
            val rect = scope.destRect
            val customPivot = pivot != TransformOrigin.Center
            val pivotPx = if (customPivot) {
                Offset(rect.width * pivot.pivotFractionX, rect.height * pivot.pivotFractionY)
            } else {
                Offset.Unspecified
            }
            scope.withCompositeLayer(
                clipToSilhouette = true,
                configure = {
                    this.cameraDistance = effectiveCameraDistance
                    if (customPivot) {
                        this.pivotOffset = pivotPx
                    }
                    if (axisAlignedY) {
                        rotationY = signedAngle
                        rotationX = 0f
                    } else {
                        rotationX = signedAngle
                        rotationY = 0f
                    }
                    renderEffect = null
                },
            ) { layer ->
                if (flip.showTarget) layer.drawTarget() else layer.drawSource()
            }
        } else {
            scope.invokeObliqueCompositeLayer(
                pivot = pivot,
                preRotateDegrees = axisAngleDegrees,
                clipToSilhouette = true,
                configure = {
                    this.cameraDistance = effectiveCameraDistance
                    rotationX = 0f
                    rotationY = flip.angleDegrees
                    rotationZ = 0f
                    renderEffect = null
                },
            ) { layer ->
                if (flip.showTarget) layer.drawTarget() else layer.drawSource()
            }
        }
    }
}

@Immutable
internal data class WipeTransition(
    val direction: WipeDirection,
) : SharedContentTransition {
    @OptIn(InternalSharedTransitionApi::class)
    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            if (scope.hasTarget) {
                scope.drawTarget()
            } else if (scope.hasSource) {
                scope.drawSource()
            }
            return
        }
        val t = scope.progress.coerceIn(0f, 1f)
        if (t <= 0.001f) {
            scope.drawSource()
            return
        }
        if (t >= 0.999f) {
            scope.drawTarget()
            return
        }
        scope.drawSource()
        if (direction == WipeDirection.CircularReveal) {
            val radius = evaluateCircularRevealRadius(scope.destRect, t)
            val circle = (scope.findScratchProvider()?.scratchTransitionPath?.also { it.reset() } ?: Path()).apply {
                addOval(
                    Rect(
                        left = scope.destRect.center.x - radius,
                        top = scope.destRect.center.y - radius,
                        right = scope.destRect.center.x + radius,
                        bottom = scope.destRect.center.y + radius,
                    ),
                )
            }
            clipPath(circle) {
                scope.drawTarget()
            }
        } else {
            val reveal = evaluateWipeRevealRect(scope.destRect, t, direction, layoutDirection)
            clipRect(
                left = reveal.left,
                top = reveal.top,
                right = reveal.right,
                bottom = reveal.bottom,
            ) {
                scope.drawTarget()
            }
        }
    }
}

@Immutable
internal data class SlideTransition(
    val direction: SlideDirection,
    val parallaxFraction: Float,
    val scrimAlpha: Float,
) : SharedContentTransition {
    init {
        require(parallaxFraction.isFinite() && parallaxFraction in 0f..1f) {
            "parallaxFraction must be finite and in [0, 1], got $parallaxFraction"
        }
        require(scrimAlpha.isFinite() && scrimAlpha in 0f..1f) {
            "scrimAlpha must be finite and in [0, 1], got $scrimAlpha"
        }
    }

    override fun DrawScope.drawContent(scope: SharedContentScope) {
        if (!scope.hasSource || !scope.hasTarget) {
            if (scope.hasTarget) {
                scope.drawTarget()
            } else if (scope.hasSource) {
                scope.drawSource()
            }
            return
        }
        val t = scope.progress.coerceIn(0f, 1f)
        if (t <= 0.001f) {
            scope.drawSource()
            return
        }
        if (t >= 0.999f) {
            scope.drawTarget()
            return
        }
        val rect = scope.destRect
        val state = evaluateSlideState(
            destRect = rect,
            progress = t,
            direction = direction,
            layoutDirection = layoutDirection,
            parallaxFraction = parallaxFraction,
            scrimAlpha = scrimAlpha,
        )
        scope.drawSource(offset = state.sourceOffset)
        if (state.sourceScrimAlpha > 0.001f) {
            drawRect(
                color = Color.Black.copy(alpha = state.sourceScrimAlpha),
                topLeft = rect.topLeft,
                size = rect.size,
            )
        }
        val targetClip = rect.translate(state.targetOffset)
        if (state.edgeShadowAlpha > 0.001f) {
            drawSlideEdgeShadow(
                destRect = rect,
                targetClip = targetClip,
                direction = direction,
                layoutDirection = layoutDirection,
                alpha = state.edgeShadowAlpha,
            )
        }
        clipRect(
            left = targetClip.left,
            top = targetClip.top,
            right = targetClip.right,
            bottom = targetClip.bottom,
        ) {
            scope.drawTarget(offset = state.targetOffset)
        }
    }
}

@Immutable
internal data class SharedFadeAlphas(
    val sourceAlpha: Float,
    val targetAlpha: Float,
)

internal fun evaluateFadeAlphas(
    progress: Float,
    exitStart: Float,
    exitEnd: Float,
    enterStart: Float,
    enterEnd: Float,
): SharedFadeAlphas {
    val exitProgress = normalizedProgress(progress, exitStart, exitEnd)
    val enterProgress = normalizedProgress(progress, enterStart, enterEnd)
    return SharedFadeAlphas(
        sourceAlpha = (1f - exitProgress).coerceIn(0f, 1f),
        targetAlpha = enterProgress.coerceIn(0f, 1f),
    )
}

@Immutable
internal data class SharedScaleDissolveState(
    val sourceAlpha: Float,
    val targetAlpha: Float,
    val sourceScale: Float,
    val targetScale: Float,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateScaleDissolveState(
    progress: Float,
    scale: Float,
    startFraction: Float,
    endFraction: Float,
): SharedScaleDissolveState {
    val u = normalizedProgress(progress, startFraction, endFraction)
    val eased = sharedSmoothstep(u)
    val delta = scale - 1f
    return SharedScaleDissolveState(
        sourceAlpha = (1f - eased * eased).coerceIn(0f, 1f),
        targetAlpha = eased.coerceIn(0f, 1f),
        sourceScale = (1f + delta * eased).coerceAtLeast(0.1f),
        targetScale = (1f + delta * (1f - eased)).coerceAtLeast(0.1f),
    )
}

@Immutable
internal data class SharedDissolveSweep(
    val solidEdge: Offset,
    val transparentEdge: Offset,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateDissolveSweep(
    destRect: Rect,
    startBounds: Rect,
    endBounds: Rect,
    progress: Float,
    featherFraction: Float,
    followTravelDirection: Boolean,
    layoutDirection: LayoutDirection,
): SharedDissolveSweep {
    val eased = sharedSmoothstep(progress)
    val defaultDirX = if (layoutDirection == LayoutDirection.Ltr) 1f else -1f
    val dirX: Float
    val dirY: Float
    if (followTravelDirection) {
        val dx = endBounds.center.x - startBounds.center.x
        val dy = endBounds.center.y - startBounds.center.y
        val dist = hypot(dx, dy)
        if (dist > 1f) {
            dirX = dx / dist
            dirY = dy / dist
        } else {
            dirX = defaultDirX
            dirY = 0f
        }
    } else {
        dirX = defaultDirX
        dirY = 0f
    }
    val halfProj = abs(dirX) * (destRect.width / 2f) + abs(dirY) * (destRect.height / 2f)
    val span = 2f * halfProj
    val feather = (span * featherFraction).coerceAtLeast(1f)
    val front = -halfProj + (span + feather) * eased
    val back = front - feather
    val cx = destRect.center.x
    val cy = destRect.center.y
    return SharedDissolveSweep(
        solidEdge = Offset(cx + dirX * back, cy + dirY * back),
        transparentEdge = Offset(cx + dirX * front, cy + dirY * front),
    )
}

@Immutable
internal data class SharedDipThroughState(
    val sourceAlpha: Float,
    val targetAlpha: Float,
    val veilAlpha: Float,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateDipThroughState(
    progress: Float,
    startFraction: Float,
    endFraction: Float,
    dipAlpha: Float,
): SharedDipThroughState {
    val u = normalizedProgress(progress, startFraction, endFraction)
    val eased = sharedSmoothstep(u)
    val veil = if (u <= 0.001f || u >= 0.999f) {
        0f
    } else {
        dipAlpha * sin(PI * u).toFloat().coerceAtLeast(0f).pow(1.2f)
    }
    return SharedDipThroughState(
        sourceAlpha = (1f - eased).coerceIn(0f, 1f),
        targetAlpha = eased.coerceIn(0f, 1f),
        veilAlpha = veil.coerceIn(0f, 1f),
    )
}

internal fun normalizedProgress(progress: Float, start: Float, end: Float): Float {
    val t = progress.coerceIn(0f, 1f)
    if (end <= start) return if (t >= end) 1f else 0f
    return ((t - start) / (end - start)).coerceIn(0f, 1f)
}

private const val AXIS_SNAP_EPSILON = 1e-3f

internal fun normalizeAngleDegrees(degrees: Float): Float {
    val mod = ((degrees % 360f) + 360f) % 360f
    return if (abs(mod - 360f) < AXIS_SNAP_EPSILON) 0f else mod
}

/** Scales [cameraDistance] for off-center pivots so doubled lever arms do not clip the camera near plane. */
private fun computeEffectiveFlipCameraDistance(
    cameraDistance: Float,
    pivot: TransformOrigin,
    normalizedAxisAngle: Float,
): Float {
    val distX = maxOf(abs(pivot.pivotFractionX), abs(1f - pivot.pivotFractionX))
    val distY = maxOf(abs(pivot.pivotFractionY), abs(1f - pivot.pivotFractionY))
    val lever = when {
        abs(normalizedAxisAngle) < AXIS_SNAP_EPSILON || abs(normalizedAxisAngle - 180f) < AXIS_SNAP_EPSILON -> distX / 0.5f
        abs(normalizedAxisAngle - 90f) < AXIS_SNAP_EPSILON || abs(normalizedAxisAngle - 270f) < AXIS_SNAP_EPSILON -> distY / 0.5f
        else -> maxOf(distX, distY) / 0.5f
    }.coerceAtLeast(1f)
    return cameraDistance * lever
}

@Immutable
internal data class SharedFlipState(
    val angleDegrees: Float,
    val showTarget: Boolean,
)

internal fun evaluateFlipState(
    progress: Float,
    direction: FlipDirection = FlipDirection.Forward,
    halfTurns: Int = 1,
): SharedFlipState {
    val t = progress.coerceIn(0f, 1f)
    val sign = if (direction == FlipDirection.Forward) 1f else -1f
    val totalDeg = t * 180f * halfTurns
    // Fold into [-90, 90] at every edge-on 90° crossing so neither side ever renders mirrored,
    // and swap source -> target once at the edge-on crossing closest to the midpoint.
    val k = floor((totalDeg + 90f) / 180f).toInt().coerceIn(0, halfTurns)
    val localDeg = totalDeg - k * 180f
    val swapK = (halfTurns + 1) / 2
    return SharedFlipState(
        angleDegrees = sign * localDeg,
        showTarget = k >= swapK,
    )
}

internal fun evaluateWipeRevealRect(
    destRect: Rect,
    progress: Float,
    direction: WipeDirection,
    layoutDirection: LayoutDirection,
): Rect {
    val t = progress.coerceIn(0f, 1f)
    val leftToRight = when (direction) {
        WipeDirection.StartToEnd -> layoutDirection == LayoutDirection.Ltr
        WipeDirection.EndToStart -> layoutDirection == LayoutDirection.Rtl
        else -> true
    }
    return when (direction) {
        WipeDirection.StartToEnd, WipeDirection.EndToStart -> {
            val w = destRect.width * t
            if (leftToRight) {
                Rect(destRect.left, destRect.top, destRect.left + w, destRect.bottom)
            } else {
                Rect(destRect.right - w, destRect.top, destRect.right, destRect.bottom)
            }
        }

        WipeDirection.TopToBottom -> {
            Rect(destRect.left, destRect.top, destRect.right, destRect.top + destRect.height * t)
        }

        WipeDirection.BottomToTop -> {
            Rect(destRect.left, destRect.bottom - destRect.height * t, destRect.right, destRect.bottom)
        }

        WipeDirection.CircularReveal -> destRect
    }
}

internal fun evaluateCircularRevealRadius(destRect: Rect, progress: Float): Float {
    val t = progress.coerceIn(0f, 1f)
    val maxRadius = hypot(destRect.width / 2f, destRect.height / 2f)
    return maxRadius * t
}

private fun DrawScope.drawSlideEdgeShadow(
    destRect: Rect,
    targetClip: Rect,
    direction: SlideDirection,
    layoutDirection: LayoutDirection,
    alpha: Float,
) {
    val maxShadowPx = 16.dp.toPx()
    val dark = Color.Black.copy(alpha = alpha)
    val clear = Color.Transparent
    val horizontalFromRight = when (direction) {
        SlideDirection.EndToStart -> layoutDirection == LayoutDirection.Ltr
        SlideDirection.StartToEnd -> layoutDirection == LayoutDirection.Rtl
        else -> false
    }
    when (direction) {
        SlideDirection.EndToStart, SlideDirection.StartToEnd -> {
            val shadowW = minOf(maxShadowPx, destRect.width * 0.14f)
            if (shadowW <= 0.5f) return
            if (horizontalFromRight) {
                val left = targetClip.left - shadowW
                drawRect(
                    brush = Brush.horizontalGradient(listOf(clear, dark), startX = left, endX = targetClip.left),
                    topLeft = Offset(left, destRect.top),
                    size = Size(shadowW, destRect.height),
                )
            } else {
                val right = targetClip.right + shadowW
                drawRect(
                    brush = Brush.horizontalGradient(listOf(dark, clear), startX = targetClip.right, endX = right),
                    topLeft = Offset(targetClip.right, destRect.top),
                    size = Size(shadowW, destRect.height),
                )
            }
        }

        SlideDirection.BottomToTop -> {
            val shadowH = minOf(maxShadowPx, destRect.height * 0.14f)
            if (shadowH <= 0.5f) return
            val top = targetClip.top - shadowH
            drawRect(
                brush = Brush.verticalGradient(listOf(clear, dark), startY = top, endY = targetClip.top),
                topLeft = Offset(destRect.left, top),
                size = Size(destRect.width, shadowH),
            )
        }

        SlideDirection.TopToBottom -> {
            val shadowH = minOf(maxShadowPx, destRect.height * 0.14f)
            if (shadowH <= 0.5f) return
            val bottom = targetClip.bottom + shadowH
            drawRect(
                brush = Brush.verticalGradient(listOf(dark, clear), startY = targetClip.bottom, endY = bottom),
                topLeft = Offset(destRect.left, targetClip.bottom),
                size = Size(destRect.width, shadowH),
            )
        }
    }
}

@Immutable
internal data class SharedSlideState(
    val sourceOffset: Offset,
    val targetOffset: Offset,
    val easedProgress: Float,
    val sourceScrimAlpha: Float,
    val edgeShadowAlpha: Float,
)

@OptIn(InternalSharedTransitionApi::class)
internal fun evaluateSlideState(
    destRect: Rect,
    progress: Float,
    direction: SlideDirection,
    layoutDirection: LayoutDirection,
    parallaxFraction: Float = 0.28f,
    scrimAlpha: Float = 0.22f,
): SharedSlideState {
    val eased = sharedSmoothstep(progress)
    val w = destRect.width
    val h = destRect.height
    val sourceOffset: Offset
    val targetOffset: Offset
    when (direction) {
        SlideDirection.EndToStart -> {
            val sign = if (layoutDirection == LayoutDirection.Ltr) 1f else -1f
            sourceOffset = Offset(-sign * w * parallaxFraction * eased, 0f)
            targetOffset = Offset(sign * w * (1f - eased), 0f)
        }

        SlideDirection.StartToEnd -> {
            val sign = if (layoutDirection == LayoutDirection.Ltr) 1f else -1f
            sourceOffset = Offset(sign * w * parallaxFraction * eased, 0f)
            targetOffset = Offset(-sign * w * (1f - eased), 0f)
        }

        SlideDirection.BottomToTop -> {
            sourceOffset = Offset(0f, -h * parallaxFraction * eased)
            targetOffset = Offset(0f, h * (1f - eased))
        }

        SlideDirection.TopToBottom -> {
            sourceOffset = Offset(0f, h * parallaxFraction * eased)
            targetOffset = Offset(0f, -h * (1f - eased))
        }
    }
    val edgeShadowAlpha = 0.18f * sin(PI * eased).toFloat().coerceAtLeast(0f)
    return SharedSlideState(
        sourceOffset = sourceOffset,
        targetOffset = targetOffset,
        easedProgress = eased,
        sourceScrimAlpha = (scrimAlpha * eased).coerceIn(0f, 1f),
        edgeShadowAlpha = edgeShadowAlpha,
    )
}
