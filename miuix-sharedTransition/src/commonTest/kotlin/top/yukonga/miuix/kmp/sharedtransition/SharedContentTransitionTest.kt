// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SharedContentTransitionTest {

    @Test
    fun flipRotatesMonotonicallyAndSwapsAtMidpoint() {
        val start = evaluateFlipState(0f)
        assertEquals(0f, start.angleDegrees)
        assertFalse(start.showTarget)

        val quarter = evaluateFlipState(0.25f)
        assertEquals(45f, quarter.angleDegrees, absoluteTolerance = 1e-4f)
        assertFalse(quarter.showTarget)

        val mid = evaluateFlipState(0.5f)
        assertEquals(-90f, mid.angleDegrees, absoluteTolerance = 1e-4f)
        assertTrue(mid.showTarget)

        val threeQuarter = evaluateFlipState(0.75f)
        assertEquals(-45f, threeQuarter.angleDegrees, absoluteTolerance = 1e-4f)
        assertTrue(threeQuarter.showTarget)

        val end = evaluateFlipState(1f)
        assertEquals(0f, end.angleDegrees, absoluteTolerance = 1e-4f)
        assertTrue(end.showTarget)
    }

    @Test
    fun wipeRespectsLayoutDirectionAndCircularRevealCoversCorners() {
        val rect = Rect(10f, 20f, 110f, 120f)

        val ltrStartToEnd = evaluateWipeRevealRect(rect, 0.5f, SharedContentTransition.WipeDirection.StartToEnd, LayoutDirection.Ltr)
        assertEquals(Rect(10f, 20f, 60f, 120f), ltrStartToEnd)

        val rtlStartToEnd = evaluateWipeRevealRect(rect, 0.5f, SharedContentTransition.WipeDirection.StartToEnd, LayoutDirection.Rtl)
        assertEquals(Rect(60f, 20f, 110f, 120f), rtlStartToEnd)

        val topToBottom = evaluateWipeRevealRect(rect, 0.4f, SharedContentTransition.WipeDirection.TopToBottom, LayoutDirection.Ltr)
        assertEquals(Rect(10f, 20f, 110f, 60f), topToBottom)

        val radiusFull = evaluateCircularRevealRadius(rect, 1f)
        assertTrue(radiusFull > 70f)
        assertEquals(0f, evaluateCircularRevealRadius(rect, 0f))
    }

    @Test
    fun slideUsesSymmetricSmoothstepParallaxAndRespectsDirection() {
        val rect = Rect(0f, 0f, 200f, 100f)

        val midLtr = evaluateSlideState(rect, 0.5f, SharedContentTransition.SlideDirection.EndToStart, LayoutDirection.Ltr)
        assertEquals(0.5f, midLtr.easedProgress, absoluteTolerance = 1e-4f)
        assertEquals(-28f, midLtr.sourceOffset.x, absoluteTolerance = 1e-4f)
        assertEquals(100f, midLtr.targetOffset.x, absoluteTolerance = 1e-4f)
        assertTrue(midLtr.sourceScrimAlpha > 0f && midLtr.edgeShadowAlpha > 0f)

        // Symmetric easing: push at 0.25 mirrors pop at 0.75.
        val q1 = evaluateSlideState(rect, 0.25f, SharedContentTransition.SlideDirection.EndToStart, LayoutDirection.Ltr)
        val q3 = evaluateSlideState(rect, 0.75f, SharedContentTransition.SlideDirection.EndToStart, LayoutDirection.Ltr)
        assertEquals(1f, q1.easedProgress + q3.easedProgress, absoluteTolerance = 1e-4f)

        val rtl = evaluateSlideState(rect, 0.5f, SharedContentTransition.SlideDirection.EndToStart, LayoutDirection.Rtl)
        assertEquals(28f, rtl.sourceOffset.x, absoluteTolerance = 1e-4f)
        assertEquals(-100f, rtl.targetOffset.x, absoluteTolerance = 1e-4f)

        // parallaxFraction = 1f keeps source and target contiguous edge-to-edge.
        val contiguous = evaluateSlideState(
            rect,
            0.4f,
            SharedContentTransition.SlideDirection.BottomToTop,
            LayoutDirection.Ltr,
            parallaxFraction = 1f,
            scrimAlpha = 0f,
        )
        assertEquals(100f, contiguous.targetOffset.y - contiguous.sourceOffset.y, absoluteTolerance = 1e-4f)
        assertEquals(0f, contiguous.sourceScrimAlpha)
    }

    @Test
    fun blurMorphRadiiZeroAtEndpointsAndBiasAlongTravelAxis() {
        val start = Rect(0f, 100f, 100f, 200f)
        val horizontalEnd = Rect(300f, 100f, 400f, 200f)

        val atZero = evaluateBlurMorphRadii(0f, 20f, start, horizontalEnd, directional = true)
        assertEquals(0f, atZero.radiusX)
        assertEquals(0f, atZero.radiusY)

        val atOne = evaluateBlurMorphRadii(1f, 20f, start, horizontalEnd, directional = true)
        assertEquals(0f, atOne.radiusX)
        assertEquals(0f, atOne.radiusY)

        val midDirectional = evaluateBlurMorphRadii(0.5f, 20f, start, horizontalEnd, directional = true)
        assertTrue(midDirectional.radiusX > midDirectional.radiusY * 3f)

        val midIsotropic = evaluateBlurMorphRadii(0.5f, 20f, start, horizontalEnd, directional = false)
        assertTrue(abs(midIsotropic.radiusX - midIsotropic.radiusY) < 1e-4f)
        assertEquals(20f, midIsotropic.radiusX, absoluteTolerance = 1e-3f)
    }

    @Test
    fun scaleDissolveDissolveAndDipThroughBehaveMonotonically() {
        val sdStart = evaluateScaleDissolveState(0f, 1.05f, 0f, 0.85f)
        assertEquals(1f, sdStart.sourceAlpha)
        assertEquals(0f, sdStart.targetAlpha)
        assertEquals(1f, sdStart.sourceScale)
        assertEquals(1.05f, sdStart.targetScale, absoluteTolerance = 1e-4f)

        val sdEnd = evaluateScaleDissolveState(1f, 1.05f, 0f, 0.85f)
        assertEquals(0f, sdEnd.sourceAlpha)
        assertEquals(1f, sdEnd.targetAlpha)
        assertEquals(1.05f, sdEnd.sourceScale, absoluteTolerance = 1e-4f)
        assertEquals(1f, sdEnd.targetScale, absoluteTolerance = 1e-4f)

        val rect = Rect(0f, 0f, 200f, 100f)
        val startBounds = Rect(0f, 0f, 80f, 80f)
        val endBounds = Rect(200f, 0f, 360f, 80f)
        val sweepStart = evaluateDissolveSweep(rect, startBounds, endBounds, 0f, 0.5f, true, LayoutDirection.Ltr)
        val sweepEnd = evaluateDissolveSweep(rect, startBounds, endBounds, 1f, 0.5f, true, LayoutDirection.Ltr)
        assertEquals(0f, sweepStart.transparentEdge.x, absoluteTolerance = 1e-3f)
        assertEquals(200f, sweepEnd.solidEdge.x, absoluteTolerance = 1e-3f)

        val dipStart = evaluateDipThroughState(0f, 0.1f, 0.9f, 0.42f)
        val dipMid = evaluateDipThroughState(0.5f, 0.1f, 0.9f, 0.42f)
        val dipEnd = evaluateDipThroughState(1f, 0.1f, 0.9f, 0.42f)
        assertEquals(0f, dipStart.veilAlpha)
        assertEquals(0.42f, dipMid.veilAlpha, absoluteTolerance = 1e-3f)
        assertEquals(0f, dipEnd.veilAlpha)
    }

    @Test
    fun specDefaultsToCrossfadeAndRejectsInvalidStrategyParameters() {
        assertEquals(SharedContentTransition.Crossfade, SharedElementSpec.Default.contentTransition)
        assertEquals(SharedContentTransition.Skip, SharedElementSpec(contentTransition = SharedContentTransition.Skip).contentTransition)
        assertTrue(SharedContentTransition.Skip.skipsTargetCapture)
        assertTrue(SharedContentTransition.Skip.withBlur(12.dp).skipsTargetCapture)
        assertFalse(SharedContentTransition.Crossfade.skipsTargetCapture)

        // SharedBoundsSpec forces Skip (including decorated chains) back to Fade.
        assertSame(
            SharedContentTransition.Fade,
            SharedBoundsSpec(contentTransition = SharedContentTransition.Skip).contentTransition,
        )
        assertEquals(SharedBoundsSpec.Default, SharedBoundsSpec(contentTransition = SharedContentTransition.Skip))
        assertSame(
            SharedContentTransition.Fade,
            SharedBoundsSpec.ContainerTransform.copy(contentTransition = SharedContentTransition.Skip).contentTransition,
        )
        assertEquals(
            SharedContentTransition.Fade.withBlur(12.dp),
            SharedBoundsSpec(contentTransition = SharedContentTransition.Skip.withBlur(12.dp)).contentTransition,
        )
        val effectProvider: androidx.compose.ui.graphics.drawscope.DrawScope.(SharedContentScope) -> androidx.compose.ui.graphics.RenderEffect? = {
            null
        }
        assertEquals(
            SharedContentTransition.Fade.withRenderEffect(effectProvider),
            SharedBoundsSpec(contentTransition = SharedContentTransition.Skip.withRenderEffect(effectProvider)).contentTransition,
        )

        val custom = SharedContentTransition.scaleDissolve()
        assertEquals(custom, SharedElementSpec(contentTransition = custom).contentTransition)

        assertFailsWith<IllegalArgumentException> { SharedContentTransition.crossfade(-0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.crossfade(0.8f, 0.3f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.slide().withBlur(maxRadius = Float.NaN.dp) }
        assertSame(SharedContentTransition.Crossfade, SharedContentTransition.crossfade(0f, 0.25f))
        assertSame(SharedContentTransition.Fade, SharedContentTransition.fade())
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(exitStart = 0.7f, exitEnd = 0.3f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(enterStart = 0.8f, enterEnd = 0.2f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(exitStart = -0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(enterEnd = 1.1f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(exitStart = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.scaleDissolve(startFraction = 0.8f, endFraction = 0.2f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.scaleDissolve(scale = 2.5f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.dissolve(featherFraction = 0.01f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.dipThrough(dipAlpha = 1.5f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.dipThrough(startFraction = 0.7f, endFraction = 0.3f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.flip(cameraDistance = 0f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.flip(halfTurns = 0) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.flip(axisAngleDegrees = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.flip(pivot = TransformOrigin(Float.NaN, 0.5f)) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.Crossfade.withRotate(quarterTurns = 0) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.Crossfade.withRotate(quarterTurns = -1) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.Crossfade.withEasing(startFraction = 0.8f, endFraction = 0.2f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.Crossfade.withEasing(startFraction = -0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.slide(parallaxFraction = 1.2f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.slide(scrimAlpha = -0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.slide().withBlur(maxRadius = (-2).dp) }

        // Decorators preserve inner clipExternally and SharedBoundsSpec Skip->Fade semantics.
        assertTrue(SharedContentTransition.slide().withBlur(12.dp).clipExternally)
        assertTrue(SharedContentTransition.slide().withEasing(FastOutSlowInEasing).clipExternally)
        assertFalse(SharedContentTransition.flip().withBlur(12.dp).clipExternally)
        assertFalse(SharedContentTransition.flip().withRenderEffect { null }.clipExternally)
        assertFalse(SharedContentTransition.flip().withEasing(FastOutSlowInEasing).clipExternally)
        assertFalse(SharedContentTransition.Crossfade.withRotate().clipExternally)
        assertFalse(SharedContentTransition.Crossfade.withRotate().withBlur(12.dp).clipExternally)
        assertFalse(SharedContentTransition.Crossfade.withRotate().withEasing(FastOutSlowInEasing).clipExternally)
        assertFalse(SharedContentTransition.flip().withRotate().clipExternally)
        assertEquals(
            SharedContentTransition.Fade.withRotate(),
            SharedBoundsSpec(contentTransition = SharedContentTransition.Skip.withRotate()).contentTransition,
        )
        assertEquals(
            SharedContentTransition.Fade.withEasing(FastOutSlowInEasing),
            SharedBoundsSpec(contentTransition = SharedContentTransition.Skip.withEasing(FastOutSlowInEasing)).contentTransition,
        )
        assertEquals(
            SharedContentTransition.flip(SharedContentTransition.FlipAxis.Horizontal),
            SharedContentTransition.flip(axisAngleDegrees = 0f),
        )
        assertEquals(
            SharedContentTransition.flip(SharedContentTransition.FlipAxis.Vertical),
            SharedContentTransition.flip(axisAngleDegrees = 90f),
        )
    }

    @Test
    fun flipSupportsDirectionMultiHalfTurnsAndNeverMirrors() {
        val revQuarter = evaluateFlipState(0.25f, SharedContentTransition.FlipDirection.Reverse, halfTurns = 1)
        assertEquals(-45f, revQuarter.angleDegrees, absoluteTolerance = 1e-4f)
        assertFalse(revQuarter.showTarget)
        val revThreeQuarter = evaluateFlipState(0.75f, SharedContentTransition.FlipDirection.Reverse, halfTurns = 1)
        assertEquals(45f, revThreeQuarter.angleDegrees, absoluteTolerance = 1e-4f)
        assertTrue(revThreeQuarter.showTarget)

        // 2 half-turns (360°): folds into [-90, 90], swaps once at edge-on (t=0.25), ends upright at 0°.
        var swaps = 0
        var prevTarget = false
        for (i in 0..100) {
            val state = evaluateFlipState(i / 100f, SharedContentTransition.FlipDirection.Forward, halfTurns = 2)
            assertTrue(state.angleDegrees in -90f..90f, "Angle must stay in [-90, 90], got ${state.angleDegrees}")
            if (i > 0 && state.showTarget != prevTarget) swaps++
            prevTarget = state.showTarget
        }
        assertEquals(1, swaps)
        assertEquals(0f, evaluateFlipState(0f, halfTurns = 2).angleDegrees, absoluteTolerance = 1e-4f)
        assertFalse(evaluateFlipState(0f, halfTurns = 2).showTarget)
        assertEquals(0f, evaluateFlipState(1f, halfTurns = 2).angleDegrees, absoluteTolerance = 1e-4f)
        assertTrue(evaluateFlipState(1f, halfTurns = 2).showTarget)

        // 3 half-turns (540°): swaps once at exact midpoint t=0.5.
        assertFalse(evaluateFlipState(0.49f, halfTurns = 3).showTarget)
        assertTrue(evaluateFlipState(0.51f, halfTurns = 3).showTarget)
        assertEquals(0f, evaluateFlipState(1f, halfTurns = 3).angleDegrees, absoluteTolerance = 1e-4f)
    }

    @Test
    fun easingDecoratorRemapsSubRangeAndCurve() {
        val ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)
        assertEquals(0f, evaluateEasedProgress(0.1f, ease, startFraction = 0.2f, endFraction = 0.8f))
        assertEquals(1f, evaluateEasedProgress(0.9f, ease, startFraction = 0.2f, endFraction = 0.8f))
        val mid = evaluateEasedProgress(0.5f, ease, startFraction = 0.2f, endFraction = 0.8f)
        assertEquals(ease.transform(0.5f), mid, absoluteTolerance = 1e-4f)
        assertTrue(mid > 0.5f)
    }

    @OptIn(InternalSharedTransitionApi::class)
    @Test
    fun rotateDecoratorEvaluatesMultiQuarterTurnsTransposedRectAndComposition() {
        val cwStart = evaluateRotateState(0f, SharedContentTransition.RotateDirection.Clockwise, quarterTurns = 1)
        assertEquals(0f, cwStart.angleDegrees)
        assertEquals(270f, cwStart.targetPreRotationDegrees)
        assertTrue(cwStart.swapTargetDimensions)

        val cwMid = evaluateRotateState(0.5f, SharedContentTransition.RotateDirection.Clockwise, quarterTurns = 1)
        assertEquals(45f, cwMid.angleDegrees, absoluteTolerance = 1e-4f)

        val cwEnd = evaluateRotateState(1f, SharedContentTransition.RotateDirection.Clockwise, quarterTurns = 1)
        assertEquals(90f, cwEnd.angleDegrees)

        val ccwEnd = evaluateRotateState(1f, SharedContentTransition.RotateDirection.CounterClockwise, quarterTurns = 1)
        assertEquals(-90f, ccwEnd.angleDegrees)
        assertEquals(90f, ccwEnd.targetPreRotationDegrees)
        assertTrue(ccwEnd.swapTargetDimensions)

        // Even quarter turns (180° / 360°) do not transpose dimensions.
        val halfSpin = evaluateRotateState(1f, SharedContentTransition.RotateDirection.Clockwise, quarterTurns = 2)
        assertEquals(180f, halfSpin.angleDegrees)
        assertEquals(180f, halfSpin.targetPreRotationDegrees)
        assertFalse(halfSpin.swapTargetDimensions)

        val fullSpin = evaluateRotateState(1f, SharedContentTransition.RotateDirection.Clockwise, quarterTurns = 4)
        assertEquals(360f, fullSpin.angleDegrees)
        assertEquals(0f, fullSpin.targetPreRotationDegrees)
        assertFalse(fullSpin.swapTargetDimensions)

        // Portrait 100x200 rotating 90° into landscape 200x100 keeps pre-rotation 100x200 dimensions throughout.
        val destCenter = Rect(100f, 150f, 300f, 250f) // center = (200, 200)
        val transposed = computeQuarterTurnCardRect(
            destRect = destCenter,
            startSize = Size(100f, 200f),
            endSize = Size(200f, 100f),
            progress = 1f,
        )
        assertEquals(100f, transposed.width, absoluteTolerance = 1e-4f)
        assertEquals(200f, transposed.height, absoluteTolerance = 1e-4f)
        assertEquals(destCenter.center.x, transposed.center.x, absoluteTolerance = 1e-4f)
        assertEquals(destCenter.center.y, transposed.center.y, absoluteTolerance = 1e-4f)

        assertTrue(SharedContentTransition.Crossfade.withRotate(SharedContentTransition.RotateDirection.Clockwise, 1).requiresTransposedBounds())
        assertFalse(SharedContentTransition.Crossfade.withRotate(SharedContentTransition.RotateDirection.Clockwise, 2).requiresTransposedBounds())
        assertTrue(SharedContentTransition.flip().withRotate(SharedContentTransition.RotateDirection.CounterClockwise, 3).withBlur(12.dp).requiresTransposedBounds())
        assertTrue(SharedContentTransition.Crossfade.withRotate().withEasing(FastOutSlowInEasing).requiresTransposedBounds())
        assertFalse(
            SharedContentTransition.Crossfade
                .withRotate(SharedContentTransition.RotateDirection.Clockwise, 1)
                .withRotate(SharedContentTransition.RotateDirection.Clockwise, 1)
                .requiresTransposedBounds(),
        )
        assertFalse(SharedContentTransition.flip().requiresTransposedBounds())
    }

    @Test
    fun transformAndSpecCopyPreservesUnmodifiedFields() {
        val strategy = SharedContentTransition.crossfade(0.25f, 0.75f)
        // Explicit copy() methods on Transform and Specs preserve unmodified fields and value equality.
        val baseTransform = SharedBoundsTransform(arcBias = 0.3f, startFraction = 0.1f, endFraction = 0.9f)
        assertEquals(baseTransform, baseTransform.copy())
        assertNotEquals(baseTransform, baseTransform.copy(arcBias = -0.3f))

        val baseElementSpec = SharedElementSpec(
            scaleMode = SharedElementScaleMode.Fit,
            contentTransition = strategy,
            boundsTransform = baseTransform,
        )
        assertEquals(baseElementSpec, baseElementSpec.copy())
        assertEquals(SharedElementScaleMode.Warp, baseElementSpec.copy(scaleMode = SharedElementScaleMode.Warp).scaleMode)
        assertEquals(strategy, baseElementSpec.copy(scaleMode = SharedElementScaleMode.Warp).contentTransition)

        val baseBoundsSpec = SharedBoundsSpec(
            resizeMode = SharedBoundsResizeMode.scaleToBounds(ContentScale.Fit, Alignment.TopStart),
            contentTransition = strategy,
            boundsTransform = baseTransform,
        )
        assertEquals(baseBoundsSpec, baseBoundsSpec.copy())
        assertEquals(
            SharedBoundsResizeMode.RemeasureToBounds,
            baseBoundsSpec.copy(resizeMode = SharedBoundsResizeMode.RemeasureToBounds).resizeMode,
        )
    }

    @Test
    fun customTransitionPropertiesPropagateThroughDecorators() {
        val defaultCustom = SharedContentTransition { scope -> scope.drawSource() }
        assertTrue(defaultCustom.requiresTargetLayer)
        assertFalse(defaultCustom.compositesAllContent)
        assertFalse(defaultCustom.skipsTargetCapture)

        val singleLayerCustom = object : SharedContentTransition {
            override val clipExternally: Boolean get() = false
            override val requiresTargetLayer: Boolean get() = false
            override val compositesAllContent: Boolean get() = true

            override fun androidx.compose.ui.graphics.drawscope.DrawScope.drawContent(scope: SharedContentScope) {
                scope.withCompositeLayer(outsetPx = 12f, configure = {}) { it.drawSource() }
            }
        }
        assertFalse(singleLayerCustom.requiresTargetLayer)
        assertTrue(singleLayerCustom.skipsTargetCapture)
        assertTrue(singleLayerCustom.compositesAllContent)
        assertFalse(SharedContentTransition.Skip.requiresTargetLayer)
        assertTrue(SharedContentTransition.flip().compositesAllContent)

        // requiresTargetLayer propagates across all decorators; compositesAllContent propagates
        // across Easing/Rotate but resets on Blur/RenderEffect so stacked effects never collide.
        val eased = singleLayerCustom.withEasing(FastOutSlowInEasing)
        assertFalse(eased.requiresTargetLayer)
        assertTrue(eased.skipsTargetCapture)
        assertTrue(eased.compositesAllContent)

        val rotated = singleLayerCustom.withRotate()
        assertFalse(rotated.requiresTargetLayer)
        assertTrue(rotated.compositesAllContent)

        val blurred = singleLayerCustom.withBlur(12.dp)
        assertFalse(blurred.requiresTargetLayer)
        assertTrue(blurred.skipsTargetCapture)
        assertFalse(blurred.compositesAllContent)

        val effected = singleLayerCustom.withRenderEffect { null }
        assertFalse(effected.requiresTargetLayer)
        assertFalse(effected.compositesAllContent)
    }
}
