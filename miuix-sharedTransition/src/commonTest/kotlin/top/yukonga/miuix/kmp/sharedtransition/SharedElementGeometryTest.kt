// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Easing
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.sharedtransition.internal.CornerRadiiResolution
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.exceedsHalfMinDimension
import top.yukonga.miuix.kmp.sharedtransition.internal.extractInterpolatableCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveCornerExtension
import top.yukonga.miuix.kmp.sharedtransition.internal.resolveInterpolatedCornerRadiiPx
import top.yukonga.miuix.kmp.sharedtransition.internal.sharedExpandProgress
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedElementGeometryTest {
    @Test
    fun transformRejectsOutOfRangeOrNonFiniteParameters() {
        assertFailsWith<IllegalArgumentException> { SharedBoundsTransform(arcBias = 1.1f) }
        assertFailsWith<IllegalArgumentException> { SharedBoundsTransform(arcBias = -1.1f) }
        assertFailsWith<IllegalArgumentException> { SharedBoundsTransform(arcBias = Float.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { SharedBoundsTransform(startFraction = 0.8f, endFraction = 0.2f) }
    }

    @Test
    fun evaluateFrameMatchesExactStartAndEndEndpoints() {
        val start = Rect(24f, 420f, 144f, 600f)
        val end = Rect(0f, 0f, 400f, 300f)

        val atStart = evaluateSharedElementFrame(start, end, 0f, SharedBoundsTransform.Default)
        assertRectNear(start, atStart.bounds)
        assertEquals(0f, atStart.sizeFraction)

        val atEnd = evaluateSharedElementFrame(start, end, 1f, SharedBoundsTransform.Default)
        assertRectNear(end, atEnd.bounds)
        assertEquals(1f, atEnd.sizeFraction)
    }

    @Test
    fun positiveArcBiasBowsTrajectoryMonotonicallyAndRemainsReversible() {
        val start = Rect(24f, 500f, 124f, 650f)
        val end = Rect(0f, 40f, 400f, 340f)
        val transform = SharedBoundsTransform(arcBias = 0.36f)

        var prevSize = -1f
        for (step in 0..100) {
            val p = step / 100f
            val frame = evaluateSharedElementFrame(start, end, p, transform)
            val linear = evaluateSharedElementFrame(start, end, p, SharedBoundsTransform.Default)
            assertTrue(frame.sizeFraction >= prevSize - 1e-6f, "sizeFraction regressed at p=$p")
            if (p in 0.15f..0.85f) {
                assertTrue(frame.bounds.center != linear.bounds.center, "arcBias should bow center off straight path at p=$p")
            }
            prevSize = frame.sizeFraction
        }
    }

    @Test
    fun driverEndpointResidualHoldsExactStartAndEndBounds() {
        val start = Rect(16f, 520f, 136f, 700f)
        val end = Rect(0f, 0f, 400f, 400f)

        val atStart = evaluateSharedElementFrame(start, end, 0f, SharedBoundsTransform.Default)
        val nearStart = evaluateSharedElementFrame(start, end, 0.002f, SharedBoundsTransform.Default)
        assertEquals(atStart, nearStart)

        val atEnd = evaluateSharedElementFrame(start, end, 1f, SharedBoundsTransform.Default)
        val nearEnd = evaluateSharedElementFrame(start, end, 0.998f, SharedBoundsTransform.Default)
        assertEquals(atEnd, nearEnd)
    }

    @Test
    fun offsetEqualSizeTranslationPreservesSizeAndLeadsHorizontally() {
        val start = Rect(20f, 400f, 120f, 500f)
        val end = Rect(260f, 100f, 360f, 200f)

        var prevLeft = start.left
        var prevTop = start.top
        for (step in 0..40) {
            val p = step / 40f
            val frame = evaluateSharedElementFrame(start, end, p, SharedBoundsTransform.Default)
            assertFloatNear(100f, frame.bounds.width, tolerance = 0.05f)
            assertFloatNear(100f, frame.bounds.height, tolerance = 0.05f)
            assertTrue(frame.bounds.left >= prevLeft - 1e-4f, "left regressed at p=$p")
            assertTrue(frame.bounds.top <= prevTop + 1e-4f, "top regressed at p=$p")
            if (p in 0.15f..0.85f) {
                val xFrac = (frame.bounds.left - start.left) / (end.left - start.left)
                val yFrac = (frame.bounds.top - start.top) / (end.top - start.top)
                assertTrue(xFrac > yFrac, "Horizontal progress should lead vertical progress at p=$p")
            }
            prevLeft = frame.bounds.left
            prevTop = frame.bounds.top
        }
    }

    @Test
    fun positiveArcBiasBowsPerpendicularToFlightVectorAndReturnsToExactEndpoints() {
        val start = Rect(20f, 220f, 68f, 268f)
        val end = Rect(28f, 110f, 372f, 304f)
        val straight = evaluateSharedElementFrame(start, end, 0.5f, SharedBoundsTransform.Default)
        val curvedTransform = SharedBoundsTransform(arcBias = 0.85f)
        val curved = evaluateSharedElementFrame(start, end, 0.5f, curvedTransform)

        assertTrue(curved.bounds.center.y > straight.bounds.center.y + 40f, "Expected visible downward lateral bow at mid-flight")
        assertRectNear(start, evaluateSharedElementFrame(start, end, 0f, curvedTransform).bounds)
        assertRectNear(end, evaluateSharedElementFrame(start, end, 1f, curvedTransform).bounds)
    }

    @Test
    fun shrinkingBoundsStayMonotonicAndNeverOvershoot() {
        val start = Rect(0f, 0f, 400f, 360f)
        val end = Rect(220f, 520f, 340f, 640f)

        var prevWidth = start.width
        var prevHeight = start.height
        for (step in 0..40) {
            val p = step / 40f
            val frame = evaluateSharedElementFrame(start, end, p, SharedBoundsTransform.Default)
            assertTrue(frame.bounds.width <= prevWidth + 1e-4f, "width grew while shrinking at p=$p")
            assertTrue(frame.bounds.height <= prevHeight + 1e-4f, "height grew while shrinking at p=$p")
            assertTrue(frame.bounds.left in start.left - 1e-3f..end.left + 1e-3f)
            assertTrue(frame.bounds.right in end.right - 1e-3f..start.right + 1e-3f)
            assertTrue(frame.bounds.top in start.top - 1e-3f..end.top + 1e-3f)
            assertTrue(frame.bounds.bottom in start.bottom - 1e-3f..end.bottom + 1e-3f)
            prevWidth = frame.bounds.width
            prevHeight = frame.bounds.height
        }
    }

    @Test
    fun heterogeneousCircleToRectInterpolatesFromEndpointSizesWithoutOvershoot() {
        val startOut = FloatArray(4)
        val endOut = FloatArray(4)
        val out = FloatArray(4)
        val density = Density(1f)

        val resolution = resolveInterpolatedCornerRadiiPx(
            startShape = CircleShape,
            endShape = RectangleShape,
            startSize = Size(48f, 48f),
            endSize = Size(1080f, 2400f),
            boundsSize = Size(900f, 1200f),
            sizeFraction = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
            startOut = startOut,
            endOut = endOut,
            out = out,
        )
        assertEquals(CornerRadiiResolution.Both, resolution)
        for (i in 0..3) {
            assertFloatNear(12f, out[i], tolerance = 1e-3f)
        }

        val toCircle = resolveInterpolatedCornerRadiiPx(
            startShape = RoundedCornerShape(16.dp),
            endShape = CircleShape,
            startSize = Size(200f, 100f),
            endSize = Size(48f, 48f),
            boundsSize = Size(124f, 74f),
            sizeFraction = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = density,
            startOut = startOut,
            endOut = endOut,
            out = out,
        )
        assertEquals(CornerRadiiResolution.Both, toCircle)
        for (i in 0..3) {
            assertFloatNear(20f, out[i], tolerance = 1e-3f)
        }
    }

    @Test
    fun homogeneousCircleToCircleTracksLiveBoundsSize() {
        val startOut = FloatArray(4)
        val endOut = FloatArray(4)
        val out = FloatArray(4)

        val resolution = resolveInterpolatedCornerRadiiPx(
            startShape = CircleShape,
            endShape = CircleShape,
            startSize = Size(48f, 48f),
            endSize = Size(200f, 200f),
            boundsSize = Size(160f, 120f),
            sizeFraction = 0.5f,
            layoutDirection = LayoutDirection.Ltr,
            density = Density(1f),
            startOut = startOut,
            endOut = endOut,
            out = out,
        )
        assertEquals(CornerRadiiResolution.Both, resolution)
        for (i in 0..3) {
            assertFloatNear(60f, out[i], tolerance = 1e-3f)
        }
    }

    @OptIn(InternalSharedTransitionApi::class)
    @Test
    fun cornerExtractionHandlesZeroSizeFullPercentShapesAndNanProgress() {
        val density = Density(1f)
        val out = FloatArray(4)

        assertTrue(extractInterpolatableCornerRadiiPx(RoundedCornerShape(24.dp), Size.Zero, LayoutDirection.Ltr, density, out))
        for (i in 0..3) {
            assertEquals(0f, out[i])
        }

        // Asymmetric single-corner 100dp on 100x100 must keep 100px instead of clamping to 50px.
        val singleLarge = RoundedCornerShape(topStart = 100.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
        assertTrue(extractInterpolatableCornerRadiiPx(singleLarge, Size(100f, 100f), LayoutDirection.Ltr, density, out))
        assertFloatNear(100f, out[0], tolerance = 1e-3f)
        assertFloatNear(0f, out[1], tolerance = 1e-3f)

        // Tall rect (100x200) with 100% corners normalizes against minDimension -> 50px per corner.
        val tallDualLarge = RoundedCornerShape(topStartPercent = 100, topEndPercent = 0, bottomEndPercent = 0, bottomStartPercent = 100)
        assertTrue(extractInterpolatableCornerRadiiPx(tallDualLarge, Size(100f, 200f), LayoutDirection.Ltr, density, out))
        assertFloatNear(50f, out[0], tolerance = 1e-3f)
        assertFloatNear(50f, out[3], tolerance = 1e-3f)

        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(CircleShape, squircleEnabled = true))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(RoundedCornerShape(100), squircleEnabled = true))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(AbsoluteRoundedCornerShape(50), squircleEnabled = true))
        assertEquals(SquircleDefaults.ExtensionMin, resolveCornerExtension(AbsoluteRoundedCornerShape(100), squircleEnabled = true))
        assertEquals(SquircleDefaults.Extension, resolveCornerExtension(RoundedCornerShape(16.dp), squircleEnabled = true))

        assertEquals(0f, sharedExpandProgress(Float.NaN))
    }

    @OptIn(InternalSharedTransitionApi::class)
    @Test
    fun asymmetricCornersInterpolateInLtrAndRtlAndCustomRoundedShapesPreserveCutCornerExclusion() {
        val density = Density(1f)
        val startOut = FloatArray(4)
        val endOut = FloatArray(4)
        val out = FloatArray(4)
        val startShape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomEnd = 12.dp, bottomStart = 0.dp)
        val endShape = RoundedCornerShape(topStart = 0.dp, topEnd = 24.dp, bottomEnd = 4.dp, bottomStart = 16.dp)

        // LTR: (topLeft, topRight, bottomRight, bottomLeft) = (topStart, topEnd, bottomEnd, bottomStart).
        assertEquals(
            CornerRadiiResolution.Both,
            resolveInterpolatedCornerRadiiPx(
                startShape = startShape,
                endShape = endShape,
                startSize = Size(120f, 80f),
                endSize = Size(240f, 160f),
                boundsSize = Size(180f, 120f),
                sizeFraction = 0.5f,
                layoutDirection = LayoutDirection.Ltr,
                density = density,
                startOut = startOut,
                endOut = endOut,
                out = out,
            ),
        )
        assertFloatNear(10f, out[0])
        assertFloatNear(14f, out[1])
        assertFloatNear(8f, out[2])
        assertFloatNear(8f, out[3])

        // RTL: topStart/topEnd and bottomStart/bottomEnd mirror horizontally while AbsoluteRoundedCornerShape stays physical.
        assertEquals(
            CornerRadiiResolution.Both,
            resolveInterpolatedCornerRadiiPx(
                startShape = startShape,
                endShape = endShape,
                startSize = Size(120f, 80f),
                endSize = Size(240f, 160f),
                boundsSize = Size(180f, 120f),
                sizeFraction = 0.5f,
                layoutDirection = LayoutDirection.Rtl,
                density = density,
                startOut = startOut,
                endOut = endOut,
                out = out,
            ),
        )
        assertFloatNear(14f, out[0])
        assertFloatNear(10f, out[1])
        assertFloatNear(8f, out[2])
        assertFloatNear(8f, out[3])

        // Single-sided > half-min-dim sector corners guard against squircle clamping, while 999.dp pills retain Miuix smooth caps.
        assertTrue(extractInterpolatableCornerRadiiPx(RoundedCornerShape(999.dp), Size(160f, 40f), LayoutDirection.Ltr, density, out))
        assertFalse(exceedsHalfMinDimension(out[0], out[1], out[2], out[3], 160f, 40f))
        assertTrue(exceedsHalfMinDimension(100f, 0f, 0f, 0f, 100f, 100f))
        assertFalse(exceedsHalfMinDimension(16f, 16f, 16f, 16f, 160f, 80f))

        // Cut-corner shapes never extract rounded corner radii.
        assertFalse(extractInterpolatableCornerRadiiPx(CutCornerShape(12.dp), Size(120f, 80f), LayoutDirection.Ltr, density, out))
        assertFalse(extractInterpolatableCornerRadiiPx(AbsoluteCutCornerShape(12.dp), Size(120f, 80f), LayoutDirection.Ltr, density, out))

        // Custom Easing returning NaN never propagates NaN into evaluated fractions or pin transforms.
        val nanEasing = Easing { Float.NaN }
        val safeFraction = evaluateSharedElementFraction(0.4f, SharedBoundsTransform(easing = nanEasing))
        assertTrue(safeFraction.isFinite() && safeFraction in 0f..1f)
        val pinTransform = SharedOverlayPinTransition.scale(easing = nanEasing)
            .evaluate(visibility = 0.4f, size = IntSize(100, 40))
        assertTrue(pinTransform.scaleX.isFinite() && pinTransform.scaleY.isFinite())
    }

    private fun assertRectNear(expected: Rect, actual: Rect, tolerance: Float = 0.01f) {
        assertFloatNear(expected.left, actual.left, tolerance)
        assertFloatNear(expected.top, actual.top, tolerance)
        assertFloatNear(expected.right, actual.right, tolerance)
        assertFloatNear(expected.bottom, actual.bottom, tolerance)
    }

    private fun assertFloatNear(expected: Float, actual: Float, tolerance: Float = 0.01f) {
        assertTrue(abs(expected - actual) <= tolerance, "Expected $expected ± $tolerance, got $actual")
    }
}
