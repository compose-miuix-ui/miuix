// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.animation.core.Easing
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedElementHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedLayerAllocator
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedOverlayPinHandle
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionBoundary
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedTransitionCoordinator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(InternalSharedTransitionApi::class)
class SharedOverlayPinTransitionTest {

    private val pinSize = IntSize(width = 200, height = 80)

    @Test
    fun noneEvaluatesToIdentityWithNullAlpha() {
        val t = SharedOverlayPinTransition.None.evaluate(0.3f, pinSize)
        assertTrue(SharedOverlayPinTransition.None.isNone)
        assertNull(t.alpha)
        assertEquals(0f, t.offsetX)
        assertEquals(0f, t.offsetY)
        assertEquals(1f, t.scaleX)
        assertEquals(1f, t.scaleY)
    }

    @Test
    fun combinesFadeSlideAndScaleAcrossVisibilityRange() {
        val transition = SharedOverlayPinTransition.fade(hiddenAlpha = 0.2f) +
            SharedOverlayPinTransition.slideVertically { it } +
            SharedOverlayPinTransition.slideHorizontally { -it / 2 } +
            SharedOverlayPinTransition.scale(hiddenScale = 0.6f, transformOrigin = TransformOrigin(0.5f, 1f))

        val hidden = transition.evaluate(0f, pinSize)
        assertEquals(0.2f, hidden.alpha!!, 1e-4f)
        assertEquals(-100f, hidden.offsetX, 1e-4f)
        assertEquals(80f, hidden.offsetY, 1e-4f)
        assertEquals(0.6f, hidden.scaleX, 1e-4f)
        assertEquals(0.6f, hidden.scaleY, 1e-4f)
        assertEquals(TransformOrigin(0.5f, 1f), hidden.transformOrigin)

        val mid = transition.evaluate(0.5f, pinSize)
        assertEquals(0.6f, mid.alpha!!, 1e-4f)
        assertEquals(-50f, mid.offsetX, 1e-4f)
        assertEquals(40f, mid.offsetY, 1e-4f)
        assertEquals(0.8f, mid.scaleX, 1e-4f)
        assertEquals(0.8f, mid.scaleY, 1e-4f)

        val resting = transition.evaluate(1f, pinSize)
        assertEquals(1f, resting.alpha!!, 1e-4f)
        assertEquals(0f, resting.offsetX, 1e-4f)
        assertEquals(0f, resting.offsetY, 1e-4f)
        assertEquals(1f, resting.scaleX, 1e-4f)
        assertEquals(1f, resting.scaleY, 1e-4f)
    }

    @Test
    fun respectsSubRangeWindowAndEasing() {
        val quadratic = Easing { it * it }
        val transition = SharedOverlayPinTransition.fade(
            startFraction = 0.4f,
            endFraction = 0.8f,
            easing = quadratic,
        )

        assertEquals(0f, transition.evaluate(0.2f, pinSize).alpha!!, 1e-4f)
        assertEquals(0.25f, transition.evaluate(0.6f, pinSize).alpha!!, 1e-4f)
        assertEquals(1f, transition.evaluate(0.9f, pinSize).alpha!!, 1e-4f)
    }

    @Test
    fun plusWithNoneReturnsSameInstanceAndSameChannelOverridesRight() {
        val fade = SharedOverlayPinTransition.fade(hiddenAlpha = 0f)
        assertSame(fade, fade + SharedOverlayPinTransition.None)
        assertSame(fade, SharedOverlayPinTransition.None + fade)

        val overridden = fade + SharedOverlayPinTransition.fade(hiddenAlpha = 0.5f)
        assertEquals(0.5f, overridden.evaluate(0f, pinSize).alpha!!, 1e-4f)
    }

    @Test
    fun customEvaluatorComposesWithBuiltInAndChainedCustom() {
        val base = SharedOverlayPinTransition.slideVertically { it }
        val customA = SharedOverlayPinTransition.custom { visibility, size, direction ->
            val sign = if (direction == LayoutDirection.Ltr) 1f else -1f
            SharedOverlayPinTransform(
                alpha = visibility,
                offsetX = sign * size.width * (1f - visibility),
                scaleX = 0.5f + 0.5f * visibility,
                scaleY = 1f,
            )
        }
        val customB = SharedOverlayPinTransition.custom { visibility, _, _ ->
            SharedOverlayPinTransform(
                offsetY = 10f * (1f - visibility),
                scaleY = 0.8f + 0.2f * visibility,
            )
        }

        val combined = base + customA + customB
        val result = combined.evaluate(0f, pinSize, LayoutDirection.Rtl)
        assertEquals(0f, result.alpha!!, 1e-4f)
        assertEquals(-200f, result.offsetX, 1e-4f)
        assertEquals(90f, result.offsetY, 1e-4f)
        assertEquals(0.5f, result.scaleX, 1e-4f)
        assertEquals(0.8f, result.scaleY, 1e-4f)
    }

