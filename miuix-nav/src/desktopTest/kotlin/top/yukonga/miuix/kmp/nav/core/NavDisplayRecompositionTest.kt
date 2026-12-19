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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.nav.transition.internal.LocalNavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionPreset
import top.yukonga.miuix.kmp.nav.transition.internal.NavExpansionState
import top.yukonga.miuix.kmp.nav.transition.internal.NavTransitionHostContext
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

private data object HomeRoute : NavKey

private data object DetailRoute : NavKey

/**
 * Recomposition-count tests for [NavDisplay]: per-frame changes of the driving float must stay
 * inside deferred `graphicsLayer { }` reads and never restart an entry host's composition scope.
 *
 * The counting transition exploits the composition/draw split of the transition contract:
 * `transformEntry` runs exactly once per host composition, while the `graphicsLayer` block it
 * installs runs once per drawn frame. Comparing the two deltas across a programmatic push tells
 * apart "animates via deferred reads" (draw count ~ frame count, composition count ~ threshold
 * crossings) from "recomposes every frame" (both counts ~ frame count).
 */
@OptIn(ExperimentalTestApi::class)
class NavDisplayRecompositionTest {

    @Test
    fun expansionSourcesSkipUnrelatedParentUpdatesAndPagesSkipAnimationFrames() = runComposeUiTest {
        val stack = navBackStackOf(HomeRoute)
        val unrelated = mutableIntStateOf(0)
        var parentCompositions = 0
        var sourceCompositions = 0
        var destinationKeyLookups = 0
        var homeCompositions = 0
        var detailCompositions = 0
        var expansionState: NavExpansionState? = null
        var homeScope: NavTransitionScope? = null
        val onSourceComposed: () -> Unit = { sourceCompositions++ }
        setContent {
            NavDisplay(stack, transition = NavTransitions.expansion(Color.Blue), effects = NavDisplayEffects.None) {
                entry<HomeRoute> {
                    homeScope = LocalNavTransitionScope.current
                    expansionState = LocalNavExpansionState.current
                    SideEffect { homeCompositions++ }
                    Box(Modifier.fillMaxSize()) {
                        SourceParent({ parentCompositions++ }, onSourceComposed, unrelated.intValue)
                    }
                }
                entry<DetailRoute>(contentKey = {
                    destinationKeyLookups++
                    it
                }) {
                    SideEffect { detailCompositions++ }
                    Box(Modifier.fillMaxSize().background(Color.Blue))
                }
            }
        }
        waitForIdle()
        val sourceAtRest = sourceCompositions
        val parentAtRest = parentCompositions
        val initialScope = homeScope
        runOnIdle { unrelated.intValue++ }
        waitForIdle()
        assertEquals(parentAtRest + 1, parentCompositions)
        assertEquals(sourceAtRest, sourceCompositions)
        assertEquals(0, destinationKeyLookups, "source policy must not build an off-stack entry")
        val homeAtRest = homeCompositions

        mainClock.autoAdvance = false
        runOnIdle { stack.add(DetailRoute) }
        mainClock.advanceTimeBy(96)
        waitForIdle()
        assertNotNull(assertNotNull(expansionState).anchorState(DetailRoute).value?.source?.layer)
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
        assertEquals(sourceAtRest, sourceCompositions)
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

    @OptIn(InternalSharedTransitionApi::class)
    @Test
    fun updatingExpansionSourceContainerColorDoesNotInvalidateCompositionWhenOpacityIsUnchanged() = runComposeUiTest {
        val stack = navBackStackOf(HomeRoute)
        val sourceColor = mutableStateOf(Color.Red)
        var homeCompositions = 0
        var detailCompositions = 0
        var transitionEvaluations = 0
        var expansionState: NavExpansionState? = null
        val hostContext = NavTransitionHostContext(
            expansion = NavExpansionState(stack) { true },
            currentEffects = { NavDisplayEffects.None },
        )
        val boundTransition = NavExpansionPreset(
            containerColor = Color.Unspecified,
            cornerRadius = 28.dp,
            motion = NavTransitions.Expansion.motion,
        ).bind(hostContext, DetailRoute)
        setContent {
            NavDisplay(
                stack,
                transition = NavTransitions.Expansion,
                effects = NavDisplayEffects(enableCornerClip = false, dimAmount = 0f, backdropColor = Color.Black),
            ) {
                entry<HomeRoute> {
                    expansionState = LocalNavExpansionState.current
                    SideEffect { homeCompositions++ }
                    Box(Modifier.fillMaxSize()) {
                        ColorUpdatingSource { sourceColor.value }
                    }
                }
                entry<DetailRoute> {
                    SideEffect { detailCompositions++ }
                    Box(Modifier.fillMaxSize().background(Color.Black))
                }
            }
            val scope = object : NavTransitionScope {
                override val relativeDepth: Float = 0f
                override val role = top.yukonga.miuix.kmp.nav.transition.NavRole.Top
                override val change = top.yukonga.miuix.kmp.nav.runtime.NavChange.None
                override val gesture = null
                override val layoutSize = androidx.compose.ui.unit.IntSize(320, 320)
                override val layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr
                override val density = androidx.compose.ui.unit.Density(1f)
            }
            val modifier = with(boundTransition) {
                transitionEvaluations++
                Modifier.transformEntry(scope)
            }
            Box(modifier)
        }
        waitForIdle()
        runOnIdle { stack.add(DetailRoute) }
        waitForIdle()
        val anchor = assertNotNull(assertNotNull(expansionState).anchorState(DetailRoute).value)
        val liveSource = assertNotNull(anchor.source)
        runOnIdle { hostContext.expansion.anchorState(DetailRoute).value = anchor }
        waitForIdle()

        val homeBaseline = homeCompositions
        val detailBaseline = detailCompositions
        val transitionBaseline = transitionEvaluations

        for (color in listOf(Color.Green, Color.Blue, Color.Yellow, Color.White, Color.DarkGray)) {
            runOnIdle { sourceColor.value = color }
            waitForIdle()
            assertEquals(color, liveSource.containerColor)
            assertEquals(color, anchor.containerColor)
        }

        assertEquals(homeBaseline, homeCompositions, "updating source containerColor must not recompose HomeRoute")
        assertEquals(detailBaseline, detailCompositions, "updating source containerColor must not recompose DetailRoute")
        assertEquals(
            transitionBaseline,
            transitionEvaluations,
            "updating source containerColor between opaque colors must not invalidate NavExpansionTransition composition readers",
        )
    }
}

@Composable
private fun SourceParent(onComposed: () -> Unit, onSourceComposed: () -> Unit, unrelated: Int) {
    SideEffect { onComposed() }
    Box {
        Box(Modifier.size(unrelated.dp))
        CountedSource(
            onSourceComposed,
            Modifier.size(64.dp).navTransitionSource(DetailRoute, containerColor = Color.Green),
        )
    }
}

@Composable
private fun CountedSource(onComposed: () -> Unit, modifier: Modifier = Modifier) {
    SideEffect { onComposed() }
    Box(modifier.background(Color.Green))
}

@Composable
private fun ColorUpdatingSource(color: () -> Color) {
    val current = color()
    Box(
        Modifier.size(64.dp)
            .navTransitionSource(DetailRoute, containerColor = current)
            .background(current),
    )
}
