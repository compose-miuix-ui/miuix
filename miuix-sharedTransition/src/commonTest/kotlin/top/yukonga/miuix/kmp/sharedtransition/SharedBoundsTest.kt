// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedBoundsConfig
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedLayerAllocator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(InternalSharedTransitionApi::class)
class SharedBoundsTest {
    private class TestLayer {
        var released = false
    }

    private class TestAllocator : SharedLayerAllocator<TestLayer> {
        override fun createLayer(): TestLayer = TestLayer()

        override fun releaseLayer(layer: TestLayer) {
            layer.released = true
        }

        override fun isUsable(layer: TestLayer): Boolean = !layer.released
    }

    @Test
    fun containerTransformFadeSeparatesExitAndEnterWindows() {
        val atStart = evaluateFadeAlphas(0f, exitStart = 0f, exitEnd = 0.35f, enterStart = 0.35f, enterEnd = 0.85f)
        assertEquals(1f, atStart.sourceAlpha, 1e-4f)
        assertEquals(0f, atStart.targetAlpha, 1e-4f)

        val atHandover = evaluateFadeAlphas(0.35f, exitStart = 0f, exitEnd = 0.35f, enterStart = 0.35f, enterEnd = 0.85f)
        assertEquals(0f, atHandover.sourceAlpha, 1e-4f)
        assertEquals(0f, atHandover.targetAlpha, 1e-4f)

        val atMidEnter = evaluateFadeAlphas(0.6f, exitStart = 0f, exitEnd = 0.35f, enterStart = 0.35f, enterEnd = 0.85f)
        assertEquals(0f, atMidEnter.sourceAlpha, 1e-4f)
        assertEquals(0.5f, atMidEnter.targetAlpha, 1e-4f)

        val atEnd = evaluateFadeAlphas(1f, exitStart = 0f, exitEnd = 0.35f, enterStart = 0.35f, enterEnd = 0.85f)
        assertEquals(0f, atEnd.sourceAlpha, 1e-4f)
        assertEquals(1f, atEnd.targetAlpha, 1e-4f)
        assertEquals(
            SharedContentTransition.fade(exitStart = 0f, exitEnd = 0.35f, enterStart = 0.35f, enterEnd = 0.85f),
            SharedBoundsSpec.ContainerTransform.contentTransition,
        )
    }

