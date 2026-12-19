// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SharedContainerStateTest {

    private data class DemoItem(
        val id: Int,
        val label: String,
    )

    @Test
    fun fadeCurvesEvaluateAndValidateBounds() {
        val crossfade = SharedAnimatedContentFade.Crossfade
        assertEquals(1f, crossfade.evaluateLowerAlpha(0f))
        assertEquals(0.5f, crossfade.evaluateLowerAlpha(0.25f))
        assertEquals(0f, crossfade.evaluateLowerAlpha(0.5f))
        assertEquals(0f, crossfade.evaluateUpperAlpha(0.25f))
        assertEquals(1f, crossfade.evaluateUpperAlpha(1f))

        val none = SharedAnimatedContentFade.None
        assertEquals(1f, none.evaluateLowerAlpha(0.5f))
        assertEquals(1f, none.evaluateUpperAlpha(0.5f))

        assertFailsWith<IllegalArgumentException> {
            SharedAnimatedContentFade(exitFadeStart = 0.8f, exitFadeEnd = 0.2f)
        }
        assertFailsWith<IllegalArgumentException> {
            SharedAnimatedContentFade(enterFadeStart = -0.1f, enterFadeEnd = 0.5f)
        }
    }

    @Test
    fun animatedContentForwardTransitionFreezesAndSettles() {
        val prepared = mutableListOf<Pair<Any, Any>>()
        val removed = mutableListOf<Any>()
        val state = SharedAnimatedContentState(
            initialState = "A",
            contentKeySelector = { it },
            onPrepareTransition = { from, to -> prepared.add(from to to) },
            onScopeRemoved = { removed.add(it) },
        )

        val initialScope = state.lowerSlot.scopeKey
        assertNull(state.upperSlot)
        assertEquals("A", state.targetState)
        assertFalse(state.isRunning)

        val plan = state.prepareTransitionPlan("B")
        assertNotNull(plan)
        assertEquals(SharedContentDirection.Forward, plan.direction)
        assertEquals(1f, plan.targetProgress)
        assertEquals("B", state.targetState)
        assertTrue(state.isRunning)

        val upperScope = state.upperSlot?.scopeKey
        assertNotNull(upperScope)
        assertNotEquals(initialScope, upperScope)
        assertEquals(listOf(initialScope to upperScope), prepared)
        assertTrue(removed.isEmpty())

        // Simulate settled forward completion via state transition helper.
        runBlockingUnit {
            state.settleActiveTransition(SharedContentDirection.Forward)
        }
        assertNull(state.upperSlot)
        assertSame(upperScope, state.lowerSlot.scopeKey)
        assertEquals("B", state.lowerSlot.state)
        assertEquals("B", state.targetState)
        assertFalse(state.isRunning)
        // Both the discarded lower scope and the promoted upper scope's stale destination snapshots are cleaned.
        assertEquals(listOf(initialScope, upperScope), removed)

        // Verify snapTo(upper) mid-flight also cleans frozen snapshots keyed by the promoted upper scope.
        removed.clear()
        val planC = state.prepareTransitionPlan("C")
        assertNotNull(planC)
        val scopeC = state.upperSlot!!.scopeKey
        runBlockingUnit {
            state.snapTo("C")
        }
        assertNull(state.upperSlot)
        assertSame(scopeC, state.lowerSlot.scopeKey)
        assertEquals(listOf(upperScope, scopeC), removed)
    }

    @Test
    fun animatedContentMidFlightReversalPreservesBoundaryFor1To1Reversibility() {
        val prepared = mutableListOf<Pair<Any, Any>>()
        val removed = mutableListOf<Any>()
        val state = SharedAnimatedContentState(
            initialState = "A",
            contentKeySelector = { it },
            onPrepareTransition = { from, to -> prepared.add(from to to) },
            onScopeRemoved = { removed.add(it) },
        )

        val scopeA = state.lowerSlot.scopeKey
        val forwardPlan = state.prepareTransitionPlan("B")
        assertNotNull(forwardPlan)
        val scopeB = state.upperSlot!!.scopeKey
        assertEquals(1, prepared.size)

        // Reverse back to A mid-flight: must keep the exact same (scopeA, scopeB) boundary.
        val reversePlan = state.prepareTransitionPlan("A")
        assertNotNull(reversePlan)
        assertEquals(SharedContentDirection.Reverse, reversePlan.direction)
        assertEquals(0f, reversePlan.targetProgress)
        assertFalse(reversePlan.resetToZeroBeforeAnimate)
        assertSame(scopeA, state.lowerSlot.scopeKey)
        assertSame(scopeB, state.upperSlot?.scopeKey)
        assertEquals(1, prepared.size)
        assertEquals("A", state.targetState)
        assertEquals("B", state.currentState)

        runBlockingUnit {
            state.settleActiveTransition(SharedContentDirection.Reverse)
        }
        assertNull(state.upperSlot)
        assertSame(scopeA, state.lowerSlot.scopeKey)
        assertEquals(listOf(scopeB), removed)
    }

    @Test
    fun animatedContentThreeWayInterruptionKeepsAtMostTwoSlotsAndCleansDiscarded() {
        val prepared = mutableListOf<Pair<Any, Any>>()
        val removed = mutableListOf<Any>()
        val state = SharedAnimatedContentState(
            initialState = "A",
            contentKeySelector = { it },
            onPrepareTransition = { from, to -> prepared.add(from to to) },
            onScopeRemoved = { removed.add(it) },
        )

        val scopeA = state.lowerSlot.scopeKey
        state.prepareTransitionPlan("B")
        val scopeB = state.upperSlot!!.scopeKey

        // Interrupt A -> B with C while moving forward: B becomes new lower, A is discarded.
        val planC = state.prepareTransitionPlan("C")
        assertNotNull(planC)
        assertTrue(planC.resetToZeroBeforeAnimate)
        assertSame(scopeB, state.lowerSlot.scopeKey)
        assertEquals("C", state.upperSlot?.state)
        val scopeC = state.upperSlot!!.scopeKey
        assertEquals(listOf(scopeA), removed)
        assertEquals(scopeB to scopeC, prepared.last())
    }

    @Test
    fun animatedContentSameContentKeyUpdatesInPlaceWithoutCancellingActivePlan() {
        val prepared = mutableListOf<Pair<Any, Any>>()
        val state = SharedAnimatedContentState(
            initialState = DemoItem(1, "v1"),
            contentKeySelector = { it.id },
            onPrepareTransition = { from, to -> prepared.add(from to to) },
            onScopeRemoved = {},
        )

        // Settled same-key update updates state in place with no transition.
        state.prepareDeclarativeTarget(DemoItem(1, "v2"))
        assertNull(state.upperSlot)
        assertNull(state.declarativePlan)
        assertEquals("v2", state.lowerSlot.state.label)
        assertTrue(prepared.isEmpty())

        // Start transition to id=2, then update id=2's label mid-flight.
        state.prepareDeclarativeTarget(DemoItem(2, "a"))
        val activePlan = state.declarativePlan
        assertNotNull(activePlan)

        state.prepareDeclarativeTarget(DemoItem(2, "b"))
        assertSame(activePlan, state.declarativePlan)
        assertEquals("b", state.upperSlot?.state?.label)
        assertEquals(1, prepared.size)
    }

    @Test
    fun animatedContentSupportsNullableStatesAndSeekTo() {
        val removed = mutableListOf<Any>()
        val state = SharedAnimatedContentState<String?>(
            initialState = null,
            contentKeySelector = { it },
            onPrepareTransition = { _, _ -> },
            onScopeRemoved = { removed.add(it) },
        )

        runBlockingUnit {
            state.seekTo(0.4f, "detail")
        }
        assertNotNull(state.upperSlot)
        assertEquals("detail", state.upperSlot?.state)
        assertEquals(0.4f, state.progress)
        assertEquals(0.4f, state.progressFor("detail"))
        assertEquals(0.6f, state.progressFor(null))
        assertEquals(0f, state.progressFor("other"))
        assertTrue(state.isRunning)

        val detailScope = state.upperSlot!!.scopeKey
        runBlockingUnit {
            state.seekTo(0f, "detail")
        }
        assertNull(state.upperSlot)
        assertEquals(0f, state.progress)
        assertEquals(1f, state.progressFor(null))
        assertEquals(0f, state.progressFor("detail"))
        assertFalse(state.isRunning)
        assertEquals(listOf(detailScope), removed)

        runBlockingUnit {
            state.snapTo("final")
        }
        assertNull(state.upperSlot)
        assertEquals("final", state.lowerSlot.state)
        assertEquals(1f, state.progressFor("final"))
        assertEquals(0f, state.progressFor(null))

        // seekBetween works seamlessly even when settled on endState.
        runBlockingUnit {
            state.seekBetween(startState = null, endState = "final", fraction = 0.7f)
        }
        assertEquals(0.7f, state.progressFor("final"), absoluteTolerance = 1e-4f)
        assertEquals(0.3f, state.progressFor(null), absoluteTolerance = 1e-4f)
        assertTrue(state.isRunning)

        runBlockingUnit {
            state.seekBetween(startState = null, endState = "final", fraction = 1f)
        }
        assertNull(state.upperSlot)
        assertEquals(1f, state.progressFor("final"))
        assertFalse(state.isRunning)
    }

    @Test
    fun overlayStateSeekExpandCollapseAndCleanup() {
        val prepared = mutableListOf<Pair<Any, Any>>()
        val removed = mutableListOf<Any>()
        val state = SharedOverlayBoxState(
            initialExpanded = false,
            onPrepareTransition = { from, to -> prepared.add(from to to) },
            onScopeRemoved = { removed.add(it) },
        )

        assertFalse(state.isExpanded)
        assertFalse(state.isOverlayMounted)
        assertFalse(state.isRunning)

        runBlockingUnit {
            state.seekTo(0.5f)
        }
        assertTrue(state.isOverlayMounted)
        assertTrue(state.isRunning)
        assertEquals(0.5f, state.progress)
        assertEquals(listOf(state.baseScopeKey to state.overlayScopeKey), prepared)

        runBlockingUnit {
            state.seekTo(1f)
        }
        assertTrue(state.isOverlayMounted)
        assertTrue(state.isExpanded)
        assertFalse(state.isRunning)

        runBlockingUnit {
            state.seekTo(0f)
        }
        assertFalse(state.isOverlayMounted)
        assertFalse(state.isExpanded)
        assertFalse(state.isRunning)
        assertEquals(listOf(state.overlayScopeKey), removed)

        // Declarative expand -> settle -> collapse -> settle.
        val expandPlan = state.prepareTransitionPlan(true)
        assertNotNull(expandPlan)
        assertTrue(state.isOverlayMounted)
        assertTrue(state.isRunning)

        runBlockingUnit {
            state.settleTransition(targetExpanded = true)
        }
        assertTrue(state.isOverlayMounted)
        assertTrue(state.isExpanded)

        val collapsePlan = state.prepareTransitionPlan(false)
        assertNotNull(collapsePlan)
        assertTrue(state.isOverlayMounted)
        assertTrue(state.isRunning)

        runBlockingUnit {
            state.settleTransition(targetExpanded = false)
        }
        assertFalse(state.isOverlayMounted)
        assertFalse(state.isExpanded)
        assertFalse(state.isRunning)
        assertEquals(2, removed.size)
    }

    private fun runBlockingUnit(block: suspend () -> Unit) {
        // Minimal synchronous coroutine driver for pure suspend functions without delay().
        var failure: Throwable? = null
        var completed = false
        val continuation = object : Continuation<Unit> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<Unit>) {
                completed = true
                failure = result.exceptionOrNull()
            }
        }
        block.startCoroutine(continuation)
        failure?.let { throw it }
        assertTrue(completed, "Expected synchronous suspend completion in unit test")
    }
}