    @Test
    fun rejectsInvalidParameterRanges() {
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.fade(hiddenAlpha = -0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.fade(hiddenAlpha = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.fade(startFraction = 0.8f, endFraction = 0.2f) }
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.scale(hiddenScale = -0.5f) }
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.slideVertically(startFraction = -0.1f) }
        assertFailsWith<IllegalArgumentException> { SharedOverlayPinTransition.slideHorizontally(endFraction = 1.2f) }
    }

    @Test
    fun coordinatorIdentifiesUpperScopePinsAcrossNestedChildScopes() {
        val allocator = object : SharedLayerAllocator<Any> {
            override fun createLayer(): Any = Any()
            override fun releaseLayer(layer: Any) = Unit
            override fun isUsable(layer: Any): Boolean = true
        }
        val coordinator = SharedTransitionCoordinator(allocator)
        val boundary = SharedTransitionBoundary(lowerScopeKey = "pageA", upperScopeKey = "pageB")

        val lowerPin = SharedOverlayPinHandle<Any>(token = "low", scopeKey = "pageA")
        val upperPin = SharedOverlayPinHandle<Any>(token = "up", scopeKey = "pageB")
        val nestedUpperPin = SharedOverlayPinHandle<Any>(token = "nestedUp", scopeKey = "innerTab")
        coordinator.registerPin(lowerPin)
        coordinator.registerPin(upperPin)
        coordinator.registerPin(nestedUpperPin)
        coordinator.registerActiveChildScope(parentScopeKey = "pageB", slotId = "tabs", childScopeKey = "innerTab")

        assertFalse(coordinator.isPinInUpperScope(lowerPin, boundary))
        assertTrue(coordinator.isPinInUpperScope(upperPin, boundary))
        assertTrue(coordinator.isPinInUpperScope(nestedUpperPin, boundary))
    }

    @Test
    fun hostStateHoldLowerScopeClearedBySetActiveTransitionOrClearTransition() {
        val allocator = object : SharedLayerAllocator<androidx.compose.ui.graphics.layer.GraphicsLayer> {
            override fun createLayer(): androidx.compose.ui.graphics.layer.GraphicsLayer = error("unused")
            override fun releaseLayer(layer: androidx.compose.ui.graphics.layer.GraphicsLayer) = Unit
            override fun isUsable(layer: androidx.compose.ui.graphics.layer.GraphicsLayer): Boolean = false
        }
        val coordinator = SharedTransitionCoordinator(allocator)
        val hostSize = IntSize(300, 300)
        val lower = SharedElementHandle<androidx.compose.ui.graphics.layer.GraphicsLayer>(
            token = "l",
            scopeKey = "base",
            sharedKey = "hero",
        ).apply { boundsInHost = Rect(10f, 10f, 90f, 90f) }
        val upper = SharedElementHandle<androidx.compose.ui.graphics.layer.GraphicsLayer>(
            token = "u",
            scopeKey = "panel",
            sharedKey = "hero",
        ).apply { boundsInHost = Rect(40f, 40f, 200f, 200f) }
        coordinator.register(lower)
        coordinator.register(upper)
        val hostState = SharedTransitionHostState(coordinator)

        hostState.holdLowerScope(sessionId = "s1", lowerScopeKey = "base", upperScopeKey = "panel")
        assertTrue(coordinator.activeSessions.isEmpty())
        assertTrue(coordinator.isKeyHiddenInScope("hero", "base", hostSize))

        hostState.setActiveTransition(
            sessionId = "s1",
            lowerScopeKey = "base",
            upperScopeKey = "panel",
            progressProvider = { 0.5f },
        )
        assertEquals(1, coordinator.activeSessions.size)

        hostState.holdLowerScope(sessionId = "s1", lowerScopeKey = "base", upperScopeKey = "panel")
        assertTrue(coordinator.activeSessions.isEmpty())
        assertTrue(coordinator.isKeyHiddenInScope("hero", "base", hostSize))

        hostState.clearTransition(sessionId = "s1")
        assertTrue(coordinator.activeSessions.isEmpty())
        assertFalse(coordinator.isKeyHiddenInScope("hero", "base", hostSize))
    }

    @Test
    fun pinTransformSupportsDataClassValueEquality() {
        val a = SharedOverlayPinTransform(alpha = 0.5f, offsetX = 12f, offsetY = -4f, scaleX = 0.9f, scaleY = 0.9f)
        val b = SharedOverlayPinTransform(alpha = 0.5f, offsetX = 12f, offsetY = -4f, scaleX = 0.9f, scaleY = 0.9f)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())

        val nullAlpha = SharedOverlayPinTransform(alpha = null)
        assertFalse(nullAlpha == SharedOverlayPinTransform(alpha = 0f))
    }

    @Test
    fun customThenBuiltInPreservesLeftToRightOrderAndOverridesSameChannel() {
        val customAlpha = SharedOverlayPinTransition.custom { _, _, _ ->
            SharedOverlayPinTransform(alpha = 0.2f, offsetX = 10f)
        }
        val rightFade = SharedOverlayPinTransition.fade(hiddenAlpha = 0.8f)
        val combined = customAlpha + rightFade
        val hidden = combined.evaluate(0f, pinSize)
        assertEquals(0.8f, hidden.alpha!!, 1e-4f)
        assertEquals(10f, hidden.offsetX, 1e-4f)

        // Right built-in channel overrides left while preserving intermediate custom transforms.
        val s1 = SharedOverlayPinTransition.slideHorizontally { 50 }
        val s2 = SharedOverlayPinTransition.slideHorizontally { 20 }
        val leftAssoc = (s1 + customAlpha) + s2
        val rightAssoc = s1 + (customAlpha + s2)
        val slideHidden = leftAssoc.evaluate(0f, pinSize)
        val rightSlideHidden = rightAssoc.evaluate(0f, pinSize)
        assertEquals(30f, slideHidden.offsetX, 1e-4f)
        assertEquals(0.2f, slideHidden.alpha!!, 1e-4f)
        assertEquals(slideHidden, rightSlideHidden)
        assertEquals(leftAssoc, rightAssoc)
        assertEquals(leftAssoc.hashCode(), rightAssoc.hashCode())

        val scaleLeft = (SharedOverlayPinTransition.scale(0.5f) + customAlpha) + SharedOverlayPinTransition.scale(0.8f)
        val scaleRight = SharedOverlayPinTransition.scale(0.5f) + (customAlpha + SharedOverlayPinTransition.scale(0.8f))
        assertEquals(0.8f, scaleRight.evaluate(0f, pinSize).scaleX, 1e-4f)
        assertEquals(scaleLeft, scaleRight)

        // Distinct channels (custom offset + built-in offset) compose symmetrically.
        val leftFirst = (customAlpha + SharedOverlayPinTransition.slideHorizontally { 50 }).evaluate(0f, pinSize)
        val rightFirst = (SharedOverlayPinTransition.slideHorizontally { 50 } + customAlpha).evaluate(0f, pinSize)
        assertEquals(60f, leftFirst.offsetX, 1e-4f)
        assertEquals(60f, rightFirst.offsetX, 1e-4f)
        assertTrue(combined.toString().startsWith("SharedOverlayPinTransition("))
    }

    @Test
    fun chainedCustomSanitizesNonFiniteAndNegativeScalePerSegment() {
        val first = SharedOverlayPinTransition.custom { _, _, _ ->
            SharedOverlayPinTransform(
                alpha = 0.4f,
                offsetX = Float.NaN,
                offsetY = Float.POSITIVE_INFINITY,
                scaleX = -2f,
                scaleY = 0.5f,
            )
        }
        val second = SharedOverlayPinTransition.custom { _, _, _ ->
            SharedOverlayPinTransform(
                alpha = Float.NaN,
                offsetX = 12f,
                offsetY = 6f,
                scaleX = -3f,
                scaleY = -3f,
            )
        }
        val result = (first + second).evaluate(0f, pinSize)
        assertEquals(0.4f, result.alpha!!, 1e-4f)
        assertEquals(12f, result.offsetX, 1e-4f)
        assertEquals(6f, result.offsetY, 1e-4f)
        assertEquals(1f, result.scaleX, 1e-4f)
        assertEquals(0.5f, result.scaleY, 1e-4f)
    }
}