    @Test
    fun zeroWidthFadeRangeActsAsStepAndValidationRejectsBadRanges() {
        val before = evaluateFadeAlphas(0.49f, exitStart = 0.5f, exitEnd = 0.5f, enterStart = 0.5f, enterEnd = 0.5f)
        assertEquals(1f, before.sourceAlpha, 1e-4f)
        assertEquals(0f, before.targetAlpha, 1e-4f)
        val at = evaluateFadeAlphas(0.5f, exitStart = 0.5f, exitEnd = 0.5f, enterStart = 0.5f, enterEnd = 0.5f)
        assertEquals(0f, at.sourceAlpha, 1e-4f)
        assertEquals(1f, at.targetAlpha, 1e-4f)

        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(exitStart = 0.6f, exitEnd = 0.4f) }
        assertFailsWith<IllegalArgumentException> { SharedContentTransition.fade(enterStart = -0.1f, enterEnd = 0.5f) }
        assertFailsWith<IllegalArgumentException> { SharedBoundsTransform(arcBias = 1.2f) }
    }

    @Test
    fun containerColorInterpolatesSpecifiedAndFadesSingleSidedEndpoints() {
        val mid = evaluateSharedBoundsContainerColor(Color.Black, Color.White, 0.5f)
        assertEquals(lerp(Color.Black, Color.White, 0.5f), mid)

        val fadeOutOnly = evaluateSharedBoundsContainerColor(Color.Red, Color.Unspecified, 0.25f)
        assertEquals(0.75f, fadeOutOnly.alpha, 1e-3f)

        val fadeInOnly = evaluateSharedBoundsContainerColor(Color.Unspecified, Color.Blue, 0.25f)
        assertEquals(0.25f, fadeInOnly.alpha, 1e-3f)

        assertEquals(Color.Unspecified, evaluateSharedBoundsContainerColor(Color.Unspecified, Color.Unspecified, 0.5f))
    }

    @Test
    fun alignedScaledLayerPlacementRespectsAlignmentAndLayoutDirection() {
        val dest = Rect(left = 100f, top = 50f, right = 300f, bottom = 150f) // 200x100
        val layer = Size(width = 50f, height = 50f) // Fit -> scale 2x -> 100x100 inside 200x100

        val topStartLtr = computeAlignedScaledLayerPlacement(dest, layer, ContentScale.Fit, Alignment.TopStart, LayoutDirection.Ltr)
        assertEquals(2f, topStartLtr.scaleX, 1e-4f)
        assertEquals(2f, topStartLtr.scaleY, 1e-4f)
        assertEquals(100f, topStartLtr.topLeft.x, 1e-3f)
        assertEquals(50f, topStartLtr.topLeft.y, 1e-3f)

        val topStartRtl = computeAlignedScaledLayerPlacement(dest, layer, ContentScale.Fit, Alignment.TopStart, LayoutDirection.Rtl)
        assertEquals(200f, topStartRtl.topLeft.x, 1e-3f)
        assertEquals(50f, topStartRtl.topLeft.y, 1e-3f)

        val center = computeAlignedScaledLayerPlacement(dest, layer, ContentScale.Fit, Alignment.Center, LayoutDirection.Ltr)
        assertEquals(150f, center.topLeft.x, 1e-3f)
        assertEquals(50f, center.topLeft.y, 1e-3f)
    }

    @Test
    fun coordinatorOrdersParentBeforeChildAtEqualZIndexAndEvaluatesRemeasureSize() {
        val coordinator = SharedTransitionCoordinator(TestAllocator())
        val hostSize = IntSize(400, 800)

        // Deliberately register child BEFORE parent to prove ordering does not rely on registration order.
        val childLower = SharedElementHandle<TestLayer>("cL", "home", "cover", zIndex = 0f, nestingDepth = 1).apply {
            boundsInHost = Rect(20f, 20f, 100f, 100f)
        }
        val childUpper = SharedElementHandle<TestLayer>("cU", "detail", "cover", zIndex = 0f, nestingDepth = 1).apply {
            boundsInHost = Rect(40f, 40f, 240f, 240f)
        }
        val parentLower = SharedElementHandle<TestLayer>(
            token = "pL",
            scopeKey = "home",
            sharedKey = "card",
            zIndex = 0f,
            nestingDepth = 0,
            boundsConfig = SharedBoundsConfig(containerColor = Color.Gray, spec = SharedBoundsSpec.Remeasure),
        ).apply {
            boundsInHost = Rect(10f, 10f, 110f, 110f) // 100x100
        }
        val parentUpper = SharedElementHandle<TestLayer>(
            token = "pU",
            scopeKey = "detail",
            sharedKey = "card",
            zIndex = 0f,
            nestingDepth = 0,
            boundsConfig = SharedBoundsConfig(containerColor = Color.White, spec = SharedBoundsSpec.Remeasure),
        ).apply {
            boundsInHost = Rect(0f, 0f, 300f, 500f) // 300x500
        }

        coordinator.register(childLower)
        coordinator.register(childUpper)
        coordinator.register(parentLower)
        coordinator.register(parentUpper)

        // Idle -> remeasure query returns null.
        assertNull(coordinator.evaluateActiveRemeasureSize(parentUpper, hostSize))

        var progress = 0.5f
        val boundary = SharedTransitionBoundary("home", "detail")
        coordinator.prepareTransition("home", "detail")
        coordinator.updateActiveBoundary(boundary, progressProvider = { progress })

        val flights = coordinator.resolveFlights(hostSize)
        assertEquals(listOf<Any>("card", "cover"), flights.map { it.sharedKey })
        assertTrue(flights[0].isSharedBounds)
        assertTrue(flights[0].isRemeasureToBounds)
        assertEquals(Color.Gray, flights[0].resolveStartContainerColor())
        assertEquals(Color.White, flights[0].resolveEndContainerColor())

        val midSize = assertNotNull(coordinator.evaluateActiveRemeasureSize(parentUpper, hostSize))
        assertTrue(midSize.width in 110..290, "Expected intermediate width, got $midSize")
        assertTrue(midSize.height in 120..480, "Expected intermediate height, got $midSize")

        progress = 1f
        val endSize = assertNotNull(coordinator.evaluateActiveRemeasureSize(parentUpper, hostSize))
        assertTrue(abs(endSize.width - 300) <= 1 && abs(endSize.height - 500) <= 1)

        // Non-remeasure child returns null.
        assertNull(coordinator.evaluateActiveRemeasureSize(childUpper, hostSize))

        coordinator.updateActiveBoundary(null)
        assertNull(coordinator.evaluateActiveRemeasureSize(parentUpper, hostSize))
    }

    @Test
    fun singleSidedRemeasureSpecMergesAndEvaluatesForBothEndpoints() {
        val coordinator = SharedTransitionCoordinator(TestAllocator())
        val hostSize = IntSize(400, 800)

        val lower = SharedElementHandle<TestLayer>(
            token = "l",
            scopeKey = "home",
            sharedKey = "para",
            boundsConfig = SharedBoundsConfig(spec = SharedBoundsSpec.Default),
        ).apply { boundsInHost = Rect(0f, 0f, 160f, 120f) }
        val upper = SharedElementHandle<TestLayer>(
            token = "u",
            scopeKey = "detail",
            sharedKey = "para",
            boundsConfig = SharedBoundsConfig(spec = SharedBoundsSpec.Remeasure),
        ).apply { boundsInHost = Rect(0f, 0f, 360f, 80f) }

        coordinator.register(lower)
        coordinator.register(upper)
        coordinator.updateActiveBoundary(SharedTransitionBoundary("home", "detail"), progressProvider = { 0.5f })

        val lowerSize = assertNotNull(coordinator.evaluateActiveRemeasureSize(lower, hostSize))
        val upperSize = assertNotNull(coordinator.evaluateActiveRemeasureSize(upper, hostSize))
        assertEquals(upperSize, lowerSize)
        assertTrue(lowerSize.width in 170..350)
    }
}
