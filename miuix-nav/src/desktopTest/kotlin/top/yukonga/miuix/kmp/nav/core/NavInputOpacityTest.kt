// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private data object OpacityUnder : NavKey

private data object OpacityOver : NavKey

/**
 * Entries are input-opaque within their bounds: a touch on a blank region of the top entry (no
 * in-page consumer there) must never operate the covered — invisible but still composed — entry
 * below, while the top entry's own consumers keep working.
 */
@OptIn(ExperimentalTestApi::class)
class NavInputOpacityTest {

    @Test
    fun blankRegionOfTopEntry_doesNotReachCoveredEntry() = runComposeUiTest {
        var coveredClicks = 0
        var topClicks = 0
        val backStack = navBackStackOf(OpacityUnder, OpacityOver)
        setContent {
            NavDisplay(backStack, transition = NavTransitions.None, effects = NavDisplayEffects.None) {
                entry<OpacityUnder> { Box(Modifier.fillMaxSize().clickable { coveredClicks++ }) }
                entry<OpacityOver> {
                    Box(Modifier.fillMaxSize()) {
                        Box(Modifier.size(40.dp).clickable { topClicks++ })
                    }
                }
            }
        }
        waitForIdle()

        // Blank region of the top entry (outside its corner clickable).
        onRoot().performTouchInput { click(center) }
        waitForIdle()
        assertEquals(0, coveredClicks, "a blank-region touch must not fall through to the covered entry")

        // The top entry's own consumer still works.
        onRoot().performTouchInput { click(Offset(20f, 20f)) }
        waitForIdle()
        assertEquals(1, topClicks, "the top entry's own clickable must still receive input")
        assertEquals(0, coveredClicks)
    }

    @Test
    fun blankRegionOfLeavingEntry_doesNotBlockRevealedTopEntry() = runComposeUiTest {
        mainClock.autoAdvance = false
        var revealedClicks = 0
        val backStack = navBackStackOf(OpacityUnder, OpacityOver)
        setContent {
            NavDisplay(
                backStack = backStack,
                transition = NavTransitions.MiuixDefault,
                effects = NavDisplayEffects(),
            ) {
                entry<OpacityUnder> { Box(Modifier.fillMaxSize().clickable { revealedClicks++ }) }
                entry<OpacityOver> { Box(Modifier.fillMaxSize()) }
            }
        }
        mainClock.advanceTimeBy(1000)
        waitForIdle()

        runOnIdle { backStack.removeLastOrNull() }
        mainClock.advanceTimeBy(80)
        waitForIdle()

        // Tap center, which lies inside both the parallaxed revealed top entry and the sliding-out leaving entry.
        onRoot().performTouchInput { click(Offset(width * 0.50f, centerY)) }
        waitForIdle()
        assertEquals(1, revealedClicks, "a blank leaving entry must not block touches to the revealed top entry")
    }

    @Test
    fun rapidInterruptedPushPop_keepsSettleDurationAlignedWithRest() = runComposeUiTest {
        mainClock.autoAdvance = false
        val backStack = navBackStackOf(OpacityUnder)
        var readDepthA: () -> Float = { Float.NaN }
        setContent {
            NavDisplay(
                backStack = backStack,
                transition = NavTransitions.MiuixDefault,
                effects = NavDisplayEffects(),
            ) {
                entry<OpacityUnder> {
                    val scope = LocalNavTransitionScope.current
                    readDepthA = { scope.relativeDepth }
                    Box(Modifier.fillMaxSize())
                }
                entry<OpacityOver> { Box(Modifier.fillMaxSize()) }
            }
        }
        waitForIdle()

        // Repeat push/pop interrupted every 250ms, then measure the interrupted push to completion.
        for (cycle in 0 until 5) {
            val isPush = cycle % 2 == 0
            val startMs = mainClock.currentTime
            runOnIdle {
                if (isPush) backStack.add(OpacityOver) else backStack.removeLastOrNull()
            }
            val targetD = if (isPush) 1f else 0f
            if (cycle < 4) {
                while (mainClock.currentTime - startMs < 250L) {
                    mainClock.advanceTimeByFrame()
                    waitForIdle()
                }
            } else {
                var t98 = -1L
                var finishMs = -1L
                while (mainClock.currentTime - startMs < 1000L) {
                    mainClock.advanceTimeByFrame()
                    waitForIdle()
                    val elapsed = mainClock.currentTime - startMs
                    val dist = abs(targetD - readDepthA())
                    if (t98 < 0 && dist <= 0.02f) t98 = elapsed
                    if (dist <= 0.0001f) {
                        finishMs = elapsed
                        break
                    }
                }
                assertTrue(t98 in 1..400, "interrupted push should reach 98% within 400ms, got ${t98}ms")
                assertTrue(finishMs in 1..560, "interrupted push should settle within 560ms, got ${finishMs}ms")
            }
        }
    }

    @Test
    fun committedSwipeBack_promotesRevealedTopToResumedBeforeUnload() = runComposeUiTest {
        mainClock.autoAdvance = false
        val backStack = navBackStackOf(OpacityUnder, OpacityOver)
        var underLifecycle: LifecycleOwner? = null
        var readDepthA: () -> Float = { Float.NaN }
        setContent {
            NavDisplay(
                backStack = backStack,
                transition = NavTransitions.MiuixDefault,
                effects = NavDisplayEffects.None,
            ) {
                entry<OpacityUnder> {
                    underLifecycle = LocalLifecycleOwner.current
                    val scope = LocalNavTransitionScope.current
                    readDepthA = { scope.relativeDepth }
                    Box(Modifier.fillMaxSize())
                }
                entry<OpacityOver>(swipeDismiss = NavSwipeDirection.LeftToRight) {
                    Box(Modifier.fillMaxSize())
                }
            }
        }
        mainClock.advanceTimeBy(1000)
        waitForIdle()

        // Swipe past 50% and release to commit pop while the leaving entry still settles out.
        onRoot().performTouchInput {
            down(Offset(width * 0.05f, centerY))
            repeat(6) { step -> moveTo(Offset(width * (0.05f + 0.1f * (step + 1)), centerY), delayMillis = 16) }
            up()
        }
        mainClock.advanceTimeBy(48)
        waitForIdle()

        assertEquals(listOf<NavKey>(OpacityUnder), backStack.toList())
        assertTrue(readDepthA() > 0f && readDepthA() < 0.5f, "expected mid-settle depth in (0, 0.5), got ${readDepthA()}")
        assertEquals(
            Lifecycle.State.RESUMED,
            checkNotNull(underLifecycle).lifecycle.currentState,
            "revealed top must promote to RESUMED during post-commit settle once d < 0.5",
        )
    }
}
