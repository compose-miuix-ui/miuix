// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.shared.LocalNavSharedTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

private data object HomeRoute : NavKey

private data object DetailRoute : NavKey

/**
 * Recomposition-count tests for [NavDisplay]: per-frame changes of the driving float must stay
 * inside deferred `graphicsLayer { }` / draw reads and never restart an entry host's or shared
 * element's composition scope.
 */
@OptIn(ExperimentalTestApi::class)
class NavDisplayRecompositionTest {

    @Test
    fun sharedElementChildrenSkipUnrelatedParentUpdatesAndPagesSkipAnimationFrames() = runComposeUiTest {
        val stack = navBackStackOf(HomeRoute)
        val unrelated = mutableIntStateOf(0)
        var parentCompositions = 0
        var sharedChildCompositions = 0
        var homeCompositions = 0
        var detailCompositions = 0
        var homeScope: NavTransitionScope? = null
        val onChildComposed: () -> Unit = { sharedChildCompositions++ }

        setContent {
            NavDisplay(stack, transition = NavTransitions.Fade, effects = NavDisplayEffects.None) {
                entry<HomeRoute> {
                    homeScope = LocalNavTransitionScope.current
                    SideEffect { homeCompositions++ }
                    Box(Modifier.fillMaxSize()) {
                        SharedParent({ parentCompositions++ }, onChildComposed, unrelated.intValue)
                    }
                }
                entry<DetailRoute> {
                    val sharedScope = LocalNavSharedTransitionScope.current
                    SideEffect { detailCompositions++ }
                    with(sharedScope) {
                        Box(
                            Modifier
                                .size(200.dp)
                                .sharedElement(rememberSharedContentState("hero"))
                                .background(Color.Blue),
                        )
                    }
                }
            }
        }
        waitForIdle()
        val childAtRest = sharedChildCompositions
        val parentAtRest = parentCompositions
        val initialScope = homeScope

        runOnIdle { unrelated.intValue++ }
        waitForIdle()
        assertEquals(parentAtRest + 1, parentCompositions)
        assertEquals(childAtRest, sharedChildCompositions)
        val homeAtRest = homeCompositions

        mainClock.autoAdvance = false
        runOnIdle { stack.add(DetailRoute) }
        mainClock.advanceTimeBy(96)
        waitForIdle()
        assertEquals(1, detailCompositions)
        mainClock.advanceTimeBy(800)
        waitForIdle()
        assertEquals(1, detailCompositions)
        assertEquals(homeAtRest, homeCompositions)
        assertSame(initialScope, homeScope)

        runOnIdle { stack.removeLastOrNull() }
        mainClock.advanceTimeBy(800)
        waitForIdle()
        assertEquals(1, detailCompositions)
        assertEquals(homeAtRest, homeCompositions)
        assertEquals(childAtRest, sharedChildCompositions)
        assertSame(initialScope, homeScope)
    }

    @Test
    fun programmaticPushRecomposesHostsOnlyOnThresholdCrossings() = runComposeUiTest {
        mainClock.autoAdvance = false
        var hostCompositions = 0
        var drawEvaluations = 0
        val countingTransition = NavTransition { scope ->
            hostCompositions++
            graphicsLayer {
                drawEvaluations++
                translationX = scope.relativeDepth.coerceIn(-1f, 0f) * size.width
            }
        }
        val backStack = navBackStackOf(HomeRoute)
        setContent {
            NavDisplay(
                backStack = backStack,
                transition = countingTransition,
                effects = NavDisplayEffects.None,
            ) {
                entry<HomeRoute> { Box(Modifier.fillMaxSize()) }
                entry<DetailRoute> { Box(Modifier.fillMaxSize()) }
            }
        }
        mainClock.advanceTimeBy(96)
        val hostBaseline = hostCompositions
        val drawBaseline = drawEvaluations

        backStack.add(DetailRoute)
        // Spans the full 500ms programmatic settle plus margin.
        mainClock.advanceTimeBy(800)

        val hostDelta = hostCompositions - hostBaseline
        val drawDelta = drawEvaluations - drawBaseline
        assertTrue(
            drawDelta >= 20,
            "the push must animate through deferred draw reads (drawEvaluations delta = $drawDelta)",
        )
        assertTrue(
            hostDelta <= 12,
            "entry hosts must recompose only on depth-threshold crossings, not per frame " +
                "(composition delta = $hostDelta across $drawDelta drawn frames)",
        )
    }
}

@Composable
private fun SharedParent(onComposed: () -> Unit, onChildComposed: () -> Unit, unrelated: Int) {
    val sharedScope = LocalNavSharedTransitionScope.current
    SideEffect { onComposed() }
    Box {
        Box(Modifier.size(unrelated.dp))
        with(sharedScope) {
            CountedSharedChild(
                onChildComposed,
                Modifier.size(64.dp).sharedElement(rememberSharedContentState("hero")),
            )
        }
    }
}

@Composable
private fun CountedSharedChild(onComposed: () -> Unit, modifier: Modifier = Modifier) {
    SideEffect { onComposed() }
    Box(modifier.background(Color.Green))
}
